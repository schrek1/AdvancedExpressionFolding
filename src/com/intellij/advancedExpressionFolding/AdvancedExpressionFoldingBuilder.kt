package com.intellij.advancedExpressionFolding

import com.google.common.collect.Lists
import com.google.common.collect.Sets
import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.advancedExpressionFolding.expression.semantic.NamedArgumentGroups
import com.intellij.advancedExpressionFolding.inlay.VirtualLines
import com.intellij.advancedExpressionFolding.processor.asInstance
import com.intellij.advancedExpressionFolding.processor.cache.CacheExt.invalidateExpired
import com.intellij.advancedExpressionFolding.processor.cache.Keys
import com.intellij.advancedExpressionFolding.processor.core.BuildExpressionExt
import com.intellij.advancedExpressionFolding.processor.language.kotlin.KotlinLambdaExt
import com.intellij.advancedExpressionFolding.settings.IConfig
import com.intellij.advancedExpressionFolding.settings.State
import com.intellij.lang.ASTNode
import com.intellij.lang.folding.FoldingBuilderEx
import com.intellij.lang.folding.FoldingDescriptor
import com.intellij.openapi.editor.Document
import com.intellij.openapi.editor.FoldingGroup
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.project.DumbService
import com.intellij.openapi.project.IndexNotReadyException
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiDocumentManager
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.PsiJavaFile
import com.intellij.util.containers.CollectionFactory
import java.util.concurrent.ConcurrentHashMap

class AdvancedExpressionFoldingBuilder : FoldingBuilderEx(), IConfig by State()(), DumbAware {
    override fun buildFoldRegions(element: PsiElement, document: Document, quick: Boolean): Array<FoldingDescriptor> {
        if (!globalOn || isFoldingFile(element)) {
            return store.store(Expression.EMPTY_ARRAY, document)
        }
        // folding needs indexes; returning nothing here would make the platform drop and later re-add every plugin
        // fold expanded, so while the text is unchanged the editor keeps the last folds through indexing
        if (DumbService.isDumb(element.project)) {
            return lastFoldsByFile[element.containingFile]
                ?.takeIf { lastFolds -> lastFolds.stamp == document.modificationStamp }
                ?.descriptors
                ?: Expression.EMPTY_ARRAY
        }
        if (debugFolding) {
            preview(element, document)
        }

        val cachedDescriptors = when {
            memoryImprovement -> readCache(element, quick, document)
            else -> null
        }
        val foldingDescriptors = cachedDescriptors ?: collect(element, document)
        if (memoryImprovement && !quick && cachedDescriptors !== foldingDescriptors) {
            writeCache(element, foldingDescriptors)
        }
        // the IDE also builds folds outside a fold pass, where nobody asks for defaults; the text is the same, so are they
        val defaultsOfSameText = lastFoldsByFile[element.containingFile]
            ?.takeIf { lastFolds -> lastFolds.stamp == document.modificationStamp }
            ?.collapsedByDefault
        lastFoldsByFile[element.containingFile] =
            LastFolds(document.modificationStamp, foldingDescriptors, defaultsOfSameText ?: ConcurrentHashMap())
        return store.store(foldingDescriptors, document)
    }

    private fun isFoldingFile(element: PsiElement) =
        element.asInstance<PsiJavaFile>()?.name?.endsWith("-folded.java") == true

    private fun readCache(
        element: PsiElement,
        quick: Boolean,
        document: Document
    ): Array<FoldingDescriptor>? {
        if (!quick) {
            (element as? PsiJavaFile)?.let { file ->
                if (!file.invalidateExpired(document, false)) {
                    return file.getUserData(Keys.FULL_CACHE)
                }
            }
        }
        return null
    }

    private fun writeCache(
        element: PsiElement,
        foldingDescriptors: Array<FoldingDescriptor>
    ) {
        (element as? PsiJavaFile)?.run {
            putUserData(Keys.FULL_CACHE, foldingDescriptors)
        }
    }

    fun preview(element: PsiElement, document: Document): List<String> {
        val groupIds = Sets.newIdentityHashSet<FoldingGroup>()
        return collect(element, document).map { descriptor ->
            descriptor.group?.let(groupIds::add)
            buildString {
                append(descriptor.range.substring(document.text))
                append(" => ")
                append(descriptor.placeholderText)
                append('[')
                append(groupIds.size)
                append("-")
                append(descriptor.group?.run {
                    toString().substringAfterLast(".")
                } ?: "null")
                append(']')
            }
        }
    }

    private fun collect(
        element: PsiElement,
        document: Document
    ): Array<FoldingDescriptor> {
        //TODO: default list size based on file size
        val allDescriptors = Lists.newArrayListWithCapacity<FoldingDescriptor>(1_000)
        NamedArgumentGroups.scope {
            BuildExpressionExt.collectFoldRegionsRecursively(element, document, Sets.newIdentityHashSet(), allDescriptors)
        }
        KotlinLambdaExt.addLambdaFolds(element, document, allDescriptors)
        // a placeholder equal to the text it covers changes nothing but greys out real code
        return allDescriptors.filterNot {
            it.placeholderText == document.getText(it.range) && !VirtualLines.isLineCarrier(it.group)
        }.toTypedArray()
    }

    override fun getPlaceholderText(astNode: ASTNode) = null

    // TODO: Collapse everything by default but use these settings when actually building the folding descriptors
    override fun isCollapsedByDefault(astNode: ASTNode): Boolean {
        // folds kept through indexing can be re-created then; without indexes assume the usual collapsed state
        if (DumbService.isDumb(astNode.psi.project)) {
            return true
        }
        try {
            val element = astNode.psi
            val document = PsiDocumentManager.getInstance(astNode.psi.project).getDocument(astNode.psi.containingFile)
            document?.let {
                val expression = BuildExpressionExt.getNonSyntheticExpression(element, it)
                return expression?.isCollapsedByDefault() == true
            }
        } catch (_: IndexNotReadyException) {
            return false
        }
        return false
    }

    // the platform rebuilds a fold expanded when its default differs from the previous pass, and without indexes the
    // default can't be computed, so a fold kept through indexing must report the default it got before
    override fun isCollapsedByDefault(foldingDescriptor: FoldingDescriptor): Boolean {
        val file = foldingDescriptor.element.psi?.containingFile
        val lastFolds = file?.let(lastFoldsByFile::get)
            ?.takeIf { lastFolds -> lastFolds.stamp == file.viewProvider.document?.modificationStamp }
            ?: return super.isCollapsedByDefault(foldingDescriptor)
        return lastFolds.collapsedByDefault.getOrPut(foldingDescriptor.range) {
            super.isCollapsedByDefault(foldingDescriptor)
        }
    }

    private val debugFolding = false

    // held by the builder, not on the PSI, so a plugin unload doesn't leave plugin objects on PSI that outlives it
    private val lastFoldsByFile = CollectionFactory.createConcurrentWeakMap<PsiFile, LastFolds>()

    private class LastFolds(
        val stamp: Long,
        val descriptors: Array<FoldingDescriptor>,
        val collapsedByDefault: ConcurrentHashMap<TextRange, Boolean>
    )
}

var store: Storage = EmptyStorage

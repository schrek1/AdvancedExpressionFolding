package com.intellij.advancedExpressionFolding.processor.methodcall.collection

import com.intellij.advancedExpressionFolding.settings.AdvancedExpressionFoldingSettings
import com.intellij.codeInsight.hints.InlayInfo
import com.intellij.codeInsight.hints.ParameterNameHintsSuppressor
import com.intellij.codeInsight.hints.declarative.InlayHintsCollector
import com.intellij.codeInsight.hints.declarative.InlayHintsProvider
import com.intellij.codeInsight.hints.declarative.InlayTreeSink
import com.intellij.codeInsight.hints.declarative.InlineInlayPosition
import com.intellij.codeInsight.hints.declarative.SharedBypassCollector
import com.intellij.openapi.editor.Editor
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiExpressionList
import com.intellij.psi.PsiFile
import com.intellij.psi.PsiJavaFile
import com.intellij.psi.PsiMethodCallExpression

/** Shows `1#`, `2#`, ... before each key of a `Map.of(...)` folded into a map literal. */
class MapLiteralPairIndexInlayProvider : InlayHintsProvider {

    override fun createCollector(file: PsiFile, editor: Editor): InlayHintsCollector? =
        if (file is PsiJavaFile && mapLiteralsOn()) Collector else null

    private object Collector : SharedBypassCollector {
        override fun collectFromElement(element: PsiElement, sink: InlayTreeSink) {
            val call = element as? PsiMethodCallExpression ?: return
            if (!call.isFoldedMapOf()) return
            call.argumentList.expressions.toList().chunked(2).forEachIndexed { index, (key) ->
                val beforeKey = InlineInlayPosition(key.textRange.startOffset, relatedToPrevious = false)
                sink.addPresentation(beforeKey, hasBackground = true) {
                    text("${index + 1}#")
                }
            }
        }
    }
}

/** Hides Java's parameter name hints (`k1:`, `e1:`, `elements:`) inside a folded `Map.of`, `List.of` or `Set.of`. */
class CollectionLiteralParameterHintsSuppressor : ParameterNameHintsSuppressor {

    override fun isSuppressedFor(file: PsiFile, inlayInfo: InlayInfo): Boolean {
        val mapEntriesOn = mapEntryLiteralsOn()
        if (!mapLiteralsOn() && !mapEntriesOn) return false
        val offset = inlayInfo.offset
        val argument = generateSequence(file.findElementAt(offset)) { it.parent }
            .takeWhile { it.textRange.startOffset == offset }
            .lastOrNull() ?: return false
        val call = (argument.parent as? PsiExpressionList)?.parent as? PsiMethodCallExpression ?: return false
        return (mapLiteralsOn() && COLLECTION_FACTORIES.any { call.isQualifiedNonEmptyOf(it) }) ||
            (mapEntriesOn && call.isMapEntryFactory())
    }
}

private fun mapLiteralsOn(): Boolean {
    val state = AdvancedExpressionFoldingSettings.getInstance().state
    return state.globalOn && state.mapAndEmptyCollectionLiterals
}

private fun mapEntryLiteralsOn(): Boolean {
    val state = AdvancedExpressionFoldingSettings.getInstance().state
    return state.globalOn && state.mapEntryLiterals
}

private fun PsiMethodCallExpression.isMapEntryFactory(): Boolean =
    methodExpression.referenceName in listOf("entry", "ofEntries") &&
        resolveMethod()?.containingClass?.qualifiedName == "java.util.Map"

private val COLLECTION_FACTORIES = listOf("java.util.Map", "java.util.List", "java.util.Set")

// same scope as CollectionLiteralMethodCall: a qualified, non-empty Map.of
private fun PsiMethodCallExpression.isFoldedMapOf(): Boolean = isQualifiedNonEmptyOf("java.util.Map")

private fun PsiMethodCallExpression.isQualifiedNonEmptyOf(className: String): Boolean =
    methodExpression.referenceName == "of" &&
        methodExpression.qualifierExpression != null &&
        argumentList.expressionCount > 0 &&
        resolveMethod()?.containingClass?.qualifiedName == className

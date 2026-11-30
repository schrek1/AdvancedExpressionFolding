package com.intellij.advancedExpressionFolding.expression.semantic.lombok

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.advancedExpressionFolding.inlay.VirtualLine
import com.intellij.advancedExpressionFolding.inlay.VirtualLines
import com.intellij.advancedExpressionFolding.processor.asInstance
import com.intellij.ide.highlighter.JavaHighlightingColors
import com.intellij.lang.folding.FoldingDescriptor
import com.intellij.openapi.editor.Document
import com.intellij.openapi.editor.FoldingGroup
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiKeyword
import com.intellij.psi.PsiModifierList
import com.intellij.psi.PsiTypeElement

typealias CustomClassAnnotation = String

open class ClassAnnotationExpression(
    element: PsiElement,
    internal val customClassAnnotations: List<CustomClassAnnotation>,
    internal val elementsToFold: List<PsiElement?>,
    private val additionalExpression: Expression? = null,
    private val group: FoldingGroup? = null,
    private val annotationAboveDeclaration: Boolean = false,
    ) : Expression(element, element.textRange) {
    override fun supportsFoldRegions(document: Document, parent: Expression?): Boolean {
        return true
    }

    override fun buildFoldRegions(element: PsiElement, document: Document, parent: Expression?): Array<FoldingDescriptor> {
        val hidden = elementsToFold
            .filterNotNull()
            .filter {
                !it.textRange.isEmpty
            }.filterNot {
                it.node == null
            }
        val foldOn = findAnnotationFoldOnElement(element)
        val annotations = customClassAnnotations.joinToString(" ")
        // The line above the declaration exists only while a fold of the group is collapsed, so a group that hides
        // nothing (`@Builder` on a hand-written builder) keeps its inline placeholder.
        val ownLine = annotationAboveDeclaration && hidden.isNotEmpty()
        val group = group ?: if (ownLine) {
            VirtualLines.group(
                this::class.java.name,
                above = VirtualLine(listOf(annotations to JavaHighlightingColors.ANNOTATION_NAME_ATTRIBUTES)),
                below = null,
                indent = VirtualLines.Indent.NONE,
                aboveAt = foldOn.textRange.startOffset,
            )
        } else {
            FoldingGroup.newGroup(this::class.java.name)
        }
        val foldingDescriptors = (hidden.asSequence().map { fold(it, it.textRange, "", group) } +
            listOfNotNull(if (ownLine) null else addAnnotation(foldOn, annotations, document, group)))
            .let { sequence ->
                additionalExpression?.let {
                    sequence.plus(it.buildFoldRegions(element, document, parent))
                } ?: sequence
            }
        return foldingDescriptors.toList().toTypedArray()
    }


    private fun addAnnotation(foldOn: PsiElement, annotations: String, document: Document, group: FoldingGroup): FoldingDescriptor {
        val start = foldOn.textRange.startOffset
        val text = document.text
        // An indented declaration lets the label replace the space before the keyword, so the keyword keeps its
        // syntax colour. At column 0 only a line break precedes it, which cannot be folded without joining lines.
        if (start > 0 && (text[start - 1] == ' ' || text[start - 1] == '	')) {
            return fold(foldOn, TextRange.create(start - 1, start), " $annotations ", group)
        }
        val firstChar = text[start]
        return fold(foldOn, TextRange.create(start, start + 1), "$annotations $firstChar", group)
    }

    private fun findAnnotationFoldOnElement(clazzOrField: PsiElement): PsiElement {
        var foldOn = clazzOrField
        for (child in clazzOrField.children) {
            if (child is PsiKeyword) {
                foldOn = child
                break
            } else {
                val keyword = child.asInstance<PsiModifierList>()?.children?.firstOrNull {
                    it is PsiKeyword
                }
                if (keyword != null) {
                    foldOn = keyword
                    break
                }
                val type = child.asInstance<PsiTypeElement>()
                if (type != null) {
                    foldOn = type
                    break
                }
            }
        }
        return foldOn
    }

    private fun fold(element: PsiElement, textRange: TextRange, placeholderText: String, group: FoldingGroup): FoldingDescriptor {
        return FoldingDescriptor(element.node, textRange, group, placeholderText, true, emptySet<Any>())
    }

    override fun isNested() = true
}

package com.intellij.advancedExpressionFolding.expression.literal

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.lang.folding.FoldingDescriptor
import com.intellij.openapi.editor.Document
import com.intellij.openapi.editor.FoldingGroup
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement

/**
 * A list factory call shown as `[a, b]`. When the elements start on the line after the call, each keeps its own line
 * and `]` gets a line of its own: the real `)` when it already stands alone, otherwise a virtual line under the line
 * that opens the list. A [spread] array reads `[*array]`.
 */
class ListLiteral(
    element: PsiElement,
    textRange: TextRange,
    val items: List<Expression>,
    val spread: Boolean = false,
) : Expression(element, textRange) {

    private val openText = if (spread) "[*" else "["

    override fun supportsFoldRegions(document: Document, parent: Expression?): Boolean = true

    override fun buildFoldRegions(
        element: PsiElement,
        document: Document,
        parent: Expression?
    ): Array<FoldingDescriptor> {
        if (items.isEmpty()) {
            return arrayOf(FoldingDescriptor(element.node, textRange, newGroup(), "[]"))
        }
        val first = items.first().textRange
        val last = items.last().textRange
        val descriptors = (multiLineBrackets(document, first, last, openText, ListLiteral::class.java.name, parent)
            ?: newGroup().let { group ->
                listOfNotNull(
                    FoldingDescriptor(element.node, TextRange(textRange.startOffset, first.startOffset), group, openText),
                    closing(last.endOffset, group),
                )
            }).toMutableList()
        for (item in items) {
            descriptors += item.buildFoldRegions(item.element, document, this).toList()
        }
        return descriptors.toTypedArray()
    }

    private fun closing(lastEnd: Int, group: FoldingGroup): FoldingDescriptor? =
        if (lastEnd < textRange.endOffset) {
            FoldingDescriptor(element.node, TextRange(lastEnd, textRange.endOffset), group, "]")
        } else {
            null
        }

    private fun newGroup() = FoldingGroup.newGroup(ListLiteral::class.java.name)
}

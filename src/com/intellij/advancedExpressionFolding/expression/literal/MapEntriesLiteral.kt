package com.intellij.advancedExpressionFolding.expression.literal

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.lang.folding.FoldingDescriptor
import com.intellij.openapi.editor.Document
import com.intellij.openapi.editor.FoldingGroup
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement

/** `Map.ofEntries(Map.entry(k1, v1), Map.entry(k2, v2))` shown as `[k1: v1, k2: v2]`. */
class MapEntriesLiteral(
    element: PsiElement,
    textRange: TextRange,
    private val entries: List<MapEntry>,
) : Expression(element, textRange) {

    override fun supportsFoldRegions(document: Document, parent: Expression?): Boolean = true

    override fun buildFoldRegions(
        element: PsiElement,
        document: Document,
        parent: Expression?
    ): Array<FoldingDescriptor> {
        val group = FoldingGroup.newGroup(MapEntriesLiteral::class.java.name)
        if (entries.isEmpty()) {
            return arrayOf(FoldingDescriptor(element.node, textRange, group, "[:]"))
        }
        val first = entries.first().textRange
        val last = entries.last().textRange
        // only the parentheses' own text folds, so entries on their own lines keep their line breaks
        val descriptors = (multiLineBrackets(document, first, last, "[", MapEntriesLiteral::class.java.name, parent) ?: run {
            val openParen = (textRange.startOffset until first.startOffset).first { document.charsSequence[it] == '(' }
            listOf(
                FoldingDescriptor(element.node, TextRange(textRange.startOffset, openParen + 1), group, "["),
                FoldingDescriptor(element.node, TextRange(textRange.endOffset - 1, textRange.endOffset), group, "]"),
            )
        }).toMutableList()
        entries.forEach { entry ->
            descriptors += entry.buildFoldRegions(entry.element, document, this)
        }
        return descriptors.toTypedArray()
    }
}

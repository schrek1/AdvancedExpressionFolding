package com.intellij.advancedExpressionFolding.expression.literal

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.lang.folding.FoldingDescriptor
import com.intellij.openapi.editor.Document
import com.intellij.openapi.editor.FoldingGroup
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement

/** `Map.entry(key, value)` shown as `key: value`; only `Map.entry(`, the comma and `)` are folded. */
class MapEntry(
    element: PsiElement,
    textRange: TextRange,
    private val key: Expression,
    private val value: Expression,
) : Expression(element, textRange) {

    override fun supportsFoldRegions(document: Document, parent: Expression?): Boolean = true

    override fun buildFoldRegions(
        element: PsiElement,
        document: Document,
        parent: Expression?
    ): Array<FoldingDescriptor> {
        val group = FoldingGroup.newGroup(MapEntry::class.java.name)
        val text = document.charsSequence
        val comma = (key.textRange.endOffset until value.textRange.startOffset).first { text[it] == ',' }
        val descriptors = mutableListOf(
            FoldingDescriptor(element.node, TextRange(textRange.startOffset, key.textRange.startOffset), group, ""),
            FoldingDescriptor(element.node, TextRange(comma, comma + 1), group, ":"),
            FoldingDescriptor(element.node, TextRange(value.textRange.endOffset, textRange.endOffset), group, ""),
        )
        listOf(key, value).filter { it.supportsFoldRegions(document, this) }.forEach { part ->
            descriptors += part.buildFoldRegions(part.element, document, this)
        }
        return descriptors.toTypedArray()
    }
}

@file:Suppress("DEPRECATION")

package com.intellij.advancedExpressionFolding.expression.math.basic

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.advancedExpressionFolding.expression.Operation
import com.intellij.lang.folding.FoldingDescriptor
import com.intellij.openapi.editor.Document
import com.intellij.openapi.editor.FoldingGroup
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement

/// Shows `date.plusDays(30)` as `date + 30.days` and `instant.plus(timeout)` as `instant + timeout`.
/// `operands` are the receiver and the amount; `unitSuffix` is the unit word that follows the amount.
/// A `wrapped` one is the receiver of another call and is shown in parentheses: `(date + 30.days).atStartOfDay()`.
/// The opening `(` goes into a fold the receiver already has at its start; otherwise it takes the receiver's first
/// character into its placeholder, since a fold cannot be empty.
class TemporalArithmetic(
    element: PsiElement,
    textRange: TextRange,
    operator: String,
    operands: List<Expression>,
    private val unitSuffix: String,
    private val wrapped: Boolean = false,
) : Operation(element, textRange, operator, COMPARISON_PRIORITY, operands) {
    override fun suffixText(): String = if (wrapped) "$unitSuffix)" else unitSuffix

    override fun buildFoldRegions(
        element: PsiElement,
        document: Document,
        parent: Expression?,
    ): Array<FoldingDescriptor> {
        val descriptors = super.buildFoldRegions(element, document, parent)
        if (!wrapped) return descriptors
        val start = textRange.startOffset
        val host = descriptors
            .filter { it.range.startOffset == start && it.placeholderText != document.getText(it.range) }
            .maxByOrNull { it.range.length }
        if (host != null) {
            val index = descriptors.indexOf(host)
            descriptors[index] = FoldingDescriptor(host.element, host.range, host.group, "(" + host.placeholderText)
            return descriptors
        }
        val firstCharacter = TextRange.create(start, start + 1)
        val group = descriptors.firstOrNull()?.group ?: FoldingGroup.newGroup(javaClass.name)
        return descriptors + FoldingDescriptor(
            element.node,
            firstCharacter,
            group,
            "(" + document.getText(firstCharacter),
        )
    }

    private companion object {
        // an operand of `a.isBefore(b)` shown as `a < b` must not rank below the comparison, or that fold is dropped
        const val COMPARISON_PRIORITY = 18
    }
}

@file:Suppress("DEPRECATION")

package com.intellij.advancedExpressionFolding.expression.math.basic

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.advancedExpressionFolding.expression.Operation
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement

/// Shows `date.plusDays(30)` as `date + 30.days` and `instant.plus(timeout)` as `instant + timeout`.
/// `operands` are the receiver and the amount; `unitSuffix` is the unit word that follows the amount.
class TemporalArithmetic(
    element: PsiElement,
    textRange: TextRange,
    operator: String,
    operands: List<Expression>,
    private val unitSuffix: String,
) : Operation(element, textRange, operator, 10, operands) {
    override fun suffixText(): String = unitSuffix
}

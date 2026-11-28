package com.intellij.advancedExpressionFolding.processor.methodcall.math

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.advancedExpressionFolding.expression.semantic.SimpleExpression
import com.intellij.advancedExpressionFolding.expression.semantic.WrapperExpression
import com.intellij.advancedExpressionFolding.processor.end
import com.intellij.advancedExpressionFolding.processor.group
import com.intellij.advancedExpressionFolding.processor.methodcall.AbstractMethodCall
import com.intellij.advancedExpressionFolding.processor.methodcall.Context
import com.intellij.advancedExpressionFolding.processor.start
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiArrayAccessExpression
import com.intellij.psi.PsiExpression
import com.intellij.psi.PsiLiteralExpression
import com.intellij.psi.PsiMethodCallExpression
import com.intellij.psi.PsiParenthesizedExpression
import com.intellij.psi.PsiReferenceExpression
import com.intellij.psi.PsiThisExpression
import com.intellij.psi.PsiTypes

/**
 * Shows `java.lang.Math` calls as the Kotlin function that does the same: `Math.max(a, b)` as `maxOf(a, b)`,
 * `Math.abs(x)` as `abs(x)`, `Math.sqrt(x)` as `sqrt(x)`, `Math.pow(a, b)` as `a.pow(b)`, `Math.floor(x)` as
 * `floor(x)`, `Math.round(x)` as `x.roundToLong()`. `Math.round` returns a `long` that rounds half up, which is
 * `roundToLong()`, not `kotlin.math.round` (a `Double`, half to even).
 *
 * A call folds only when Kotlin accepts the same operand types and returns the same type: both operands of `max` /
 * `min` have one type, `sqrt`, `floor`, `ceil` and the base of `pow` are `double` (Kotlin has no `Int.pow` or
 * `sqrt(Int)`, and `Float.pow` returns a `Float`), and `round` takes a `double` or `float`. The receiver of `pow` /
 * `roundToLong` must bind tighter than a postfix call. Only the call syntax is folded; the operands stay real code.
 */
class KotlinMathMethodCall : AbstractMethodCall() {

    override fun canExecute() = kotlinMathFunctions

    override val methodNames by lazy { listOf("max", "min", "abs", "sqrt", "floor", "ceil", "pow", "round") }

    override val classNames by lazy { listOf("java.lang.Math") }

    override fun onSingleArgument(
        element: PsiMethodCallExpression,
        context: Context,
        argument: PsiExpression,
        argumentExpression: Expression
    ): Expression? = when (context.methodName) {
        "abs" -> argument.takeIf { it.isNumber() }?.let { dropQualifier(element) }
        "sqrt", "floor", "ceil" -> argument.takeIf { it.type == PsiTypes.doubleType() }?.let { dropQualifier(element) }
        "round" -> roundExtension(element, argument)
        else -> null
    }

    override fun onTwoArguments(
        element: PsiMethodCallExpression,
        context: Context,
        a1: PsiExpression,
        a2: PsiExpression,
        a1Expression: Expression,
        a2Expression: Expression
    ): Expression? = when (context.methodName) {
        "max", "min" -> if (a1.isNumber() && a1.type == a2.type) renameCall(element, context) else null
        "pow" -> if (a1.type == PsiTypes.doubleType() && a2.type in EXPONENT_TYPES && a1.bindsTighterThanCall()) {
            powExtension(element, a1, a2)
        } else {
            null
        }
        else -> null
    }

    private fun dropQualifier(element: PsiMethodCallExpression): Expression? {
        val qualifier = element.methodExpression.qualifierExpression ?: return null
        return wrap(element, TextRange.create(element.start(), qualifier.end() + 1) to "")
    }

    private fun renameCall(element: PsiMethodCallExpression, context: Context): Expression? {
        val name = if (context.methodName == "max") "maxOf" else "minOf"
        val nameEnd = element.methodExpression.referenceNameElement?.textRange?.endOffset ?: return null
        return wrap(element, TextRange.create(element.start(), nameEnd) to name)
    }

    private fun roundExtension(element: PsiMethodCallExpression, argument: PsiExpression): Expression? {
        val extension = when (argument.type) {
            PsiTypes.doubleType() -> ".roundToLong()"
            PsiTypes.floatType() -> ".roundToInt()"
            else -> return null
        }
        if (!argument.bindsTighterThanCall()) {
            return null
        }
        return wrap(
            element,
            TextRange.create(element.start(), argument.start()) to "",
            TextRange.create(argument.end(), element.end()) to extension,
        )
    }

    private fun powExtension(element: PsiMethodCallExpression, base: PsiExpression, exponent: PsiExpression) =
        wrap(
            element,
            TextRange.create(element.start(), base.start()) to "",
            TextRange.create(base.end(), exponent.start()) to ".pow(",
        )

    private fun wrap(element: PsiMethodCallExpression, vararg folds: Pair<TextRange, String>): Expression {
        val group = KotlinMathMethodCall::class.group()
        return WrapperExpression(
            element,
            element.textRange,
            folds.map { (range, text) -> SimpleExpression(element, range, text, group) }
        )
    }

    private fun PsiExpression.isNumber() = type in NUMBER_TYPES

    // the base becomes the receiver of `.pow(…)` / `.roundToLong()`, so it must bind tighter than a postfix call
    private fun PsiExpression.bindsTighterThanCall() =
        this is PsiReferenceExpression || this is PsiMethodCallExpression || this is PsiLiteralExpression ||
            this is PsiParenthesizedExpression || this is PsiArrayAccessExpression || this is PsiThisExpression

    private companion object {
        val NUMBER_TYPES = listOf(PsiTypes.intType(), PsiTypes.longType(), PsiTypes.floatType(), PsiTypes.doubleType())
        val EXPONENT_TYPES = listOf(PsiTypes.intType(), PsiTypes.doubleType())
    }
}

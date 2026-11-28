package com.intellij.advancedExpressionFolding.processor.methodcall.basic

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.advancedExpressionFolding.expression.operation.basic.Equal
import com.intellij.advancedExpressionFolding.processor.methodcall.AbstractMethodCall
import com.intellij.advancedExpressionFolding.processor.methodcall.Context
import com.intellij.psi.JavaTokenType
import com.intellij.psi.PsiAssignmentExpression
import com.intellij.psi.PsiConditionalExpression
import com.intellij.psi.PsiExpression
import com.intellij.psi.PsiInstanceOfExpression
import com.intellij.psi.PsiLambdaExpression
import com.intellij.psi.PsiMethodCallExpression
import com.intellij.psi.PsiMethodReferenceExpression
import com.intellij.psi.PsiParenthesizedExpression
import com.intellij.psi.PsiPolyadicExpression

/**
 * Folds the null-safe two-argument `Objects.equals(a, b)` (JDK, also Guava `Objects.equal` and Spring
 * `ObjectUtils.nullSafeEquals`) like the instance `a.equals(b)`: Kotlin's `==` is exactly that null-safe comparison.
 * `Objects.deepEquals` and `Arrays.equals` stay unfolded because `==` would hide that they compare array contents.
 */
class ObjectsEqualsMethodCall : AbstractMethodCall() {
    override fun canExecute() = comparingExpressionsCollapse

    override val methodNames by lazy { listOf("equals", "equal", "nullSafeEquals") }

    override val classNames by lazy {
        listOf("java.util.Objects", "com.google.common.base.Objects", "org.springframework.util.ObjectUtils")
    }

    override fun onTwoArguments(
        element: PsiMethodCallExpression,
        context: Context,
        a1: PsiExpression,
        a2: PsiExpression,
        a1Expression: Expression,
        a2Expression: Expression
    ): Expression? {
        if (!standsOnItsOwn(a1) || !standsOnItsOwn(a2) || !fitsItsParent(element)) {
            return null
        }
        return Equal(element, element.textRange, listOf(a1Expression, a2Expression))
    }

    // `a ≡ b` has no parentheses, so an operand that binds looser than `≡` would read as another expression
    private fun standsOnItsOwn(argument: PsiExpression): Boolean =
        argument !is PsiConditionalExpression &&
            argument !is PsiAssignmentExpression &&
            argument !is PsiLambdaExpression &&
            argument !is PsiMethodReferenceExpression &&
            argument !is PsiInstanceOfExpression &&
            argument !is PsiPolyadicExpression

    // inside `x == Objects.equals(a, b)` the folded `a ≡ b` would be read with the wrong grouping
    private fun fitsItsParent(call: PsiMethodCallExpression): Boolean {
        var outer = call.parent
        while (outer is PsiParenthesizedExpression) {
            outer = outer.parent
        }
        val polyadic = outer as? PsiPolyadicExpression ?: return true
        return polyadic.operationTokenType == JavaTokenType.ANDAND || polyadic.operationTokenType == JavaTokenType.OROR
    }
}

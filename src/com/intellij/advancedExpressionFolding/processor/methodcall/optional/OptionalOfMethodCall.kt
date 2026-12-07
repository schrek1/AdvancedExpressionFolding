package com.intellij.advancedExpressionFolding.processor.methodcall.optional

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.advancedExpressionFolding.expression.operation.optional.OptionalOf
import com.intellij.advancedExpressionFolding.processor.methodcall.Context
import com.intellij.psi.PsiExpression
import com.intellij.psi.PsiMethodCallExpression
import com.intellij.psi.PsiReferenceExpression

class OptionalOfMethodCall : AbstractOptionalMethodCall() {
    override val methodNames by lazy { listOf("of") }
    
    override fun onSingleArgument(
        element: PsiMethodCallExpression,
        context: Context,
        argument: PsiExpression,
        argumentExpression: Expression
    ): Expression? = if (element.isChainReceiver()) {
        OptionalOf(
            element,
            element.textRange,
            context.getOperands()
        )
    } else {
        null
    }
}

/** Standalone, `x!!` would read as unwrapping the value that `Optional.of` actually wraps. */
private fun PsiMethodCallExpression.isChainReceiver(): Boolean {
    val reference = parent as? PsiReferenceExpression ?: return false
    return reference.qualifierExpression == this && reference.parent is PsiMethodCallExpression
}

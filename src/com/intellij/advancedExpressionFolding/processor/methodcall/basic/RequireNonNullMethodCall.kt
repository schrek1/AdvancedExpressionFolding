package com.intellij.advancedExpressionFolding.processor.methodcall.basic

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.advancedExpressionFolding.processor.language.kotlin.NullCheckHelperExt
import com.intellij.advancedExpressionFolding.processor.language.kotlin.PreconditionExt
import com.intellij.advancedExpressionFolding.processor.methodcall.AbstractMethodCall
import com.intellij.advancedExpressionFolding.processor.methodcall.Context
import com.intellij.psi.PsiExpression
import com.intellij.psi.PsiMethodCallExpression

class RequireNonNullMethodCall : AbstractMethodCall() {
    override val methodNames by lazy { listOf("requireNonNull", "requireNotNull", "checkNotNull") }

    // Any class may hold the helper: `Objects` and Guava by name, a project's own by its body.
    private fun Context.isNullCheck() =
        NullCheckHelperExt.isKnownNullCheck(className, methodName) || NullCheckHelperExt.isNullCheckHelper(method)

    override fun onSingleArgument(
        element: PsiMethodCallExpression,
        context: Context,
        argument: PsiExpression,
        argumentExpression: Expression
    ): Expression? = if (context.isNullCheck()) {
        PreconditionExt.getRequireNonNullExpression(element, argument, null, context.document)
    } else {
        null
    }

    override fun onTwoArguments(
        element: PsiMethodCallExpression,
        context: Context,
        a1: PsiExpression,
        a2: PsiExpression,
        a1Expression: Expression,
        a2Expression: Expression
    ): Expression? = if (context.isNullCheck()) {
        PreconditionExt.getRequireNonNullExpression(element, a1, a2, context.document)
    } else {
        null
    }
}

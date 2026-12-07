package com.intellij.advancedExpressionFolding.processor.methodcall.optional

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.advancedExpressionFolding.expression.operation.optional.OptionalGapElvis
import com.intellij.advancedExpressionFolding.expression.operation.optional.OptionalOrElseElvis
import com.intellij.advancedExpressionFolding.processor.core.BuildExpressionExt.getAnyExpression
import com.intellij.advancedExpressionFolding.processor.end
import com.intellij.advancedExpressionFolding.processor.methodcall.Context
import com.intellij.advancedExpressionFolding.processor.start
import com.intellij.advancedExpressionFolding.processor.toTextRange
import com.intellij.advancedExpressionFolding.processor.util.Helper
import com.intellij.openapi.util.TextRange
import com.intellij.psi.JavaTokenType
import com.intellij.psi.PsiComment
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiExpression
import com.intellij.psi.PsiExpressionList
import com.intellij.psi.PsiLambdaExpression
import com.intellij.psi.PsiLiteralExpression
import com.intellij.psi.PsiMethodCallExpression
import com.intellij.psi.PsiMethodReferenceExpression
import com.intellij.psi.PsiThisExpression
import com.intellij.psi.util.PsiTreeUtil

/**
 * `orElse(x)` as `?: x`. `orElseGet(supplier)` as `?: expr`, as the right side of `?:` is already lazy:
 * `() -> expr` and `this::m` / `x::m` / `T::m` / `T::new` become `expr`, `m()`, `x.m()`, `T.m()`, `T()`.
 * A block lambda stays unfolded, as its statements would need a `run { }` wrapper.
 * `orElse(null)` is hidden entirely, as `x ?: null` is just `x`.
 */
class OptionalOrElseMethodCall : AbstractOptionalMethodCall() {
    override val methodNames by lazy { listOf("orElseGet", "orElse") }
    
    override fun onSingleArgument(
        element: PsiMethodCallExpression,
        context: Context,
        argument: PsiExpression,
        argumentExpression: Expression
    ): Expression? {
        if (element.methodExpression.referenceName == "orElseGet") {
            return orElseGetElvis(element, context, argument)
        }
        if (argument.isNullLiteral()) {
            return hiddenOrElseNull(element, context)
        }
        if (Helper.findChildByTypeHierarchy(element, PsiExpressionList::class.java, PsiExpressionList::class.java) != null) {
            return OptionalOrElseElvis(
                element,
                element.textRange,
                context.getOperands()
            )
        }
        return null
    }

    /** `x ?: null` is just `x`, so the whole `.orElse(null)` is hidden. */
    private fun hiddenOrElseNull(element: PsiMethodCallExpression, context: Context): Expression? {
        val dot = element.methodExpression.node.findChildByType(JavaTokenType.DOT)?.psi ?: return null
        if (hasDirectComment(element.argumentList)) return null
        val gap = (dot.start() to element.end()).toTextRange() to ""
        return OptionalGapElvis(element, listOf(gap), listOf(context.qualifierExpr))
    }

    private fun PsiExpression.isNullLiteral() = this is PsiLiteralExpression && text == "null"

    private fun orElseGetElvis(element: PsiMethodCallExpression, context: Context, argument: PsiExpression): Expression? {
        val dot = element.methodExpression.node.findChildByType(JavaTokenType.DOT)?.psi ?: return null
        // A comment would end up inside a hidden span, so it keeps the call as Java.
        if (hasDirectComment(argument) || hasDirectComment(element.argumentList)) return null
        val document = context.document
        val elvis = spaceBeforeElvis(dot, document) + "?: "
        val gaps = mutableListOf<Pair<TextRange, String>>()
        val children = mutableListOf(context.qualifierExpr)
        when (argument) {
            is PsiLambdaExpression -> {
                val body = argument.body as? PsiExpression ?: return null
                if (argument.parameterList.parametersCount != 0) return null
                gaps += (dot.start() to body.start()).toTextRange() to elvis
                gaps += (body.end() to element.end()).toTextRange() to ""
                children += getAnyExpression(body, document)
            }

            is PsiMethodReferenceExpression -> {
                val qualifier = argument.qualifier ?: return null
                val name = argument.referenceNameElement ?: return null
                if (argument.parameterList?.typeArguments?.isNotEmpty() == true) return null
                when {
                    argument.isConstructor -> {
                        gaps += (dot.start() to qualifier.start()).toTextRange() to elvis
                        gaps += (qualifier.end() to element.end()).toTextRange() to "()"
                    }

                    qualifier is PsiThisExpression -> {
                        gaps += (dot.start() to name.start()).toTextRange() to elvis
                        gaps += (name.end() to element.end()).toTextRange() to "()"
                    }

                    else -> {
                        gaps += (dot.start() to qualifier.start()).toTextRange() to elvis
                        gaps += (qualifier.end() to name.start()).toTextRange() to "."
                        gaps += (name.end() to element.end()).toTextRange() to "()"
                        (qualifier as? PsiExpression)?.let { children += getAnyExpression(it, document) }
                    }
                }
            }

            else -> return null
        }
        return OptionalGapElvis(element, gaps, children)
    }

    private fun hasDirectComment(element: PsiElement?) =
        element != null && PsiTreeUtil.getChildrenOfType(element, PsiComment::class.java)?.isNotEmpty() == true
}

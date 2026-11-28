package com.intellij.advancedExpressionFolding.processor.methodcall.nullable

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.advancedExpressionFolding.expression.semantic.SimpleExpression
import com.intellij.advancedExpressionFolding.expression.semantic.WrapperExpression
import com.intellij.advancedExpressionFolding.processor.group
import com.intellij.advancedExpressionFolding.processor.methodcall.AbstractMethodCall
import com.intellij.advancedExpressionFolding.processor.methodcall.Context
import com.intellij.advancedExpressionFolding.processor.methodcall.NeedsQualifier
import com.intellij.advancedExpressionFolding.processor.start
import com.intellij.openapi.util.TextRange
import com.intellij.psi.CommonClassNames
import com.intellij.psi.JavaTokenType
import com.intellij.psi.PsiMethodCallExpression
import com.intellij.psi.PsiPrefixExpression
import com.intellij.psi.util.InheritanceUtil

/**
 * Folds a negated `x.isEmpty()` on a collection, map or string into `x.isNotEmpty()`: the `!` and the name are the
 * only changed text. `Optional.isEmpty()` has no such Kotlin extension and keeps its other folds.
 */
class NotEmptyMethodCall : AbstractMethodCall(), NeedsQualifier {

    override fun canExecute() = nullOrEmpty

    override val methodNames by lazy { listOf("isEmpty") }

    override fun onNoArguments(element: PsiMethodCallExpression, context: Context): Expression? {
        val negation = (element.parent as? PsiPrefixExpression)
            ?.takeIf { it.operationTokenType == JavaTokenType.EXCL } ?: return null
        val receiver = element.methodExpression.qualifierExpression ?: return null
        if (EMPTINESS_TYPES.none { InheritanceUtil.isInheritor(receiver.type, it) }) {
            return null
        }
        val group = NotEmptyMethodCall::class.group()
        val folds = listOf(
            SimpleExpression(negation, TextRange.create(negation.start(), receiver.start()), "", group),
            SimpleExpression(element, context.identifier.textRange, "isNotEmpty", group),
        )
        // spanning the `!` lets the negation hand its node to this expression; the receiver's own folds come through the chain
        return WrapperExpression(element, negation.textRange, folds + context.qualifierExpr)
    }

    private companion object {
        val EMPTINESS_TYPES = listOf(
            CommonClassNames.JAVA_UTIL_COLLECTION,
            CommonClassNames.JAVA_UTIL_MAP,
            CommonClassNames.JAVA_LANG_CHAR_SEQUENCE,
        )
    }
}

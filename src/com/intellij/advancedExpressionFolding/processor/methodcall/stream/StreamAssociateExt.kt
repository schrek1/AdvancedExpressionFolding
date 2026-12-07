package com.intellij.advancedExpressionFolding.processor.methodcall.stream

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.advancedExpressionFolding.expression.operation.stream.StreamSpreadChain
import com.intellij.advancedExpressionFolding.processor.end
import com.intellij.advancedExpressionFolding.processor.methodcall.stream.StreamSpreadChainExt.COLLECTORS
import com.intellij.advancedExpressionFolding.processor.methodcall.stream.StreamSpreadChainExt.STREAM
import com.intellij.advancedExpressionFolding.processor.methodcall.stream.StreamSpreadChainExt.isCallOf
import com.intellij.advancedExpressionFolding.processor.methodcall.stream.StreamSpreadChainExt.propertyName
import com.intellij.advancedExpressionFolding.processor.methodcall.stream.StreamSpreadChainExt.qualifierCall
import com.intellij.advancedExpressionFolding.processor.start
import com.intellij.advancedExpressionFolding.settings.State
import com.intellij.advancedExpressionFolding.settings.state.ICollectionsStreamsState
import com.intellij.openapi.util.TextRange
import com.intellij.psi.CommonClassNames
import com.intellij.psi.JavaTokenType
import com.intellij.psi.PsiComment
import com.intellij.psi.PsiExpression
import com.intellij.psi.PsiJavaToken
import com.intellij.psi.PsiLambdaExpression
import com.intellij.psi.PsiMethod
import com.intellij.psi.PsiMethodCallExpression
import com.intellij.psi.PsiMethodReferenceExpression
import com.intellij.psi.PsiReferenceExpression
import com.intellij.psi.util.InheritanceUtil
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.psi.util.PsiUtil

/**
 * `items.stream().collect(toMap(Type::getId, identity()))` → `items.associateBy { it.id }`; a value accessor gives
 * `associate { it.id to it.amount }`, an `identity()` key `associateWith { it.amount }`.
 *
 * Key and value must be a getter / record accessor reference, or `identity()` / `x -> x`. A keep-last merge matches
 * Kotlin's `associate`; a keep-first merge adds `distinctBy { it.key }`. Any other merge, a map supplier or a lambda
 * stays unfolded.
 */
object StreamAssociateExt : ICollectionsStreamsState by State()() {

    private const val FUNCTION = "java.util.function.Function"

    fun createExpression(terminal: PsiMethodCallExpression): Expression? {
        if (!streamAssociate || terminal.methodExpression.referenceName != "collect" || !terminal.isCallOf(STREAM)) {
            return null
        }
        val toMap = terminal.argumentList.expressions.singleOrNull() as? PsiMethodCallExpression ?: return null
        if (toMap.methodExpression.referenceName != "toMap" || !toMap.isCallOf(COLLECTORS)) {
            return null
        }
        val arguments = toMap.argumentList.expressions
        if (arguments.size !in 2..3) {
            return null
        }
        val key = if (arguments[0].isIdentity()) null else arguments[0].accessedProperty() ?: return null
        val value = if (arguments[1].isIdentity()) null else arguments[1].accessedProperty() ?: return null
        if (key == null && value == null) {
            return null
        }
        val keepFirst = when (arguments.getOrNull(2)?.let(::keptMergeArgument)) {
            null -> if (arguments.size == 3) return null else false
            0 -> true
            else -> false
        }

        val stream = terminal.qualifierCall()?.takeIf { it.methodExpression.referenceName == "stream" && it.argumentList.isEmpty }
        val collectionReceiver = stream?.methodExpression?.qualifierExpression
            ?.takeIf { InheritanceUtil.isInheritor(it.type, CommonClassNames.JAVA_UTIL_COLLECTION) }
        val receiver = collectionReceiver ?: terminal.methodExpression.qualifierExpression ?: return null
        // a chain kept on its own lines folds only from the `.` of `collect`, so its line breaks stay
        val foldStart = if (collectionReceiver != null) receiver.end() else terminal.collectDot()?.start() ?: return null
        if (PsiTreeUtil.findChildrenOfType(terminal, PsiComment::class.java).any { it.start() >= foldStart }) {
            return null
        }

        val associate = when {
            key == null -> "associateWith { it.$value }"
            value == null -> "associateBy { it.$key }"
            else -> "associate { it.$key to it.$value }"
        }
        val distinct = if (key == null) ".distinct()" else ".distinctBy { it.$key }"
        val placeholder = (if (keepFirst) distinct else "") + ".$associate"
        return StreamSpreadChain(terminal, receiver, listOf(TextRange(foldStart, terminal.end()) to placeholder))
    }

    private fun PsiExpression.accessedProperty(): String? =
        ((this as? PsiMethodReferenceExpression)?.resolve() as? PsiMethod)?.propertyName()

    private fun PsiExpression.isIdentity(): Boolean = when (this) {
        is PsiMethodCallExpression -> methodExpression.referenceName == "identity" && argumentList.isEmpty &&
                resolveMethod()?.containingClass?.qualifiedName == FUNCTION
        is PsiLambdaExpression -> parameterList.parameters.singleOrNull()?.let { it == bodyReference() } == true
        else -> false
    }

    /** The index of the parameter a `(first, second) -> first` merge returns, or null for any other merge. */
    private fun keptMergeArgument(merge: PsiExpression): Int? {
        val lambda = merge as? PsiLambdaExpression ?: return null
        val parameters = lambda.parameterList.parameters.takeIf { it.size == 2 } ?: return null
        return parameters.indexOf(lambda.bodyReference()).takeIf { it >= 0 }
    }

    private fun PsiLambdaExpression.bodyReference() =
        (PsiUtil.skipParenthesizedExprDown(body as? PsiExpression) as? PsiReferenceExpression)?.resolve()

    private fun PsiMethodCallExpression.collectDot() =
        methodExpression.children.lastOrNull { it is PsiJavaToken && it.tokenType == JavaTokenType.DOT }
}

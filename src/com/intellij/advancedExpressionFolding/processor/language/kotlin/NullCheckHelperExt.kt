package com.intellij.advancedExpressionFolding.processor.language.kotlin

import com.intellij.psi.JavaTokenType
import com.intellij.psi.PsiBlockStatement
import com.intellij.psi.PsiExpression
import com.intellij.psi.PsiExpressionStatement
import com.intellij.psi.PsiIfStatement
import com.intellij.psi.PsiLiteralExpression
import com.intellij.psi.PsiMethod
import com.intellij.psi.PsiMethodCallExpression
import com.intellij.psi.PsiParameter
import com.intellij.psi.PsiParenthesizedExpression
import com.intellij.psi.PsiPolyadicExpression
import com.intellij.psi.PsiReferenceExpression
import com.intellij.psi.PsiReturnStatement
import com.intellij.psi.PsiStatement
import com.intellij.psi.PsiThrowStatement
import com.intellij.psi.util.CachedValueProvider
import com.intellij.psi.util.CachedValuesManager
import com.intellij.psi.util.PsiModificationTracker

/**
 * Recognises a project's own null-check helper by its source: a static method named `requireNotNull`,
 * `requireNonNull` or `checkNotNull` whose body only checks its first parameter for null and returns it.
 */
object NullCheckHelperExt {

    private const val OBJECTS = "java.util.Objects"
    private const val GUAVA_PRECONDITIONS = "com.google.common.base.Preconditions"
    private const val MAX_DELEGATION_DEPTH = 3
    private val HELPER_NAMES = setOf("requireNotNull", "requireNonNull", "checkNotNull")
    private val GUAVA_CHECKS = setOf("checkArgument", "checkState")

    fun isKnownNullCheck(className: String, methodName: String): Boolean =
        (className == OBJECTS && methodName == "requireNonNull") ||
            (className == GUAVA_PRECONDITIONS && methodName == "checkNotNull")

    /** A compiled method has no body to read, so only the known list above folds it. */
    fun isNullCheckHelper(method: PsiMethod): Boolean =
        method.name in HELPER_NAMES && CachedValuesManager.getCachedValue(method) {
            CachedValueProvider.Result.create(analyze(method, MAX_DELEGATION_DEPTH), PsiModificationTracker.MODIFICATION_COUNT)
        }

    private fun analyze(method: PsiMethod, depth: Int): Boolean {
        val body = method.body ?: return false
        val parameter = method.parameterList.parameters.firstOrNull() ?: return false
        if (!method.hasModifierProperty("static") || method.returnType?.canonicalText != parameter.type.canonicalText) {
            return false
        }
        val statements = body.statements
        val returned = (statements.lastOrNull() as? PsiReturnStatement)?.returnValue ?: return false
        val before = statements.dropLast(1)
        return when {
            returned.isReferenceTo(parameter) -> before.isNotEmpty() && before.all { it.isNullCheckOf(parameter) }
            else -> before.all { it.isNullCheckOf(parameter) } && returned.isNullCheckResult(parameter, depth)
        }
    }

    private fun PsiExpression.isNullCheckResult(parameter: PsiParameter, depth: Int): Boolean {
        val call = unwrap() as? PsiMethodCallExpression ?: return false
        if (call.argumentList.expressions.firstOrNull()?.isReferenceTo(parameter) != true) {
            return false
        }
        val callee = call.resolveMethod() ?: return false
        val className = callee.containingClass?.qualifiedName
        return when {
            className != null && isKnownNullCheck(className, callee.name) -> true
            depth > 1 && callee.name in HELPER_NAMES -> analyze(callee, depth - 1)
            else -> false
        }
    }

    private fun PsiStatement.isNullCheckOf(parameter: PsiParameter): Boolean = when (this) {
        is PsiIfStatement -> elseBranch == null && condition.isComparisonWithNull(parameter, JavaTokenType.EQEQ) &&
            thenBranch.isThrow()
        is PsiExpressionStatement -> (expression as? PsiMethodCallExpression)?.let { call ->
            call.methodExpression.referenceName in GUAVA_CHECKS &&
                call.argumentList.expressions.firstOrNull().isComparisonWithNull(parameter, JavaTokenType.NE)
        } ?: false
        else -> false
    }

    private fun PsiStatement?.isThrow(): Boolean = when (this) {
        is PsiThrowStatement -> true
        is PsiBlockStatement -> codeBlock.statements.singleOrNull() is PsiThrowStatement
        else -> false
    }

    private fun PsiExpression?.isComparisonWithNull(parameter: PsiParameter, token: com.intellij.psi.tree.IElementType): Boolean {
        val comparison = this?.unwrap() as? PsiPolyadicExpression ?: return false
        val operands = comparison.operands
        return comparison.operationTokenType == token && operands.size == 2 &&
            ((operands[0].isReferenceTo(parameter) && operands[1].isNullLiteral()) ||
                (operands[1].isReferenceTo(parameter) && operands[0].isNullLiteral()))
    }

    private fun PsiExpression.unwrap(): PsiExpression =
        (this as? PsiParenthesizedExpression)?.expression?.unwrap() ?: this

    private fun PsiExpression.isNullLiteral() = (unwrap() as? PsiLiteralExpression)?.type == com.intellij.psi.PsiTypes.nullType()

    private fun PsiExpression.isReferenceTo(parameter: PsiParameter) =
        (unwrap() as? PsiReferenceExpression)?.resolve() == parameter
}

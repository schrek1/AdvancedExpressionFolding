package com.intellij.advancedExpressionFolding.processor.language.kotlin

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.advancedExpressionFolding.expression.semantic.SimpleExpression
import com.intellij.advancedExpressionFolding.expression.semantic.WrapperExpression
import com.intellij.advancedExpressionFolding.processor.core.BuildExpressionExt
import com.intellij.advancedExpressionFolding.processor.end
import com.intellij.advancedExpressionFolding.processor.group
import com.intellij.advancedExpressionFolding.processor.methodcall.nullable.NullOrEmptyUtilMethodCall
import com.intellij.advancedExpressionFolding.processor.start
import com.intellij.advancedExpressionFolding.processor.util.Helper
import com.intellij.advancedExpressionFolding.settings.State
import com.intellij.advancedExpressionFolding.settings.state.IKotlinLanguageState
import com.intellij.openapi.editor.Document
import com.intellij.openapi.util.TextRange
import com.intellij.psi.JavaTokenType
import com.intellij.psi.PsiBinaryExpression
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiExpression
import com.intellij.psi.PsiLiteralExpression
import com.intellij.psi.PsiMethodCallExpression
import com.intellij.psi.PsiParenthesizedExpression
import com.intellij.psi.PsiPolyadicExpression
import com.intellij.psi.PsiPrefixExpression
import com.intellij.psi.PsiReferenceExpression
import com.intellij.psi.PsiThisExpression
import com.intellij.psi.PsiVariable
import com.intellij.psi.tree.IElementType

/**
 * Folds `x == null || x.isEmpty()` into `x.isNullOrEmpty()` and `x != null && !x.isEmpty()` into `x.isNotEmpty()`
 * (a non-empty value is never null); `length()` / `size()` compared with `0` count as the emptiness check too.
 *
 * Only a plain local, parameter or field (`x` or `this.x`) qualifies, so the fold never hides a second call.
 *
 * A null check of the owner folds into a safe call: `o == null || isBlank(o.getX())` reads `o?.x.isNullOrBlank()`,
 * `o != null && isNotBlank(o.getX())` reads `!o?.x.isNullOrBlank()`.
 */
object NullOrEmptyExt : IKotlinLanguageState by State()() {

    fun createExpression(element: PsiPolyadicExpression, document: Document): Expression? {
        if (!nullOrEmpty) {
            return null
        }
        val operands = element.operands
        val folds = mutableListOf<Expression>()
        val foldedOperands = mutableSetOf<PsiExpression>()
        var index = 0
        while (index < operands.size - 1) {
            val nullCheck = operands[index]
            val emptinessCheck = operands[index + 1]
            val token = element.getTokenBeforeOperand(emptinessCheck)?.tokenType
            val match = token?.let { match(nullCheck, it, emptinessCheck) }
            if (match == null) {
                val ownerFolds = token?.let { ownerFolds(element, nullCheck, it, emptinessCheck, document) }
                if (ownerFolds == null) {
                    index++
                    continue
                }
                folds += ownerFolds
                foldedOperands += nullCheck
                foldedOperands += emptinessCheck
                index += 2
                continue
            }
            folds += foldsOf(element, nullCheck, emptinessCheck, match, token == JavaTokenType.ANDAND)
            foldedOperands += nullCheck
            foldedOperands += emptinessCheck
            index += 2
        }
        if (folds.isEmpty()) {
            return null
        }
        // not nested: a fold inside a folded pair (e.g. `isEmpty()` read as `empty`) would cover the new method name
        val untouched = mutableListOf<Expression>()
        operands.filterNot { it in foldedOperands }.forEach { operand ->
            val expression = BuildExpressionExt.getNonSyntheticExpression(operand, document)
            expression?.let { untouched += it }
            if (expression == null || expression.isNested()) {
                Helper.findChildExpressions(operand, untouched, document)
            }
        }
        if (operands.size == 2 && foldedOperands.size == 2) {
            folds += redundantParentheses(element)
        }
        return WrapperExpression(element, element.textRange, folds + untouched, nested = false)
    }

    /** The parentheses of `a && (o == null || isBlank(o.x))` hold one postfix call once merged, so they add nothing. */
    private fun redundantParentheses(element: PsiPolyadicExpression): List<Expression> {
        val parenthesized = element.parent as? PsiParenthesizedExpression ?: return emptyList()
        val outer = parenthesized.parent as? PsiPolyadicExpression ?: return emptyList()
        if (outer.operationTokenType != JavaTokenType.ANDAND && outer.operationTokenType != JavaTokenType.OROR) {
            return emptyList()
        }
        val group = NullOrEmptyExt::class.group()
        return listOf(
            SimpleExpression(element, TextRange.create(parenthesized.start(), element.start()), "", group),
            SimpleExpression(element, TextRange.create(element.end(), parenthesized.end()), "", group),
        )
    }

    /**
     * Hides as little as possible: the null check with a negating `!`, the method name (`isEmpty` / `size` /
     * `length` read as `isNullOrEmpty` / `isNotEmpty`) and a `== 0` / `> 0` comparison. The variable, the dot and the
     * parentheses stay code.
     */
    private fun foldsOf(
        element: PsiPolyadicExpression,
        nullCheck: PsiExpression,
        emptinessCheck: PsiExpression,
        call: PsiMethodCallExpression,
        negated: Boolean
    ): List<Expression> {
        val group = NullOrEmptyExt::class.group()
        val receiver = call.methodExpression.qualifierExpression ?: return emptyList()
        val methodName = call.methodExpression.referenceNameElement ?: return emptyList()
        val folds = mutableListOf<Expression>(
            SimpleExpression(element, TextRange.create(nullCheck.start(), receiver.start()), "", group),
            SimpleExpression(element, methodName.textRange, if (negated) "isNotEmpty" else "isNullOrEmpty", group)
        )
        if (emptinessCheck is PsiBinaryExpression) {
            folds += SimpleExpression(element, TextRange.create(call.end(), emptinessCheck.end()), "", group)
        }
        return folds
    }

    /**
     * Merges `o == null || isBlank(o.x)` (also `isEmpty`, and `o.x.isEmpty()`) into `o?.x.isNullOrBlank()`, and
     * `o != null && isNotBlank(o.x)` into `!o?.x.isNullOrBlank()`: a null `o` makes the safe call null, which
     * `isNullOrBlank()` reads as blank, exactly what the `||` short-circuit returned. Only `o` and `.` / `?.` change.
     */
    private fun ownerFolds(
        element: PsiPolyadicExpression,
        nullCheck: PsiExpression,
        token: IElementType,
        second: PsiExpression,
        document: Document
    ): List<Expression>? {
        val negated = when (token) {
            JavaTokenType.OROR -> false
            JavaTokenType.ANDAND -> true
            else -> return null
        }
        val owner = nullComparedVariable(nullCheck, if (negated) JavaTokenType.NE else JavaTokenType.EQEQ) ?: return null
        val group = NullOrEmptyExt::class.group()
        val instanceCall = (second as? PsiMethodCallExpression)?.takeIf { !negated && it.isCallOf("isEmpty") }
        val extension: String
        val member: PsiExpression
        var methodName: PsiElement? = null
        var replacement = ""
        var tail: TextRange? = null
        if (instanceCall != null) {
            member = instanceCall.methodExpression.qualifierExpression ?: return null
            methodName = instanceCall.methodExpression.referenceNameElement ?: return null
            extension = "isNullOrEmpty"
        } else {
            val call = (second as? PsiMethodCallExpression)
                ?: ((second as? PsiPrefixExpression)?.operand as? PsiMethodCallExpression)
                ?: return null
            val check = NullOrEmptyUtilMethodCall.classify(call) ?: return null
            if (check.notForm != negated || (second is PsiPrefixExpression && check.negation == null)) {
                return null
            }
            member = check.argument
            replacement = if (negated) "!" else ""
            tail = TextRange.create(member.end(), second.end())
            extension = if (check.blank) ".isNullOrBlank()" else ".isNullOrEmpty()"
        }
        val dot = (member as? PsiMethodCallExpression)?.takeIf { it.argumentList.isEmpty }?.methodExpression?.dotOf(owner)
            ?: (member as? PsiReferenceExpression)?.dotOf(owner)
            ?: return null
        val folds = mutableListOf<Expression>(
            SimpleExpression(element, TextRange.create(nullCheck.start(), member.start()), replacement, group),
            SimpleExpression(element, dot, "?.", group),
        )
        if (methodName != null) {
            folds += SimpleExpression(element, methodName.textRange, extension, group)
        } else if (tail != null) {
            folds += SimpleExpression(element, tail, extension, group)
        }
        // the member's own folds (`getName()` read as `name`) stay
        BuildExpressionExt.getNonSyntheticExpression(member, document)?.let { folds += it }
        return folds
    }

    /** @return the `.` after the null-checked [owner] when this reference reads `owner.x`, so the safe call can use it */
    private fun PsiReferenceExpression.dotOf(owner: PsiReferenceExpression): TextRange? {
        val qualifier = qualifierExpression as? PsiReferenceExpression ?: return null
        if (!qualifier.isPlainVariable() || qualifier.resolve() != owner.resolve()) {
            return null
        }
        return node.findChildByType(JavaTokenType.DOT)?.textRange
    }

    /** @return the emptiness call (`x.isEmpty()`, `x.size()`, `x.length()`) when the pair is a null-or-empty check */
    private fun match(nullCheck: PsiExpression, token: IElementType, emptinessCheck: PsiExpression): PsiMethodCallExpression? {
        val negated = when (token) {
            JavaTokenType.OROR -> false
            JavaTokenType.ANDAND -> true
            else -> return null
        }
        val variable = nullComparedVariable(nullCheck, if (negated) JavaTokenType.NE else JavaTokenType.EQEQ)
            ?: return null
        val call = emptinessCall(emptinessCheck, negated) ?: return null
        val receiver = (call.methodExpression.qualifierExpression as? PsiReferenceExpression)
            ?.takeIf { it.isPlainVariable() } ?: return null
        return call.takeIf { variable.resolve() == receiver.resolve() }
    }

    private fun nullComparedVariable(check: PsiExpression, operator: IElementType): PsiReferenceExpression? {
        val binary = check as? PsiBinaryExpression ?: return null
        if (binary.operationTokenType != operator) {
            return null
        }
        val right = binary.rOperand ?: return null
        val variable = when {
            right.isNullLiteral() -> binary.lOperand
            binary.lOperand.isNullLiteral() -> right
            else -> null
        }
        return (variable as? PsiReferenceExpression)?.takeIf { it.isPlainVariable() }
    }

    private fun emptinessCall(check: PsiExpression, negated: Boolean): PsiMethodCallExpression? =
        when (check) {
            is PsiMethodCallExpression -> check.takeIf { !negated && it.isCallOf("isEmpty") }
            is PsiPrefixExpression -> (check.operand as? PsiMethodCallExpression)?.takeIf {
                negated && check.operationTokenType == JavaTokenType.EXCL && it.isCallOf("isEmpty")
            }
            is PsiBinaryExpression -> sizeCall(check, negated)
            else -> null
        }

    private fun sizeCall(check: PsiBinaryExpression, negated: Boolean): PsiMethodCallExpression? {
        if (check.rOperand?.text != "0") {
            return null
        }
        val operators = if (negated) setOf(JavaTokenType.NE, JavaTokenType.GT) else setOf(JavaTokenType.EQEQ)
        if (check.operationTokenType !in operators) {
            return null
        }
        return (check.lOperand as? PsiMethodCallExpression)?.takeIf { it.isCallOf("length") || it.isCallOf("size") }
    }

    private fun PsiMethodCallExpression.isCallOf(name: String) =
        methodExpression.referenceName == name && argumentList.isEmpty

    private fun PsiExpression.isNullLiteral() = this is PsiLiteralExpression && text == "null"

    private fun PsiReferenceExpression.isPlainVariable(): Boolean {
        val qualifier = qualifierExpression
        val plainQualifier = qualifier == null || qualifier is PsiThisExpression && qualifier.qualifier == null
        return plainQualifier && resolve() is PsiVariable
    }
}

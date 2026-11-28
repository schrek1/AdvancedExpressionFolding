package com.intellij.advancedExpressionFolding.processor.methodcall.nullable

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.advancedExpressionFolding.expression.semantic.SimpleExpression
import com.intellij.advancedExpressionFolding.expression.semantic.WrapperExpression
import com.intellij.advancedExpressionFolding.processor.end
import com.intellij.advancedExpressionFolding.processor.group
import com.intellij.advancedExpressionFolding.processor.methodcall.AbstractMethodCall
import com.intellij.advancedExpressionFolding.processor.methodcall.Context
import com.intellij.advancedExpressionFolding.processor.start
import com.intellij.openapi.util.TextRange
import com.intellij.psi.JavaTokenType
import com.intellij.psi.PsiExpression
import com.intellij.psi.PsiMethodCallExpression
import com.intellij.psi.PsiPrefixExpression
import com.intellij.psi.PsiReferenceExpression

/**
 * Folds the null-safe checks of Apache Commons and Spring utility classes into the Kotlin extension that means the
 * same: `isEmpty(x)` / `isNotEmpty(x)` / `!isEmpty(x)` into `x.isNullOrEmpty()` / `x.isNotEmpty()`, and
 * `isBlank(x)` / `isNotBlank(x)` / `!isBlank(x)` / `hasText(x)` into `x.isNullOrBlank()` / `x.isNotBlank()`;
 * Spring `hasLength(x)` reads `x.isNotEmpty()`.
 */
class NullOrEmptyUtilMethodCall : AbstractMethodCall() {

    override fun canExecute() = nullOrEmpty

    override val methodNames by lazy { listOf("isEmpty", "isNotEmpty", "isBlank", "isNotBlank", "hasText", "hasLength") }

    override val classNames by lazy { EMPTINESS_OWNERS + BLANK_OWNERS + SPRING_STRING_UTILS }

    override fun onSingleArgument(
        element: PsiMethodCallExpression,
        context: Context,
        argument: PsiExpression,
        argumentExpression: Expression
    ): Expression? {
        val check = classify(element) ?: return null
        val group = NullOrEmptyUtilMethodCall::class.group()
        val negation = check.negation
        val start = negation ?: element
        val folds = listOf(
            SimpleExpression(start, TextRange.create(start.start(), argument.start()), "", group),
            SimpleExpression(element, TextRange.create(argument.end(), element.end()), check.extension, group),
        )
        // spanning the `!` lets the negation hand its node to this expression (collapsed by default); the traversal then
        // stops at this already-seen call, so the argument's own folds come through the chain
        return WrapperExpression(element, start.textRange, if (negation != null) folds + argumentExpression else folds)
    }

    /**
     * A utility check on [argument]: [blank] when whitespace counts as empty, [notForm] when it asks whether the
     * argument has content; [negation] is the `!` that was folded into the not-form.
     */
    class UtilCheck(
        val argument: PsiExpression,
        val blank: Boolean,
        val notForm: Boolean,
        val negation: PsiPrefixExpression?,
    ) {
        val extension: String
            get() = when {
                blank && notForm -> ".isNotBlank()"
                blank -> ".isNullOrBlank()"
                notForm -> ".isNotEmpty()"
                else -> ".isNullOrEmpty()"
            }
    }

    companion object {
        private val EMPTINESS_OWNERS = listOf(
            "org.apache.commons.lang3.StringUtils",
            "org.apache.commons.lang.StringUtils",
            "org.apache.commons.collections4.CollectionUtils",
            "org.apache.commons.collections.CollectionUtils",
            "org.apache.commons.collections4.MapUtils",
            "org.apache.commons.collections.MapUtils",
            "org.springframework.util.CollectionUtils",
            "org.springframework.util.ObjectUtils",
        )
        private val BLANK_OWNERS = listOf("org.apache.commons.lang3.StringUtils", "org.apache.commons.lang.StringUtils")
        private const val SPRING_STRING_UTILS = "org.springframework.util.StringUtils"

        /** @return what [call] checks, or null when it is not a null-safe utility check or its argument cannot be a receiver */
        fun classify(call: PsiMethodCallExpression): UtilCheck? {
            val argument = call.argumentList.expressions.singleOrNull() ?: return null
            // the argument becomes the receiver of `.isNullOrEmpty()`, so it must bind tighter than a postfix call
            if (argument !is PsiReferenceExpression && argument !is PsiMethodCallExpression) {
                return null
            }
            val method = call.resolveMethod() ?: return null
            val owner = method.containingClass?.qualifiedName ?: return null
            val (known, blank, notForm) = when (method.name) {
                "isEmpty" -> Triple(owner in EMPTINESS_OWNERS || owner == SPRING_STRING_UTILS, false, false)
                "isNotEmpty" -> Triple(owner in EMPTINESS_OWNERS, false, true)
                "isBlank" -> Triple(owner in BLANK_OWNERS, true, false)
                "isNotBlank" -> Triple(owner in BLANK_OWNERS, true, true)
                "hasText" -> Triple(owner == SPRING_STRING_UTILS, true, true)
                "hasLength" -> Triple(owner == SPRING_STRING_UTILS, false, true)
                else -> return null
            }
            if (!known) {
                return null
            }
            val negation = (call.parent as? PsiPrefixExpression)
                ?.takeIf { it.operationTokenType == JavaTokenType.EXCL && !notForm }
            return UtilCheck(argument, blank, notForm || negation != null, negation)
        }
    }
}

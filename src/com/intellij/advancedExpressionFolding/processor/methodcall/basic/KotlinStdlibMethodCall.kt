package com.intellij.advancedExpressionFolding.processor.methodcall.basic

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
import com.intellij.psi.PsiField
import com.intellij.psi.PsiLiteralExpression
import com.intellij.psi.PsiMethodCallExpression
import com.intellij.psi.PsiParenthesizedExpression
import com.intellij.psi.PsiReferenceExpression
import com.intellij.psi.PsiThisExpression

/**
 * Shows a Java utility call as the Kotlin standard-library extension that behaves the same:
 * `Integer.parseInt(s)` as `s.toInt()` (likewise `Long`, `Double`, `Float`) and `s.toLowerCase(Locale.ROOT)` as
 * `s.lowercase()` (likewise `toUpperCase` / `uppercase()`).
 *
 * Only the pairs with identical semantics fold: the parse methods without a radix, and the case conversions with
 * `Locale.ROOT`, which is what `lowercase()` / `uppercase()` use. Only the changed tokens fold; the operand stays
 * real code. The operand of a parse call becomes a receiver, so it must bind tighter than a postfix call.
 */
class KotlinStdlibMethodCall : AbstractMethodCall() {

    override fun canExecute() = kotlinStdlibExtensions

    override val methodNames by lazy { (PARSE_EXTENSIONS.keys + CASE_EXTENSIONS.keys).toList() }

    override val classNames by lazy { listOf("java.lang.Integer", "java.lang.Long", "java.lang.Double", "java.lang.Float", "java.lang.String") }

    override fun onSingleArgument(
        element: PsiMethodCallExpression,
        context: Context,
        argument: PsiExpression,
        argumentExpression: Expression
    ): Expression? {
        val parse = PARSE_EXTENSIONS[context.methodName]
        if (parse != null && context.className == parse.first) {
            return parseExtension(element, argument, parse.second)
        }
        val caseExtension = CASE_EXTENSIONS[context.methodName]
        if (caseExtension != null && context.className == STRING && argument.isLocaleRoot()) {
            return caseExtension(element, argument, caseExtension)
        }
        return null
    }

    private fun parseExtension(element: PsiMethodCallExpression, argument: PsiExpression, extension: String): Expression? {
        if (!argument.isString() || !argument.bindsTighterThanCall()) {
            return null
        }
        return wrap(
            element,
            TextRange.create(element.start(), argument.start()) to "",
            TextRange.create(argument.end(), element.end()) to ".$extension()",
        )
    }

    private fun caseExtension(element: PsiMethodCallExpression, locale: PsiExpression, extension: String): Expression? {
        val nameRange = element.methodExpression.referenceNameElement?.textRange ?: return null
        return wrap(element, nameRange to extension, locale.textRange to "")
    }

    private fun wrap(element: PsiMethodCallExpression, vararg folds: Pair<TextRange, String>): Expression {
        val group = KotlinStdlibMethodCall::class.group()
        return WrapperExpression(
            element,
            element.textRange,
            folds.map { (range, text) -> SimpleExpression(element, range, text, group) }
        )
    }

    private fun PsiExpression.isString() = type?.equalsToText(STRING) == true

    private fun PsiExpression.isLocaleRoot(): Boolean {
        val field = (this as? PsiReferenceExpression)?.resolve() as? PsiField ?: return false
        return field.name == "ROOT" && field.containingClass?.qualifiedName == "java.util.Locale"
    }

    // the operand becomes the receiver of `.toInt()` and friends, so it must bind tighter than a postfix call
    private fun PsiExpression.bindsTighterThanCall() =
        this is PsiReferenceExpression || this is PsiMethodCallExpression || this is PsiLiteralExpression ||
            this is PsiParenthesizedExpression || this is PsiArrayAccessExpression || this is PsiThisExpression

    private companion object {
        const val STRING = "java.lang.String"

        val PARSE_EXTENSIONS = mapOf(
            "parseInt" to ("java.lang.Integer" to "toInt"),
            "parseLong" to ("java.lang.Long" to "toLong"),
            "parseDouble" to ("java.lang.Double" to "toDouble"),
            "parseFloat" to ("java.lang.Float" to "toFloat"),
        )

        val CASE_EXTENSIONS = mapOf(
            "toLowerCase" to "lowercase",
            "toUpperCase" to "uppercase",
        )
    }
}

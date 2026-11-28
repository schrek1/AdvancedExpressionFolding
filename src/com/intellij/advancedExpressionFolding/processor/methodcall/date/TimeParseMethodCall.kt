package com.intellij.advancedExpressionFolding.processor.methodcall.date

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.advancedExpressionFolding.expression.literal.DurationLiteral
import com.intellij.advancedExpressionFolding.processor.end
import com.intellij.advancedExpressionFolding.processor.methodcall.AbstractMethodCall
import com.intellij.advancedExpressionFolding.processor.methodcall.Context
import com.intellij.advancedExpressionFolding.processor.start
import com.intellij.advancedExpressionFolding.processor.toTextRange
import com.intellij.psi.PsiExpression
import com.intellij.psi.PsiLiteralExpression
import com.intellij.psi.PsiMethodCallExpression
import java.time.DateTimeException
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.Period
import java.time.ZonedDateTime

/// Shows `OffsetDateTime.parse("2020-07-10T10:29:41Z")` as its ISO text. Only a string literal that the
/// java.time class really parses folds; the text itself stays real code, only the call around it is folded.
class TimeParseMethodCall : AbstractMethodCall() {
    override fun canExecute() = timeParseLiteralCollapse

    override val methodNames by lazy { listOf("parse") }

    override val classNames by lazy { PARSERS.keys.toList() }

    override fun onSingleArgument(
        element: PsiMethodCallExpression,
        context: Context,
        argument: PsiExpression,
        argumentExpression: Expression
    ): Expression? {
        val text = (argument as? PsiLiteralExpression)?.value as? String ?: return null
        val parser = PARSERS[context.className] ?: return null
        try {
            parser(text)
        } catch (_: DateTimeException) {
            return null
        }
        // the quotes are folded too, so the literal reads as bare ISO text
        return DurationLiteral(
            element,
            element.textRange,
            listOf(
                (element.start() to argument.start() + 1).toTextRange() to "",
                (argument.end() - 1 to element.end()).toTextRange() to "",
            ),
        )
    }

    companion object {
        private val PARSERS: Map<String, (String) -> Any> = mapOf(
            "java.time.OffsetDateTime" to OffsetDateTime::parse,
            "java.time.Instant" to Instant::parse,
            "java.time.ZonedDateTime" to ZonedDateTime::parse,
            "java.time.LocalDateTime" to LocalDateTime::parse,
            "java.time.LocalDate" to LocalDate::parse,
            "java.time.LocalTime" to LocalTime::parse,
            "java.time.Duration" to Duration::parse,
            "java.time.Period" to Period::parse,
        )
    }
}

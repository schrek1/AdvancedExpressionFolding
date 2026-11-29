package com.intellij.advancedExpressionFolding.processor.methodcall.date

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.advancedExpressionFolding.expression.literal.DurationLiteral
import com.intellij.advancedExpressionFolding.processor.end
import com.intellij.advancedExpressionFolding.processor.methodcall.AbstractMethodCall
import com.intellij.advancedExpressionFolding.processor.methodcall.Context
import com.intellij.advancedExpressionFolding.processor.start
import com.intellij.advancedExpressionFolding.processor.toTextRange
import com.intellij.openapi.util.TextRange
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

/// Shows `OffsetDateTime.parse("2020-07-10T10:29:41Z")` as its ISO text, and `Duration.parse("PT1H30M")` as
/// `1.hours + 30.minutes`. Only a string literal that the java.time class really parses folds; the digits
/// stay real code, only the call around them and the letters between them are folded.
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
        val regions = foldRegions(element, argument, context.className) ?: return null
        return DurationLiteral(element, element.textRange, regions)
    }

    companion object {
        /// The regions that fold `element`, or null when this `parse` call does not fold. Shared with the
        /// annotator that colours the literal, so both apply the same conditions.
        fun foldRegions(
            element: PsiMethodCallExpression,
            argument: PsiExpression,
            className: String,
        ): List<Pair<TextRange, String>>? {
            val text = (argument as? PsiLiteralExpression)?.value as? String ?: return null
            val parser = PARSERS[className] ?: return null
            try {
                parser(text)
            } catch (_: DateTimeException) {
                return null
            }
            // an escape in the source would shift the offsets
            if (argument.text != "\"$text\"") return null
            val textStart = argument.start() + 1
            return when (className) {
                "java.time.Duration" -> unitRegions(element, text, textStart, DURATION_PATTERN, DURATION_UNITS)
                "java.time.Period" -> unitRegions(element, text, textStart, PERIOD_PATTERN, PERIOD_UNITS)
                else -> isoTextRegions(element, argument)
            }
        }

        // the quotes are folded too, so the literal reads as bare ISO text
        private fun isoTextRegions(element: PsiMethodCallExpression, argument: PsiExpression) = listOf(
            (element.start() to argument.start() + 1).toTextRange() to "",
            (argument.end() - 1 to element.end()).toTextRange() to "",
        )

        /// `PT1H30M` -> `1.hours + 30.minutes`: the call and the leading letters fold to nothing, the letters after
        /// each number to its unit. Null for a form that is not a plain run of unsigned numbers with units.
        private fun unitRegions(
            element: PsiMethodCallExpression,
            text: String,
            textStart: Int,
            pattern: Regex,
            units: List<String>,
        ): List<Pair<TextRange, String>>? {
            val groups = pattern.matchEntire(text)?.groups ?: return null
            val components = units.indices.mapNotNull { index -> groups[index + 1]?.let { it.range to units[index] } }
            if (components.isEmpty()) return null

            val regions = mutableListOf<Pair<TextRange, String>>()
            regions += (element.start() to textStart + components.first().first.first).toTextRange() to ""
            components.zipWithNext().forEach { (current, next) ->
                regions += (textStart + current.first.last + 1 to textStart + next.first.first).toTextRange() to
                    ".${current.second} + "
            }
            val last = components.last()
            regions += (textStart + last.first.last + 1 to element.end()).toTextRange() to ".${last.second}"
            return regions
        }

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

        private val DURATION_PATTERN = Regex("P(?:(\\d+)D)?(?:T(?:(\\d+)H)?(?:(\\d+)M)?(?:(\\d+(?:\\.\\d+)?)S)?)?")
        private val DURATION_UNITS = listOf(DurationLiteral.DAYS, DurationLiteral.HOURS, DurationLiteral.MINUTES, DurationLiteral.SECONDS)
        private val PERIOD_PATTERN = Regex("P(?:(\\d+)Y)?(?:(\\d+)M)?(?:(\\d+)W)?(?:(\\d+)D)?")
        private val PERIOD_UNITS = listOf(DurationLiteral.YEARS, DurationLiteral.MONTHS, DurationLiteral.WEEKS, DurationLiteral.DAYS)
    }
}

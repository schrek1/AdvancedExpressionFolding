package com.intellij.advancedExpressionFolding.highlighting

import com.intellij.advancedExpressionFolding.folding.BaseTest
import com.intellij.advancedExpressionFolding.processor.methodcall.MethodCallFactory
import com.intellij.advancedExpressionFolding.folding.util.TestDynamicDataProvider
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.editor.colors.EditorColorsManager
import com.intellij.testFramework.runInEdtAndGet
import com.intellij.testFramework.runInEdtAndWait
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class DateTimeLiteralHighlightingTest : BaseTest() {

    private fun coloured(source: String): List<String> = runInEdtAndGet {
        MethodCallFactory.initialize(TestDynamicDataProvider())
        fixture.configureByText(
            "Probe.java",
            """
            import java.time.*;
            class Probe {
                void m(String text) {
                    $source
                }
            }
            """.trimIndent()
        )
        val document = fixture.editor.document
        fixture.doHighlighting()
            .filter { it.forcedTextAttributesKey == AefTextAttributes.DATE_TIME_LITERAL }
            .map { document.getText(com.intellij.openapi.util.TextRange(it.startOffset, it.endOffset)) }
    }

    @Test
    fun parseLiteral_foldedIsoText_isColouredWithoutTheQuotes() {
        // GIVEN - the parse-literal fold is on
        assignState(state::timeParseLiteralCollapse)

        // WHEN - parse calls of every foldable kind are highlighted
        val ranges = coloured(
            """
            OffsetDateTime a = OffsetDateTime.parse("2023-10-01T15:38:22Z");
            LocalDate b = LocalDate.parse("2020-07-10");
            Duration c = Duration.parse("PT1H30M");
            Period d = Period.parse("P1Y6M");
            """.trimIndent()
        )

        // THEN - only the text between the quotes carries the date/time literal colour
        assertEquals(listOf("2023-10-01T15:38:22Z", "2020-07-10", "PT1H30M", "P1Y6M"), ranges)
    }

    @Test
    fun parseLiteral_whereTheFoldDoesNotApply_staysStringColoured() {
        // GIVEN - the parse-literal fold is on
        assignState(state::timeParseLiteralCollapse)

        // WHEN - calls the fold leaves alone are highlighted
        val ranges = coloured(
            """
            OffsetDateTime.parse(text);
            OffsetDateTime.parse("2020-07-10T" + text);
            OffsetDateTime.parse("2020-07-10T10:29:41Z", java.time.format.DateTimeFormatter.ISO_DATE_TIME);
            LocalDate.parse("10 July 2020");
            Duration.parse("-PT5M");
            """.trimIndent()
        )

        // THEN - no text gets the date/time literal colour
        assertEquals(emptyList<String>(), ranges)
    }

    @Test
    fun parseLiteral_optionOff_staysStringColoured() {
        // GIVEN - the parse-literal fold is off
        assignState()

        // WHEN - a foldable parse call is highlighted
        val ranges = coloured("""LocalDate b = LocalDate.parse("2020-07-10");""")

        // THEN - the string literal keeps its own colour
        assertEquals(emptyList<String>(), ranges)
    }

    @Test
    fun dateTimeLiteralKey_inEveryBundledScheme_defaultsToTheNumberColour() {
        runInEdtAndWait {
            val schemes = EditorColorsManager.getInstance().allSchemes
            assertTrue(schemes.size > 1)
            schemes.forEach { scheme ->
                val literal = scheme.getAttributes(AefTextAttributes.DATE_TIME_LITERAL)
                val number = scheme.getAttributes(DefaultLanguageHighlighterColors.NUMBER)
                assertNotNull(number.foregroundColor, scheme.name)
                assertEquals(number.foregroundColor, literal.foregroundColor, scheme.name)
            }
        }
    }
}

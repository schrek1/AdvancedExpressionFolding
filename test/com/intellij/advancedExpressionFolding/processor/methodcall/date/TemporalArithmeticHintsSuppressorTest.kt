package com.intellij.advancedExpressionFolding.processor.methodcall.date

import com.intellij.advancedExpressionFolding.folding.BaseTest
import com.intellij.codeInsight.hints.JavaInlayParameterHintsProvider
import com.intellij.codeInsight.hints.ParameterNameHintsSuppressor
import com.intellij.ide.highlighter.JavaFileType
import com.intellij.openapi.application.ReadAction
import com.intellij.psi.PsiMethodCallExpression
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.testFramework.runInEdtAndWait
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class TemporalArithmeticHintsSuppressorTest : BaseTest() {

    private var globalOnBefore = true
    private var temporalArithmeticBefore = true

    @BeforeEach
    fun rememberOptions() {
        globalOnBefore = state.globalOn
        temporalArithmeticBefore = state.temporalArithmeticCollapse
        state.globalOn = true
    }

    @AfterEach
    fun restoreOptions() {
        state.globalOn = globalOnBefore
        state.temporalArithmeticCollapse = temporalArithmeticBefore
    }

    @Test
    fun parameterHints_onFoldedPlusDays_areHidden() {
        // GIVEN - the call is shown as `invoiceDate + 30.days`
        state.temporalArithmeticCollapse = true

        // WHEN - the IDE asks for the parameter hints of the call
        val hints = visibleHints("LocalDate dueDate = invoiceDate.plusDays(30);", "plusDays")

        // THEN - no `daysToAdd:` hint hangs between the operator and the amount
        assertEquals(emptyList<String>(), hints)
    }

    @Test
    fun parameterHints_onFoldedPlusWithUnit_areHidden() {
        // GIVEN - the call is shown as `invoiceDate + 3.days`
        state.temporalArithmeticCollapse = true

        // WHEN - the IDE asks for the parameter hints of the call
        val hints = visibleHints("LocalDate dueDate = invoiceDate.plus(3, ChronoUnit.DAYS);", "plus")

        // THEN - neither the amount nor the unit gets a hint
        assertEquals(emptyList<String>(), hints)
    }

    @Test
    fun parameterHints_onFoldedNegativeLiteral_areHidden() {
        // GIVEN - the call is shown as `invoiceDate - 1.days`
        state.temporalArithmeticCollapse = true

        // WHEN - the IDE asks for the parameter hints of the call
        val hints = visibleHints("LocalDate dueDate = invoiceDate.plusDays(-1);", "plusDays")

        // THEN - no hint lands next to the amount
        assertEquals(emptyList<String>(), hints)
    }

    @Test
    fun parameterHints_onPlusDaysThatStaysJava_stayVisible() {
        // GIVEN - the call is the qualifier of `.atStartOfDay()`, so it is not folded
        state.temporalArithmeticCollapse = true

        // WHEN - the IDE asks for the parameter hints of the call
        val hints = visibleHints("Object start = invoiceDate.plusDays(30).atStartOfDay();", "plusDays")

        // THEN - the Java hint is still shown
        assertEquals(listOf("daysToAdd"), hints)
    }

    @Test
    fun parameterHints_withOptionOff_stayVisible() {
        // GIVEN - the arithmetic fold is switched off
        state.temporalArithmeticCollapse = false

        // WHEN - the IDE asks for the parameter hints of the call
        val hints = visibleHints("LocalDate dueDate = invoiceDate.plusDays(30);", "plusDays")

        // THEN - the Java hint is still shown
        assertEquals(listOf("daysToAdd"), hints)
    }

    private fun visibleHints(statement: String, methodName: String): List<String> {
        var hints = emptyList<String>()
        runInEdtAndWait {
            val file = fixture.configureByText(
                JavaFileType.INSTANCE,
                """
                import java.time.LocalDate;
                import java.time.temporal.ChronoUnit;

                class Invoices {
                    void due(LocalDate invoiceDate) {
                        $statement
                    }
                }
                """.trimIndent()
            )
            hints = ReadAction.compute<List<String>, RuntimeException> {
                val call = PsiTreeUtil.findChildrenOfType(file, PsiMethodCallExpression::class.java)
                    .single { it.methodExpression.referenceName == methodName }
                JavaInlayParameterHintsProvider().getParameterHints(call)
                    .filterNot { ParameterNameHintsSuppressor.All.isSuppressedFor(file, it) }
                    .map { it.text.removeSuffix(":") }
            }
        }
        return hints
    }
}

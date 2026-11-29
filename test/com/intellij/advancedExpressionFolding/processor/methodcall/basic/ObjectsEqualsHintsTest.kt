package com.intellij.advancedExpressionFolding.processor.methodcall.basic

import com.intellij.advancedExpressionFolding.folding.BaseTest
import com.intellij.codeInsight.hints.InlayInfo
import com.intellij.ide.highlighter.JavaFileType
import com.intellij.openapi.application.ReadAction
import com.intellij.psi.PsiMethodCallExpression
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.testFramework.runInEdtAndWait
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class ObjectsEqualsHintsTest : BaseTest() {

    private var globalOnBefore = true
    private var comparingBefore = true

    @BeforeEach
    fun turnOptionOn() {
        globalOnBefore = state.globalOn
        comparingBefore = state.comparingExpressionsCollapse
        state.globalOn = true
        state.comparingExpressionsCollapse = true
        rebuildMethodCallFactory()
    }

    @AfterEach
    fun restoreOptions() {
        state.globalOn = globalOnBefore
        state.comparingExpressionsCollapse = comparingBefore
    }

    @Test
    fun parameterHints_onFoldedObjectsEquals_areSuppressed() {
        // GIVEN - the call is shown as `reviewDate ≡ recordedDate`

        // WHEN - the suppressor is asked about the hint of each argument
        val suppressed = hintsSuppressed("java.util.Objects.equals(reviewDate, recordedDate)")

        // THEN - neither `a:` nor `b:` is shown inside the folded text
        assertEquals(listOf(true, true), suppressed)
    }

    @Test
    fun parameterHints_onObjectsEqualsWithOptionOff_areNotSuppressed() {
        // GIVEN - the comparison fold is off, so the call stays Java
        state.comparingExpressionsCollapse = false
        rebuildMethodCallFactory()

        // WHEN - the suppressor is asked about the hint of each argument
        val suppressed = hintsSuppressed("java.util.Objects.equals(reviewDate, recordedDate)")

        // THEN - the Java hints stay
        assertEquals(listOf(false, false), suppressed)
    }

    @Test
    fun parameterHints_onObjectsEqualsKeptAsCall_areNotSuppressed() {
        // GIVEN - a conditional argument keeps the call unfolded

        // WHEN - the suppressor is asked about the hint of each argument
        val suppressed = hintsSuppressed("java.util.Objects.equals(reviewDate == null ? recordedDate : reviewDate, recordedDate)")

        // THEN - the Java hints stay
        assertEquals(listOf(false, false), suppressed)
    }

    private fun hintsSuppressed(call: String): List<Boolean> {
        var result = emptyList<Boolean>()
        runInEdtAndWait {
            val file = fixture.configureByText(
                JavaFileType.INSTANCE,
                """
                class Review {
                    void check(String reviewDate, String recordedDate) {
                        boolean same = $call;
                    }
                }
                """.trimIndent()
            )
            result = ReadAction.compute<List<Boolean>, RuntimeException> {
                val equalsCall = PsiTreeUtil.findChildrenOfType(file, PsiMethodCallExpression::class.java)
                    .single { it.methodExpression.referenceName == "equals" }
                equalsCall.argumentList.expressions.map { argument ->
                    ObjectsEqualsHintsSuppressor().isSuppressedFor(file, InlayInfo("a", argument.textRange.startOffset))
                }
            }
        }
        return result
    }
}

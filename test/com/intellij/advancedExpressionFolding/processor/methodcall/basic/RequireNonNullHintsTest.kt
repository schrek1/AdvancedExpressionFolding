package com.intellij.advancedExpressionFolding.processor.methodcall.basic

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

class RequireNonNullHintsTest : BaseTest() {

    private var globalOnBefore = true
    private var kotlinPreconditionsBefore = false

    @BeforeEach
    fun turnOptionOn() {
        globalOnBefore = state.globalOn
        kotlinPreconditionsBefore = state.kotlinPreconditions
        state.globalOn = true
        state.kotlinPreconditions = true
        rebuildMethodCallFactory()
    }

    @AfterEach
    fun restoreOptions() {
        state.globalOn = globalOnBefore
        state.kotlinPreconditions = kotlinPreconditionsBefore
    }

    @Test
    fun parameterHints_onFoldedMessageOfObjectsRequireNonNull_areHidden() {
        // GIVEN - the call is shown as `requireNotNull(name) { "name" }`

        // WHEN - the IDE asks for the parameter hints of the call
        val hints = visibleHints("java.util.Objects.requireNonNull(name, \"name\");")

        // THEN - no `message:` hint lands inside the folded text
        assertEquals(emptyList<String>(), hints)
    }

    @Test
    fun parameterHints_onFoldedMessageOfOwnHelper_areHidden() {
        // GIVEN - a helper that only null-checks its first argument, shown as `requireNotNull(name) { "name" }`

        // WHEN - the IDE asks for the parameter hints of the call
        val hints = visibleHints("Checks.requireNotNull(name, \"name\");")

        // THEN - no hint lands inside the folded text
        assertEquals(emptyList<String>(), hints)
    }

    @Test
    fun parameterHints_onUnfoldedHelperWithOtherBody_stayVisible() {
        // GIVEN - a same-named helper that does not throw, so the call stays Java

        // WHEN - the IDE asks for the parameter hints of the call
        val hints = visibleHints("Lenient.requireNotNull(name, \"name\");")

        // THEN - the Java hint is still shown
        assertEquals(listOf("message"), hints)
    }

    private fun visibleHints(statement: String): List<String> {
        var hints = emptyList<String>()
        runInEdtAndWait {
            val file = fixture.configureByText(
                JavaFileType.INSTANCE,
                """
                class Greeter {
                    void greet(String name) {
                        $statement
                    }

                    static class Checks {
                        static <T> T requireNotNull(T value, String message) {
                            if (value == null) throw new NullPointerException(message);
                            return value;
                        }

                    }

                    static class Lenient {
                        static <T> T requireNotNull(T value, String message) {
                            return value;
                        }
                    }
                }
                """.trimIndent()
            )
            hints = ReadAction.compute<List<String>, RuntimeException> {
                val call = PsiTreeUtil.findChildrenOfType(file, PsiMethodCallExpression::class.java)
                    .first { it.methodExpression.referenceName?.startsWith("require") == true }
                JavaInlayParameterHintsProvider().getParameterHints(call)
                    .filterNot { ParameterNameHintsSuppressor.All.isSuppressedFor(file, it) }
                    .map { it.text.removeSuffix(":") }
            }
        }
        return hints
    }
}

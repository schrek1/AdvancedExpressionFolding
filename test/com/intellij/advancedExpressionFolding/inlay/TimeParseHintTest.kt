package com.intellij.advancedExpressionFolding.inlay

import com.intellij.advancedExpressionFolding.folding.BaseTest
import com.intellij.advancedExpressionFolding.folding.util.TestDynamicDataProvider
import com.intellij.advancedExpressionFolding.processor.methodcall.MethodCallFactory
import com.intellij.codeInsight.daemon.impl.ParameterHintsPresentationManager
import com.intellij.codeInsight.hints.ParameterHintsPassFactory
import com.intellij.testFramework.EditorTestUtil
import com.intellij.testFramework.runInEdtAndWait
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class TimeParseHintTest : BaseTest() {

    @Test
    fun parseLiteralFold_parameterNameHint_sitsInsideCollapsedFold() {
        runInEdtAndWait {
            // GIVEN - a parse call that the IDE decorates with a `text:` parameter hint
            assignState(state::timeParseLiteralCollapse)
            MethodCallFactory.initialize(TestDynamicDataProvider())
            fixture.configureByText(
                "Probe.java",
                """
                import java.time.*;
                class Probe {
                    void m() {
                        OffsetDateTime createdAt = OffsetDateTime.parse("2020-07-10T10:29:41Z");
                    }
                }
                """.trimIndent()
            )
            val editor = fixture.editor
            ParameterHintsPassFactory.forceHintsUpdateOnNextPass()
            fixture.doHighlighting()

            // WHEN - the parse call is folded to its ISO text
            EditorTestUtil.buildInitialFoldingsInBackground(editor)

            // THEN - the hint is hidden inside the collapsed fold instead of hanging before the literal
            val hints = editor.inlayModel.getInlineElementsInRange(0, editor.document.textLength)
                .filter { ParameterHintsPresentationManager.getInstance().isParameterHint(it) }
            assertEquals(listOf("text:"), hints.map { ParameterHintsPresentationManager.getInstance().getHintText(it) })
            assertTrue(hints.all { editor.foldingModel.isOffsetCollapsed(it.offset) })
        }
    }
}

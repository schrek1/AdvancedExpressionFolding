package com.intellij.advancedExpressionFolding.unit

import com.intellij.advancedExpressionFolding.folding.BaseTest
import com.intellij.advancedExpressionFolding.settings.AdvancedExpressionFoldingSettings
import com.intellij.codeInsight.folding.CodeFoldingManager
import com.intellij.testFramework.PlatformTestUtil
import com.intellij.testFramework.runInEdtAndWait
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/** What the editor really shows for index loops, with the collapsed folds replaced by their placeholders. */
class IndexLoopRenderedTextTest : BaseTest() {

    @BeforeEach
    fun enableLoopOptions() {
        with(AdvancedExpressionFoldingSettings.getInstance()) {
            disableAll()
            enableAll(
                state::emojify,
                state::finalEmoji,
                state::arithmeticExpressions,
                state::expressionFuncEquals,
                state::conditionalAsIfElseAlways,
            )
        }
        rebuildMethodCallFactory()
    }

    @AfterEach
    fun restoreSettings() = AdvancedExpressionFoldingSettings.getInstance().restoreDefaults()

    @Test
    fun render_indexLoopReadingElementOnFirstLine_compactOn_showsCompactForEachHeader() {
        // GIVEN - compact control flow on, a loop over indices whose first statement reads the element
        state.compactControlFlowSyntaxCollapse = true

        // WHEN - the file is opened with the collapsed folds applied
        val rendered = render(singleUseIndexLoop)

        // THEN - the header reads as a for-each over the elements, nothing of the old header left
        assertHeader(rendered, "for val arg : args {")
    }

    @Test
    fun render_indexLoopReadingElementOnFirstLine_compactOff_showsForEachHeader() {
        // GIVEN - compact control flow off, the same loop
        state.compactControlFlowSyntaxCollapse = false

        // WHEN - the file is opened with the collapsed folds applied
        val rendered = render(singleUseIndexLoop)

        // THEN - the header keeps its parentheses
        assertHeader(rendered, "for (val arg : args) {")
    }

    @Test
    fun render_indexLoopWithIndexUsedInBody_compactOn_showsDestructuringHeader() {
        // GIVEN - compact control flow on, the index is also used in the body
        state.compactControlFlowSyntaxCollapse = true

        // WHEN - the file is opened with the collapsed folds applied
        val rendered = render(indexUsedInBodyLoop)

        // THEN - index and element are destructured, only the outer parentheses are dropped
        assertHeader(rendered, "for (i, arg) : args {")
    }

    @Test
    fun render_indexLoopWithIndexUsedInBody_compactOff_showsDestructuringHeader() {
        // GIVEN - compact control flow off, the same loop
        state.compactControlFlowSyntaxCollapse = false

        // WHEN - the file is opened with the collapsed folds applied
        val rendered = render(indexUsedInBodyLoop)

        // THEN - index and element are destructured inside the for-each parentheses
        assertHeader(rendered, "for ((i, arg) : args) {")
    }

    private fun assertHeader(rendered: String, expectedHeader: String) =
        assertTrue(expectedHeader in rendered && "i = 0" !in rendered, rendered)

    private val singleUseIndexLoop = loop(body = "")
    private val indexUsedInBodyLoop = loop(body = "i++;")

    private fun loop(body: String) = """
        class Sample {
            void run(String[] args) {
                for (int i = 0; i < args.length; i++) {
                    String arg = args[i];
                    System.out.println(arg);
                    $body
                }
            }
        }
    """.trimIndent()

    private fun render(source: String): String {
        fixture.configureByText("Sample.java", source)
        var rendered = ""
        runInEdtAndWait {
            CodeFoldingManager.getInstance(fixture.project).updateFoldRegions(fixture.editor)
            PlatformTestUtil.dispatchAllInvocationEventsInIdeEventQueue()
            val text = fixture.editor.document.text
            val builder = StringBuilder()
            var offset = 0
            fixture.editor.foldingModel.allFoldRegions
                .filter { region -> !region.isExpanded && region.isValid }
                .sortedBy { region -> region.startOffset }
                .forEach { region ->
                    if (region.startOffset >= offset) {
                        builder.append(text, offset, region.startOffset).append(region.placeholderText)
                        offset = region.endOffset
                    }
                }
            rendered = builder.append(text, offset, text.length).toString()
        }
        return rendered
    }
}

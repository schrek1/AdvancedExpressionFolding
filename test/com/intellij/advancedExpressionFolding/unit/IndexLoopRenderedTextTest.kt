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
    fun render_indexLoopReadingElementOnFirstLine_showsForEachHeader() {
        // GIVEN - a loop over indices whose first statement reads the element and whose index is used once
        val source = """
            class Sample {
                void run(String[] args) {
                    for (int i = 0; i < args.length; i++) {
                        String arg = args[i];
                        System.out.println(arg);
                    }
                }
            }
        """.trimIndent()

        // WHEN - the file is opened with the collapsed folds applied
        val rendered = render(source)

        // THEN - the header reads as a compact for-each over the elements, with nothing of the old header left
        assertTrue("for val arg : args {" in rendered && "i = 0" !in rendered, rendered)
    }

    @Test
    fun render_indexLoopWithIndexUsedInBody_showsIndexedForEachHeader() {
        // GIVEN - the same loop, but the index is also used in the body
        val source = """
            class Sample {
                void run(String[] args) {
                    for (int i = 0; i < args.length; i++) {
                        String arg = args[i];
                        System.out.println(arg);
                        i++;
                    }
                }
            }
        """.trimIndent()

        // WHEN - the file is opened with the collapsed folds applied
        val rendered = render(source)

        // THEN - the header reads as an indexed for-each
        assertTrue("for var (i, arg : args) {" in rendered && "i = 0" !in rendered, rendered)
    }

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

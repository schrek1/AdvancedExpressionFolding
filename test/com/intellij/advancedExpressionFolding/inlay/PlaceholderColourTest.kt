package com.intellij.advancedExpressionFolding.inlay

import com.intellij.advancedExpressionFolding.folding.BaseTest
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.FoldRegion
import com.intellij.openapi.editor.colors.EditorColors
import com.intellij.openapi.editor.ex.FoldingModelEx
import com.intellij.openapi.editor.ex.RangeHighlighterEx
import com.intellij.testFramework.EditorTestUtil
import com.intellij.testFramework.runInEdtAndWait
import org.intellij.lang.annotations.Language
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.awt.image.BufferedImage

class PlaceholderColourTest : BaseTest() {

    @Language("JAVA")
    private val source = """
        class Shop {
            void checkout() {
                final String customer = "Acme";
                int items = 3;
                items++;
            }
        }
    """.trimIndent()

    @Test
    fun sync_collapsedVarValFolds_placeholdersPaintedInKeywordColourNotFoldedGrey() {
        runInEdtAndWait {
            // GIVEN - `val` and `var` folds of two declarations, collapsed
            val editor = foldedEditor(keywordColour = true)

            // WHEN - the editor is painted
            val keyword = editor.colorsScheme.getAttributes(DefaultLanguageHighlighterColors.KEYWORD).foregroundColor.rgb
            val foldedGrey = editor.colorsScheme.getAttributes(EditorColors.FOLDED_TEXT_ATTRIBUTES).foregroundColor.rgb
            val paintedColours = declarationFolds(editor).map { fold -> pixelCounts(editor, fold) }

            // THEN - each placeholder shows keyword-coloured glyphs and no folded-text grey
            paintedColours.forEach { colours ->
                assertTrue((colours[keyword and 0xffffff] ?: 0) > 0, "no keyword-coloured pixel: $colours")
                assertEquals(null, colours[foldedGrey and 0xffffff], "folded grey still painted: $colours")
            }
        }
    }

    @Test
    fun sync_collapsedVarValFolds_textAfterThePlaceholderKeepsItsOwnColour() {
        runInEdtAndWait {
            // GIVEN - a collapsed `val` fold followed by the variable name and initializer
            val editor = foldedEditor(keywordColour = true)
            val fold = declarationFolds(editor).first()
            val nameStart = editor.offsetToXY(fold.endOffset + 1).x
            val lineEnd = editor.offsetToXY(editor.document.getLineEndOffset(editor.document.getLineNumber(fold.endOffset))).x

            // WHEN - the editor is painted
            val keyword = editor.colorsScheme.getAttributes(DefaultLanguageHighlighterColors.KEYWORD).foregroundColor.rgb
            val colours = pixelCounts(editor, fold, nameStart, lineEnd)

            // THEN - nothing after the placeholder is keyword-coloured
            assertEquals(null, colours[keyword and 0xffffff], "keyword colour leaked past the fold: $colours")
        }
    }

    @Test
    fun foldingListener_expandThenCollapse_highlightersFollowTheFolds() {
        runInEdtAndWait {
            // GIVEN - two collapsed declaration folds with their keyword highlighters
            val editor = foldedEditor(keywordColour = true)
            VirtualLines.install(editor)
            assertEquals(2, keywordHighlighters(editor).size)

            // WHEN - the folds are expanded
            setExpanded(editor, true)

            // THEN - no highlighter is left to colour the real `final String`
            assertEquals(0, keywordHighlighters(editor).size)

            // WHEN - the folds are collapsed again
            setExpanded(editor, false)

            // THEN - each fold is coloured again
            assertEquals(2, keywordHighlighters(editor).size)
        }
    }

    @Test
    fun sync_colourOptionOff_foldsStayGrey() {
        runInEdtAndWait {
            // GIVEN - the same folds built with the colour option off
            val editor = foldedEditor(keywordColour = false)

            // WHEN - the highlighters are synced with the collapsed folds
            VirtualLines.sync(editor)

            // THEN - the folds exist and nothing is coloured
            assertEquals(listOf("val", "var"), declarationFolds(editor).map(FoldRegion::getPlaceholderText))
            assertEquals(0, keywordHighlighters(editor).size)
        }
    }

    @Test
    fun uninstall_colouredFolds_removesTheHighlighters() {
        runInEdtAndWait {
            // GIVEN - collapsed declaration folds with their keyword highlighters
            val editor = foldedEditor(keywordColour = true)
            VirtualLines.install(editor)

            // WHEN - the plugin is taken off the editor
            VirtualLines.uninstall(editor)

            // THEN - no highlighter is left
            assertEquals(0, keywordHighlighters(editor).size)
        }
    }

    private fun foldedEditor(keywordColour: Boolean): Editor {
        if (keywordColour) {
            assignState(state::varExpressionsCollapse, state::varKeywordColour)
        } else {
            assignState(state::varExpressionsCollapse)
        }
        fixture.configureByText("Shop.java", source)
        val editor = fixture.editor
        EditorTestUtil.buildInitialFoldingsInBackground(editor)
        VirtualLines.sync(editor)
        return editor
    }

    private fun declarationFolds(editor: Editor): List<FoldRegion> =
        editor.foldingModel.allFoldRegions.filter { it.group != null && !it.isExpanded }.sortedBy { it.startOffset }

    private fun keywordHighlighters(editor: Editor) = editor.markupModel.allHighlighters
        .filterIsInstance<RangeHighlighterEx>()
        .filter { it.isVisibleIfFolded && it.textAttributesKey == DefaultLanguageHighlighterColors.KEYWORD }

    private fun setExpanded(editor: Editor, expanded: Boolean) {
        val foldingModel = editor.foldingModel as FoldingModelEx
        foldingModel.runBatchFoldingOperation {
            foldingModel.allFoldRegions.filter { it.group != null }.forEach { it.isExpanded = expanded }
        }
    }

    /** How many pixels of each non-background colour the editor paints between [xFrom] and [xTo] on the fold's line. */
    private fun pixelCounts(
        editor: Editor,
        fold: FoldRegion,
        xFrom: Int = editor.offsetToXY(fold.startOffset).x,
        xTo: Int = editor.offsetToXY(fold.endOffset).x,
    ): Map<Int, Int> {
        val image = BufferedImage(900, 400, BufferedImage.TYPE_INT_RGB)
        val graphics = image.createGraphics()
        editor.contentComponent.setSize(image.width, image.height)
        editor.contentComponent.paint(graphics)
        graphics.dispose()
        val background = editor.colorsScheme.defaultBackground.rgb
        val top = editor.offsetToXY(fold.startOffset).y
        val counts = HashMap<Int, Int>()
        for (x in xFrom until xTo) {
            for (y in top until top + editor.lineHeight) {
                val rgb = image.getRGB(x, y)
                if (rgb != background) counts.merge(rgb and 0xffffff, 1, Int::plus)
            }
        }
        return counts
    }
}

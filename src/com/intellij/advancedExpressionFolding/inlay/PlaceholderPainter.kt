package com.intellij.advancedExpressionFolding.inlay

import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.FoldRegion
import com.intellij.openapi.editor.HighlighterColors
import com.intellij.openapi.editor.colors.EditorColors
import com.intellij.openapi.editor.colors.EditorFontType
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.editor.ex.EditorEx
import com.intellij.openapi.editor.ex.MarkupModelEx
import com.intellij.openapi.editor.ex.RangeHighlighterEx
import com.intellij.openapi.editor.ex.util.EditorUIUtil
import com.intellij.openapi.editor.markup.CustomHighlighterOrder
import com.intellij.openapi.editor.markup.CustomHighlighterRenderer
import com.intellij.openapi.editor.markup.HighlighterTargetArea
import com.intellij.openapi.editor.markup.RangeHighlighter
import com.intellij.openapi.editor.markup.TextAttributes
import com.intellij.openapi.util.Key
import java.awt.Color
import java.awt.Font
import java.awt.Graphics

/** A piece of a fold placeholder and the key whose colour and font style it is drawn in. */
internal typealias PlaceholderSegment = Pair<String, TextAttributesKey>

/**
 * Draws a collapsed fold placeholder as [segments], each in the colour and font style of its key.
 *
 * The editor paints a placeholder in one foreground and drops the font style of the highlighters inside the region, so
 * a placeholder that mixes token classes (`(` plain, `@Min(1)` annotation) or a keyword that should be bold would
 * otherwise be one flat colour. The renderer is attached to the placeholder's highlighter and runs after the text,
 * drawing every segment over the glyph cells. A placeholder of several segments gets [HIDDEN_INK] on its highlighter,
 * so the editor's own glyphs are invisible and nothing needs erasing: the grey box with its outline or underline,
 * the caret, selection, copy and click-to-expand all stay the editor's. A single segment keeps its own key as the
 * highlighter's colour and is drawn again only when its font style is not regular.
 *
 * Where the editor would leave the placeholder as a hole in a whole-line background, the painter first fills it with
 * that background and then draws every segment itself, see [lineColourBehindBoxlessFold].
 */
internal object PlaceholderPainter : CustomHighlighterRenderer {

    /** Text the editor draws but nobody sees; a static colour, so it needs no re-sync when the scheme changes. */
    val HIDDEN_INK = TextAttributes(Color(0, 0, 0, 0), null, null, null, Font.PLAIN)

    private val SEGMENTS = Key.create<List<PlaceholderSegment>>("AEF placeholder segments")

    fun attach(highlighter: RangeHighlighterEx, segments: List<PlaceholderSegment>) {
        highlighter.putUserData(SEGMENTS, segments)
        highlighter.customRenderer = this
    }

    fun segmentsOf(highlighter: RangeHighlighter): List<PlaceholderSegment>? = highlighter.getUserData(SEGMENTS)

    override fun getOrder(): CustomHighlighterOrder = CustomHighlighterOrder.AFTER_TEXT

    override fun paint(editor: Editor, highlighter: RangeHighlighter, g: Graphics) {
        val segments = segmentsOf(highlighter) ?: return
        // an expanded region shows real source, which the editor draws in its own style
        val region = editor.foldingModel.getCollapsedRegionAtOffset(highlighter.startOffset) ?: return
        if (region.startOffset != highlighter.startOffset || region.endOffset != highlighter.endOffset) {
            return
        }
        val scheme = editor.colorsScheme
        val lineColour = lineColourBehindBoxlessFold(editor, region)
        if (lineColour == null && segments.size == 1 && scheme.getAttributes(segments.single().second)?.fontType == Font.PLAIN) {
            return
        }
        val position = editor.offsetToXY(region.startOffset)
        val plainMetrics = g.getFontMetrics(scheme.getFont(EditorFontType.PLAIN))
        EditorUIUtil.setupAntialiasing(g)
        if (lineColour != null) {
            // covers the editor's own glyphs, which the segments below replace
            g.color = lineColour
            g.fillRect(position.x, position.y, editor.offsetToXY(region.endOffset).x - position.x, editor.lineHeight)
        }
        var drawn = ""
        segments.forEach { (text, key) ->
            val attributes = scheme.getAttributes(key)
            g.font = scheme.getFont(EditorFontType.forJavaStyle(attributes?.fontType ?: Font.PLAIN))
            g.color = attributes?.foregroundColor ?: scheme.defaultForeground
            g.drawString(text, position.x + plainMetrics.stringWidth(drawn), position.y + editor.ascent)
            drawn += text
        }
    }

    /**
     * The editor paints a collapsed placeholder from its own attributes only, never from the line's highlighters. When
     * the folded text has no box of its own the box colour is the editor background, which the editor leaves unpainted:
     * inside a whole-line background (a diff's added block) the placeholder becomes a hole in it.
     *
     * @return the colour of the topmost whole-line highlighter at the fold, or `null` when nothing is missing
     */
    private fun lineColourBehindBoxlessFold(editor: Editor, region: FoldRegion): Color? {
        val scheme = editor.colorsScheme
        val boxColour = scheme.getAttributes(EditorColors.FOLDED_TEXT_ATTRIBUTES)?.backgroundColor
            ?: scheme.getAttributes(HighlighterColors.TEXT)?.backgroundColor
        if (boxColour != null && boxColour != scheme.defaultBackground && boxColour != (editor as? EditorEx)?.backgroundColor) {
            return null
        }
        // the editor paints a selected placeholder in the selection colour
        if (editor.caretModel.allCarets.any { caret -> caret.hasSelection() && caret.selectionStart < region.endOffset && region.startOffset < caret.selectionEnd }) {
            return null
        }
        var topmostLayer = Int.MIN_VALUE
        var topmostColour: Color? = null
        (editor.markupModel as MarkupModelEx).processRangeHighlightersOverlappingWith(region.startOffset, region.startOffset) { highlighter ->
            val colour = highlighter.takeIf { it.targetArea == HighlighterTargetArea.LINES_IN_RANGE }
                ?.getTextAttributes(scheme)?.backgroundColor
            if (colour != null && highlighter.layer > topmostLayer) {
                topmostLayer = highlighter.layer
                topmostColour = colour
            }
            true
        }
        return topmostColour
    }
}

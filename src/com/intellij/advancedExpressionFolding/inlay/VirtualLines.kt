package com.intellij.advancedExpressionFolding.inlay

import com.intellij.advancedExpressionFolding.isAdvancedExpressionFoldingGroup
import com.intellij.advancedExpressionFolding.settings.AdvancedExpressionFoldingSettings
import com.intellij.application.options.CodeStyle
import com.intellij.openapi.Disposable
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.EditorCustomElementRenderer
import com.intellij.openapi.editor.FoldRegion
import com.intellij.openapi.editor.FoldingGroup
import com.intellij.openapi.editor.Inlay
import com.intellij.openapi.editor.colors.EditorColorsScheme
import com.intellij.openapi.editor.colors.EditorFontType
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.editor.ex.FoldingListener
import com.intellij.openapi.editor.ex.FoldingModelEx
import com.intellij.openapi.editor.ex.RangeHighlighterEx
import com.intellij.openapi.editor.ex.util.EditorUIUtil
import com.intellij.openapi.editor.ex.util.EditorUtil
import com.intellij.openapi.editor.markup.HighlighterLayer
import com.intellij.openapi.editor.markup.HighlighterTargetArea
import com.intellij.openapi.editor.markup.TextAttributes
import com.intellij.openapi.util.Disposer
import com.intellij.openapi.util.Key
import java.awt.Font
import java.awt.Graphics
import java.awt.Rectangle
import java.util.Collections
import java.util.WeakHashMap

/** One line of virtual text: segments drawn one after another, each in the colour of its key. */
data class VirtualLine(val segments: List<Pair<String, TextAttributesKey>>)

/**
 * Lines of text above and below a fold group that exist only while the group is collapsed, plus an invisible extra
 * indent on the lines the group spans; folds cannot insert line breaks, so Kotlin-style blocks get their own
 * `with(x) {` / `}` lines this way. Nothing is added to the document.
 *
 * A fold opts in by creating its [FoldingGroup] through [group]; [install] keeps an editor's inlays in step with its
 * collapsed groups.
 *
 * A group made by [colouredGroup] draws its placeholder in the colour of a text attributes key instead of the grey of
 * folded text, through a highlighter that exists only while the group is collapsed. Only a placeholder made of
 * words alone is coloured; one that carries punctuation (`val (`) would paint it in the keyword colour too.
 */
object VirtualLines {

    /** Which real lines of a group get the extra indent. */
    enum class Indent { ALL_LINES, AFTER_FIRST_LINE, NONE }

    private class Spec(
        val above: VirtualLine?,
        val below: VirtualLine?,
        val lastLinePrefix: VirtualLine?,
        val trailingLines: Int,
        val indent: Indent,
        val firstLineSuffix: VirtualLine?,
        val extraLastLine: VirtualLine?,
        val placeholderColour: TextAttributesKey?,
        val aboveAt: Int?,
    )

    // written by the folding builder in a background read action, read on the EDT
    private val specs: MutableMap<FoldingGroup, Spec> = Collections.synchronizedMap(WeakHashMap())

    private val carriers: MutableSet<FoldingGroup> = Collections.synchronizedSet(Collections.newSetFromMap(WeakHashMap()))

    private val INSTALLED = Key.create<Disposable>("AEF virtual lines")

    /**
     * Marks [group] as one whose only fold covers a blank, shows that same blank and exists to carry the group's virtual
     * lines. Its fold stays expanded (the plugin never collapses it), so it draws no folded-text box, and its lines are
     * drawn while it is expanded.
     */
    fun lineCarrier(group: FoldingGroup): FoldingGroup = group.also { carriers += it }

    fun isLineCarrier(group: FoldingGroup?): Boolean = group != null && group in carriers

    /**
     * @param above line drawn above the line of the group's first region
     * @param below line drawn below the line of the group's last region, in the column of the first line's code
     * @param lastLinePrefix text drawn after the extra indent of the last line, before its code (e.g. `else -> `)
     * @param trailingLines lines below the line of the last region that belong to the group too (a last block's body
     * no region touches); they get the extra indent, and the last of them counts as the group's last line
     * @param indent the lines that get the extra indent
     * @param firstLineSuffix text drawn after the end of the line of the group's first region
     * @param extraLastLine line drawn below the group's last line, one indent right of the first line's column and
     * above [below] (e.g. `else -> return z` for text the group hides on the last line)
     * @param aboveAt offset on the line that [above] is drawn over, in that line's column (default: the line of the
     * group's first region); for text that belongs above a declaration whose own line holds no region
     */
    fun group(
        name: String,
        above: VirtualLine?,
        below: VirtualLine?,
        lastLinePrefix: VirtualLine? = null,
        trailingLines: Int = 0,
        indent: Indent = Indent.ALL_LINES,
        firstLineSuffix: VirtualLine? = null,
        extraLastLine: VirtualLine? = null,
        placeholderColour: TextAttributesKey? = null,
        aboveAt: Int? = null,
    ): FoldingGroup = FoldingGroup.newGroup(name).also {
        specs[it] = Spec(above, below, lastLinePrefix, trailingLines, indent, firstLineSuffix, extraLastLine, placeholderColour, aboveAt)
    }

    /**
     * A group whose placeholder is one token in [colour] (a keyword such as `val`), no virtual lines.
     * The editor paints a placeholder with the foreground of the highlighters that lie inside its region
     * (registry `editor.highlight.foldings`, on by default); without it the placeholder stays grey.
     */
    fun colouredGroup(name: String, colour: TextAttributesKey): FoldingGroup =
        group(name, above = null, below = null, indent = Indent.NONE, placeholderColour = colour)

    fun install(editor: Editor) {
        val foldingModel = editor.foldingModel as? FoldingModelEx ?: return
        if (editor.getUserData(INSTALLED) != null) {
            return
        }
        val disposable = Disposer.newDisposable("AEF virtual lines")
        EditorUtil.disposeWithEditor(editor, disposable)
        editor.putUserData(INSTALLED, disposable)
        foldingModel.addListener(object : FoldingListener {
            override fun onFoldProcessingEnd() = sync(editor)
        }, disposable)
        sync(editor)
    }

    /** Takes the listener and the inlays of [install] off the editor; both are plugin code the editor would keep alive. */
    fun uninstall(editor: Editor) {
        editor.getUserData(INSTALLED)?.let(Disposer::dispose)
        editor.putUserData(INSTALLED, null)
        if (editor.isDisposed) {
            return
        }
        val inlayModel = editor.inlayModel
        val length = editor.document.textLength
        placeholderHighlighters(editor).forEach(editor.markupModel::removeHighlighter)
        (inlayModel.getBlockElementsInRange(0, length, LineRenderer::class.java) +
            inlayModel.getInlineElementsInRange(0, length, IndentRenderer::class.java) +
            inlayModel.getInlineElementsInRange(0, length, SuffixRenderer::class.java)).forEach(Disposer::dispose)
    }

    /** Adds the inlays of collapsed groups that are missing and removes the ones whose group is gone or expanded. */
    fun sync(editor: Editor) {
        if (editor.isDisposed) {
            return
        }
        val wanted = wanted(editor).toMutableSet()
        val inlayModel = editor.inlayModel
        val length = editor.document.textLength
        val existing = inlayModel.getBlockElementsInRange(0, length, LineRenderer::class.java) +
            inlayModel.getInlineElementsInRange(0, length, IndentRenderer::class.java) +
            inlayModel.getInlineElementsInRange(0, length, SuffixRenderer::class.java)
        existing.forEach { inlay ->
            // the renderer keeps its creation offset; the inlay's own offset follows edits
            val current = when (val renderer = inlay.renderer) {
                is IndentRenderer -> renderer.copy(offset = inlay.offset)
                is LineRenderer -> renderer.copy(offset = inlay.offset)
                is SuffixRenderer -> renderer.copy(offset = inlay.offset)
                else -> renderer
            }
            if (!wanted.remove(current)) {
                Disposer.dispose(inlay)
            }
        }
        placeholderHighlighters(editor).forEach { highlighter ->
            val current = PlaceholderColour(highlighter.startOffset, highlighter.endOffset, PlaceholderPainter.segmentsOf(highlighter)!!)
            if (!wanted.remove(current)) {
                editor.markupModel.removeHighlighter(highlighter)
            }
        }
        wanted.forEach { renderer ->
            when (renderer) {
                is PlaceholderColour -> addPlaceholderHighlighter(editor, renderer)
                is IndentRenderer -> inlayModel.addInlineElement(renderer.offset, true, renderer)
                is LineRenderer -> inlayModel.addBlockElement(renderer.offset, !renderer.above, renderer.above, renderer.priority, renderer)
                // bound to the line break, so a fold ending at the line's end does not hide it
                is SuffixRenderer -> inlayModel.addInlineElement(renderer.offset, false, renderer)
            }
        }
    }

    /** Words only (`val`, `return null`): a placeholder with punctuation (`val (`, ` ?: `) stays grey. */
    private fun isBareKeywords(placeholder: String): Boolean =
        placeholder.isNotBlank() && placeholder.all { it.isLetter() || it == ' ' }

    /** The renderers the collapsed groups need; renderers are data classes, so equal ones mean an inlay can stay. */
    private fun wanted(editor: Editor): Set<Any> {
        val document = editor.document
        val chars = document.charsSequence
        val wanted = mutableSetOf<Any>()
        editor.foldingModel.allFoldRegions
            .filter { it.isValid && it.group != null && (!it.isExpanded || isLineCarrier(it.group)) }
            .groupBy { it.group!! }
            .forEach { (group, regions) ->
                val spec = specs[group] ?: return@forEach
                spec.placeholderColour?.let { colour ->
                    regions.filter { isBareKeywords(it.placeholderText) }
                        .forEach { wanted += PlaceholderColour(it.startOffset, it.endOffset, listOf(it.placeholderText to colour)) }
                }
                val firstLine = document.getLineNumber(regions.minOf { it.startOffset })
                val lastLine = minOf(
                    document.getLineNumber(regions.maxOf { it.endOffset }) + spec.trailingLines,
                    document.lineCount - 1,
                )
                val codeStarts = (firstLine..lastLine).associateWith { line ->
                    codeStart(document.getLineStartOffset(line), document.getLineEndOffset(line), chars)
                }
                fun column(line: Int) = codeStarts[line]?.let { editor.offsetToLogicalPosition(it).column } ?: 0
                spec.above?.let {
                    val aboveLine = spec.aboveAt?.let { offset -> document.getLineNumber(offset.coerceIn(0, document.textLength)) } ?: firstLine
                    val aboveColumn = if (aboveLine == firstLine) {
                        column(firstLine)
                    } else {
                        codeStart(document.getLineStartOffset(aboveLine), document.getLineEndOffset(aboveLine), chars)
                            ?.let { start -> editor.offsetToLogicalPosition(start).column } ?: 0
                    }
                    wanted += LineRenderer(document.getLineStartOffset(aboveLine), it, true, aboveColumn)
                }
                spec.extraLastLine?.let {
                    wanted += LineRenderer(
                        document.getLineEndOffset(lastLine), it, false, column(firstLine), extraIndent = true, priority = 1,
                    )
                }
                spec.below?.let { wanted += LineRenderer(document.getLineEndOffset(lastLine), it, false, column(firstLine)) }
                spec.firstLineSuffix?.let { wanted += SuffixRenderer(document.getLineEndOffset(firstLine), it) }
                codeStarts.forEach { (line, codeStart) ->
                    val indented = when (spec.indent) {
                        Indent.ALL_LINES -> true
                        Indent.AFTER_FIRST_LINE -> line != firstLine
                        Indent.NONE -> false
                    }
                    if (codeStart == null || !indented) {
                        return@forEach
                    }
                    // an inline inlay on the edge of a collapsed fold is hidden with it, so anchor inside the indentation
                    val inIndent = codeStart > 0 && chars[codeStart - 1].let { it == ' ' || it == '\t' }
                    val prefix = spec.lastLinePrefix.takeIf { line == lastLine }
                    wanted += IndentRenderer(if (inIndent) codeStart - 1 else codeStart, prefix, inIndent)
                }
            }
        if (foldedWordColoursOn()) {
            // a group that colours its own placeholder (`val`, `var`) is not coloured a second time
            val colouredRanges = wanted.filterIsInstance<PlaceholderColour>().mapTo(mutableSetOf()) { it.start to it.end }
            editor.foldingModel.allFoldRegions
                .filter { it.isValid && !it.isExpanded && (it.startOffset to it.endOffset) !in colouredRanges }
                .forEach { region ->
                    placeholderSegments(region, editor.colorsScheme)
                        ?.let { segments -> wanted += PlaceholderColour(region.startOffset, region.endOffset, segments) }
                }
        }
        return wanted
    }

    /** How a placeholder is painted: in pieces, in one key, or not at all (grey). */
    private fun placeholderSegments(region: FoldRegion, scheme: EditorColorsScheme): List<PlaceholderSegment>? {
        val placeholder = region.placeholderText
        val own = region.isAdvancedExpressionFoldingGroup
        val inInterpolation = own && INTERPOLATION_GROUPS.any { name -> name in region.group.toString() }
        return (if (own) PlaceholderWords.segmentsFor(placeholder, scheme, inInterpolation) else null)
            ?: (PlaceholderWords.keyFor(placeholder, scheme) ?: tokenKey(region, scheme, inInterpolation))?.let { key -> listOf(placeholder to key) }
    }

    /** The key of an operator, bracket, name or template entry; only this plugin's own folds, never the platform's or another plugin's. */
    private fun tokenKey(region: FoldRegion, scheme: EditorColorsScheme, inInterpolation: Boolean): TextAttributesKey? =
        if (region.isAdvancedExpressionFoldingGroup) PlaceholderTokens.keyFor(region.placeholderText, scheme, inInterpolation) else null

    // the folds whose `$`, `${` and `}` are string-template entries
    private val INTERPOLATION_GROUPS = listOf("InterpolatedString", "LoggerBracket")

    private fun foldedWordColoursOn(): Boolean {
        val state = AdvancedExpressionFoldingSettings.getInstance().state
        return state.globalOn && state.foldedWordColours
    }

    private fun placeholderHighlighters(editor: Editor): List<RangeHighlighterEx> =
        editor.markupModel.allHighlighters.filterIsInstance<RangeHighlighterEx>()
            .filter { PlaceholderPainter.segmentsOf(it) != null }

    private fun addPlaceholderHighlighter(editor: Editor, colour: PlaceholderColour) {
        val key = colour.segments.singleOrNull()?.second
        val attributes = key?.let { editor.colorsScheme.getAttributes(it) }
        // the editor merges a highlighter's attributes into the folded-text ones: a key that carries its own background
        // or effect (plain text has the editor background) would replace the grey box, so only its foreground is taken
        val created = if (key != null && attributes != null && attributes.backgroundColor == null && attributes.effectColor == null) {
            editor.markupModel.addRangeHighlighter(
                key, colour.start, colour.end, HighlighterLayer.ADDITIONAL_SYNTAX, HighlighterTargetArea.EXACT_RANGE,
            )
        } else {
            // several pieces: the painter draws them over text the editor draws invisible
            val inkAttributes = if (key == null) {
                PlaceholderPainter.HIDDEN_INK
            } else {
                TextAttributes(
                    attributes?.foregroundColor ?: editor.colorsScheme.defaultForeground, null, null, null, attributes?.fontType ?: Font.PLAIN,
                )
            }
            editor.markupModel.addRangeHighlighter(
                colour.start, colour.end, HighlighterLayer.ADDITIONAL_SYNTAX, inkAttributes, HighlighterTargetArea.EXACT_RANGE,
            )
        }
        val highlighter = created as RangeHighlighterEx
        // the editor takes the placeholder's colour from highlighters inside the region that stay visible when folded
        highlighter.isVisibleIfFolded = true
        PlaceholderPainter.attach(highlighter, colour.segments)
    }

    private fun codeStart(lineStart: Int, lineEnd: Int, chars: CharSequence): Int? =
        (lineStart until lineEnd).firstOrNull { chars[it] != ' ' && chars[it] != '\t' }

    private fun indentWidth(editor: Editor): Int =
        EditorUtil.getPlainSpaceWidth(editor) * CodeStyle.getSettings(editor).getIndentSize(editor.virtualFile?.fileType)

    private fun font(editor: Editor, key: TextAttributesKey): Font {
        val style = editor.colorsScheme.getAttributes(key)?.fontType ?: Font.PLAIN
        return editor.colorsScheme.getFont(EditorFontType.forJavaStyle(style))
    }

    private fun VirtualLine.width(editor: Editor): Int = segments.sumOf { (text, key) ->
        editor.contentComponent.getFontMetrics(font(editor, key)).stringWidth(text)
    }

    /** Draws the segments from [x] on, in the editor font and each key's colour, without background. */
    private fun VirtualLine.paint(editor: Editor, g: Graphics, x: Int, lineTop: Int) {
        EditorUIUtil.setupAntialiasing(g)
        var segmentX = x
        segments.forEach { (text, key) ->
            val font = font(editor, key)
            g.font = font
            g.color = editor.colorsScheme.getAttributes(key)?.foregroundColor ?: editor.colorsScheme.defaultForeground
            g.drawString(text, segmentX, lineTop + editor.ascent)
            segmentX += g.getFontMetrics(font).stringWidth(text)
        }
    }

    /**
     * The extra indent of a real line inside a virtual block, then the optional [prefix]. When anchored before the
     * line's last indentation character ([inIndent]), the prefix is painted over that blank character.
     */
    internal data class IndentRenderer(
        val offset: Int,
        val prefix: VirtualLine?,
        val inIndent: Boolean,
    ) : EditorCustomElementRenderer {

        override fun calcWidthInPixels(inlay: Inlay<*>): Int =
            indentWidth(inlay.editor) + (prefix?.width(inlay.editor) ?: 0)

        override fun paint(inlay: Inlay<*>, g: Graphics, targetRegion: Rectangle, textAttributes: TextAttributes) {
            val editor = inlay.editor
            // shifted past the blank indentation character that follows the inlay, so the prefix touches the code
            val shift = if (inIndent) EditorUtil.getPlainSpaceWidth(editor) else 0
            prefix?.paint(editor, g, targetRegion.x + indentWidth(editor) + shift, targetRegion.y)
        }
    }

    /** The colour of the collapsed fold region [start]..[end]'s placeholder; the highlighter has the region's exact range. */
    internal data class PlaceholderColour(val start: Int, val end: Int, val segments: List<PlaceholderSegment>)

    /** Draws [line] inline at [offset]. */
    internal data class SuffixRenderer(
        val offset: Int,
        val line: VirtualLine,
    ) : EditorCustomElementRenderer {

        override fun calcWidthInPixels(inlay: Inlay<*>): Int = line.width(inlay.editor)

        override fun paint(inlay: Inlay<*>, g: Graphics, targetRegion: Rectangle, textAttributes: TextAttributes) {
            line.paint(inlay.editor, g, targetRegion.x, targetRegion.y)
        }
    }

    /** Draws [line] [above] or below the line of [offset], from logical [column] on (the real line's indentation). */
    internal data class LineRenderer(
        val offset: Int,
        val line: VirtualLine,
        val above: Boolean,
        val column: Int,
        val extraIndent: Boolean = false,
        val priority: Int = 0,
    ) : EditorCustomElementRenderer {

        override fun calcWidthInPixels(inlay: Inlay<*>): Int = indentX(inlay.editor) + line.width(inlay.editor)

        override fun paint(inlay: Inlay<*>, g: Graphics, targetRegion: Rectangle, textAttributes: TextAttributes) {
            line.paint(inlay.editor, g, targetRegion.x + indentX(inlay.editor), targetRegion.y)
        }

        private fun indentX(editor: Editor): Int =
            column * EditorUtil.getPlainSpaceWidth(editor) + if (extraIndent) indentWidth(editor) else 0
    }
}

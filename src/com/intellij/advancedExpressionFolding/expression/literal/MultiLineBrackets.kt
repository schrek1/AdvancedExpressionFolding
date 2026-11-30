package com.intellij.advancedExpressionFolding.expression.literal

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.advancedExpressionFolding.inlay.VirtualLine
import com.intellij.advancedExpressionFolding.inlay.VirtualLines
import com.intellij.lang.folding.FoldingDescriptor
import com.intellij.openapi.editor.Document
import com.intellij.openapi.editor.FoldingGroup
import com.intellij.openapi.editor.HighlighterColors
import com.intellij.openapi.util.TextRange

private val TAIL = setOf(';', ',')

/**
 * The `[` and `]` folds of a factory call whose elements start on the line after the call, so each element keeps its
 * own line: only `Name.of(` folds to [openText], and `]` stands on a line of its own, the real `)` when it already
 * does, otherwise a virtual line under the last element. Returns the folds without the elements' own folds, or null
 * when the first element sits on the call's line, where the caller folds the whole text between the elements.
 */
internal fun Expression.multiLineBrackets(
    document: Document,
    first: TextRange,
    last: TextRange,
    openText: String,
    groupName: String,
): List<FoldingDescriptor>? {
    if (document.getLineNumber(textRange.startOffset) == document.getLineNumber(first.startOffset)) {
        return null
    }
    val text = document.charsSequence
    val openParen = (textRange.startOffset until first.startOffset).last { text[it] == '(' }
    fun open(group: FoldingGroup) =
        FoldingDescriptor(element.node, TextRange(textRange.startOffset, openParen + 1), group, openText)

    fun inlineClose(group: FoldingGroup) =
        FoldingDescriptor(element.node, TextRange(last.endOffset, textRange.endOffset), group, "]")

    val closeParen = textRange.endOffset - 1
    if (document.getLineNumber(closeParen) != document.getLineNumber(last.endOffset)) {
        val group = FoldingGroup.newGroup(groupName)
        return listOf(open(group), FoldingDescriptor(element.node, TextRange(closeParen, textRange.endOffset), group, "]"))
    }
    // `)` glued to the last element: it moves to a virtual `]` line, with the `;` or `,` that follows it, so the
    // order stays `]` then `;`; anything else after it on the line keeps `]` inline
    val tailEnd = textRange.endOffset + if (text.getOrNull(textRange.endOffset) in TAIL) 1 else 0
    val lineEnd = document.getLineEndOffset(document.getLineNumber(closeParen))
    if ((tailEnd until lineEnd).any { !text[it].isWhitespace() }) {
        val group = FoldingGroup.newGroup(groupName)
        return listOf(open(group), inlineClose(group))
    }
    val closingLine = "]" + text.subSequence(textRange.endOffset, tailEnd)
    val group = VirtualLines.group(
        groupName,
        above = null,
        below = VirtualLine(listOf(closingLine to HighlighterColors.TEXT)),
        indent = VirtualLines.Indent.NONE,
    )
    return listOf(open(group), FoldingDescriptor(element.node, TextRange(last.endOffset, tailEnd), group, ""))
}

package com.intellij.advancedExpressionFolding.expression.operation.stream

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.advancedExpressionFolding.expression.Operation
import com.intellij.lang.folding.FoldingDescriptor
import com.intellij.openapi.editor.Document
import com.intellij.openapi.editor.FoldingGroup
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiMethodCallExpression

/**
 * `.map(Type::accessor)` as `*.accessor()`. Only `.map` and the method reference are folded; the parentheses stay real
 * text, so a bracket colouring plugin colours them like the rest of the chain. The `*.accessor` fold runs from the dot to
 * the end of `map`, as the `.map(` fold did before: it crosses a hidden `.stream().` fold and so keeps `.stream()` visible.
 */
class StreamMapCall(
    private val call: PsiMethodCallExpression,
    textRange: TextRange,
    operands: List<Expression>,
    flatMap: Boolean,
    private val accessor: String,
) : Operation(call, textRange, if (flatMap) "**." else "*.", 300, operands) {

    /** Shared with the hidden method reference, so a click into the spread opens `.map(Type::accessor)` as a whole. */
    val group: FoldingGroup = FoldingGroup.newGroup(javaClass.name)

    override fun buildFoldRegions(
        element: PsiElement,
        document: Document,
        parent: Expression?
    ): Array<FoldingDescriptor> {
        val identifier = call.methodExpression.referenceNameElement?.textRange ?: return emptyArray()
        val dotStart = element.spreadStartFrom(operands[0].textRange.endOffset)
        val descriptors = mutableListOf(
            FoldingDescriptor(element.node, TextRange(dotStart, identifier.endOffset), group, characterValue + accessor)
        )
        for (operand in operands) {
            if (operand.supportsFoldRegions(document, this)) {
                descriptors += operand.buildFoldRegions(operand.element, document, this)
            }
        }
        return descriptors.toTypedArray()
    }

    override fun isCollapsedByDefault(): Boolean = true

    override fun supportsFoldRegions(document: Document, parent: Expression?): Boolean = true
}

/**
 * A spread fold starts at the call's dot, so a chain written one call per line keeps its line breaks.
 * It stays glued to its receiver right after `.stream()` and when both lines fit on [MAX_LINE_WIDTH] characters.
 */
private fun PsiElement.spreadStartFrom(offset: Int): Int {
    val text = containingFile.viewProvider.contents
    if (text.startsWith(STREAM_CALL, offset - STREAM_CALL.length)) return offset
    val callStart = skipLineBreakFrom(offset)
    if (callStart == offset) return offset
    val lineStart = text.lastIndexOf(LINE_BREAK, offset - 1) + 1
    val callLineEnd = text.indexOf(LINE_BREAK, callStart).takeIf { it >= 0 } ?: text.length
    // source widths overestimate the folded text, so this only glues what surely fits
    val joinedWidth = (offset - lineStart) + (callLineEnd - callStart)
    return if (joinedWidth <= MAX_LINE_WIDTH) offset else callStart
}

/** The offset of the call's dot when a line break precedes it, otherwise [offset] unchanged. */
internal fun PsiElement.skipLineBreakFrom(offset: Int): Int {
    val text = containingFile.viewProvider.contents
    var callStart = offset
    while (callStart < text.length && text[callStart].isWhitespace()) callStart++
    return if (text.substring(offset, callStart).contains(LINE_BREAK)) callStart else offset
}

private const val STREAM_CALL = ".stream()"
private const val LINE_BREAK = '\n'
private const val MAX_LINE_WIDTH = 120

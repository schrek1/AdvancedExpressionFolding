package com.intellij.advancedExpressionFolding.expression.operation.stream

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.advancedExpressionFolding.expression.Operation
import com.intellij.openapi.editor.Document
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement

class StreamMapCall(
    element: PsiElement,
    textRange: TextRange,
    operands: List<Expression>,
    flatMap: Boolean
) : Operation(element, textRange, if (flatMap) "**." else "*.", 300, operands) {
    override fun buildFolding(character: String): String = character

    override fun changeOperandsStartOffset(offset: Int): Int = element.skipWhitespaceFrom(offset)

    override fun isCollapsedByDefault(): Boolean = true

    override fun supportsFoldRegions(document: Document, parent: Expression?): Boolean = true
}

/**
 * The fold starts at the call's dot, so a chain written one call per line keeps its line breaks.
 * Right after `.stream()` the line break stays swallowed, which keeps `list*.name()` glued to its receiver.
 */
internal fun PsiElement.skipWhitespaceFrom(offset: Int): Int {
    val text = containingFile.viewProvider.contents
    if (text.startsWith(STREAM_CALL, offset - STREAM_CALL.length)) return offset
    var start = offset
    while (start < text.length && text[start].isWhitespace()) start++
    return if (text.substring(offset, start).contains('\n')) start else offset
}

private const val STREAM_CALL = ".stream()"

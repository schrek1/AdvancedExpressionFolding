package com.intellij.advancedExpressionFolding.expression.literal

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.advancedExpressionFolding.expression.operation.basic.Variable
import com.intellij.advancedExpressionFolding.expression.semantic.kotlin.MapEntryComponent
import com.intellij.lang.folding.FoldingDescriptor
import com.intellij.openapi.editor.Document
import com.intellij.openapi.editor.FoldingGroup
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement

class InterpolatedString(
    element: PsiElement,
    textRange: TextRange,
    private val operands: List<Expression>
) : Expression(element, textRange) {

    override fun supportsFoldRegions(document: Document, parent: Expression?): Boolean = true

    override fun buildFoldRegions(
        element: PsiElement,
        document: Document,
        parent: Expression?
    ): Array<FoldingDescriptor> {
        return buildFoldRegions(element, document, parent, null, null, null)
    }

    override fun buildFoldRegions(
        element: PsiElement,
        document: Document,
        parent: Expression?,
        overflowGroup: FoldingGroup?,
        overflowLeftPlaceholder: String?,
        overflowRightPlaceholder: String?
    ): Array<FoldingDescriptor> {
        val first = operands.first()
        val last = operands.last()
        val firstIsQuoteCharacter = first.isQuoteCharacter()
        val lastIsQuoteCharacter = last.isQuoteCharacter()
        val group = overflowGroup ?: FoldingGroup.newGroup(
            InterpolatedString::class.java.name + if (isHighlighted()) Expression.HIGHLIGHTED_GROUP_POSTFIX else ""
        )
        val descriptors = mutableListOf<FoldingDescriptor>()
        val operandDescriptors = operands.map { operand ->
            if (operand.supportsFoldRegions(document, this)) {
                operand.buildFoldRegions(operand.element, document, this).toMutableList()
            } else {
                mutableListOf()
            }
        }
        var suffix = ""
        val leftHost = if (first !is CharSequenceLiteral && !firstIsQuoteCharacter) {
            operandDescriptors.first().hostAt(document, first.textRange.startOffset, atStart = true)
        } else {
            null
        }
        if (leftHost != null) {
            // the operand already folds at the string's start, so its placeholder opens the string
            // and the real character before it keeps its colour
            val opening = if (first.isPlainName()) "\"${'$'}" else "\"${'$'}{"
            if (!first.isPlainName()) {
                suffix = "}"
            }
            operandDescriptors.first().replace(leftHost, opening + leftHost.placeholderText)
            foldTakenCharacter(document, first.textRange.startOffset - 1, overflowLeftPlaceholder, group, descriptors)
        } else if (firstIsQuoteCharacter) {
            descriptors += FoldingDescriptor(
                element.node,
                TextRange.create(first.textRange.startOffset, first.textRange.endOffset),
                group,
                "\""
            )
        } else if (first !is CharSequenceLiteral) {
            val startOffset = first.textRange.startOffset
            if (startOffset > 0) {
                val overflowLeftRange = TextRange.create(startOffset - 1, startOffset)
                val overflowLeftText = document.getText(overflowLeftRange)
                if (OVERFLOW_CHARACTERS.contains(overflowLeftText)) {
                    val overflowText = overflowLeftPlaceholder ?: overflowLeftText
                    if (first.isPlainName()) {
                        descriptors += FoldingDescriptor(
                            element.node,
                            overflowLeftRange,
                            group,
                            overflowText + "\"${'$'}"
                        )
                    } else {
                        descriptors += FoldingDescriptor(
                            element.node,
                            overflowLeftRange,
                            group,
                            overflowText + "\"${'$'}{"
                        )
                        suffix = "}"
                    }
                } else {
                    val placeholder = if (first.isPlainName()) {
                        "\"${'$'}" + first.plainNameText()
                    } else {
                        "\"${'$'}{" + first.element.text + "}"
                    }
                    descriptors += FoldingDescriptor(
                        element.node,
                        TextRange.create(startOffset, first.textRange.endOffset),
                        group,
                        placeholder
                    )
                }
            }
        }
        for (i in 0 until operands.size - 1) {
            val start = if (operands[i] is CharSequenceLiteral) {
                operands[i].textRange.endOffset - 1
            } else {
                operands[i].textRange.endOffset
            }
            val end = if (operands[i + 1] is CharSequenceLiteral) {
                operands[i + 1].textRange.startOffset + 1
            } else {
                operands[i + 1].textRange.startOffset
            }
            val current = operands[i]
            val currentIsQuoteCharacter = current.isQuoteCharacter()
            val next = operands[i + 1]
            val nextIsQuoteCharacter = next.isQuoteCharacter()
            val placeholder = StringBuilder().append(suffix)
            if (currentIsQuoteCharacter) {
                placeholder.append("\\\"")
            }
            if (next !is CharSequenceLiteral && !nextIsQuoteCharacter) {
                placeholder.append('$')
            }
            if (
                !next.isPlainName() &&
                next !is CharSequenceLiteral &&
                !nextIsQuoteCharacter
            ) {
                placeholder.append('{')
                suffix = "}"
            } else {
                suffix = ""
            }
            descriptors += FoldingDescriptor(
                element.node,
                TextRange.create(start, end),
                group,
                placeholder.toString()
            )
        }
        if (lastIsQuoteCharacter) {
            descriptors += FoldingDescriptor(
                element.node,
                TextRange.create(last.textRange.startOffset, last.textRange.endOffset),
                group,
                "\\\"\""
            )
        } else if (last !is CharSequenceLiteral && document.textLength > last.textRange.endOffset + 1) {
            val overflowRightRange = TextRange.create(last.textRange.endOffset, last.textRange.endOffset + 1)
            val beforeLast = operands[operands.size - 2]
            val start = if (beforeLast is CharSequenceLiteral) {
                beforeLast.textRange.endOffset - 1
            } else {
                beforeLast.textRange.endOffset
            }
            val end = last.textRange.startOffset
            val overflowRightText = document.getText(overflowRightRange)
            val rightHost = operandDescriptors.last().hostAt(document, last.textRange.endOffset, atStart = false)
            if (rightHost != null) {
                descriptors += FoldingDescriptor(
                    element.node,
                    TextRange.create(start, end),
                    group,
                    if (last.isPlainName()) "$" else "${'$'}{"
                )
                val closing = (if (last.isPlainName()) "" else "}") + "\""
                operandDescriptors.last().replace(rightHost, rightHost.placeholderText + closing)
                foldTakenCharacter(document, last.textRange.endOffset, overflowRightPlaceholder, group, descriptors)
            } else if (OVERFLOW_CHARACTERS.contains(overflowRightText)) {
                val overflowText = overflowRightPlaceholder ?: overflowRightText
                if (last.isPlainName()) {
                    descriptors += FoldingDescriptor(
                        element.node,
                        TextRange.create(start, end),
                        group,
                        "$"
                    )
                    descriptors += FoldingDescriptor(
                        element.node,
                        overflowRightRange,
                        group,
                        "\"" + overflowText
                    )
                } else {
                    descriptors += FoldingDescriptor(
                        element.node,
                        TextRange.create(start, end),
                        group,
                        "${'$'}{"
                    )
                    descriptors += FoldingDescriptor(
                        element.node,
                        overflowRightRange,
                        group,
                        "}\"" + overflowText
                    )
                }
            } else {
                descriptors += FoldingDescriptor(
                    element.node,
                    TextRange.create(last.textRange.startOffset, last.textRange.endOffset),
                    group,
                    last.element.text + suffix + "\""
                )
            }
        }
        operandDescriptors.forEach { descriptors += it }
        return descriptors.toTypedArray()
    }

    /// What a hidden `;` right behind this string must show: the closing quote the string would otherwise borrow
    /// the `;` for. Null when the string closes itself (an operand fold or the last operand carries the quote).
    fun closingForHiddenSemicolon(document: Document): String? {
        val last = operands.last()
        val end = last.textRange.endOffset
        if (last.isQuoteCharacter() || last is CharSequenceLiteral || document.textLength <= end + 1) {
            return null
        }
        val lastHost = if (last.supportsFoldRegions(document, this)) {
            last.buildFoldRegions(last.element, document, this).toList().hostAt(document, end, atStart = false)
        } else {
            null
        }
        if (lastHost != null || !OVERFLOW_CHARACTERS.contains(document.getText(TextRange.create(end, end + 1)))) {
            return null
        }
        return (if (last.isPlainName()) "" else "}") + "\""
    }

    /// What a hidden `blank` right before this string must show: the opening quote the string would otherwise
    /// borrow the blank for. Null when the string opens itself (a literal, or an operand fold carries the quote).
    fun openingForHiddenBlank(document: Document, blank: TextRange): String? {
        val first = operands.first()
        val start = first.textRange.startOffset
        if (first is CharSequenceLiteral || first.isQuoteCharacter() || start == 0 ||
            blank != TextRange.create(start - 1, start)
        ) {
            return null
        }
        val firstHost = if (first.supportsFoldRegions(document, this)) {
            first.buildFoldRegions(first.element, document, this).toList().hostAt(document, start, atStart = true)
        } else {
            null
        }
        if (firstHost != null || !OVERFLOW_CHARACTERS.contains(document.getText(blank))) {
            return null
        }
        return if (first.isPlainName()) "\"${'$'}" else "\"${'$'}{"
    }

    /// The operand's own fold that starts (or ends) exactly at `offset` and changes its text, the widest one.
    private fun List<FoldingDescriptor>.hostAt(document: Document, offset: Int, atStart: Boolean): FoldingDescriptor? =
        filter { if (atStart) it.range.startOffset == offset else it.range.endOffset == offset }
            .filter { it.placeholderText != document.getText(it.range) }
            .maxByOrNull { it.range.length }

    private fun MutableList<FoldingDescriptor>.replace(host: FoldingDescriptor, placeholder: String) {
        this[indexOf(host)] = FoldingDescriptor(host.element, host.range, host.group, placeholder)
    }

    /// A caller that took the neighbouring character out of its own fold (see `PreconditionExt`) still needs it
    /// replaced by that fold's text, even though the string no longer borrows it.
    private fun foldTakenCharacter(
        document: Document,
        offset: Int,
        placeholder: String?,
        group: FoldingGroup,
        descriptors: MutableList<FoldingDescriptor>,
    ) {
        if (placeholder == null || offset < 0 || offset >= document.textLength) {
            return
        }
        val range = TextRange.create(offset, offset + 1)
        if (document.getText(range) != placeholder) {
            descriptors += FoldingDescriptor(element.node, range, group, placeholder)
        }
    }

    override fun isRightOverflow(): Boolean = operands.last() !is CharSequenceLiteral

    override fun isLeftOverflow(): Boolean = operands.first() !is CharSequenceLiteral

    override fun isHighlighted(): Boolean {
        val literalCount = operands.count { it is CharSequenceLiteral }
        return literalCount == operands.size && operands.first() is StringLiteral && operands.last() is StringLiteral
    }

    private fun Expression.isPlainName(): Boolean = this is Variable || this is MapEntryComponent

    private fun Expression.plainNameText(): String = if (this is MapEntryComponent) name else element.text

    private fun Expression.isQuoteCharacter(): Boolean {
        return this is CharacterLiteral && this.character == '"'
    }

    companion object {
        val OVERFLOW_CHARACTERS: Set<String> = setOf(".", ";", ",", ")", "(", " ")
    }
}

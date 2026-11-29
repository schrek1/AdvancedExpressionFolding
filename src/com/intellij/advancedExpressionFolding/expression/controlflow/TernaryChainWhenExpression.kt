package com.intellij.advancedExpressionFolding.expression.controlflow

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.advancedExpressionFolding.inlay.VirtualLine
import com.intellij.advancedExpressionFolding.inlay.VirtualLines
import com.intellij.advancedExpressionFolding.processor.declaration.PsiVariableExt
import com.intellij.advancedExpressionFolding.processor.language.kotlin.SingleExpressionFunctionExt
import com.intellij.lang.folding.FoldingDescriptor
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.editor.Document
import com.intellij.openapi.editor.HighlighterColors
import com.intellij.openapi.util.TextRange
import com.intellij.psi.JavaTokenType
import com.intellij.psi.PsiAssignmentExpression
import com.intellij.psi.PsiComment
import com.intellij.psi.PsiDeclarationStatement
import com.intellij.psi.PsiConditionalExpression
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiErrorElement
import com.intellij.psi.PsiExpressionStatement
import com.intellij.psi.PsiLocalVariable
import com.intellij.psi.PsiReturnStatement
import com.intellij.psi.util.PsiTreeUtil

/**
 * Shows a ternary chain `c1 ? a : c2 ? b : d`, written with one branch per line, as a subject-less Kotlin `when`.
 * Only ` ? ` (` -> `), the `:` and the closing `;` fold; conditions and values stay real code in source order.
 *
 * `when {`, with the statement's own prefix (`return `, `String label = `) folded and redrawn in front of it, and the
 * closing `}` are virtual lines of the fold group ([VirtualLines]); the branches are indented and the last one gets
 * `else -> `. Built for the head ternary; the other links get an instance with no folds, so the if-else fold steps aside.
 */
class TernaryChainWhenExpression private constructor(
    element: PsiConditionalExpression,
    private val plan: Plan?,
) : Expression(element, element.textRange) {

    override fun isNested(): Boolean = true

    override fun supportsFoldRegions(document: Document, parent: Expression?): Boolean = plan != null

    override fun buildFoldRegions(
        element: PsiElement,
        document: Document,
        parent: Expression?
    ): Array<FoldingDescriptor> {
        val plan = plan ?: return EMPTY_ARRAY
        val prefixSegments = if (plan.prefix.startsWith("return")) {
            listOf(
                "return" to DefaultLanguageHighlighterColors.KEYWORD,
                plan.prefix.removePrefix("return") to HighlighterColors.TEXT,
            )
        } else {
            listOf(plan.prefix to HighlighterColors.TEXT)
        }
        val group = VirtualLines.group(
            TernaryChainWhenExpression::class.java.name,
            above = VirtualLine(
                prefixSegments + listOf(
                    "when" to DefaultLanguageHighlighterColors.KEYWORD,
                    " {" to HighlighterColors.TEXT,
                )
            ),
            below = VirtualLine(listOf("}" to HighlighterColors.TEXT)),
            lastLinePrefix = VirtualLine(
                listOf("else" to DefaultLanguageHighlighterColors.KEYWORD, " -> " to HighlighterColors.TEXT)
            ),
        )
        return plan.folds.map { (range, placeholder) -> FoldingDescriptor(element.node, range, group, placeholder) }
            .toTypedArray()
    }

    private class Plan(val prefix: String, val folds: List<Pair<TextRange, String>>)

    companion object {

        /** The head of the chain gets the `when`, every other link an inert instance; null when nothing changes. */
        fun create(element: PsiConditionalExpression, document: Document): Expression? {
            val head = headOf(element)
            val plan = planOf(head, document) ?: return null
            return TernaryChainWhenExpression(element, plan.takeIf { head == element })
        }

        private fun headOf(element: PsiConditionalExpression): PsiConditionalExpression {
            var head = element
            while (true) {
                val parent = head.parent as? PsiConditionalExpression ?: return head
                if (parent.elseExpression != head) {
                    return head
                }
                head = parent
            }
        }

        private fun planOf(head: PsiConditionalExpression, document: Document): Plan? {
            val chain = generateSequence(head) { it.elseExpression as? PsiConditionalExpression }.toList()
            if (chain.size < 2 || PsiTreeUtil.hasErrorElements(head) ||
                PsiTreeUtil.findChildOfAnyType(head, PsiComment::class.java, PsiErrorElement::class.java) != null
            ) {
                return null
            }
            val chars = document.charsSequence
            val start = head.textRange.startOffset
            val end = head.textRange.endOffset
            val statement = statementOf(head) ?: return null
            if ((head.parent as? PsiReturnStatement)?.let(SingleExpressionFunctionExt::foldsReturnOf) == true ||
                end >= chars.length || chars[end] != ';'
            ) {
                return null
            }
            val statementStart = statement.textRange.startOffset
            val lineStart = document.getLineStartOffset(document.getLineNumber(statementStart))
            if (chars.subSequence(lineStart, statementStart).isNotBlank() ||
                '\n' in chars.subSequence(statementStart, start)
            ) {
                return null
            }

            val folds = mutableListOf<Pair<TextRange, String>>()
            folds += TextRange(statementStart, start) to ""
            for (link in chain) {
                val condition = link.condition
                val thenBranch = link.thenExpression ?: return null
                val elseBranch = link.elseExpression ?: return null
                val colon = link.node.findChildByType(JavaTokenType.COLON)?.textRange ?: return null
                val valueEnd = thenBranch.textRange.endOffset
                // `condition ? value` stays on one line, so a branch is one line
                if ('\n' in chars.subSequence(condition.textRange.startOffset, valueEnd)) {
                    return null
                }
                val quest = link.node.findChildByType(JavaTokenType.QUEST)?.textRange ?: return null
                // the blank before the value stays real: a template fold of the value may use it
                folds += TextRange(condition.textRange.endOffset, quest.endOffset) to " ->"
                val beforeColon = '\n' in chars.subSequence(valueEnd, colon.startOffset)
                val afterColon = '\n' in chars.subSequence(colon.endOffset, elseBranch.textRange.startOffset)
                folds += when {
                    beforeColon && !afterColon -> TextRange(
                        colon.startOffset,
                        // a string-building value folds the blank after the colon itself
                        if (IfElseConditionalExpression.buildsString(elseBranch)) colon.endOffset
                        else elseBranch.textRange.startOffset,
                    )
                    !beforeColon && afterColon -> TextRange(valueEnd, colon.endOffset)
                    else -> return null
                } to ""
            }
            folds += TextRange(end, end + 1) to ""
            // continuation lines keep the indent of the statement's line, so all branches align under `when {`
            val baseIndent = indentOf(chars, lineStart)
            for (line in document.getLineNumber(start) + 1..document.getLineNumber(end)) {
                val continuationStart = document.getLineStartOffset(line)
                val surplus = indentOf(chars, continuationStart) - baseIndent
                if (surplus > 0) {
                    folds += TextRange(continuationStart, continuationStart + surplus) to ""
                }
            }
            return Plan(shownPrefix(statement, start, chars, document), folds)
        }

        private fun indentOf(chars: CharSequence, lineStart: Int): Int =
            (lineStart until chars.length).takeWhile { chars[it] == ' ' || chars[it] == '	' }.size

        /** The prefix as the editor shows it: a declaration's type is already folded to `val` / `var`. */
        private fun shownPrefix(statement: PsiElement, ternaryStart: Int, chars: CharSequence, document: Document): String {
            val statementStart = statement.textRange.startOffset
            val text = chars.subSequence(statementStart, ternaryStart).toString()
            val variable = (statement as? PsiDeclarationStatement)?.declaredElements?.singleOrNull() as? PsiLocalVariable
            val fold = variable?.let { PsiVariableExt.getVariableDeclaration(it, document) } ?: return text
            return (if (fold.isFinal) "val" else "var") + text.substring(fold.textRange.endOffset - statementStart)
        }

        /** The statement the ternary is the whole value of: `return`, a declaration or an assignment. */
        private fun statementOf(head: PsiConditionalExpression): PsiElement? = when (val parent = head.parent) {
            is PsiReturnStatement -> parent
            is PsiLocalVariable -> parent.parent?.takeIf { parent.initializer == head }
            is PsiAssignmentExpression -> (parent.parent as? PsiExpressionStatement)?.takeIf { parent.rExpression == head }
            else -> null
        }
    }
}

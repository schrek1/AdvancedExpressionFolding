package com.intellij.advancedExpressionFolding.expression.controlflow

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.advancedExpressionFolding.inlay.VirtualLine
import com.intellij.advancedExpressionFolding.inlay.VirtualLines
import com.intellij.advancedExpressionFolding.settings.State
import com.intellij.advancedExpressionFolding.settings.state.IKotlinLanguageState
import com.intellij.lang.folding.FoldingDescriptor
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.editor.HighlighterColors
import com.intellij.openapi.editor.Document
import com.intellij.openapi.util.TextRange
import com.intellij.psi.JavaTokenType
import com.intellij.psi.PsiBlockStatement
import com.intellij.psi.PsiCodeBlock
import com.intellij.psi.PsiComment
import com.intellij.psi.PsiConditionalExpression
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiErrorElement
import com.intellij.psi.PsiIfStatement
import com.intellij.psi.PsiReturnStatement
import com.intellij.psi.PsiStatement
import com.intellij.psi.PsiWhiteSpace
import com.intellij.psi.util.PsiTreeUtil

/**
 * Shows a run of guard `if (cond) { return x; }` or `if (cond) return x;` statements followed by a final `return y;`
 * as a subject-less Kotlin `when`: `when { cond -> return x` ... `else -> return y }`. A final ternary
 * `return c ? y : z;` is two branches (`c -> return y`, `else -> return z`), so one guard plus it qualifies.
 *
 * Only the tokens that change fold (`if (`, `)`, the braces, the `;`s and a ternary's `return `, `?` and `:`);
 * `when {`, `else -> ` and the closing `}` are virtual text of the fold group ([VirtualLines]) and the branches are
 * indented one level. A ternary written on one line shows its `else -> return` inline, after a `;`.
 * Built for the head `if`; the other links get an instance with no chain, so their own if-foldings step aside.
 */
class GuardReturnWhenExpression private constructor(
    ifStatement: PsiIfStatement,
    private val chain: Chain?,
) : Expression(ifStatement, ifStatement.textRange) {

    override fun isNested(): Boolean = true

    override fun supportsFoldRegions(document: Document, parent: Expression?): Boolean = chain != null

    override fun buildFoldRegions(
        element: PsiElement,
        document: Document,
        parent: Expression?
    ): Array<FoldingDescriptor> {
        val chain = chain ?: return EMPTY_ARRAY
        val group = VirtualLines.group(
            GuardReturnWhenExpression::class.java.name,
            above = VirtualLine(listOf("when" to DefaultLanguageHighlighterColors.KEYWORD, " {" to HighlighterColors.TEXT)),
            below = VirtualLine(listOf("}" to HighlighterColors.TEXT)),
            lastLinePrefix = chain.final.lastLinePrefix?.let { prefix ->
                VirtualLine(listOf("else" to DefaultLanguageHighlighterColors.KEYWORD, prefix to HighlighterColors.TEXT))
            },
            extraLastLine = chain.final.elseLine?.let { value ->
                VirtualLine(
                    listOf(
                        "else" to DefaultLanguageHighlighterColors.KEYWORD,
                        " -> " to HighlighterColors.TEXT,
                        "return" to DefaultLanguageHighlighterColors.KEYWORD,
                        " $value" to HighlighterColors.TEXT,
                    )
                )
            },
        )
        val descriptors = mutableListOf<FoldingDescriptor>()
        fun fold(start: Int, end: Int, placeholder: String) {
            descriptors += FoldingDescriptor(element.node, TextRange(start, end), group, placeholder)
        }

        chain.branches.forEach { branch ->
            val ifStatement = branch.ifStatement
            val rParenth = ifStatement.rParenth!!
            val block = branch.block
            val returnStatement = branch.returnStatement
            val bodyStart = (block?.lBrace ?: returnStatement).textRange.startOffset
            fold(ifStatement.textRange.startOffset, ifStatement.lParenth!!.textRange.endOffset, "")
            val spaceBeforeBody = bodyStart > rParenth.textRange.endOffset
            fold(rParenth.textRange.startOffset, rParenth.textRange.endOffset, if (spaceBeforeBody) " ->" else " -> ")
            if (block != null) {
                fold(block.lBrace!!.textRange.startOffset, returnStatement.textRange.startOffset, "")
                fold(returnStatement.textRange.endOffset - 1, block.rBrace!!.textRange.endOffset, "")
            } else {
                fold(returnStatement.textRange.endOffset - 1, returnStatement.textRange.endOffset, "")
            }
        }
        chain.final.folds.forEach { (range, placeholder) -> fold(range.startOffset, range.endOffset, placeholder) }
        val finalEnd = chain.final.returnStatement.textRange.endOffset
        if (chain.final.elseLine == null) {
            fold(finalEnd - 1, finalEnd, "")
        }
        return descriptors.toTypedArray()
    }

    private class Branch(
        val ifStatement: PsiIfStatement,
        val block: PsiCodeBlock?,
        val returnStatement: PsiReturnStatement,
    )

    /** The last `return`; [folds] and [lastLinePrefix] describe its ternary when that is split into two branches. */
    private class Final(
        val returnStatement: PsiReturnStatement,
        val folds: List<Pair<TextRange, String>> = emptyList(),
        val lastLinePrefix: String? = " -> ",
        /** The ternary's else value when it is hidden on the last line and shown as a virtual `else -> return` line. */
        val elseLine: String? = null,
    )

    private class Chain(val branches: List<Branch>, val final: Final)

    companion object : IKotlinLanguageState by State()() {

        fun create(element: PsiIfStatement): Expression? {
            if (!guardReturnWhen || branchOf(element) == null) {
                return null
            }
            var head = element
            while (true) {
                head = (previousInChain(head) as? PsiIfStatement)?.takeIf { branchOf(it) != null } ?: break
            }
            val chain = chainFrom(head) ?: return null
            return GuardReturnWhenExpression(element, chain.takeIf { head == element })
        }

        /** True when [ifStatement] is a link of a chain shown as a `when`. */
        fun foldsAsWhen(ifStatement: PsiIfStatement): Boolean = create(ifStatement) != null

        private fun chainFrom(head: PsiIfStatement): Chain? {
            val branches = mutableListOf<Branch>()
            var current: PsiStatement = head
            while (current is PsiIfStatement) {
                branches += branchOf(current) ?: break
                current = nextInChain(current) ?: return null
            }
            val finalReturn = current as? PsiReturnStatement ?: return null
            if (!finalReturn.text.endsWith(';') || PsiTreeUtil.hasErrorElements(finalReturn)) {
                return null
            }
            val splitTernary = splitTernary(finalReturn)
            if (branches.size + (if (splitTernary != null) 1 else 0) < 2) {
                return null
            }
            return Chain(branches, splitTernary ?: Final(finalReturn))
        }

        /**
         * `return c ? y : z;` as the branches `c -> return y` and `else -> return z`. Null when `c ? y` is not on
         * one line, a branch is a ternary again (a chain of those is a `when` of its own) or a comment is inside.
         */
        private fun splitTernary(finalReturn: PsiReturnStatement): Final? {
            val ternary = finalReturn.returnValue as? PsiConditionalExpression ?: return null
            val thenBranch = ternary.thenExpression ?: return null
            val elseBranch = ternary.elseExpression ?: return null
            val quest = ternary.node.findChildByType(JavaTokenType.QUEST)?.textRange ?: return null
            val colon = ternary.node.findChildByType(JavaTokenType.COLON)?.textRange ?: return null
            if (thenBranch is PsiConditionalExpression || elseBranch is PsiConditionalExpression ||
                PsiTreeUtil.findChildOfAnyType(ternary, PsiComment::class.java, PsiErrorElement::class.java) != null
            ) {
                return null
            }
            val text = finalReturn.containingFile.text
            val conditionStart = ternary.condition.textRange.startOffset
            val thenEnd = thenBranch.textRange.endOffset
            if ('\n' in text.substring(conditionStart, thenEnd) ||
                '\n' in text.substring(finalReturn.textRange.startOffset, conditionStart)
            ) {
                return null
            }
            val folds = mutableListOf(
                TextRange(finalReturn.textRange.startOffset, conditionStart) to "",
                TextRange(ternary.condition.textRange.endOffset, quest.endOffset) to " -> return",
            )
            folds += surplusIndentFolds(text, finalReturn.textRange)
            val newlineBeforeColon = '\n' in text.substring(thenEnd, colon.startOffset)
            val newlineAfterColon = '\n' in text.substring(colon.endOffset, elseBranch.textRange.startOffset)
            return when {
                !newlineBeforeColon && !newlineAfterColon -> {
                    val returnEnd = finalReturn.textRange.endOffset
                    if ('\n' in text.substring(thenEnd, returnEnd)) {
                        return null
                    }
                    folds += TextRange(thenEnd, returnEnd) to ""
                    val value = elseBranch.text
                    Final(finalReturn, folds, lastLinePrefix = null, elseLine = value)
                }
                newlineBeforeColon && !newlineAfterColon -> {
                    folds += TextRange(colon.startOffset, elseBranch.textRange.startOffset) to ""
                    Final(finalReturn, folds, " -> return ")
                }
                !newlineBeforeColon -> {
                    folds += TextRange(thenEnd, colon.endOffset) to ""
                    Final(finalReturn, folds, " -> return ")
                }
                else -> null
            }
        }

        /** Continuation lines keep their source indent beyond the `return`'s own; folded, the branches align. */
        private fun surplusIndentFolds(text: String, range: TextRange): List<Pair<TextRange, String>> {
            fun indentAt(lineStart: Int) = (lineStart until text.length).takeWhile { text[it] == ' ' || text[it] == '\t' }.size
            val baseIndent = indentAt(text.lastIndexOf('\n', range.startOffset) + 1)
            return (range.startOffset until range.endOffset).filter { text[it] == '\n' }.mapNotNull { newline ->
                val surplus = indentAt(newline + 1) - baseIndent
                (TextRange(newline + 1, newline + 1 + surplus) to "").takeIf { surplus > 0 }
            }
        }

        private fun branchOf(ifStatement: PsiIfStatement): Branch? {
            if (ifStatement.parent !is PsiCodeBlock || ifStatement.elseBranch != null ||
                ifStatement.lParenth == null || ifStatement.rParenth == null || ifStatement.condition == null ||
                PsiTreeUtil.findChildOfAnyType(ifStatement, PsiComment::class.java, PsiErrorElement::class.java) != null
            ) {
                return null
            }
            val body = ifStatement.thenBranch
            if (body is PsiReturnStatement) {
                return braceLessBranch(ifStatement, body)
            }
            val thenBranch = body as? PsiBlockStatement ?: return null
            val block = thenBranch.codeBlock
            // `{` on its own line would leave the branch split over two lines.
            if (block.lBrace == null || block.rBrace == null ||
                (thenBranch.prevSibling as? PsiWhiteSpace)?.textContains('\n') == true
            ) {
                return null
            }
            val returnStatement = block.statements.singleOrNull() as? PsiReturnStatement ?: return null
            return returnStatement.takeIf { it.text.endsWith(';') }?.let { Branch(ifStatement, block, it) }
        }

        /** `if (cond) return x;` with the `return` on the line of the `)`. */
        private fun braceLessBranch(ifStatement: PsiIfStatement, returnStatement: PsiReturnStatement): Branch? {
            val gap = ifStatement.containingFile.text.substring(
                ifStatement.rParenth!!.textRange.endOffset,
                returnStatement.textRange.startOffset,
            )
            return Branch(ifStatement, null, returnStatement).takeIf { '\n' !in gap && returnStatement.text.endsWith(';') }
        }

        /** The next statement when only a line break (no comment) separates it from [statement]. */
        private fun nextInChain(statement: PsiStatement): PsiStatement? {
            val gap = statement.nextSibling as? PsiWhiteSpace ?: return null
            return (gap.nextSibling as? PsiStatement)?.takeIf { gap.textContains('\n') }
        }

        private fun previousInChain(statement: PsiStatement): PsiStatement? {
            val gap = statement.prevSibling as? PsiWhiteSpace ?: return null
            return (gap.prevSibling as? PsiStatement)?.takeIf { gap.textContains('\n') }
        }
    }
}

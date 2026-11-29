package com.intellij.advancedExpressionFolding.expression.semantic.kotlin

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.advancedExpressionFolding.processor.group
import com.intellij.lang.folding.FoldingDescriptor
import com.intellij.openapi.editor.Document
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement

/**
 * Folds the given gaps of a null-guard `if` into `?: <jump>`; the jump statement itself stays real code.
 * The statements inside the `if` fold on their own.
 */
class NullCheckJumpExpression(
    element: PsiElement,
    private val gaps: List<Pair<TextRange, String>>,
) : Expression(element, element.textRange) {

    override fun isNested(): Boolean = true

    override fun supportsFoldRegions(document: Document, parent: Expression?): Boolean = true

    override fun buildFoldRegions(
        element: PsiElement,
        document: Document,
        parent: Expression?
    ): Array<FoldingDescriptor> {
        val group = NullCheckJumpExpression::class.group()
        return gaps
            .filter { (range, _) -> !range.isEmpty }
            .map { (range, text) -> FoldingDescriptor(element.node, range, group, text) }
            .toTypedArray()
    }
}

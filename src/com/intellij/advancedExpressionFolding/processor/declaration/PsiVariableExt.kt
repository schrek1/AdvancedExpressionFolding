package com.intellij.advancedExpressionFolding.processor.declaration

import com.intellij.advancedExpressionFolding.expression.VariableDeclarationImpl
import com.intellij.advancedExpressionFolding.processor.util.Helper
import com.intellij.advancedExpressionFolding.settings.State
import com.intellij.advancedExpressionFolding.settings.state.IExpressionCollapseState
import com.intellij.advancedExpressionFolding.processor.controlflow.ForStatementExpressionExt
import com.intellij.advancedExpressionFolding.expression.controlflow.ForEachIndexedStatement
import com.intellij.openapi.editor.Document
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiCodeBlock
import com.intellij.psi.PsiDeclarationStatement
import com.intellij.psi.PsiForStatement
import com.intellij.psi.PsiForeachStatement
import com.intellij.psi.PsiVariable

object PsiVariableExt : IExpressionCollapseState by State()() {

    fun getVariableDeclaration(element: PsiVariable, document: Document): VariableDeclarationImpl? {
        if (!shouldCollapseVariableDeclaration(element) || isHiddenByForEach(element, document)) {
            return null
        }
        val isFinal = Helper.calculateIfFinal(element)
        val endOffset = element.typeElement?.textRange?.endOffset ?: return null
        return VariableDeclarationImpl(
            element,
            TextRange.create(element.textRange.startOffset, endOffset),
            element.modifierList != null && isFinal,
            varKeywordColour,
        )
    }

    // The for-each header hides the index declaration, and the indexed form also hides the first statement's type.
    private fun isHiddenByForEach(element: PsiVariable, document: Document): Boolean {
        val declaration = element.parent as? PsiDeclarationStatement ?: return false
        val owner = declaration.parent
        if (owner is PsiForStatement) {
            return owner.initialization == declaration && ForStatementExpressionExt.isConvertedToForEach(owner, document)
        }
        val forStatement = owner?.parent?.parent as? PsiForStatement ?: return false
        return (owner as? PsiCodeBlock)?.statements?.firstOrNull() == declaration &&
            ForStatementExpressionExt.getForStatementExpression(forStatement, document) is ForEachIndexedStatement
    }

    private fun shouldCollapseVariableDeclaration(
        element: PsiVariable
    ): Boolean {
        val typeElement = element.typeElement ?: return false
        return varExpressionsCollapse &&
            element.name != null &&
            (element.initializer != null || element.parent is PsiForeachStatement) &&
            element.textRange.startOffset < typeElement.textRange.endOffset
    }
}

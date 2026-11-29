package com.intellij.advancedExpressionFolding.processor.declaration

import com.intellij.advancedExpressionFolding.expression.VariableDeclarationImpl
import com.intellij.advancedExpressionFolding.processor.util.Helper
import com.intellij.advancedExpressionFolding.settings.State
import com.intellij.advancedExpressionFolding.settings.state.IExpressionCollapseState
import com.intellij.advancedExpressionFolding.expression.controlflow.ForEachIndexedStatement
import com.intellij.advancedExpressionFolding.expression.controlflow.ForEachStatement
import com.intellij.advancedExpressionFolding.processor.controlflow.ForStatementExpressionExt
import com.intellij.openapi.editor.Document
import com.intellij.openapi.util.TextRange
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
            element.modifierList != null && isFinal
        )
    }

    // The for-each conversion hides the whole `(int i = 0` header, so a var fold inside it would overlap.
    private fun isHiddenByForEach(element: PsiVariable, document: Document): Boolean {
        val forStatement = element.parent?.parent as? PsiForStatement ?: return false
        if (forStatement.initialization != element.parent) return false
        val converted = ForStatementExpressionExt.getForStatementExpression(forStatement, document)
        return converted is ForEachStatement || converted is ForEachIndexedStatement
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

package com.intellij.advancedExpressionFolding.expression.semantic.kotlin

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.lang.folding.FoldingDescriptor
import com.intellij.openapi.editor.Document
import com.intellij.openapi.editor.FoldingGroup
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement

/**
<fold text=''>Expression expression = </fold>ForStatementExpressionExt.getForStatementExpression((PsiForStatement) element, document)<fold text='?.let { return it }'>;
if (expression != null) {
   return expression;
}</fold>
 */
class LetReturnIt(
    element: PsiElement, textRange: TextRange,
    private val declarationRange: TextRange, private val letRange: TextRange, private val foldVariable: Boolean,
        ) : Expression(element, textRange) {
    override fun supportsFoldRegions(document: Document,
                                     parent: Expression?): Boolean {
        return true
    }

    override fun buildFoldRegions(element: PsiElement, document: Document, parent: Expression?): Array<FoldingDescriptor> {
        val descriptors = mutableListOf<FoldingDescriptor>()
        val group = FoldingGroup.newGroup(LetReturnIt::class.java.name)
        if (foldVariable) {
            descriptors.add(
                FoldingDescriptor(element.node, declarationRange,
                    group, ""))
        }
        descriptors.add(
                FoldingDescriptor(element.node, letRange,
                    group, "?.let { return it }"))
        return descriptors.toTypedArray()
    }

}

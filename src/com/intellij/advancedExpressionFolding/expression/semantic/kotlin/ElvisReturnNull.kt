package com.intellij.advancedExpressionFolding.expression.semantic.kotlin

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.lang.folding.FoldingDescriptor
import com.intellij.openapi.editor.Document
import com.intellij.openapi.editor.FoldingGroup
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement

/**
<fold text=''>Expression expression = </fold>ForStatementExpressionExt.getForStatementExpression((PsiForStatement) element, document)<fold text=' ?: return null'>;
if (expression == null) {
   return null;
}</fold>
 */
class ElvisReturnNull(
    element: PsiElement, textRange: TextRange,
    private val declarationRange: TextRange, private val letRange: TextRange, val foldVariable: Boolean,
        ) : Expression(element, textRange) {
    override fun supportsFoldRegions(document: Document,
                                     parent: Expression?): Boolean {
        return true
    }

    override fun buildFoldRegions(element: PsiElement, document: Document, parent: Expression?): Array<FoldingDescriptor> {
        val descriptors = mutableListOf<FoldingDescriptor>()
        val group = FoldingGroup.newGroup(ElvisReturnNull::class.java.name)
        if (foldVariable) {
            descriptors.add(
                FoldingDescriptor(element.node, declarationRange,
                    group, ""))
        }
        descriptors.add(descriptorOf(element, letRange.startOffset, letRange.endOffset, group, " ?: return null"))
        return descriptors.toTypedArray()
    }

    private fun descriptorOf(element: PsiElement, start: Int, end: Int, group: FoldingGroup, placeholder: String) =
        FoldingDescriptor(element.node, TextRange(start, end), group, placeholder)

}

package com.intellij.advancedExpressionFolding.expression.semantic.kotlin

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.lang.folding.FoldingDescriptor
import com.intellij.openapi.editor.Document
import com.intellij.openapi.editor.FoldingGroup
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiBlockStatement
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiIfStatement

/**
<fold text=''>Expression expression = </fold>ForStatementExpressionExt.getForStatementExpression((PsiForStatement) element, document)<fold text=' ?: return null'>;
if (expression == null) {
   return null;
}</fold>
 */
class ElvisReturnNull(
    element: PsiElement, textRange: TextRange,
    private val declarationRange: TextRange, private val letRange: TextRange, val foldVariable: Boolean,
    private val keepReturnNullReal: Boolean = false,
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
        val block = ((element as? PsiIfStatement)?.thenBranch as? PsiBlockStatement)?.codeBlock
        val lBrace = block?.lBrace
        val jump = block?.statements?.singleOrNull()
        if (keepReturnNullReal && lBrace != null && jump != null) {
            // `return null` stays real text, so the editor draws it in the keyword colour; the pieces around it are cut
            // at the braces, which carry the platform's own `{...}` fold, so none of them crosses it
            descriptors.add(descriptorOf(element, letRange.startOffset, lBrace.textRange.startOffset, group, " ?: "))
            descriptors.add(descriptorOf(element, lBrace.textRange.startOffset, jump.textRange.startOffset, group, ""))
            descriptors.add(descriptorOf(element, jump.textRange.endOffset - 1, letRange.endOffset, group, ""))
        } else {
            descriptors.add(descriptorOf(element, letRange.startOffset, letRange.endOffset, group, " ?: return null"))
        }
        return descriptors.toTypedArray()
    }

    private fun descriptorOf(element: PsiElement, start: Int, end: Int, group: FoldingGroup, placeholder: String) =
        FoldingDescriptor(element.node, TextRange(start, end), group, placeholder)

}

package com.intellij.advancedExpressionFolding.expression.operation.stream

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.advancedExpressionFolding.expression.literal.StringLiteral
import com.intellij.lang.folding.FoldingDescriptor
import com.intellij.openapi.editor.Document
import com.intellij.openapi.editor.FoldingGroup
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import java.util.ArrayList

/** The method reference of a `map`; folded away, [StreamMapCall] shows its [accessor] in place of `map`. */
class StreamMapCallParam(
    element: PsiElement,
    textRange: TextRange,
    val accessor: String
) : Expression(element, textRange) {
    override fun buildFoldRegions(
        element: PsiElement,
        document: Document,
        parent: Expression?
    ): Array<FoldingDescriptor> {
        val group = (parent as? StreamMapCall)?.group ?: FoldingGroup.newGroup(StringLiteral::class.java.name)
        val descriptors = ArrayList<FoldingDescriptor>()
        descriptors.add(FoldingDescriptor(element.node, element.textRange, group, ""))
        return descriptors.toTypedArray()
    }

    override fun isCollapsedByDefault(): Boolean = true

    override fun supportsFoldRegions(document: Document, parent: Expression?): Boolean = true
}

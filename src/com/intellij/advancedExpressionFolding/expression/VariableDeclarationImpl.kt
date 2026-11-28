package com.intellij.advancedExpressionFolding.expression

import com.intellij.advancedExpressionFolding.inlay.VirtualLines
import com.intellij.lang.folding.FoldingDescriptor
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.editor.Document
import com.intellij.openapi.editor.FoldingGroup
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement

class VariableDeclarationImpl(
    element: PsiElement,
    textRange: TextRange,
    val isFinal: Boolean,
    private val keywordColour: Boolean = false,
) : Expression(element, textRange) {

    override fun supportsFoldRegions(document: Document, parent: Expression?): Boolean = true

    override fun buildFoldRegions(
        element: PsiElement,
        document: Document,
        parent: Expression?
    ): Array<FoldingDescriptor> {
        val name = VariableDeclarationImpl::class.java.name
        val group = if (keywordColour) {
            VirtualLines.colouredGroup(name, DefaultLanguageHighlighterColors.KEYWORD)
        } else {
            FoldingGroup.newGroup(name)
        }
        val placeholder = if (isFinal) "val" else "var"
        return arrayOf(FoldingDescriptor(element.node, textRange, group, placeholder))
    }
}

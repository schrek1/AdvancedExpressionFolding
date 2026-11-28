package com.intellij.advancedExpressionFolding.processor.methodcall.optional

import com.intellij.advancedExpressionFolding.processor.methodcall.AbstractMethodCall
import com.intellij.advancedExpressionFolding.processor.methodcall.NeedsQualifier
import com.intellij.advancedExpressionFolding.processor.start
import com.intellij.openapi.editor.Document
import com.intellij.psi.PsiElement

abstract class AbstractOptionalMethodCall : AbstractMethodCall(), NeedsQualifier {
    override fun canExecute() = optional
    
    override val classNames by lazy { listOf("java.util.Optional") }

    /** The receiver may end a line; then the line break stays and needs no space before `?:`. */
    protected fun spaceBeforeElvis(dot: PsiElement, document: Document): String =
        if (dot.start() > 0 && document.charsSequence[dot.start() - 1].isWhitespace()) "" else " "
}

package com.intellij.advancedExpressionFolding.processor.methodcall.basic

import com.intellij.advancedExpressionFolding.expression.operation.basic.Equal
import com.intellij.advancedExpressionFolding.processor.core.getNonSyntheticExpression
import com.intellij.advancedExpressionFolding.settings.State
import com.intellij.codeInsight.hints.InlayInfo
import com.intellij.codeInsight.hints.ParameterNameHintsSuppressor
import com.intellij.psi.PsiExpressionList
import com.intellij.psi.PsiFile
import com.intellij.psi.PsiMethodCallExpression

/** Hides the `a:` / `b:` parameter name hints of a `Objects.equals(a, b)` call shown as `a ≡ b`. */
class ObjectsEqualsHintsSuppressor : ParameterNameHintsSuppressor {

    override fun isSuppressedFor(file: PsiFile, inlayInfo: InlayInfo): Boolean {
        val state = State()()
        if (!state.globalOn || !state.comparingExpressionsCollapse) {
            return false
        }
        val argument = generateSequence(file.findElementAt(inlayInfo.offset)) { it.parent }
            .takeWhile { it.textRange.startOffset == inlayInfo.offset }
            .firstOrNull { it.parent is PsiExpressionList }
            ?: return false
        val call = argument.parent.parent as? PsiMethodCallExpression ?: return false
        return call.argumentList.expressionCount == 2 && getNonSyntheticExpression(call) is Equal
    }
}

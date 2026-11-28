package com.intellij.advancedExpressionFolding.processor.methodcall.date

import com.intellij.advancedExpressionFolding.settings.State
import com.intellij.codeInsight.hints.InlayInfo
import com.intellij.codeInsight.hints.ParameterNameHintsSuppressor
import com.intellij.psi.PsiExpressionList
import com.intellij.psi.PsiFile
import com.intellij.psi.PsiMethodCallExpression

/// Hides parameter name hints (`daysToAdd:`) on the arguments of a `plusDays(30)` call shown as `date + 30.days`,
/// where a hint would hang between the operator and the amount.
class TemporalArithmeticHintsSuppressor : ParameterNameHintsSuppressor {

    override fun isSuppressedFor(file: PsiFile, inlayInfo: InlayInfo): Boolean {
        val state = State()()
        if (!state.globalOn || !state.temporalArithmeticCollapse) {
            return false
        }
        val argument = generateSequence(file.findElementAt(inlayInfo.offset)) { it.parent }
            .takeWhile { it.textRange.startOffset == inlayInfo.offset }
            .firstOrNull { it.parent is PsiExpressionList }
            ?: return false
        val call = argument.parent.parent as? PsiMethodCallExpression ?: return false
        return TemporalArithmeticMethodCall.isFolded(call)
    }
}

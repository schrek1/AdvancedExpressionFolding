package com.intellij.advancedExpressionFolding.highlighting

import com.intellij.advancedExpressionFolding.processor.methodcall.date.TimeParseMethodCall
import com.intellij.advancedExpressionFolding.processor.util.Helper.eraseGenerics
import com.intellij.advancedExpressionFolding.settings.State
import com.intellij.lang.annotation.AnnotationHolder
import com.intellij.lang.annotation.Annotator
import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiLiteralExpression
import com.intellij.psi.PsiMethod
import com.intellij.psi.PsiMethodCallExpression

/// Colours the text between the quotes of a `X.parse("...")` that `timeParseLiteralCollapse` folds, so the folded
/// literal does not read as a string. Applies the fold's own conditions; the quotes stay string-coloured.
class DateTimeLiteralAnnotator : Annotator {
    private val state by State()

    override fun annotate(element: PsiElement, holder: AnnotationHolder) {
        if (!state.timeParseLiteralCollapse || element !is PsiLiteralExpression) return
        val call = element.parent?.parent as? PsiMethodCallExpression ?: return
        if (call.argumentList.expressions.singleOrNull() !== element) return
        if (call.methodExpression.referenceName != "parse") return
        val method = call.methodExpression.resolve() as? PsiMethod ?: return
        val className = method.containingClass?.qualifiedName?.let(::eraseGenerics) ?: return
        TimeParseMethodCall.foldRegions(call, element, className) ?: return

        val range = element.textRange
        holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
            .range(TextRange(range.startOffset + 1, range.endOffset - 1))
            .textAttributes(AefTextAttributes.DATE_TIME_LITERAL)
            .create()
    }
}

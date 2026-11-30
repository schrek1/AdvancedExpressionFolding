package com.intellij.advancedExpressionFolding.processor.lombok

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.advancedExpressionFolding.expression.semantic.NamedArgumentsCall
import com.intellij.advancedExpressionFolding.settings.State
import com.intellij.advancedExpressionFolding.settings.state.IExpressionCollapseState
import com.intellij.openapi.editor.Document
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiExpressionList
import com.intellij.psi.PsiMethodCallExpression
import com.intellij.psi.PsiReferenceExpression

/**
 * Folds `person.toBuilder().name("Alice").age(31).build()` into `person.copy(name = "Alice", age = 31)`.
 *
 * Only a clean chain folds: `toBuilder()`, then the setter links [BuilderChainLinks] accepts, then `build()`
 * returning the receiver's class.
 */
object ToBuilderCopyExt : IExpressionCollapseState by State()() {

    fun createExpression(build: PsiMethodCallExpression, document: Document): Expression? {
        if (!toBuilderCopy || build.methodExpression.referenceName != "build" || !build.argumentList.isEmpty) {
            return null
        }
        val setters = generateSequence(build.qualifierCall()) { it.qualifierCall() }
            .takeWhile { it.methodExpression.referenceName != "toBuilder" }
            .toList()
            .asReversed()
        val toBuilder = (setters.firstOrNull() ?: return null).qualifierCall() ?: return null
        if (toBuilder.methodExpression.referenceName != "toBuilder" || !toBuilder.argumentList.isEmpty) {
            return null
        }
        val builderClass = toBuilder.type.resolveClass() ?: return null
        val targetClass = toBuilder.resolveMethod()?.containingClass ?: return null
        if (!BuilderChainLinks.isBuildOf(build, builderClass, targetClass)) {
            return null
        }
        val arguments = BuilderChainLinks.namedArguments(setters, builderClass, targetClass, document) ?: return null
        toBuilder.dotOffset() ?: return null
        val toBuilderName = toBuilder.methodExpression.referenceNameElement?.textRange ?: return null
        return NamedArgumentsCall(
            element = build,
            openRange = TextRange(toBuilderName.startOffset, toBuilder.textRange.endOffset),
            openText = "copy(",
            arguments = arguments,
            closeRange = TextRange(build.dotOffset() ?: return null, build.textRange.endOffset),
        )
    }

    /**
     * Folds the unfinished `shipping.toBuilder().setShippedAt(now())` passed as an argument to a link of a chain that
     * ends in `build()` into `shipping.toBuilder(shippedAt = now())`, so a nested builder argument reads like the
     * `copy(...)` around it. Nothing else changes: `toBuilder` stays real text.
     */
    fun createNestedExpression(last: PsiMethodCallExpression, document: Document): Expression? {
        if (!toBuilderCopy || !last.isArgumentOfBuilderLink()) {
            return null
        }
        val setters = generateSequence(last) { it.qualifierCall() }
            .takeWhile { it.methodExpression.referenceName != "toBuilder" }
            .toList()
            .asReversed()
        val toBuilder = (setters.firstOrNull() ?: return null).qualifierCall() ?: return null
        if (toBuilder.methodExpression.referenceName != "toBuilder" || !toBuilder.argumentList.isEmpty) {
            return null
        }
        val builderClass = toBuilder.type.resolveClass() ?: return null
        val targetClass = toBuilder.resolveMethod()?.containingClass ?: return null
        if (!builderClass.isSame(last.type.resolveClass())) {
            return null
        }
        val arguments = BuilderChainLinks.namedArguments(setters, builderClass, targetClass, document) ?: return null
        return NamedArgumentsCall(
            element = last,
            openRange = toBuilder.argumentList.textRange,
            openText = "(",
            arguments = arguments,
            closeRange = TextRange(last.textRange.endOffset, last.textRange.endOffset),
        )
    }

    /** Whether the call is an argument of a link `x.setName(…)` whose chain goes on to a `build()`. */
    private fun PsiMethodCallExpression.isArgumentOfBuilderLink(): Boolean {
        val link = (parent as? PsiExpressionList)?.parent as? PsiMethodCallExpression ?: return false
        return link.qualifierCall() != null &&
            generateSequence(link) { (it.parent as? PsiReferenceExpression)?.parent as? PsiMethodCallExpression }
                .any { it.name() == "build" }
    }
}

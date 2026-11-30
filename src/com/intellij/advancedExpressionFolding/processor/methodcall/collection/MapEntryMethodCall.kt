package com.intellij.advancedExpressionFolding.processor.methodcall.collection

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.advancedExpressionFolding.expression.literal.MapEntriesLiteral
import com.intellij.advancedExpressionFolding.expression.literal.MapEntry
import com.intellij.advancedExpressionFolding.processor.methodcall.AbstractMethodCall
import com.intellij.advancedExpressionFolding.processor.methodcall.Context
import com.intellij.psi.PsiExpression
import com.intellij.psi.PsiMethodCallExpression

/**
 * `Map.entry(k, v)` as `k: v`; `Map.ofEntries(...)` of such entries as `[k1: v1, k2: v2]`. Also after a static import.
 * An entry that spans several lines stays as written.
 */
class MapEntryMethodCall : AbstractMethodCall() {
    override fun canExecute() = mapEntryLiterals

    override val methodNames by lazy { listOf("entry", "ofEntries") }

    override val classNames by lazy { listOf("java.util.Map") }

    override fun onAnyArguments(
        element: PsiMethodCallExpression,
        context: Context,
        expressions: Array<PsiExpression>
    ): Expression? {
        val arguments = context.argumentExpressions
        return when {
            // a multi-line entry would read as `}:` with the value alone on the next line
            context.methodName == "entry" && arguments.size == 2 && '\n' !in element.text ->
                MapEntry(element, element.textRange, arguments[0], arguments[1])
            // a single non-entry argument may be the array form, which has no literal
            context.methodName == "ofEntries" && arguments.all { it is MapEntry } ->
                MapEntriesLiteral(element, element.textRange, arguments.map { it as MapEntry })
            else -> null
        }
    }
}

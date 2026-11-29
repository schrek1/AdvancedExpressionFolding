package com.intellij.advancedExpressionFolding.processor.methodcall.collection

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.advancedExpressionFolding.expression.literal.ListLiteral
import com.intellij.advancedExpressionFolding.expression.literal.MapLiteral
import com.intellij.advancedExpressionFolding.processor.methodcall.AbstractMethodCall
import com.intellij.advancedExpressionFolding.processor.methodcall.Context
import com.intellij.advancedExpressionFolding.processor.methodcall.NeedsQualifier
import com.intellij.psi.PsiArrayType
import com.intellij.psi.PsiExpression
import com.intellij.psi.PsiMethodCallExpression

class CollectionLiteralMethodCall : AbstractMethodCall(), NeedsQualifier {
    override fun canExecute() = mapAndEmptyCollectionLiterals

    override val methodNames by lazy {
        listOf("of", "emptyList", "emptySet", "emptyMap") + GUAVA_EMPTY_FACTORIES.keys.map { it.substringAfter('#') }
    }

    override val classNames by lazy {
        listOf("java.util.Map", "java.util.List", "java.util.Set", "java.util.Collections") +
            GUAVA_EMPTY_FACTORIES.keys.map { it.substringBefore('#') }
    }

    override fun onAnyArguments(
        element: PsiMethodCallExpression,
        context: Context,
        expressions: Array<PsiExpression>
    ): Expression? {
        val guavaFactory = GUAVA_EMPTY_FACTORIES["${context.className}#${context.methodName}"]
        return when {
            guavaFactory != null -> if (expressions.isEmpty()) emptyLiteral(element, guavaFactory) else null
            context.className == "java.util.Map" || context.methodName == "emptyMap" ->
                MapLiteral(element, element.textRange, context.argumentExpressions)
            expressions.isEmpty() -> ListLiteral(element, element.textRange, emptyList())
            // a set reads like a list, so both show `[a, b]`
            context.className == "java.util.List" || context.className == "java.util.Set" ->
                ListLiteral(element, element.textRange, context.argumentExpressions, spread = isVarargsArray(expressions))
            else -> null
        }
    }

    private fun emptyLiteral(element: PsiMethodCallExpression, isMap: Boolean): Expression =
        if (isMap) {
            MapLiteral(element, element.textRange, emptyList())
        } else {
            ListLiteral(element, element.textRange, emptyList())
        }

    companion object {
        // `Class#method` to "is a map"; only the no-argument form is empty, the others copy or size
        private val GUAVA_EMPTY_FACTORIES = mapOf(
            "com.google.common.collect.Lists#newArrayList" to false,
            "com.google.common.collect.Lists#newLinkedList" to false,
            "com.google.common.collect.Lists#newCopyOnWriteArrayList" to false,
            "com.google.common.collect.Sets#newHashSet" to false,
            "com.google.common.collect.Sets#newLinkedHashSet" to false,
            "com.google.common.collect.Sets#newTreeSet" to false,
            "com.google.common.collect.Maps#newHashMap" to true,
            "com.google.common.collect.Maps#newLinkedHashMap" to true,
            "com.google.common.collect.Maps#newTreeMap" to true,
            "com.google.common.collect.Maps#newConcurrentMap" to true,
            "com.google.common.collect.Maps#newIdentityHashMap" to true,
        )

        /** `List.of(array)` passes the array as the varargs, so its elements are spread, not one element. */
        fun isVarargsArray(expressions: Array<PsiExpression>) =
            expressions.size == 1 && expressions[0].type is PsiArrayType
    }
}

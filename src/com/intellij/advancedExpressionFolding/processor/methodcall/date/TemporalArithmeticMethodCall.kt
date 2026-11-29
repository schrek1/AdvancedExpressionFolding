package com.intellij.advancedExpressionFolding.processor.methodcall.date

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.advancedExpressionFolding.expression.literal.DurationLiteral
import com.intellij.advancedExpressionFolding.expression.math.basic.TemporalArithmetic
import com.intellij.advancedExpressionFolding.processor.methodcall.AbstractMethodCall
import com.intellij.advancedExpressionFolding.processor.methodcall.Context
import com.intellij.advancedExpressionFolding.processor.core.BuildExpressionExt
import com.intellij.advancedExpressionFolding.settings.State
import com.intellij.psi.JavaTokenType
import com.intellij.psi.PsiArrayAccessExpression
import com.intellij.psi.PsiArrayInitializerExpression
import com.intellij.psi.PsiAssignmentExpression
import com.intellij.psi.PsiConditionalExpression
import com.intellij.psi.PsiEnumConstant
import com.intellij.psi.PsiExpression
import com.intellij.psi.PsiExpressionList
import com.intellij.psi.PsiExpressionStatement
import com.intellij.psi.PsiLambdaExpression
import com.intellij.psi.PsiLiteralExpression
import com.intellij.psi.PsiMethodCallExpression
import com.intellij.psi.PsiParenthesizedExpression
import com.intellij.psi.PsiPolyadicExpression
import com.intellij.psi.PsiPrefixExpression
import com.intellij.psi.PsiReferenceExpression
import com.intellij.psi.PsiReturnStatement
import com.intellij.psi.PsiThisExpression
import com.intellij.psi.PsiTypeCastExpression
import com.intellij.psi.PsiVariable
import com.intellij.psi.PsiYieldStatement
import com.intellij.psi.util.InheritanceUtil

/// Shows `issuedAt.plus(Duration.ofMinutes(15))` as `issuedAt + 15.minutes`, `invoiceDate.plusDays(30)` as
/// `invoiceDate + 30.days` and `start.plus(n, ChronoUnit.HOURS)` as `start + n.hours`.
///
/// The receiver is matched by type: any `java.time.temporal.Temporal` or `TemporalAmount` whose method is declared
/// in `java.time`. Only the call is folded; the receiver and the amount stay real code. A call whose folded form
/// would read differently in its place (an operand of a string concatenation,
/// the amount of another plus/minus) stays unfolded. The receiver of another call is shown in parentheses.
class TemporalArithmeticMethodCall : AbstractMethodCall() {
    override fun canExecute() = temporalArithmeticCollapse

    override val methodNames by lazy {
        listOf("plus", "minus") + UNITS.keys.flatMap { unit -> listOf("plus$unit", "minus$unit") }
    }

    override fun onAnyArguments(
        element: PsiMethodCallExpression,
        context: Context,
        expressions: Array<PsiExpression>,
    ): Expression? {
        val receiver = context.qualifierExprNullable ?: return null
        val operation = foldableOperation(element) ?: return null
        // a negative literal folds without its minus, which turns into the operator
        val amount = if (operation.amount === expressions.first()) {
            context.argumentExpressions.first()
        } else {
            BuildExpressionExt.getAnyExpression(operation.amount, context.document)
        }
        return TemporalArithmetic(
            element,
            element.textRange,
            operation.operator,
            listOf(receiver, amount),
            operation.unitSuffix,
            isWrapped(element),
        )
    }

    companion object {
        private class Operation(val operator: String, val amount: PsiExpression, val unitSuffix: String)

        private fun foldableOperation(call: PsiMethodCallExpression): Operation? =
            operation(call)?.takeIf { isFoldableHere(call) }

        private fun operation(call: PsiMethodCallExpression): Operation? {
            val name = call.methodExpression.referenceName ?: return null
            val receiver = call.methodExpression.qualifierExpression ?: return null
            val declaringClass = call.resolveMethod()?.containingClass?.qualifiedName ?: return null
            if (!declaringClass.startsWith("java.time.")) return null
            val receiverType = receiver.type
            if (!InheritanceUtil.isInheritor(receiverType, TEMPORAL) && !InheritanceUtil.isInheritor(receiverType, AMOUNT)) {
                return null
            }
            val operator = when {
                name.startsWith("plus") -> "+"
                name.startsWith("minus") -> "-"
                else -> return null
            }
            val arguments = call.argumentList.expressions
            val unitName = name.removePrefix("plus").removePrefix("minus")
            return when {
                unitName.isEmpty() && arguments.size == 1 -> arguments[0]
                    .takeIf { it.isOperand() && InheritanceUtil.isInheritor(it.type, AMOUNT) }
                    ?.let { Operation(operator, it, "") }

                unitName.isEmpty() && arguments.size == 2 -> {
                    val unit = chronoUnitWord(arguments[1]) ?: return null
                    numberOperation(operator, arguments[0], ".$unit")
                }

                arguments.size == 1 -> UNITS[unitName]?.let { unit -> numberOperation(operator, arguments[0], ".$unit") }

                else -> null
            }
        }

        // `plusDays(-1)` is `- 1.days`: the literal's minus swaps the operator
        private fun numberOperation(operator: String, argument: PsiExpression, unitSuffix: String): Operation? {
            val negated = (argument as? PsiPrefixExpression)?.takeIf { it.operationTokenType == JavaTokenType.MINUS }
                ?.operand?.takeIf { it is PsiLiteralExpression && it.value is Number }
            return when {
                negated != null -> Operation(if (operator == "+") "-" else "+", negated, unitSuffix)
                argument.isNumberOperand() -> Operation(operator, argument, unitSuffix)
                else -> null
            }
        }

        private fun chronoUnitWord(argument: PsiExpression): String? {
            val constant = (argument as? PsiReferenceExpression)?.resolve() as? PsiEnumConstant ?: return null
            if (constant.containingClass?.qualifiedName != CHRONO_UNIT) return null
            return CHRONO_UNITS[constant.name]
        }

        // `a + b.days` and `a + b` read as the folded text says only for a self-contained amount
        private fun PsiExpression.isOperand() = this is PsiReferenceExpression || this is PsiMethodCallExpression ||
            this is PsiParenthesizedExpression || this is PsiArrayAccessExpression || this is PsiThisExpression

        private fun PsiExpression.isNumberOperand() = isOperand() || (this is PsiLiteralExpression && value is Number)

        /// The folded `a + b` binds looser than a qualifier, a cast or a binary operator around it, so the call is
        /// folded only where it is a whole value: an initializer, an argument, a return, a branch, or the receiver of
        /// another call (in parentheses unless that call folds too). As the amount of a foldable call it needs parentheses, so it stays.
        private fun isFoldableHere(call: PsiMethodCallExpression): Boolean {
            val parent = call.parent
            return when {
                parent is PsiReferenceExpression && parent.qualifierExpression === call -> {
                    val outer = parent.parent as? PsiMethodCallExpression
                    outer != null && outer.methodExpression === parent
                }

                parent is PsiExpressionList -> {
                    val outer = parent.parent as? PsiMethodCallExpression
                    outer == null || operation(outer)?.amount !== call || foldableOperation(outer) == null
                }

                parent is PsiTypeCastExpression -> State()().castExpressionsCollapse
                parent is PsiPolyadicExpression -> isInterpolatedOperand(parent)
                parent is PsiConditionalExpression -> parent.condition !== call
                parent is PsiAssignmentExpression -> parent.rExpression === call
                else -> parent is PsiVariable || parent is PsiReturnStatement || parent is PsiYieldStatement ||
                    parent is PsiExpressionStatement || parent is PsiLambdaExpression ||
                    parent is PsiArrayInitializerExpression || parent is PsiParenthesizedExpression
            }
        }

        // `a + 1.days < b` is honest without parentheses, since `+` binds tighter than `<`
        private fun isFoldedComparison(call: PsiMethodCallExpression) =
            State()().comparingLocalDatesCollapse && call.methodExpression.referenceName in COMPARISONS &&
                call.argumentList.expressionCount == 1

        // inside a `"text ${a + 1.days}"` template the `+` is the arithmetic, not a concatenation
        private fun isInterpolatedOperand(concatenation: PsiPolyadicExpression) =
            State()().concatenationExpressionsCollapse && concatenation.operationTokenType == JavaTokenType.PLUS &&
                concatenation.operands.any { it is PsiLiteralExpression && it.value is String }

        /// A chained call that is not itself folded needs the folded `a + b` in parentheses: `(a + b).truncatedTo(x)`.
        private fun isWrapped(call: PsiMethodCallExpression): Boolean {
            val parent = call.parent as? PsiReferenceExpression ?: return false
            val outer = parent.parent as? PsiMethodCallExpression ?: return false
            return parent.qualifierExpression === call && outer.methodExpression === parent &&
                foldableOperation(outer) == null && !isFoldedComparison(outer)
        }

        /// True when the call is shown as `receiver + amount`.
        fun isFolded(call: PsiMethodCallExpression): Boolean = foldableOperation(call) != null

        private val COMPARISONS = setOf("isBefore", "isAfter", "before", "after")

        private const val TEMPORAL = "java.time.temporal.Temporal"
        private const val AMOUNT = "java.time.temporal.TemporalAmount"
        private const val CHRONO_UNIT = "java.time.temporal.ChronoUnit"

        private val UNITS = mapOf(
            "Nanos" to DurationLiteral.NANOS,
            "Millis" to DurationLiteral.MILLIS,
            "Seconds" to DurationLiteral.SECONDS,
            "Minutes" to DurationLiteral.MINUTES,
            "Hours" to DurationLiteral.HOURS,
            "Days" to DurationLiteral.DAYS,
            "Weeks" to DurationLiteral.WEEKS,
            "Months" to DurationLiteral.MONTHS,
            "Years" to DurationLiteral.YEARS,
        )

        private val CHRONO_UNITS = mapOf(
            "NANOS" to DurationLiteral.NANOS,
            "MICROS" to DurationLiteral.MICROS,
            "MILLIS" to DurationLiteral.MILLIS,
            "SECONDS" to DurationLiteral.SECONDS,
            "MINUTES" to DurationLiteral.MINUTES,
            "HOURS" to DurationLiteral.HOURS,
            "DAYS" to DurationLiteral.DAYS,
            "WEEKS" to DurationLiteral.WEEKS,
            "MONTHS" to DurationLiteral.MONTHS,
            "YEARS" to DurationLiteral.YEARS,
        )
    }
}

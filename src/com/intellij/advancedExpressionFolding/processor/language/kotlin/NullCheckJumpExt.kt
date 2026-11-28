package com.intellij.advancedExpressionFolding.processor.language.kotlin

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.advancedExpressionFolding.expression.controlflow.GuardReturnWhenExpression
import com.intellij.advancedExpressionFolding.expression.semantic.kotlin.NullCheckJumpExpression
import com.intellij.advancedExpressionFolding.processor.isDebugSessionActive
import com.intellij.advancedExpressionFolding.processor.prevRealSibling
import com.intellij.advancedExpressionFolding.settings.State
import com.intellij.advancedExpressionFolding.settings.state.IKotlinLanguageState
import com.intellij.openapi.util.TextRange
import com.intellij.psi.JavaRecursiveElementWalkingVisitor
import com.intellij.psi.JavaTokenType
import com.intellij.psi.PsiArrayAccessExpression
import com.intellij.psi.PsiBinaryExpression
import com.intellij.psi.PsiBlockStatement
import com.intellij.psi.PsiBreakStatement
import com.intellij.psi.PsiCodeBlock
import com.intellij.psi.PsiComment
import com.intellij.psi.PsiContinueStatement
import com.intellij.psi.PsiDeclarationStatement
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiErrorElement
import com.intellij.psi.PsiIfStatement
import com.intellij.psi.PsiLambdaExpression
import com.intellij.psi.PsiLiteralExpression
import com.intellij.psi.PsiLocalVariable
import com.intellij.psi.PsiLoopStatement
import com.intellij.psi.PsiMethod
import com.intellij.psi.PsiMethodCallExpression
import com.intellij.psi.PsiReferenceExpression
import com.intellij.psi.PsiReturnStatement
import com.intellij.psi.PsiStatement
import com.intellij.psi.PsiSwitchStatement
import com.intellij.psi.PsiThrowStatement
import com.intellij.psi.PsiVariable
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.psi.util.PsiUtil

/**
 * A null guard whose whole body is one jump, shown as Kotlin's Elvis with a jump:
 * `Order order = repository.find(id); if (order == null) return;` as `val order = repository.find(id) ?: return`,
 * and a guard with nothing declared right above it as `order ?: return`.
 *
 * Only the line breaks, `if (order == null)` and the `;` fold; the jump keeps its own tokens.
 */
object NullCheckJumpExt : IKotlinLanguageState by State()() {

    private class Shape(
        val subject: PsiReferenceExpression,
        val jump: PsiStatement,
        val initializer: PsiElement?,
    )

    fun getIfExpression(element: PsiIfStatement): Expression? {
        val shape = shapeOf(element) ?: return null
        val gaps = mutableListOf<Pair<TextRange, String>>()
        val jump = shape.jump
        val before = shape.initializer ?: shape.subject
        if (shape.initializer == null) {
            gaps += TextRange.create(element.textRange.startOffset, shape.subject.textRange.startOffset) to ""
        }
        // the braces' own `{...}` fold would cross a gap that ends inside them
        val lBrace = (element.thenBranch as? PsiBlockStatement)?.codeBlock?.lBrace
        if (lBrace == null) {
            gaps += TextRange.create(before.textRange.endOffset, jump.textRange.startOffset) to " ?: "
        } else {
            gaps += TextRange.create(before.textRange.endOffset, lBrace.textRange.startOffset) to " ?: "
            gaps += TextRange.create(lBrace.textRange.startOffset, jump.textRange.startOffset) to ""
        }
        gaps += TextRange.create(jump.textRange.endOffset - 1, element.textRange.endOffset) to ""
        return NullCheckJumpExpression(element, gaps)
    }

    /** True when [ifStatement] folds as a null-guard jump, so its own braces and line must stay as they are. */
    fun folds(ifStatement: PsiIfStatement): Boolean = shapeOf(ifStatement) != null

    private fun shapeOf(element: PsiIfStatement): Shape? {
        if (!kotlinElvisJump || element.parent !is PsiCodeBlock || element.elseBranch != null ||
            element.lParenth == null || element.rParenth == null ||
            PsiTreeUtil.findChildOfAnyType(element, PsiComment::class.java, PsiErrorElement::class.java) != null ||
            isDebugSessionActive(element)
        ) {
            return null
        }
        val condition = element.condition as? PsiBinaryExpression ?: return null
        val subject = condition.lOperand as? PsiReferenceExpression ?: return null
        if (condition.operationTokenType != JavaTokenType.EQEQ ||
            (condition.rOperand as? PsiLiteralExpression)?.let { it.value == null && it.text == "null" } != true
        ) {
            return null
        }
        val jump = jumpOf(element) ?: return null
        if (!jump.text.endsWith(';') || !canJumpFrom(element, jump)) {
            return null
        }
        // `return null` after a method call is the quick-return fold's
        if (kotlinQuickReturn && LetReturnExt.getIfExpression(element) != null) {
            return null
        }
        if (GuardReturnWhenExpression.foldsAsWhen(element)) {
            return null
        }
        val initializer = declaredInitializer(element, subject)
        if (initializer == null) {
            // a throw that is a precondition is left to require/check
            if (jump is PsiThrowStatement && kotlinPreconditions && PreconditionExt.guardThrow(element) != null) {
                return null
            }
            if (subject.resolve() !is PsiVariable) {
                return null
            }
        }
        return Shape(subject, jump, initializer)
    }

    /** The initializer of the variable declared right above [element] and checked by [subject], when it can stand before `?:`. */
    private fun declaredInitializer(element: PsiIfStatement, subject: PsiReferenceExpression): PsiElement? {
        val declaration = element.prevRealSibling as? PsiDeclarationStatement ?: return null
        val variable = declaration.declaredElements.singleOrNull() as? PsiLocalVariable ?: return null
        val initializer = variable.initializer
        if (subject.resolve() != variable ||
            initializer !is PsiMethodCallExpression && initializer !is PsiReferenceExpression &&
            initializer !is PsiArrayAccessExpression ||
            !declaration.text.endsWith(';') || PsiTreeUtil.hasErrorElements(declaration) ||
            isAssignedAfter(element, variable)
        ) {
            return null
        }
        return initializer
    }

    private fun jumpOf(element: PsiIfStatement): PsiStatement? {
        val statement = when (val thenBranch = element.thenBranch) {
            is PsiBlockStatement -> thenBranch.codeBlock.statements.singleOrNull()
            else -> thenBranch
        }
        return statement?.takeIf {
            it is PsiReturnStatement || it is PsiThrowStatement || it is PsiContinueStatement || it is PsiBreakStatement
        }
    }

    /** A Kotlin `return` inside a lambda is not the Java one, and a `break` of a `switch` is not a loop's. */
    private fun canJumpFrom(element: PsiIfStatement, jump: PsiStatement): Boolean {
        val label = when (jump) {
            is PsiReturnStatement -> {
                val owner = PsiTreeUtil.getParentOfType(element, PsiLambdaExpression::class.java, PsiMethod::class.java)
                return owner !is PsiLambdaExpression
            }
            is PsiBreakStatement -> jump.labelIdentifier
            is PsiContinueStatement -> jump.labelIdentifier
            else -> return true
        }
        val breakable = PsiTreeUtil.getParentOfType(element, PsiLoopStatement::class.java, PsiSwitchStatement::class.java)
        return label != null || breakable is PsiLoopStatement
    }

    /** A variable that is reassigned would not read as the `val` the fold turns it into. */
    private fun isAssignedAfter(element: PsiIfStatement, variable: PsiLocalVariable): Boolean {
        var assigned = false
        val scope = element.parent ?: return false
        scope.accept(object : JavaRecursiveElementWalkingVisitor() {
            override fun visitReferenceExpression(expression: PsiReferenceExpression) {
                if (!assigned && PsiUtil.isAccessedForWriting(expression) && expression.resolve() == variable) {
                    assigned = true
                }
                super.visitReferenceExpression(expression)
            }
        })
        return assigned
    }
}

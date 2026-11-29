package com.intellij.advancedExpressionFolding.processor.declaration

import com.intellij.advancedExpressionFolding.expression.Expression
import com.intellij.advancedExpressionFolding.expression.semantic.NamedArgumentGroups
import com.intellij.advancedExpressionFolding.expression.semantic.NamedArgumentsCall
import com.intellij.advancedExpressionFolding.inlay.VirtualLine
import com.intellij.advancedExpressionFolding.inlay.VirtualLines
import com.intellij.advancedExpressionFolding.processor.core.BuildExpressionExt
import com.intellij.advancedExpressionFolding.processor.util.Helper
import com.intellij.advancedExpressionFolding.processor.util.PropertyUtil.guessPropertyName
import com.intellij.advancedExpressionFolding.settings.State
import com.intellij.advancedExpressionFolding.settings.state.IExpressionCollapseState
import com.intellij.lang.folding.FoldingDescriptor
import com.intellij.openapi.editor.Document
import com.intellij.openapi.editor.HighlighterColors
import com.intellij.openapi.editor.FoldingGroup
import com.intellij.openapi.util.TextRange
import com.intellij.psi.JavaPsiFacade
import com.intellij.psi.JavaTokenType
import com.intellij.psi.PsiDeclarationStatement
import com.intellij.psi.PsiJavaToken
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiExpressionStatement
import com.intellij.psi.PsiLocalVariable
import com.intellij.psi.PsiMethodCallExpression
import com.intellij.psi.PsiNewExpression
import com.intellij.psi.PsiParameter
import com.intellij.psi.PsiReferenceExpression
import com.intellij.psi.PsiStatement
import com.intellij.psi.PsiWhiteSpace
import com.intellij.psi.util.PsiTreeUtil

/**
 * Folds `var p = new Person();` followed by setters on `p` into `val p = Person(name = "Alice", age = 31);`,
 * one argument per line one level deeper and `)` on a line of its own.
 *
 * The run is the setter statements right after the declaration: `p.setX(value);` with one argument that does
 * not read `p` and sets a property not set earlier in the run. Any other statement or a comment ends it.
 */
object SetterNamedArgumentsExt : IExpressionCollapseState by State()() {

    fun createExpression(declaration: PsiDeclarationStatement, document: Document): Expression? {
        val variable = declaration.newObjectVariable() ?: return null
        val newExpression = variable.initializer as PsiNewExpression
        val classReference = newExpression.classReference ?: return null
        val setters = setterRun(declaration, variable, document).ifEmpty { return null }
        if (newExpression.hasArguments()) {
            return createApplyExpression(declaration, newExpression, classReference, setters, document)
        }
        val folds = mutableListOf(
            TextRange(newExpression.textRange.startOffset, classReference.textRange.startOffset) to "",
        )
        val open = TextRange(classReference.textRange.endOffset, declaration.textRange.endOffset)
        val multiLine = isMultiLine(setters, document, open.startOffset)
        setters.forEachIndexed { index, setter ->
            val value = setter.argumentList.expressions.single().textRange
            val nameRange = setter.methodExpression.referenceNameElement!!.textRange
            val (hiddenEnd, shownName) = propertyNameFold(
                setter.methodExpression.referenceName!!,
                guessPropertyName(setter.methodExpression.referenceName!!),
                nameRange
            )
            val receiverAndSet = TextRange(setter.parent.textRange.startOffset, hiddenEnd)
            if (setters.size == 1) {
                folds += open.union(receiverAndSet) to "($shownName"
            } else {
                if (index == 0) folds += open to "("
                folds += receiverAndSet to shownName
            }
            folds += TextRange(nameRange.endOffset, value.startOffset) to " = "
            val suffix = TextRange(value.endOffset, setter.parent.textRange.endOffset)
            // a one-line run keeps the last setter's real `);` to close the call, a multi-line one a virtual `)` line
            if (index < setters.lastIndex) {
                folds += suffix to ","
            } else if (multiLine) {
                folds += suffix to ""
            }
        }
        return NewObjectNamedArguments(declaration, folds, multiLine)
    }

    /**
     * `val c = HttpClient(url).apply {` over the setters, which read `timeout = 5` (`this.timeout = timeout` when the
     * value is an identifier of the property's own name). Folds only the changed tokens; the constructor arguments and
     * the setter values stay real text.
     */
    private fun createApplyExpression(
        declaration: PsiDeclarationStatement,
        newExpression: PsiNewExpression,
        classReference: PsiElement,
        setters: List<PsiMethodCallExpression>,
        document: Document
    ): Expression? {
        val semicolon = declaration.declaredElements.single().lastChild as? PsiJavaToken ?: return null
        if (semicolon.tokenType != JavaTokenType.SEMICOLON || !isMultiLine(declaration, setters, document)) {
            return null
        }
        val folds = mutableListOf(
            TextRange(newExpression.textRange.startOffset, classReference.textRange.startOffset) to "",
            semicolon.textRange to ".apply {",
        )
        setters.forEachIndexed { index, setter ->
            val value = setter.argumentList.expressions.single()
            val nameRange = setter.methodExpression.referenceNameElement!!.textRange
            val propertyName = guessPropertyName(setter.methodExpression.referenceName!!)
            val (hiddenEnd, shownName) = propertyNameFold(setter.methodExpression.referenceName!!, propertyName, nameRange)
            val sameNamedValue = (value as? PsiReferenceExpression)?.let {
                it.qualifierExpression == null && it.referenceName == propertyName
            } == true
            // a bare name inside `apply` would resolve to a visible local or parameter first
            val needsThis = sameNamedValue || shadowsProperty(propertyName, setter)
            folds += TextRange(setter.parent.textRange.startOffset, hiddenEnd) to
                (if (needsThis) "this.$shownName" else shownName)
            folds += TextRange(nameRange.endOffset, value.textRange.startOffset) to " = "
            val nextOnSameLine = setters.getOrNull(index + 1)?.let {
                document.getLineNumber(it.textRange.startOffset) == document.getLineNumber(setter.textRange.startOffset)
            } == true
            folds += TextRange(value.textRange.endOffset, setter.parent.textRange.endOffset) to
                (if (nextOnSameLine) ";" else "")
        }
        return NewObjectNamedArguments(declaration, folds, multiLine = true, closeLine = APPLY_CLOSE_LINE)
    }

    private fun shadowsProperty(propertyName: String, context: PsiElement): Boolean =
        JavaPsiFacade.getInstance(context.project).resolveHelper
            .resolveAccessibleReferencedVariable(propertyName, context)
            .let { it is PsiLocalVariable || it is PsiParameter }

    /** Where a getter call on the apply variable starts once its qualifier is hidden, and what the name gets in front. */
    class ImplicitReceiver(val startOffset: Int, val prefix: String)

    private val computingRun = ThreadLocal.withInitial { false }

    /**
     * For `partial.getTimeout()` inside a setter of the apply block of `partial`: in `apply` the receiver is implicit,
     * so the qualifier folds away together with the accessor prefix.
     */
    fun implicitReceiver(call: PsiMethodCallExpression, document: Document): ImplicitReceiver? {
        if (!setterApplyBlock) {
            return null
        }
        val qualifier = call.methodExpression.qualifierExpression as? PsiReferenceExpression ?: return null
        val variable = qualifier.resolve() as? PsiLocalVariable ?: return null
        val statementCall = PsiTreeUtil.getParentOfType(call, PsiExpressionStatement::class.java)?.expression
            as? PsiMethodCallExpression ?: return null
        val isSetterOnVariable = (statementCall.methodExpression.qualifierExpression as? PsiReferenceExpression)
            ?.isReferenceTo(variable) == true && Helper.isSetter(statementCall.methodExpression.referenceName ?: "")
        // while the run itself is being measured the setter is taken as part of it, so the cached expression is final
        if (!isSetterOnVariable || !computingRun.get() && setterRunOf(statementCall, document)?.contains(statementCall) != true) {
            return null
        }
        val declaration = variable.parent as? PsiDeclarationStatement ?: return null
        val isApply = (declaration.newObjectVariable()?.initializer as? PsiNewExpression)?.hasArguments() == true
        if (!isApply) {
            return null
        }
        val propertyName = guessPropertyName(call.methodExpression.referenceName ?: return null)
        return ImplicitReceiver(qualifier.textRange.startOffset, if (shadowsProperty(propertyName, call)) "this." else "")
    }

    private val APPLY_CLOSE_LINE = VirtualLine(listOf("}" to HighlighterColors.TEXT))

    /**
     * Where the hidden accessor prefix of a method name ends and what replaces it, so the rest of the name stays real
     * text: `setCustomer` hides `setC` behind `c`, `setURL` hides only `set`; the same for `get` and `is`.
     */
    fun propertyNameFold(
        methodName: String,
        propertyName: String,
        nameRange: TextRange,
        prefix: String = "set"
    ): Pair<Int, String> {
        val afterPrefix = methodName.removePrefix(prefix)
        return when {
            afterPrefix.isEmpty() || afterPrefix == methodName -> nameRange.endOffset to propertyName
            propertyName == afterPrefix -> nameRange.startOffset + prefix.length to ""
            propertyName.drop(1) == afterPrefix.drop(1) ->
                nameRange.startOffset + prefix.length + 1 to propertyName.take(1)
            else -> nameRange.endOffset to propertyName
        }
    }

    /**
     * Setters on a new object shown as named arguments; only the changed tokens fold, all in one group. Over several
     * lines the arguments get a virtual indent and a virtual `)` line closes the call.
     */
    private class NewObjectNamedArguments(
        declaration: PsiDeclarationStatement,
        private val folds: List<Pair<TextRange, String>>,
        private val multiLine: Boolean,
        private val closeLine: VirtualLine = NamedArgumentsCall.CLOSE_LINE,
    ) : Expression(declaration, declaration.textRange) {

        override fun supportsFoldRegions(document: Document, parent: Expression?): Boolean = true

        // the argument values keep their own foldings through the normal traversal
        override fun isNested(): Boolean = true

        override fun buildFoldRegions(
            element: PsiElement,
            document: Document,
            parent: Expression?
        ): Array<FoldingDescriptor> {
            val name = NewObjectNamedArguments::class.java.name
            val runRange = TextRange(folds.minOf { (range, _) -> range.startOffset }, folds.maxOf { (range, _) -> range.endOffset })
            val group = NamedArgumentGroups.groupFor(runRange, joinEnclosing = !multiLine) {
                if (multiLine) {
                    VirtualLines.group(name, above = null, below = closeLine, indent = VirtualLines.Indent.AFTER_FIRST_LINE)
                } else {
                    FoldingGroup.newGroup(name)
                }
            }
            return folds.map { (range, text) -> FoldingDescriptor(element.node, range, group, text) }.toTypedArray()
        }
    }

    /** Whether `call` is a setter folded into a named argument, so it must not get its own setter folding. */
    fun isInSetterRun(call: PsiMethodCallExpression, document: Document): Boolean =
        setterRunOf(call, document)?.contains(call) == true

    /**
     * Whether [element] sits in a setter statement of a run folded over several lines, where every line after the
     * first gets a virtual extra indent that a re-indented nested call has to account for.
     */
    fun isInMultiLineRun(element: PsiElement, document: Document): Boolean {
        val call = PsiTreeUtil.getParentOfType(element, PsiExpressionStatement::class.java)?.expression
            as? PsiMethodCallExpression ?: return false
        val setters = setterRunOf(call, document)?.takeIf { it.contains(call) } ?: return false
        val declaration = (call.methodExpression.qualifierExpression as PsiReferenceExpression)
            .resolve()?.parent as PsiDeclarationStatement
        return isMultiLine(declaration, setters, document)
    }

    private fun isMultiLine(
        declaration: PsiDeclarationStatement,
        setters: List<PsiMethodCallExpression>,
        document: Document
    ): Boolean {
        val newExpression = declaration.newObjectVariable()!!.initializer as PsiNewExpression
        if (newExpression.hasArguments()) {
            // the closing `}` is always a line of its own, so a single setter counts too
            return document.getLineNumber(setters.last().textRange.startOffset) !=
                document.getLineNumber(declaration.textRange.endOffset)
        }
        return isMultiLine(setters, document, newExpression.classReference!!.textRange.endOffset)
    }

    private fun isMultiLine(setters: List<PsiMethodCallExpression>, document: Document, openOffset: Int) =
        setters.size > 1 &&
            document.getLineNumber(setters.last().textRange.startOffset) != document.getLineNumber(openOffset)

    private fun setterRunOf(call: PsiMethodCallExpression, document: Document): List<PsiMethodCallExpression>? {
        if (!Helper.isSetter(call.methodExpression.referenceName ?: return null)) {
            return null
        }
        val qualifier = call.methodExpression.qualifierExpression as? PsiReferenceExpression ?: return null
        val variable = qualifier.resolve() as? PsiLocalVariable ?: return null
        val declaration = variable.parent as? PsiDeclarationStatement ?: return null
        return declaration.takeIf { it.newObjectVariable() == variable }?.let { setterRun(it, variable, document) }
    }

    /** Whether `creation` opens a setter run, whose fold already hides its `new`. */
    fun opensSetterRun(creation: PsiNewExpression, document: Document): Boolean {
        val variable = creation.parent as? PsiLocalVariable ?: return false
        val declaration = variable.parent as? PsiDeclarationStatement ?: return false
        return declaration.newObjectVariable() == variable && setterRun(declaration, variable, document).isNotEmpty()
    }

    private fun setterRun(
        declaration: PsiDeclarationStatement,
        variable: PsiLocalVariable,
        document: Document
    ): List<PsiMethodCallExpression> {
        val propertyNames = mutableSetOf<String>()
        // a property set twice would be a duplicate named argument, so its second setter ends the run; in an apply
        // block the repeat is plain code and stays in
        val isApply = (variable.initializer as? PsiNewExpression)?.hasArguments() == true
        computingRun.set(true)
        try {
            return generateSequence(declaration.nextStatement()) { it.nextStatement() }
                .map { it.setterCallOn(variable, document, isApply) }
                .takeWhile { it != null && (isApply || propertyNames.add(it.methodExpression.referenceName!!)) }
                .filterNotNull()
                .toList()
        } finally {
            computingRun.set(false)
        }
    }

    private fun PsiDeclarationStatement.newObjectVariable(): PsiLocalVariable? {
        val variable = declaredElements.singleOrNull() as? PsiLocalVariable ?: return null
        val newExpression = variable.initializer as? PsiNewExpression ?: return null
        val enabled = if (newExpression.hasArguments()) setterApplyBlock else setterNamedArguments
        return variable.takeIf { enabled && newExpression.argumentList != null && newExpression.anonymousClass == null }
    }

    private fun PsiNewExpression.hasArguments() = argumentList?.isEmpty == false

    private fun PsiStatement.setterCallOn(
        variable: PsiLocalVariable,
        document: Document,
        isApply: Boolean
    ): PsiMethodCallExpression? {
        val call = (this as? PsiExpressionStatement)?.expression as? PsiMethodCallExpression ?: return null
        val qualifier = call.methodExpression.qualifierExpression as? PsiReferenceExpression ?: return null
        val value = call.argumentList.expressions.singleOrNull() ?: return null
        val isSetter = Helper.isSetter(call.methodExpression.referenceName ?: return null) &&
            qualifier.qualifierExpression == null &&
            qualifier.isReferenceTo(variable) &&
            call.resolveMethod()?.parameterList?.parametersCount == 1 &&
            PsiTreeUtil.processElements(value) {
                !(it is PsiReferenceExpression && it.isReferenceTo(variable)) || isApply && it.isGetterReceiver()
            } &&
            // shortcut: a concatenation folded into "…$x" also folds the call's parentheses, so it ends the run
            !BuildExpressionExt.getAnyExpression(value, document).isOverflow()
        return call.takeIf { isSetter }
    }

    // inside `apply` a read of the receiver through a getter turns into the implicit `this`
    private fun PsiElement.isGetterReceiver(): Boolean {
        val call = parent?.parent as? PsiMethodCallExpression ?: return false
        return getSetExpressionsCollapse && (parent as? PsiReferenceExpression)?.qualifierExpression == this &&
            call.argumentList.isEmpty && Helper.isGetter(call.methodExpression.referenceName ?: return false)
    }

    private fun PsiStatement.nextStatement(): PsiStatement? {
        var sibling = nextSibling
        while (sibling is PsiWhiteSpace) {
            sibling = sibling.nextSibling
        }
        return sibling as? PsiStatement
    }
}

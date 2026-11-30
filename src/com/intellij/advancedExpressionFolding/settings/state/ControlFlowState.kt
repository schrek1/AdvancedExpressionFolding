package com.intellij.advancedExpressionFolding.settings.state

interface IControlFlowState {
    var compactControlFlowSyntaxCollapse: Boolean
    var controlFlowMultiStatementCodeBlockCollapse: Boolean
    var controlFlowSingleStatementCodeBlockCollapse: Boolean
    var assertsCollapse: Boolean
    var guardIfOneLiner: Boolean
    var switchArrow: Boolean
    var conditionalAsIfElse: Boolean
    var conditionalAsIfElseAlways: Boolean
    var ternaryChainAsWhen: Boolean
    var singleStatementIfOneLiner: Boolean
}

data class ControlFlowState(
    override var compactControlFlowSyntaxCollapse: Boolean = false,
    override var controlFlowMultiStatementCodeBlockCollapse: Boolean = false,
    override var controlFlowSingleStatementCodeBlockCollapse: Boolean = false,
    override var assertsCollapse: Boolean = true,
    override var guardIfOneLiner: Boolean = true,
    override var switchArrow: Boolean = true,
    override var conditionalAsIfElse: Boolean = true,
    override var conditionalAsIfElseAlways: Boolean = false,
    override var ternaryChainAsWhen: Boolean = true,
    override var singleStatementIfOneLiner: Boolean = true,
): IControlFlowState

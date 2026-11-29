package com.intellij.advancedExpressionFolding.settings.state

interface IExpressionCollapseState {
    var castExpressionsCollapse: Boolean
    var checkExpressionsCollapse: Boolean
    var comparingExpressionsCollapse: Boolean
    var concatenationExpressionsCollapse: Boolean
    var getExpressionsCollapse: Boolean
    var getSetExpressionsCollapse: Boolean
    var rangeExpressionsCollapse: Boolean
    var kotlinRangeLoops: Boolean
    var reverseSteppedLoopsCollapse: Boolean
    var slicingExpressionsCollapse: Boolean
    var varExpressionsCollapse: Boolean
    var fieldShift: Boolean
    var toBuilderCopy: Boolean
    var builderNamedArguments: Boolean
    var getOrDefaultElvis: Boolean
    var requireNonNullElseElvis: Boolean
    var mapAndEmptyCollectionLiterals: Boolean
    var setterNamedArguments: Boolean
    var setterApplyBlock: Boolean
    var mapEntryLiterals: Boolean
    var varKeywordColour: Boolean
    var foldedWordColours: Boolean
}

data class ExpressionCollapseState(
    override var castExpressionsCollapse: Boolean = true,
    override var checkExpressionsCollapse: Boolean = true,
    override var comparingExpressionsCollapse: Boolean = true,
    override var concatenationExpressionsCollapse: Boolean = true,
    override var getExpressionsCollapse: Boolean = true,
    override var getSetExpressionsCollapse: Boolean = true,
    override var rangeExpressionsCollapse: Boolean = true,
    override var kotlinRangeLoops: Boolean = true,
    override var reverseSteppedLoopsCollapse: Boolean = true,
    override var slicingExpressionsCollapse: Boolean = true,
    override var varExpressionsCollapse: Boolean = true,
    override var fieldShift: Boolean = true,
    override var toBuilderCopy: Boolean = true,
    override var builderNamedArguments: Boolean = true,
    override var getOrDefaultElvis: Boolean = true,
    override var requireNonNullElseElvis: Boolean = true,
    override var mapAndEmptyCollectionLiterals: Boolean = true,
    override var setterNamedArguments: Boolean = true,
    override var setterApplyBlock: Boolean = true,
    override var mapEntryLiterals: Boolean = true,
    override var varKeywordColour: Boolean = true,
    override var foldedWordColours: Boolean = true,
) : IExpressionCollapseState

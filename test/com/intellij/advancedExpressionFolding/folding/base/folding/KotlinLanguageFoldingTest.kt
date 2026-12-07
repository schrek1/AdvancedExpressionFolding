package com.intellij.advancedExpressionFolding.folding.base.folding

import com.intellij.advancedExpressionFolding.folding.util.GUAVA_PRECONDITIONS_STUBS
import com.intellij.advancedExpressionFolding.folding.util.NULL_OR_EMPTY_UTILITY_STUBS
import com.intellij.codeInsight.folding.JavaCodeFoldingSettings
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test

interface KotlinLanguageFoldingTest : FoldingTestSection {
    @Test
    fun letReturnIt() = testCase.runFoldingTest(
        foldingState()::varExpressionsCollapse,
        foldingState()::kotlinQuickReturn,
    )

    @Test
    fun nullCheckJumpTestData() = testCase.runFoldingTest(
        foldingState()::kotlinElvisJump,
        foldingState()::varExpressionsCollapse,
        foldingState()::kotlinQuickReturn,
        foldingState()::kotlinPreconditions,
        foldingState()::guardIfOneLiner,
        foldingState()::optional,
    )

    @Test
    fun kotlinPreconditionsTestData() = testCase.runFoldingTest(foldingState()::kotlinPreconditions)

    @Test
    fun customNullChecksTestData() {
        testCase.addLibraryStubs(*GUAVA_PRECONDITIONS_STUBS)
        testCase.runFoldingTest(foldingState()::kotlinPreconditions)
    }

    @Test
    fun withLockTestData() = testCase.runFoldingTest(foldingState()::kotlinWithLock)

    @Test
    fun kotlinLambdaTestData() = testCase.runFoldingTest(
        foldingState()::kotlinLambda,
        foldingState()::getSetExpressionsCollapse,
    )

    @Test
    fun kotlinLambdaCollectorTestData() = testCase.runFoldingTest(
        foldingState()::kotlinLambda,
        foldingState()::getSetExpressionsCollapse,
        foldingState()::concatenationExpressionsCollapse,
    )

    @Test
    fun ifNullSafeData() = testCase.runFoldingTest(
        foldingState()::checkExpressionsCollapse,
        foldingState()::getSetExpressionsCollapse,
        foldingState()::ifNullSafe,
    )

    @Test
    fun nullOrEmptyTestData() {
        testCase.addLibraryStubs(*NULL_OR_EMPTY_UTILITY_STUBS)
        testCase.runFoldingTest(foldingState()::nullOrEmpty)
    }

    @Test
    fun kotlinMathTestData() = testCase.runFoldingTest(foldingState()::kotlinMathFunctions)
    fun nullOrBlankTestData() {
        testCase.addLibraryStubs(*NULL_OR_EMPTY_UTILITY_STUBS)
        testCase.runFoldingTest(
            foldingState()::nullOrEmpty,
            foldingState()::getSetExpressionsCollapse,
        )
    }

    @Test
    fun kotlinStdlibTestData() = testCase.runFoldingTest(foldingState()::kotlinStdlibExtensions)

    @Test
    fun destructuringAssignmentArrayTestData() = testCase.runFoldingTest(
        foldingState()::destructuring,
        foldingState()::getSetExpressionsCollapse,
        foldingState()::varExpressionsCollapse,
    )

    @Test
    fun destructuringAssignmentArrayWithoutValTestData() = testCase.runFoldingTest(
        foldingState()::destructuring,
        foldingState()::getSetExpressionsCollapse,
    )

    @Test
    fun destructuringAssignmentListTestData() = testCase.runFoldingTest(
        foldingState()::destructuring,
        foldingState()::getSetExpressionsCollapse,
        foldingState()::varExpressionsCollapse,
    )

    @Test
    fun destructuringAssignmentListWithoutValTestData() = testCase.runFoldingTest(
        foldingState()::destructuring,
        foldingState()::getSetExpressionsCollapse,
    )

    @Test
    fun mapEntryDestructuringTestData() = testCase.runFoldingTest(
        foldingState()::mapEntryDestructuring,
        foldingState()::concatenationExpressionsCollapse,
        foldingState()::getSetExpressionsCollapse,
    )

    @Test
    fun objectDestructuringTestData() = testCase.runFoldingTest(
        foldingState()::objectDestructuring,
        foldingState()::getSetExpressionsCollapse,
        foldingState()::varExpressionsCollapse,
    )

    @Test
    fun repeatLoopTestData() = testCase.runFoldingTest(
        foldingState()::repeatLoop,
        foldingState()::rangeExpressionsCollapse,
    )

    @Test
    fun printlnTestData() = testCase.runFoldingTest(foldingState()::println)

    @Test
    fun todoTestData() = testCase.runFoldingTest(foldingState()::todo)

    @Test
    fun todoExpressionFuncTestData() = testCase.runFoldingTest(
        foldingState()::todo,
        foldingState()::expressionFunc,
    )

    @Test
    fun nullableAnnotationTestData()= testCase.runFoldingTest(
        foldingState()::nullable,
        foldingState()::lombok,
    )

    @Test
    fun nullableAnnotationCheckNotNullTestData() = testCase.runFoldingTest(
        foldingState()::nullable,
        foldingState()::getSetExpressionsCollapse,
    )

    @Test
    fun nullableAnnotationCheckNotNullFieldShiftTestData() = testCase.runFoldingTest(
        foldingState()::nullable,
        foldingState()::getSetExpressionsCollapse,
        foldingState()::fieldShift,
    )

    @Test
    fun constTestData() = testCase.runFoldingTest(foldingState()::const)

    @Test
    fun expressionFuncTestData() = testCase.runFoldingTest(foldingState()::expressionFunc)

    // IntelliJ's own "One-line methods" fold wraps the braces and would hide the `=`, so the option requires it off
    @Test
    fun expressionFuncEqualsTestData() {
        val javaFolding = JavaCodeFoldingSettings.getInstance()
        val oneLineMethodsBefore = javaFolding.isCollapseOneLineMethods
        javaFolding.isCollapseOneLineMethods = false
        try {
            testCase.runFoldingTest(
                foldingState()::expressionFunc,
                foldingState()::expressionFuncEquals,
            )
        } finally {
            javaFolding.isCollapseOneLineMethods = oneLineMethodsBefore
        }
    }

    @Test
    fun patternMatchingInstanceofTestData() = testCase.runFoldingTest(foldingState()::patternMatchingInstanceof)

    @Test
    fun patternMatchingRecordPatternTestData() = testCase.runFoldingTest(foldingState()::patternMatchingInstanceof)

    @Test
    fun patternMatchingRecordPatternEdgeCasesTestData() =
        testCase.runFoldingTest(foldingState()::patternMatchingInstanceof)

    @Test
    fun instanceofSwitchTestData() = testCase.runFoldingTest(foldingState()::instanceofSwitch, foldingState()::instanceofSwitchGuard)

    @Test
    fun isOperatorTestData() = testCase.runFoldingTest(foldingState()::kotlinIsOperator)

    @Test
    fun constructorReferenceNotationTestData() = testCase.runFoldingTest(foldingState()::constructorReferenceNotation)

    @Test
    fun constructorReferenceNotationWithConstTestData() = testCase.runFoldingTest(
        foldingState()::constructorReferenceNotation,
        foldingState()::const,
    )

    @Test
    fun methodDefaultParametersTestData() = testCase.runFoldingTest(foldingState()::methodDefaultParameters)

    @Test
    fun inOperatorTestData() = testCase.runFoldingTest(foldingState()::inOperator)

    @Test
    fun singletonObjectTestData() = testCase.runFoldingTest(foldingState()::singletonObject)

    @Test
    fun stringJoinTestData() = testCase.runFoldingTest(foldingState()::joinToString)

    @Test
    fun lazyPropertyTestData() = testCase.runFoldingTest(foldingState()::lazyProperty, foldingState()::lombok)

    @Test
    fun scopeLetTestData() = testCase.runFoldingTest(
        foldingState()::scopeLet,
        foldingState()::getSetExpressionsCollapse,
    )

    @Test
    fun kotlinConstructorCallTestData() = testCase.runFoldingTest(foldingState()::kotlinConstructorCall)

    @Test
    fun collectionConstructorCapacityTestData() = testCase.runFoldingTest(
        foldingState()::kotlinConstructorCall,
        foldingState()::constructorReferenceNotation,
        foldingState()::getExpressionsCollapse,
    )

    @Test
    fun guardReturnWhenTestData() = testCase.runFoldingTest(foldingState()::guardReturnWhen)

    @Test
    fun guardReturnWhenTernaryTestData() = testCase.runFoldingTest(foldingState()::guardReturnWhen)

    @Test
    fun scopeWithTestData() = testCase.runFoldingTest(foldingState()::scopeWith)
}

@Disabled("Split from FoldingTest")
open class KotlinLanguageFoldingTestCase : FoldingFeatureTestCase(), KotlinLanguageFoldingTest

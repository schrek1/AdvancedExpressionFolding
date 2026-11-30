package com.intellij.advancedExpressionFolding.folding.base.folding

import com.intellij.advancedExpressionFolding.folding.util.SLF4J_STUBS
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test

interface LombokFoldingTest : FoldingTestSection {
    @Test
    fun lombokTestData() = testCase.runFoldingTest(foldingState()::lombok)

    @Test
    fun classAnnotationLineTestData() = testCase.runFoldingTest(foldingState()::lombok)

    @Test
    fun lombokUsageTestData() = testCase.runFoldingTest(foldingState()::lombok)

    @Test
    fun lombokWithTestData() = testCase.runFoldingTest(foldingState()::lombok)

    @Test
    fun lombokDirtyOffTestData() = testCase.runFoldingTest(
        foldingState()::lombok,
        foldingState()::lombokDirtyOff,
    )

    @Test
    fun lombokNonNullTestData() = testCase.runFoldingTest(foldingState()::lombokNonNull)

    @Test
    fun constructorAssignmentNonNullTestData() = testCase.runFoldingTest(
        foldingState()::lombokNonNull,
        foldingState()::kotlinPreconditions,
    )

    @Test
    fun jakartaConstraintsTestData() = testCase.runFoldingTest(
        foldingState()::jakartaConstraints,
        foldingState()::lombokNonNull,
    )

    @Test
    fun lombokBuilderTestData() = testCase.runFoldingTest(
        foldingState()::lombok,
        foldingState()::lombokBuilder,
    )

    @Test
    fun lombokDelegateTestData() = testCase.runFoldingTest(
        foldingState()::lombok,
        foldingState()::lombokDelegate,
    )

    @Test
    fun lombokUtilityClassTestData() = testCase.runFoldingTest(
        foldingState()::lombok,
        foldingState()::lombokUtilityClass,
    )

    @Test
    fun lombokStandardExceptionTestData() = testCase.runFoldingTest(
        foldingState()::lombok,
        foldingState()::lombokStandardException,
    )

    @Test
    fun interfaceExtensionPropertiesTestData() = testCase.runFoldingTest(
        foldingState()::interfaceExtensionProperties,
        foldingState()::lombok,
        foldingState()::nullable,
    )

    @Test
    fun lombokSneakyThrowsTestData() = testCase.runFoldingTest(foldingState()::lombokSneakyThrows)

    @Test
    fun lombokGeneratedTestData() {
        testCase.addLibraryStubs(*SLF4J_STUBS)
        testCase.withLombokLibrary {
            testCase.runFoldingTest(
                foldingState()::logFolding,
                foldingState()::logFoldingKeepMessageText,
                foldingState()::getSetExpressionsCollapse,
                foldingState()::toBuilderCopy,
                foldingState()::builderNamedArguments,
                foldingState()::mapAndEmptyCollectionLiterals,
            )
        }
    }

    @Test
    fun lombokSuperBuilderTestData() {
        testCase.withLombokLibrary {
            testCase.runFoldingTest(
                foldingState()::toBuilderCopy,
                foldingState()::builderNamedArguments,
            )
        }
    }

    @Test
    fun lombokPatternOffTestData() {
        val state = foldingState()
        state.lombokPatternOff = "LombokPa[t]{2}ernOffTestData"
        try {
            testCase.runFoldingTest(state::lombok)
        } finally {
            state.lombokPatternOff = null
        }
    }

    @Test
    fun lombokPatternOffNegativeTestData() {
        val state = foldingState()
        state.lombokPatternOff = "LombokPatternOffTestData"
        try {
            testCase.runFoldingTest(state::lombok)
        } finally {
            state.lombokPatternOff = null
        }
    }
}

@Disabled("Split from FoldingTest")
open class LombokFoldingTestCase : FoldingFeatureTestCase(), LombokFoldingTest

package com.intellij.advancedExpressionFolding.folding.util

/** Signature-only copy of the Guava null and argument checks used by `CustomNullChecksTestData`. */
val GUAVA_PRECONDITIONS_STUBS = arrayOf(
    """
    package com.google.common.base;
    public final class Preconditions {
        public static void checkArgument(boolean expression, Object errorMessage) {}
        public static void checkState(boolean expression, Object errorMessage) {}
        public static <T> T checkNotNull(T reference) { return reference; }
        public static <T> T checkNotNull(T reference, Object errorMessage) { return reference; }
    }
    """,
)

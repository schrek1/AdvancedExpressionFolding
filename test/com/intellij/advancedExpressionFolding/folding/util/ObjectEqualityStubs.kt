package com.intellij.advancedExpressionFolding.folding.util

/** Signature-only copies of the null-safe equality helpers used by `EqualsCompareTestData`. */
val OBJECT_EQUALITY_STUBS = arrayOf(
    """
    package com.google.common.base;
    public final class Objects {
        public static boolean equal(Object a, Object b) { return false; }
    }
    """,
    """
    package org.springframework.util;
    public abstract class ObjectUtils {
        public static boolean nullSafeEquals(Object o1, Object o2) { return false; }
    }
    """,
)

package com.intellij.advancedExpressionFolding.folding.util

/** Signature-only copies of the Guava collection factories used by `EmptyCollectionImplementationsTestData`. */
val GUAVA_COLLECTION_STUBS = arrayOf(
    """
    package com.google.common.collect;
    public final class Lists {
        public static <E> java.util.ArrayList<E> newArrayList() { return null; }
        public static <E> java.util.ArrayList<E> newArrayList(E... elements) { return null; }
        public static <E> java.util.ArrayList<E> newArrayList(Iterable<? extends E> elements) { return null; }
        public static <E> java.util.LinkedList<E> newLinkedList() { return null; }
    }
    """,
    """
    package com.google.common.collect;
    public final class Sets {
        public static <E> java.util.HashSet<E> newHashSet() { return null; }
        public static <E> java.util.HashSet<E> newHashSet(E... elements) { return null; }
        public static <E> java.util.LinkedHashSet<E> newLinkedHashSet() { return null; }
    }
    """,
    """
    package com.google.common.collect;
    public final class Maps {
        public static <K, V> java.util.HashMap<K, V> newHashMap() { return null; }
        public static <K, V> java.util.HashMap<K, V> newHashMap(java.util.Map<? extends K, ? extends V> map) { return null; }
        public static <K, V> java.util.LinkedHashMap<K, V> newLinkedHashMap() { return null; }
    }
    """,
)

package com.intellij.advancedExpressionFolding.expression.semantic

import com.intellij.openapi.editor.FoldingGroup
import com.intellij.openapi.util.TextRange

/**
 * Fold groups of the named-argument calls built so far in one [scope], by the range each call covers.
 *
 * A call nested in another one (a builder chain inside a setter run) joins the enclosing call's group, so revealing
 * either, by navigation or from saved fold state, shows both and never a half-expanded statement. Outside a scope every
 * call gets a group of its own.
 */
object NamedArgumentGroups {

    private val built = ThreadLocal<MutableList<Pair<TextRange, FoldingGroup>>?>()

    /** Runs [collect] with an empty registry, so groups are shared only within one fold collection. */
    fun <T> scope(collect: () -> T): T {
        val enclosingScope = built.get()
        built.set(mutableListOf())
        try {
            return collect()
        } finally {
            built.set(enclosingScope)
        }
    }

    /**
     * The group for a call covering [range]: the innermost enclosing call's group when [joinEnclosing], else the one
     * made by [create]. Group-specific virtual lines belong to a single call, so a call that needs its own passes false.
     */
    fun groupFor(range: TextRange, joinEnclosing: Boolean, create: () -> FoldingGroup): FoldingGroup {
        val calls = built.get()
        val group = calls
            ?.takeIf { joinEnclosing }
            ?.filter { (callRange, _) -> callRange.contains(range) }
            ?.minByOrNull { (callRange, _) -> callRange.length }
            ?.second
            ?: create()
        calls?.add(range to group)
        return group
    }
}

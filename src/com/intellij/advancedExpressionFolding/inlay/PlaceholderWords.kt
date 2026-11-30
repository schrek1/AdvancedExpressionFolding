package com.intellij.advancedExpressionFolding.inlay

import com.intellij.ide.highlighter.JavaHighlightingColors
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.editor.HighlighterColors
import com.intellij.openapi.editor.colors.EditorColorsScheme
import com.intellij.openapi.editor.colors.TextAttributesKey

/**
 * The editor colour of a fold placeholder that is exactly one Kotlin word (or several keywords, `default const`), or a
 * run of annotations (`@Getter @Setter`, `@Constructor(private)`) that gets the annotation colour, so it reads like
 * real code instead of the grey of folded text. A placeholder with anything else in it (`?.let { return it }`) has no
 * colour here; [PlaceholderTokens] colours the punctuation, operator and name tokens.
 *
 * Keys come from the scheme being painted: Kotlin's own keys when the scheme (or the Kotlin plugin) defines them,
 * the generic Java ones otherwise.
 */
internal object PlaceholderWords {

    private const val KOTLIN_EXTENSION_FUNCTION_CALL = "KOTLIN_EXTENSION_FUNCTION_CALL"
    private const val KOTLIN_CLOSURE_DEFAULT_PARAMETER = "KOTLIN_CLOSURE_DEFAULT_PARAMETER"

    // plugin "Kotlin Additional Highlighting"
    private const val CUSTOM_KOTLIN_INFIX_FUN = "CUSTOM_KOTLIN_INFIX_FUN"

    // `data` is left out: a folded property can be called `data`, and only `data class` is the keyword
    private val keywords = setOf(
        "const", "econst", "is", "!is", "in", "!in", "if", "else", "when", "for", "null", "this", "object", "by", "throw",
        "return", "case", "default",
    )
    private val functions = setOf("repeat", "let", "with", "run", "apply", "also", "lazy")
    private val infixFunctions = setOf("step", "downTo", "until")

    // one or more `@Name` / `@Name(arguments)` in a row, nothing else: `@Getter`, `@Constructor(private)`, `@Getter @Setter`;
    // a leading `(` is the parameter list's own bracket, which the constraint folds swallow: `(@Min(1) `
    private val annotations = Regex("""\(?(@\w+(\(.*?\))?\s*)+""")

    fun keyFor(placeholder: String, scheme: EditorColorsScheme): TextAttributesKey? = when (val text = placeholder.trim()) {
        in keywords -> JavaHighlightingColors.KEYWORD
        in functions -> withColour(scheme, functionKey(scheme))
        in infixFunctions -> withColour(scheme, definedKey(scheme, CUSTOM_KOTLIN_INFIX_FUN) ?: functionKey(scheme))
        "it" -> withColour(scheme, definedKey(scheme, KOTLIN_CLOSURE_DEFAULT_PARAMETER) ?: DefaultLanguageHighlighterColors.PARAMETER)
        else -> when {
            // one colour per fold region: the arguments of `@Constructor(private)` take the annotation colour too
            annotations.matches(text) -> JavaHighlightingColors.ANNOTATION_NAME_ATTRIBUTES
            isKeywordPhrase(text) -> JavaHighlightingColors.KEYWORD
            else -> null
        }
    }

    /** Several keywords in a row (`default const`) are all one colour, so the fold needs no split. */
    private fun isKeywordPhrase(text: String): Boolean =
        text.split(' ').filter(String::isNotEmpty).let { words -> words.size > 1 && words.all { word -> word in keywords } }

    /** Plain Darcula gives function calls and parameters no colour of their own; they then read as normal code, not as the grey placeholder. */
    internal fun withColour(scheme: EditorColorsScheme, key: TextAttributesKey): TextAttributesKey =
        if (scheme.getAttributes(key)?.foregroundColor != null) key else HighlighterColors.TEXT

    internal fun functionKey(scheme: EditorColorsScheme): TextAttributesKey =
        definedKey(scheme, KOTLIN_EXTENSION_FUNCTION_CALL) ?: DefaultLanguageHighlighterColors.FUNCTION_CALL

    /** The key called [name] when [scheme] gives it a colour, directly or through its fallback; an unknown key has none. */
    internal fun definedKey(scheme: EditorColorsScheme, name: String): TextAttributesKey? =
        TextAttributesKey.find(name).takeIf { key -> scheme.getAttributes(key)?.foregroundColor != null }
}

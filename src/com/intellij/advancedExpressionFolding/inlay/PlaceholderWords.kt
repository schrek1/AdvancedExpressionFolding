package com.intellij.advancedExpressionFolding.inlay

import com.intellij.ide.highlighter.JavaHighlightingColors
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.editor.HighlighterColors
import com.intellij.openapi.editor.colors.EditorColorsScheme
import com.intellij.openapi.editor.colors.TextAttributesKey

/**
 * The editor colour of a fold placeholder that is exactly one Kotlin word (or several keywords, `default const`), or a
 * run of annotations (`@Getter @Setter`, `@Slf4j(name = audit)`, `@ToString.Include`) that gets the annotation colour, so it reads like
 * real code instead of the grey of folded text. A placeholder with anything else in it (`?.let { return it }`) has no
 * colour here; [PlaceholderTokens] colours the punctuation, operator and name tokens, and [segmentsFor] cuts a placeholder
 * that mixes token kinds into pieces for [PlaceholderPainter].
 *
 * Keys come from the scheme being painted: Kotlin's own keys when the scheme (or the Kotlin plugin) defines them,
 * the generic Java ones otherwise.
 */
internal object PlaceholderWords {

    private const val KOTLIN_EXTENSION_FUNCTION_CALL = "KOTLIN_EXTENSION_FUNCTION_CALL"
    private const val KOTLIN_CLOSURE_DEFAULT_PARAMETER = "KOTLIN_CLOSURE_DEFAULT_PARAMETER"
    private const val KOTLIN_INSTANCE_PROPERTY = "KOTLIN_INSTANCE_PROPERTY"

    // the colour of `${`, `}` and the `$` of a short entry in a Kotlin string
    private const val KOTLIN_STRING_ESCAPE = "KOTLIN_STRING_ESCAPE"

    // plugin "Kotlin Additional Highlighting"
    private const val CUSTOM_KOTLIN_INFIX_FUN = "CUSTOM_KOTLIN_INFIX_FUN"

    // `data` is left out: a folded property can be called `data`, and only `data class` is the keyword
    private val keywords = setOf(
        "const", "econst", "is", "!is", "in", "!in", "if", "else", "when", "for", "null", "this", "object", "by", "throw",
        "return", "case", "default", "as", "rethrow",
    )
    private val functions = setOf("repeat", "let", "with", "run", "apply", "also", "lazy", "error")

    // stdlib extension functions: only these are real Kotlin extensions and keep its colour; members (`copy(`) and
    // top-level functions (`maxOf`, `require`, `TODO`) read as the Java method calls around them
    private val kotlinExtensions = setOf(
        "let", "run", "apply", "also", "any", "all", "none", "first", "last",
        "lowercase", "uppercase", "isNotEmpty", "isNullOrEmpty", "isNullOrBlank", "isNotBlank",
        "toInt", "toLong", "toDouble", "toFloat", "toShort", "toByte", "toBoolean", "toList", "toSet",
    )
    private val infixFunctions = setOf("step", "downTo", "until")

    // the functions of a folded `collect(toMap(...))` chain: `.distinctBy { it.id }.associate { it.id to it.region }`
    private val associateFunctions = setOf("distinct", "distinctBy", "associate", "associateBy", "associateWith")

    // alone they are painted by their own fold group (`varKeywordColour`); only inside a longer placeholder (`val (`) they are words here
    private val declarationKeywords = setOf("val", "var")

    // one or more `@Name` / `@Name(arguments)` in a row, nothing else: `@Getter`, `@Slf4j(name = audit)`, `@Getter @Setter`,
    // `@ToString.Include` (a dotted name is one annotation);
    // a leading `(` is the parameter list's own bracket, which the constraint folds swallow: `(@Min(1) `
    private val annotations = Regex("""\(?(@\w+(\.\w+)*(\(.*?\))?\s*)+""")

    // a run of blanks, a word, an operator the placeholders use, a number, or any other single character
    private val functionCall = Regex("""(\*{0,2}\.)?([A-Za-z_]\w*)(\(\)|\()?([a-z])?""")

    private val tokens = Regex("""\s+|!in|!is|[A-Za-z_]\w*|\?[.:]|->|\d+|.""")

    fun keyFor(placeholder: String, scheme: EditorColorsScheme): TextAttributesKey? {
        val text = placeholder.trim()
        return wordKey(text, scheme) ?: when {
            // one colour per fold region: the arguments of `@Constructor(private)` take the annotation colour too
            annotations.matches(text) -> JavaHighlightingColors.ANNOTATION_NAME_ATTRIBUTES
            isKeywordPhrase(text) -> JavaHighlightingColors.KEYWORD
            else -> null
        }
    }

    private fun wordKey(word: String, scheme: EditorColorsScheme): TextAttributesKey? = when (word) {
        in keywords -> JavaHighlightingColors.KEYWORD
        in functions -> withColour(scheme, functionKey(scheme, word))
        in infixFunctions -> withColour(scheme, definedKey(scheme, CUSTOM_KOTLIN_INFIX_FUN) ?: functionKey(scheme, word))
        "it" -> withColour(scheme, definedKey(scheme, KOTLIN_CLOSURE_DEFAULT_PARAMETER) ?: DefaultLanguageHighlighterColors.PARAMETER)
        else -> null
    }

    /** Several keywords in a row (`default const`) are all one colour, so the fold needs no split. */
    private fun isKeywordPhrase(text: String): Boolean =
        text.split(' ').filter(String::isNotEmpty).let { words -> words.size > 1 && words.all { word -> word in keywords } }

    /**
     * The pieces of a placeholder that mixes token kinds, each with its key, or null when it is not one of them (a single
     * word, operator or name is coloured as a whole by [keyFor] and [PlaceholderTokens]). The pieces add up to the placeholder.
     *
     * @param inInterpolation the fold is a string interpolation or a folded log message, whose `}` closes an entry
     */
    fun segmentsFor(placeholder: String, scheme: EditorColorsScheme, inInterpolation: Boolean): List<PlaceholderSegment>? =
        templateSegments(placeholder, scheme, inInterpolation)
            ?: annotationInParameterList(placeholder, scheme)
            ?: functionNameSegments(placeholder, scheme)
            ?: codeSegments(placeholder, scheme)

    /**
     * A folded call (`.isNullOrBlank()`, `copy(`, the spread `*.name`): only the name takes the function colour, the dot
     * and the brackets are punctuation as in real code. A `(` may be followed by the first letter of a property name that the same fold leaves
     * as real text (`copy(v` of `copy(validTo = …)`); that letter keeps the accessor colour.
     */
    private fun functionNameSegments(placeholder: String, scheme: EditorColorsScheme): List<PlaceholderSegment>? {
        val (dot, name, brackets, letter) = functionCall.matchEntire(placeholder)?.destructured ?: return null
        if (dot.isEmpty() && brackets.isEmpty() || letter.isNotEmpty() && brackets != "(") {
            return null
        }
        val nameKey = PlaceholderTokens.keyFor((if (dot.isEmpty()) "" else ".") + name + brackets, scheme, false) ?: return null
        val pieces = SegmentBuilder()
        fun punctuation(token: String) = PlaceholderTokens.keyFor(token, scheme, false) ?: HighlighterColors.TEXT
        if (dot.isNotEmpty()) pieces.add(dot, punctuation(dot))
        pieces.add(name, nameKey)
        brackets.forEach { char -> pieces.add(char.toString(), punctuation(char.toString())) }
        if (letter.isNotEmpty()) {
            pieces.add(letter, PlaceholderTokens.keyFor(letter, scheme, false) ?: HighlighterColors.TEXT)
        }
        return pieces.build()
    }

    /** The `(` of the parameter list that the constraint folds swallow: `(@Min(1) ` is a plain bracket, then the annotations. */
    private fun annotationInParameterList(placeholder: String, scheme: EditorColorsScheme): List<PlaceholderSegment>? =
        placeholder.takeIf { it.startsWith("(") && annotations.matches(it.drop(1).trim()) }?.let {
            listOf(
                "(" to (PlaceholderTokens.keyFor("(", scheme, false) ?: HighlighterColors.TEXT),
                it.drop(1) to JavaHighlightingColors.ANNOTATION_NAME_ATTRIBUTES,
            )
        }

    /**
     * A placeholder of known words and punctuation, each in the colour it has in real code: `if (`, ` ?: return null`,
     * `?.let { return it }`, `(key, value) in`. Null when it holds a word it does not know (outside the parentheses of a
     * destructuring pattern), a character it has no colour for, or no word at all.
     */
    private fun codeSegments(placeholder: String, scheme: EditorColorsScheme): List<PlaceholderSegment>? {
        if (placeholder.trim() in declarationKeywords) {
            return null
        }
        val pieces = SegmentBuilder()
        var parentheses = 0
        var braces = 0
        var words = 0
        var previous = ""
        var beforePrevious = ""
        for (match in tokens.findAll(placeholder)) {
            val token = match.value
            val afterIt = previous == "." && beforePrevious == "it"
            val key = when {
                token.isBlank() -> null
                token[0].isLetter() || token[0] == '_' || token == "!in" || token == "!is" ->
                    (if (token in declarationKeywords) JavaHighlightingColors.KEYWORD else wordKey(token, scheme))?.also { words++ }
                        ?: associateKey(token, previous, afterIt, braces, scheme)?.also { words++ }
                        ?: DefaultLanguageHighlighterColors.LOCAL_VARIABLE.takeIf { parentheses > 0 }
                        ?: return null
                else -> PlaceholderTokens.keyFor(token, scheme, false) ?: return null
            }
            when (token) {
                "(" -> parentheses++
                ")" -> parentheses--
                "{" -> braces++
                "}" -> braces--
            }
            if (token.isNotBlank()) {
                beforePrevious = previous
                previous = token
            }
            pieces.add(token, key)
        }
        return pieces.build().takeIf { words > 0 }
    }

    /**
     * A word of a folded `distinctBy { it.id }.associate { it.id to it.region }` chain: its function names in the method-call
     * colour, the property after `it.` in the property colour, and `to` between two of them an infix function.
     */
    private fun associateKey(word: String, previous: String, afterIt: Boolean, braces: Int, scheme: EditorColorsScheme): TextAttributesKey? = when {
        previous == "." && word in associateFunctions -> withColour(scheme, functionKey(scheme, word))
        afterIt -> definedKey(scheme, KOTLIN_INSTANCE_PROPERTY) ?: withColour(scheme, DefaultLanguageHighlighterColors.INSTANCE_FIELD)
        braces > 0 && word == "to" -> withColour(scheme, definedKey(scheme, CUSTOM_KOTLIN_INFIX_FUN) ?: functionKey(scheme, word))
        else -> null
    }

    /**
     * A string-template fragment: `$` / `${` / `}` in the template-entry colour and the string text around them in the
     * string colour; what is plain code (a `(` before the opening quote, a `)` after the closing one, the expression
     * inside `${…}`) is plain.
     */
    private fun templateSegments(placeholder: String, scheme: EditorColorsScheme, inInterpolation: Boolean): List<PlaceholderSegment>? {
        // a `}` that closes an entry an earlier fold opened is a template entry only in an interpolation (elsewhere it is a lambda brace)
        if ('$' !in placeholder && !(inInterpolation && placeholder.startsWith("}"))) {
            return null
        }
        val entry = definedKey(scheme, KOTLIN_STRING_ESCAPE) ?: DefaultLanguageHighlighterColors.VALID_STRING_ESCAPE
        val string = PlaceholderTokens.keyFor("\"", scheme, true) ?: DefaultLanguageHighlighterColors.STRING
        val parentheses = PlaceholderTokens.keyFor("(", scheme, false) ?: HighlighterColors.TEXT
        val quotes = placeholder.indices.filter { placeholder[it] == '"' && (it == 0 || placeholder[it - 1] != '\\') }
        // before its first quote a fragment is code (`(`) only when nothing but brackets and blanks come first; otherwise it starts inside the string
        val codeBeforeFirstQuote = quotes.firstOrNull()?.let { first -> placeholder.take(first).all { it in "( ,\t" } } == true
        val pieces = SegmentBuilder()
        var openEntries = 0
        var index = 0
        while (index < placeholder.length) {
            val char = placeholder[index]
            val next = placeholder.getOrNull(index + 1)
            if (char == '$' && next == '{') {
                pieces.add("\${", entry)
                openEntries++
                index += 2
            } else if (char == '$' && (next == null || next.isLetterOrDigit() || next == '_')) {
                pieces.add("$", entry)
                val name = placeholder.drop(index + 1).takeWhile { it.isLetterOrDigit() || it == '_' }
                if (name.isNotEmpty()) {
                    pieces.add(name, HighlighterColors.TEXT)
                }
                index += 1 + name.length
            } else {
                val outsideQuotes = quotes.isNotEmpty() && (index > quotes.last() || codeBeforeFirstQuote && index < quotes.first())
                val key = when {
                    char == '}' -> entry.also { openEntries = maxOf(openEntries - 1, 0) }
                    openEntries > 0 -> HighlighterColors.TEXT
                    outsideQuotes && (char == '(' || char == ')') -> parentheses
                    outsideQuotes -> HighlighterColors.TEXT
                    else -> string
                }
                pieces.add(char.toString(), key)
                index++
            }
        }
        return pieces.build()
    }

    /** Joins neighbouring pieces of one key; a blank (no key) goes with the piece before it, a leading one with the piece after it. */
    private class SegmentBuilder {
        private val pieces = mutableListOf<PlaceholderSegment>()
        private var leadingBlank = ""

        fun add(text: String, key: TextAttributesKey?) {
            val last = pieces.lastOrNull()
            when {
                key == null && last == null -> leadingBlank += text
                key == null || last?.second == key -> pieces[pieces.lastIndex] = (last!!.first + text) to last.second
                else -> pieces += (leadingBlank + text) to key
            }
            if (pieces.isNotEmpty()) {
                leadingBlank = ""
            }
        }

        fun build(): List<PlaceholderSegment>? = pieces.toList().takeIf { it.isNotEmpty() }
    }

    /** Plain Darcula gives function calls and parameters no colour of their own; they then read as normal code, not as the grey placeholder. */
    internal fun withColour(scheme: EditorColorsScheme, key: TextAttributesKey): TextAttributesKey =
        if (scheme.getAttributes(key)?.foregroundColor != null) key else HighlighterColors.TEXT

    /** A folded function [name] (`.isNullOrBlank()`, `copy(`, `maxOf`) takes the Kotlin extension colour only for a stdlib extension, else the Java method-call colour. */
    internal fun functionKey(scheme: EditorColorsScheme, name: String): TextAttributesKey {
        val bare = name.trim().removePrefix(".").substringBefore('(')
        return definedKey(scheme, KOTLIN_EXTENSION_FUNCTION_CALL).takeIf { bare in kotlinExtensions }
            ?: DefaultLanguageHighlighterColors.FUNCTION_CALL
    }

    /** The key called [name] when [scheme] gives it a colour, directly or through its fallback; an unknown key has none. */
    internal fun definedKey(scheme: EditorColorsScheme, name: String): TextAttributesKey? =
        TextAttributesKey.find(name).takeIf { key -> scheme.getAttributes(key)?.foregroundColor != null }
}

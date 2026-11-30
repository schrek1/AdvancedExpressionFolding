package com.intellij.advancedExpressionFolding.inlay

import com.intellij.advancedExpressionFolding.highlighting.AefTextAttributes
import com.intellij.ide.highlighter.JavaHighlightingColors
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.editor.colors.EditorColorsScheme
import com.intellij.openapi.editor.colors.TextAttributesKey

/**
 * The editor colour of a fold placeholder that is one token of Kotlin-like code that [PlaceholderWords] does not cover:
 * an operator, a bracket, a number, a call or property name, a string-template entry. It is the colour the same token
 * has in real source, so a folded line is not a patchwork of grey and coloured text.
 *
 * Only for placeholders of this plugin's own folds; a placeholder that mixes token kinds (`?.let { return it }`) has no
 * colour. Each key is the Kotlin plugin's key when the scheme gives it a colour, otherwise the generic one; a generic
 * key the scheme leaves uncoloured gives plain text, never the folded grey.
 */
internal object PlaceholderTokens {

    private val operators = setOf(
        "+", "-", "*", "/", "%", "&", "|", "^", "<<", ">>", "<", ">", "<=", ">=", "==", "!=", "=", "+=", "-=", "*=", "/=",
        "&&", "||", "&& !", "|| !", "!", "..", "..<", "≡", "≢", "≤", "≥", "²", "ᵇ", "∛", "𝑒ᵃ", "?:", "] ?:", "<~>",
    )

    private val brackets = setOf("[", "]", "[]", "[:]", "[*", ":]")

    private val primitiveTypes = setOf("int", "long", "boolean", "double", "float", "byte", "short", "char", "void")

    // names that are Kotlin functions even without parentheses; any other bare name is a property of an accessor
    private val functionWords = setOf(
        "require", "check", "error", "assert", "TODO", "requireNotNull", "any", "all", "none", "maxOf", "minOf",
        "lowercase", "uppercase", "isNotEmpty", "isNullOrEmpty", "isNullOrBlank", "isNotBlank", "require(!", "check(!",
    )

    private val numberLiteral = Regex("-?\\d+(\\.\\d+)?")
    private val dateLiteralPart = Regex("[YMD]-?0?|-0?")
    private val timeUnit = Regex(
        "\\.(days|hours|minutes|seconds|milliseconds|microseconds|nanoseconds|weeks|months|years)(\\)| \\+)?",
    )
    private val nameOrCall = Regex("(\\.)?([A-Za-z_][A-Za-z0-9_]*)(\\(\\)|\\()?")
    private val punctuation = Regex("[(){}\\[\\];,]+")

    private val templateEntries = Regex("(\\$\\{[^{}]*}|\\$[A-Za-z_][A-Za-z0-9_]*|\\$\\{?|})+")
    private val aroundTemplateEntries = Regex("[()\";,.\\\\ ]")

    /**
     * @param inInterpolation the fold is a string interpolation or a folded log message; only there `$`, `${` and `}`
     * are template entries (a lone `}` is a lambda brace elsewhere)
     */
    fun keyFor(placeholder: String, scheme: EditorColorsScheme, inInterpolation: Boolean): TextAttributesKey? {
        if (dateLiteralPart.matches(placeholder)) {
            return AefTextAttributes.DATE_TIME_LITERAL
        }
        val text = placeholder.trim()
        return when {
            text.isEmpty() -> null
            inInterpolation && ('$' in text || '"' in text || text == "}") -> templateOrString(text, scheme)
            numberLiteral.matches(text) -> native(scheme, "KOTLIN_NUMBER", DefaultLanguageHighlighterColors.NUMBER)
            timeUnit.matches(text) -> native(scheme, "KOTLIN_EXTENSION_PROPERTY", DefaultLanguageHighlighterColors.INSTANCE_FIELD)
            else -> punctuationOrOperator(text, scheme) ?: nameKey(text, scheme)
        }
    }

    private fun templateOrString(text: String, scheme: EditorColorsScheme): TextAttributesKey {
        val withoutAround = text.replace(aroundTemplateEntries, "")
        return if (withoutAround.isNotEmpty() && templateEntries.matches(withoutAround)) {
            native(scheme, "KOTLIN_STRING_ESCAPE", DefaultLanguageHighlighterColors.VALID_STRING_ESCAPE)
        } else {
            native(scheme, "KOTLIN_STRING", DefaultLanguageHighlighterColors.STRING)
        }
    }

    private fun punctuationOrOperator(text: String, scheme: EditorColorsScheme): TextAttributesKey? = when {
        text == "?." -> native(scheme, "KOTLIN_SAFE_ACCESS", DefaultLanguageHighlighterColors.OPERATION_SIGN)
        text == "!!" || text == "!!!" -> native(scheme, "KOTLIN_EXCLEXCL", DefaultLanguageHighlighterColors.OPERATION_SIGN)
        text == "?" -> native(scheme, "KOTLIN_QUEST", DefaultLanguageHighlighterColors.OPERATION_SIGN)
        text == "->" || text == "_ ->" -> native(scheme, "KOTLIN_ARROW", DefaultLanguageHighlighterColors.OPERATION_SIGN)
        text == "::" -> native(scheme, "KOTLIN_DOUBLE_COLON", DefaultLanguageHighlighterColors.OPERATION_SIGN)
        text == ":" -> native(scheme, "KOTLIN_COLON", DefaultLanguageHighlighterColors.OPERATION_SIGN)
        text == "," -> native(scheme, "KOTLIN_COMMA", DefaultLanguageHighlighterColors.COMMA)
        text == "." || text == "*." || text == "**." -> native(scheme, "KOTLIN_DOT", DefaultLanguageHighlighterColors.DOT)
        text in operators -> native(scheme, "KOTLIN_OPERATION_SIGN", DefaultLanguageHighlighterColors.OPERATION_SIGN)
        text in brackets -> native(scheme, "KOTLIN_BRACKETS", DefaultLanguageHighlighterColors.BRACKETS)
        punctuation.matches(text) -> bracesOrParentheses(text, scheme)
        else -> null
    }

    // a placeholder of braces with parentheses or a `;`/`,` beside them (`) {`, `})`, `};`) is drawn as the braces
    private fun bracesOrParentheses(text: String, scheme: EditorColorsScheme): TextAttributesKey =
        if (text.any { char -> char == '{' || char == '}' }) {
            native(scheme, "KOTLIN_BRACES", DefaultLanguageHighlighterColors.BRACES)
        } else {
            native(scheme, "KOTLIN_PARENTHESIS", DefaultLanguageHighlighterColors.PARENTHESES)
        }

    private fun nameKey(text: String, scheme: EditorColorsScheme): TextAttributesKey? {
        if (text in functionWords) {
            return PlaceholderWords.withColour(scheme, PlaceholderWords.functionKey(scheme))
        }
        val (dot, name, parenthesis) = nameOrCall.matchEntire(text)?.destructured ?: return accessorLetter(text, scheme)
        return when {
            dot.isEmpty() && parenthesis.isEmpty() && name in primitiveTypes -> JavaHighlightingColors.KEYWORD
            dot.isEmpty() && parenthesis.isEmpty() && name.length > 1 && name.first().isUpperCase() ->
                PlaceholderWords.withColour(scheme, DefaultLanguageHighlighterColors.CLASS_NAME)
            dot.isNotEmpty() || parenthesis.isNotEmpty() ->
                PlaceholderWords.withColour(scheme, PlaceholderWords.functionKey(scheme))
            else -> accessor(scheme)
        }
    }

    // the one letter of `getD` that is left of a getter or setter fold, or that and the parenthesis of a builder setter
    private fun accessorLetter(text: String, scheme: EditorColorsScheme): TextAttributesKey? =
        accessor(scheme).takeIf { text.length in 1..2 && text.last().isLowerCase() && text.dropLast(1).all { char -> char == '(' } }

    /** The name of an accessor stays in the colour of the method call it came from. */
    private fun accessor(scheme: EditorColorsScheme): TextAttributesKey =
        PlaceholderWords.definedKey(scheme, "JAVA_METHOD_CALL")
            ?: PlaceholderWords.withColour(scheme, DefaultLanguageHighlighterColors.FUNCTION_CALL)

    private fun native(scheme: EditorColorsScheme, kotlinName: String, generic: TextAttributesKey): TextAttributesKey =
        PlaceholderWords.definedKey(scheme, kotlinName) ?: PlaceholderWords.withColour(scheme, generic)
}

package com.intellij.advancedExpressionFolding.inlay

import com.intellij.advancedExpressionFolding.folding.BaseTest
import com.intellij.advancedExpressionFolding.highlighting.AefTextAttributes
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.editor.colors.EditorColorsScheme
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.editor.markup.TextAttributes
import com.intellij.testFramework.runInEdtAndWait
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.awt.Color
import java.awt.Font

class PlaceholderTokensTest : BaseTest() {

    private val javaMethodCall = TextAttributesKey.find("JAVA_METHOD_CALL")

    // every generic key the classifier can return gets a colour, so `withColour` keeps the key instead of plain text
    private fun scheme(): EditorColorsScheme {
        fixture.configureByText("Shop.java", "class Shop {}")
        val scheme = fixture.editor.colorsScheme
        listOf(
            DefaultLanguageHighlighterColors.OPERATION_SIGN, DefaultLanguageHighlighterColors.COMMA, DefaultLanguageHighlighterColors.DOT, DefaultLanguageHighlighterColors.PARENTHESES, DefaultLanguageHighlighterColors.BRACES, DefaultLanguageHighlighterColors.BRACKETS,
            DefaultLanguageHighlighterColors.NUMBER, DefaultLanguageHighlighterColors.STRING, DefaultLanguageHighlighterColors.VALID_STRING_ESCAPE, DefaultLanguageHighlighterColors.FUNCTION_CALL, DefaultLanguageHighlighterColors.INSTANCE_FIELD,
            DefaultLanguageHighlighterColors.CLASS_NAME,
        ).forEachIndexed { index, key -> scheme.setAttributes(key, plain(0x10 + index)) }
        scheme.setAttributes(javaMethodCall, plain(0x40))
        return scheme
    }

    private fun plain(shade: Int) = TextAttributes(Color(shade, 0x80, 0x80), null, null, null, Font.PLAIN)

    private fun keys(scheme: EditorColorsScheme, placeholders: List<String>, inInterpolation: Boolean = false) =
        placeholders.map { placeholder -> PlaceholderTokens.keyFor(placeholder, scheme, inInterpolation) }

    @Test
    fun keyFor_accessorRemnantAndName_methodCallKey() {
        runInEdtAndWait {
            // GIVEN - the letter left of `getD`, a builder setter's `(n`, and a record accessor name
            val scheme = scheme()

            // WHEN - their colour keys are looked up
            val keys = keys(scheme, listOf("d", "(n", "customer", "total", "length", "changedStaticMethod"))

            // THEN - all of them stay in the colour of the Java method call they came from
            assertEquals(List(6) { javaMethodCall }, keys)
        }
    }

    @Test
    fun keyFor_nullSafetyTokens_operatorKey() {
        runInEdtAndWait {
            // GIVEN - the placeholders of `?.`, `?:`, `!!` and `?`
            val scheme = scheme()

            // WHEN - their colour keys are looked up
            val keys = keys(scheme, listOf("?.", " ?: ", " ?:", "] ?:", "!!", "!! ", "!!! ", "?", "? "))

            // THEN - they are operators
            assertEquals(List(9) { DefaultLanguageHighlighterColors.OPERATION_SIGN }, keys)
        }
    }

    @Test
    fun keyFor_kotlinKeyDefinedByScheme_kotlinKeyWins() {
        runInEdtAndWait {
            // GIVEN - a scheme that colours the Kotlin safe-access, string and brace keys
            val scheme = scheme()
            val safeAccess = TextAttributesKey.find("KOTLIN_SAFE_ACCESS")
            val stringKey = TextAttributesKey.find("KOTLIN_STRING")
            val braces = TextAttributesKey.find("KOTLIN_BRACES")
            listOf(safeAccess, stringKey, braces).forEachIndexed { index, key -> scheme.setAttributes(key, plain(0xa0 + index)) }

            // WHEN - the colour keys are looked up
            val safeAccessKey = PlaceholderTokens.keyFor("?.", scheme, false)
            val interpolationKey = PlaceholderTokens.keyFor("$", scheme, true)
            val bracesKey = PlaceholderTokens.keyFor(" { ", scheme, false)

            // THEN - the Kotlin keys are used
            assertEquals(listOf(safeAccess, stringKey, braces), listOf(safeAccessKey, interpolationKey, bracesKey))
        }
    }

    @Test
    fun keyFor_templateEntriesOfAnInterpolation_stringKeyLikeTheRestOfThePlaceholder() {
        runInEdtAndWait {
            // GIVEN - the `$`, `${` and `}` of an interpolated string, with the quote and parenthesis a fold may carry along
            val scheme = scheme()
            val entries = listOf("$", "\${", "}", "}\$", "\$name", "\${data.name}", "(\"$", "\")\$", "}\")", "\"\${")

            // WHEN - their colour keys are looked up inside an interpolation
            val keys = keys(scheme, entries, inInterpolation = true)

            // THEN - they take the string key; a separate template-entry colour needs a multi-colour placeholder painter
            assertEquals(List(entries.size) { DefaultLanguageHighlighterColors.STRING }, keys)
        }
    }

    @Test
    fun keyFor_stringTextOfAnInterpolation_stringKey() {
        runInEdtAndWait {
            // GIVEN - fold text that is string text, a quote or a quote with a closing parenthesis
            val scheme = scheme()
            val strings = listOf("\"", "\")", "\";", ", Age: \$", "\"Hello, \"", ", empty: %s\")")

            // WHEN - their colour keys are looked up inside an interpolation
            val keys = keys(scheme, strings, inInterpolation = true)

            // THEN - the string text keeps the string key
            assertEquals(List(strings.size) { DefaultLanguageHighlighterColors.STRING }, keys)
        }
    }

    @Test
    fun keyFor_loneClosingBraceOutsideAnInterpolation_braceKeyNotTemplateEntry() {
        runInEdtAndWait {
            // GIVEN - a `}` that closes a Kotlin lambda
            val scheme = scheme()

            // WHEN - its colour key is looked up outside an interpolation
            val keys = keys(scheme, listOf("}", " }", "{", " { ", " },", " };", "{}"))

            // THEN - it is a brace
            assertEquals(List(7) { DefaultLanguageHighlighterColors.BRACES }, keys)
        }
    }

    @Test
    fun keyFor_punctuationOfNamedArgumentsListsAndLambdas_theirOwnKeys() {
        runInEdtAndWait {
            // GIVEN - a scheme with colours for the generic punctuation keys
            val scheme = scheme()

            // WHEN - the placeholders of builder calls, list literals and lambdas are looked up
            val keys = keys(scheme, listOf(" = ", ",", "(", ")", "()", "[", "]", "[]", "[:]", "[*", ":]", ":", " ->", "->", " ::", "*."))

            // THEN - each takes the key its token has in Kotlin source
            assertEquals(
                listOf(
                    DefaultLanguageHighlighterColors.OPERATION_SIGN, DefaultLanguageHighlighterColors.COMMA, DefaultLanguageHighlighterColors.PARENTHESES, DefaultLanguageHighlighterColors.PARENTHESES, DefaultLanguageHighlighterColors.PARENTHESES,
                    DefaultLanguageHighlighterColors.BRACKETS, DefaultLanguageHighlighterColors.BRACKETS, DefaultLanguageHighlighterColors.BRACKETS, DefaultLanguageHighlighterColors.BRACKETS, DefaultLanguageHighlighterColors.BRACKETS, DefaultLanguageHighlighterColors.BRACKETS,
                    DefaultLanguageHighlighterColors.OPERATION_SIGN, DefaultLanguageHighlighterColors.OPERATION_SIGN, DefaultLanguageHighlighterColors.OPERATION_SIGN, DefaultLanguageHighlighterColors.OPERATION_SIGN, DefaultLanguageHighlighterColors.DOT,
                ),
                keys,
            )
        }
    }

    @Test
    fun keyFor_calls_javaCallKeyForMembersAndTopLevelFunctionsKotlinKeyForStdlibExtensions() {
        runInEdtAndWait {
            // GIVEN - a scheme with distinct attributes for the Kotlin extension key and the Java call key
            val scheme = scheme()
            val kotlinKey = TextAttributesKey.find("KOTLIN_EXTENSION_FUNCTION_CALL")
            scheme.setAttributes(DefaultLanguageHighlighterColors.FUNCTION_CALL, TextAttributes(Color(0x44, 0x55, 0x66), null, null, null, Font.PLAIN))
            scheme.setAttributes(kotlinKey, TextAttributes(Color(0x11, 0x22, 0x33), null, null, null, Font.PLAIN))
            val extensions = listOf("lowercase", "any", ".isNullOrBlank()", ".isNullOrEmpty()", ".toInt()", ".isNotEmpty()", ".last()")
            val javaCalls = listOf("maxOf", "require", "check", "error", "assert", "TODO", "copy(", "arrayOf(", "sqrt(", ".getFirst", "data()", "require(!")

            // WHEN - their colour keys are looked up
            val extensionKeys = keys(scheme, extensions)
            val javaCallKeys = keys(scheme, javaCalls)

            // THEN - stdlib extensions are gold, members and top-level functions take the Java method-call key
            assertEquals(List(extensions.size) { kotlinKey }, extensionKeys)
            assertEquals(List(javaCalls.size) { DefaultLanguageHighlighterColors.FUNCTION_CALL }, javaCallKeys)
        }
    }

    @Test
    fun keyFor_operatorsOfComparisonArithmeticAndRanges_operatorKeyWhileDateSeparatorIsNumberLike() {
        runInEdtAndWait {
            // GIVEN - the operators folded from equals, compareTo, BigDecimal calls and range checks, a minus among them
            val scheme = scheme()
            val operators = listOf(" + ", " - ", " * ", " < ", " ≤ ", " ≡ ", " ≢ ", " += ", "..<", "..", "!=", ">=", "&& !", "<<", "²", "<~>")

            // WHEN - their colour keys are looked up, and those of a date literal's separators
            val operatorKeys = keys(scheme, operators)
            val dateKeys = keys(scheme, listOf("-", "Y-", "M-0", "D"))

            // THEN - operators are operators; the unspaced separators belong to the date literal
            assertEquals(List(operators.size) { DefaultLanguageHighlighterColors.OPERATION_SIGN }, operatorKeys)
            assertEquals(List(4) { AefTextAttributes.DATE_TIME_LITERAL }, dateKeys)
        }
    }

    @Test
    fun keyFor_numbersAndTimeUnits_numberKeyAndPropertyKey() {
        runInEdtAndWait {
            // GIVEN - digits left of `BigDecimal("10")`, and the units of `30.days`
            val scheme = scheme()

            // WHEN - their colour keys are looked up
            val numberKeys = keys(scheme, listOf("10", "-10", "3119.5", "0"))
            val unitKeys = keys(scheme, listOf(".days", ".minutes", ".milliseconds)", ".years + "))

            // THEN - digits are numbers and units are properties
            assertEquals(List(4) { DefaultLanguageHighlighterColors.NUMBER }, numberKeys)
            assertEquals(List(4) { DefaultLanguageHighlighterColors.INSTANCE_FIELD }, unitKeys)
        }
    }

    @Test
    fun keyFor_placeholderMixingTokenKinds_hasNoColour() {
        runInEdtAndWait {
            // GIVEN - placeholders that carry several token kinds, copied code, or text IntelliJ folds itself
            val scheme = scheme()
            val mixed = listOf(
                "?.let { return it }", " = \"DESC\",", ".joinToString(\", \")", "Customer(String name, int age)", "(key, value) in",
                " ?: throw ", "{...}", "...", "/** Gets the name. ...*/", "", " ", "this.t",
            )

            // WHEN - their colour keys are looked up
            val keys = keys(scheme, mixed)

            // THEN - none of them gets a colour
            assertEquals(mixed.map { null }, keys)
            assertNull(PlaceholderTokens.keyFor("@Getter", scheme, false))
        }
    }
}

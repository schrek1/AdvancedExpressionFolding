package com.intellij.advancedExpressionFolding.inlay

import com.intellij.advancedExpressionFolding.folding.BaseTest
import com.intellij.ide.highlighter.JavaHighlightingColors
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.editor.HighlighterColors
import com.intellij.openapi.editor.colors.EditorColorsScheme
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.editor.markup.TextAttributes
import com.intellij.testFramework.runInEdtAndWait
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.awt.Color
import java.awt.Font

class PlaceholderWordsTest : BaseTest() {

    private fun scheme(): EditorColorsScheme {
        fixture.configureByText("Shop.java", "class Shop {}")
        return fixture.editor.colorsScheme
    }

    /** Every key the pieces use gets its own colour, so no two neighbouring pieces are joined and each key is the one painted. */
    private fun schemeWithDistinctColours(): EditorColorsScheme {
        val scheme = scheme()
        listOf(
            DefaultLanguageHighlighterColors.PARENTHESES, DefaultLanguageHighlighterColors.BRACES, DefaultLanguageHighlighterColors.BRACKETS,
            DefaultLanguageHighlighterColors.COMMA, DefaultLanguageHighlighterColors.DOT, DefaultLanguageHighlighterColors.OPERATION_SIGN,
            DefaultLanguageHighlighterColors.FUNCTION_CALL, DefaultLanguageHighlighterColors.PARAMETER, DefaultLanguageHighlighterColors.STRING,
            DefaultLanguageHighlighterColors.VALID_STRING_ESCAPE,
        ).forEachIndexed { index, key ->
            scheme.setAttributes(key, TextAttributes(Color(0x10 + 0x14 * index, 0x30, 0x90 - 0x08 * index), null, null, null, Font.PLAIN))
        }
        return scheme
    }

    @Test
    fun keyFor_exactKeywordWord_javaKeywordKeyEvenWithPaddingSpaces() {
        runInEdtAndWait {
            // GIVEN - placeholders that are one keyword, alone or padded the way operators are folded
            val scheme = scheme()
            val keywords = listOf("const", "is", "!is", " in ", "!in", "if", "else", "when", "for", "null", "this", "object", "by", "case", "default")

            // WHEN - their colour keys are looked up
            val keys = keywords.map { word -> PlaceholderWords.keyFor(word, scheme) }

            // THEN - all of them take the Java keyword key
            assertEquals(keywords.map { JavaHighlightingColors.KEYWORD }, keys)
        }
    }

    @Test
    fun keyFor_severalKeywordsInARow_oneKeywordKeySoTheFoldNeedsNoSplit() {
        runInEdtAndWait {
            // GIVEN - the placeholders of `static final` and of an enum constant that read as two keywords
            val scheme = scheme()

            // WHEN - their colour keys are looked up
            val keys = listOf("default const", "default econst").map { placeholder -> PlaceholderWords.keyFor(placeholder, scheme) }

            // THEN - both take the Java keyword key
            assertEquals(listOf(JavaHighlightingColors.KEYWORD, JavaHighlightingColors.KEYWORD), keys)
        }
    }

    @Test
    fun keyFor_placeholderWithMoreThanTheWord_hasNoColour() {
        runInEdtAndWait {
            // GIVEN - placeholders that carry other text, or are a word that is also a property name
            val scheme = scheme()
            val placeholders = listOf(" by lazy ", " ?: throw ", " !in banned", "val (", "data", "index", "?.let { return it }", "")

            // WHEN / THEN - none of them gets a colour
            placeholders.forEach { placeholder -> assertNull(PlaceholderWords.keyFor(placeholder, scheme), "'$placeholder'") }
        }
    }

    @Test
    fun keyFor_stdlibFunctionWords_kotlinKeyForExtensionsJavaCallKeyForTopLevelFunctions() {
        runInEdtAndWait {
            // GIVEN - a scheme that gives the Kotlin extension-call key and the Java call key their own attributes
            val scheme = scheme()
            val kotlinKey = TextAttributesKey.find("KOTLIN_EXTENSION_FUNCTION_CALL")
            scheme.setAttributes(DefaultLanguageHighlighterColors.FUNCTION_CALL, TextAttributes(Color(0x44, 0x55, 0x66), null, null, null, Font.PLAIN))
            scheme.setAttributes(kotlinKey, TextAttributes(Color(0x11, 0x22, 0x33), null, null, null, Font.PLAIN))

            // WHEN - the function words are looked up
            val extensions = listOf("let", "with", "run", "apply", "also", "repeat", "lazy").associateWith { PlaceholderWords.keyFor(it, scheme) }

            // THEN - the stdlib extensions take the Kotlin key, the top-level functions the Java method-call key
            assertEquals(
                mapOf(
                    "let" to kotlinKey, "run" to kotlinKey, "apply" to kotlinKey, "also" to kotlinKey,
                    "with" to DefaultLanguageHighlighterColors.FUNCTION_CALL, "repeat" to DefaultLanguageHighlighterColors.FUNCTION_CALL,
                    "lazy" to DefaultLanguageHighlighterColors.FUNCTION_CALL,
                ),
                extensions,
            )
        }
    }

    @Test
    fun keyFor_infixWords_customInfixKeyOnlyWhenSchemeDefinesIt() {
        runInEdtAndWait {
            // GIVEN - a scheme without the infix key
            val scheme = scheme()
            val infixKey = TextAttributesKey.find("CUSTOM_KOTLIN_INFIX_FUN")
            val functionKey = PlaceholderWords.keyFor("let", scheme)

            // WHEN / THEN - the infix words use the function colour
            assertEquals(listOf(functionKey, functionKey, functionKey), listOf("step", "downTo", "until").map { PlaceholderWords.keyFor(it, scheme) })

            // WHEN - the scheme defines the infix key
            scheme.setAttributes(infixKey, TextAttributes(Color(0xff, 0xc6, 0x6d), null, null, null, Font.PLAIN))

            // THEN - the infix words take it, the other function words do not
            assertEquals(listOf(infixKey, infixKey, infixKey), listOf("step", "downTo", "until").map { PlaceholderWords.keyFor(it, scheme) })
            assertEquals(functionKey, PlaceholderWords.keyFor("let", scheme))
        }
    }

    @Test
    fun keyFor_implicitLambdaParameter_closureParameterKeyWhenSchemeDefinesItElseParameter() {
        runInEdtAndWait {
            // GIVEN - a scheme that gives the Kotlin closure parameter key its own attributes
            val scheme = scheme()
            val closureKey = TextAttributesKey.find("KOTLIN_CLOSURE_DEFAULT_PARAMETER")
            scheme.setAttributes(closureKey, TextAttributes(Color(0x44, 0x55, 0x66), null, null, null, Font.ITALIC))

            // WHEN / THEN - `it` takes that key
            assertEquals(closureKey, PlaceholderWords.keyFor("it", scheme))
        }
    }

    @Test
    fun keyFor_schemeWithoutColourForFunctionsAndParameters_usesDefaultTextColour() {
        runInEdtAndWait {
            // GIVEN - a scheme like plain Darcula: no foreground for function calls, parameters or the Kotlin keys
            val scheme = scheme()
            val withoutColour = TextAttributes(null, null, null, null, Font.BOLD)
            listOf(
                DefaultLanguageHighlighterColors.FUNCTION_CALL,
                DefaultLanguageHighlighterColors.PARAMETER,
                TextAttributesKey.find("KOTLIN_EXTENSION_FUNCTION_CALL"),
                TextAttributesKey.find("KOTLIN_CLOSURE_DEFAULT_PARAMETER"),
                TextAttributesKey.find("CUSTOM_KOTLIN_INFIX_FUN"),
            ).forEach { key -> scheme.setAttributes(key, withoutColour) }

            // WHEN - function, infix and parameter words are looked up
            val keys = listOf("let", "step", "it").map { PlaceholderWords.keyFor(it, scheme) }

            // THEN - they take the scheme's default text colour, which is a real colour and not the placeholder grey
            assertEquals(List(3) { HighlighterColors.TEXT }, keys)
            // the plain text key may leave its foreground to the scheme's default, which another test would otherwise have to set first
            assertNotNull(scheme.getAttributes(HighlighterColors.TEXT).foregroundColor ?: scheme.defaultForeground)
        }
    }

    @Test
    fun keyFor_annotationShapedPlaceholders_annotationNameKeyArgumentsIncluded() {
        runInEdtAndWait {
            // GIVEN - the pseudo-annotation and generated constraint placeholders the plugin folds to
            val scheme = scheme()
            val annotations = listOf(
                "@Getter", "@Setter ", "@Getter @Setter", "@Constructor(private)", "@Constructor(4-3,protected) ",
                "@Getter(wrapper, lazy)", " @NotBlank ", "@SneakyThrows(IllegalArgumentException)", "@Min(1)", "@Size(min = 4, max = 12)",
                "@HasBuilder(ClassWithBuilder) @Getter @Setter @Serial ",
                "@ToString.Include", " @EqualsAndHashCode.Include ", "@ToString.Include @EqualsAndHashCode.Include",
                "@Slf4j(name = audit)", "@Getter(lazy = true)", "@RequiredArgsConstructor(package) ", "@RequiredArgsConstructor @Getter",
                "@SneakyThrows(IOException.class)", "@SneakyThrows({IOException.class, SecurityException.class})",
            )

            // WHEN - their colour keys are looked up
            val keys = annotations.map { annotation -> PlaceholderWords.keyFor(annotation, scheme) }

            // THEN - all of them take the annotation name key
            assertEquals(annotations.map { JavaHighlightingColors.ANNOTATION_NAME_ATTRIBUTES }, keys)
        }
    }

    @Test
    fun keyFor_textThatOnlyContainsAnAnnotation_hasNoColour() {
        runInEdtAndWait {
            // GIVEN - placeholders that merely contain an `@`
            val scheme = scheme()
            val placeholders = listOf("@", "@ Getter", "val @Getter", "@Getter val", "x@Getter", "@Getter(")

            // WHEN / THEN - none of them gets a colour
            placeholders.forEach { placeholder -> assertNull(PlaceholderWords.keyFor(placeholder, scheme), "'$placeholder'") }
        }
    }

    @Test
    fun segmentsFor_annotationInParameterList_plainBracketThenAnnotation() {
        runInEdtAndWait {
            // GIVEN - the constraint fold that swallows the parameter list's `(`
            val scheme = schemeWithDistinctColours()

            // WHEN - the pieces are looked up
            val segments = PlaceholderWords.segmentsFor("(@Min(1) ", scheme, inInterpolation = false)

            // THEN - the bracket is a bracket, the annotations are annotation-coloured
            assertEquals(
                listOf("(" to DefaultLanguageHighlighterColors.PARENTHESES, "@Min(1) " to JavaHighlightingColors.ANNOTATION_NAME_ATTRIBUTES),
                segments,
            )
        }
    }

    @Test
    fun segmentsFor_foldedCalls_onlyTheNameInTheFunctionColourDotAndBracketsPunctuation() {
        runInEdtAndWait {
            // GIVEN - a scheme where the Kotlin extension key, the Java call key, the dot and the brackets all differ
            val scheme = schemeWithDistinctColours()
            val kotlinKey = TextAttributesKey.find("KOTLIN_EXTENSION_FUNCTION_CALL")
            scheme.setAttributes(kotlinKey, TextAttributes(Color(0xee, 0xc6, 0x6d), null, null, null, Font.PLAIN))
            val dot = DefaultLanguageHighlighterColors.DOT
            val brackets = DefaultLanguageHighlighterColors.PARENTHESES
            val javaCall = DefaultLanguageHighlighterColors.FUNCTION_CALL

            // WHEN - the pieces of a Kotlin extension call, a member call and a bare name are looked up
            val extensionCall = PlaceholderWords.segmentsFor(".isNullOrBlank()", scheme, inInterpolation = false)
            val memberCall = PlaceholderWords.segmentsFor("copy(", scheme, inInterpolation = false)
            val bareName = PlaceholderWords.segmentsFor("maxOf", scheme, inInterpolation = false)

            // THEN - the dot and brackets are punctuation, only the name has the function colour; a bare name is no split
            assertEquals(listOf("." to dot, "isNullOrBlank" to kotlinKey, "()" to brackets), extensionCall)
            assertEquals(listOf("copy" to javaCall, "(" to brackets), memberCall)
            assertNull(bareName)
        }
    }

    @Test
    fun segmentsFor_spreadAccessor_spreadDotPunctuationNameInCallColour() {
        runInEdtAndWait {
            // GIVEN - a scheme where the Java call key and the dot differ
            val scheme = schemeWithDistinctColours()
            val dot = DefaultLanguageHighlighterColors.DOT
            val javaCall = DefaultLanguageHighlighterColors.FUNCTION_CALL

            // WHEN - the pieces of a spread and a flat-map spread placeholder are looked up
            val spread = PlaceholderWords.segmentsFor("*.data", scheme, inInterpolation = false)
            val flatSpread = PlaceholderWords.segmentsFor("**.dataList", scheme, inInterpolation = false)

            // THEN - the spread dot is one punctuation piece, the accessor has the call colour
            assertEquals(listOf("*." to dot, "data" to javaCall), spread)
            assertEquals(listOf("**." to dot, "dataList" to javaCall), flatSpread)
        }
    }

    @Test
    fun segmentsFor_copyWithFirstArgumentLetter_copyInCallColourBracketPunctuationLetterInAccessorColour() {
        runInEdtAndWait {
            // GIVEN - a scheme where the Java call key, the accessor key and the brackets all differ; a single-argument copy folds to `copy(v` (the `v` of `validTo`)
            val scheme = schemeWithDistinctColours()
            val accessorKey = TextAttributesKey.find("JAVA_METHOD_CALL")
            scheme.setAttributes(accessorKey, TextAttributes(Color(0x44, 0x88, 0xcc), null, null, null, Font.PLAIN))
            val brackets = DefaultLanguageHighlighterColors.PARENTHESES
            val javaCall = DefaultLanguageHighlighterColors.FUNCTION_CALL

            // WHEN - the pieces of that placeholder are looked up
            val segments = PlaceholderWords.segmentsFor("copy(v", scheme, inInterpolation = false)

            // THEN - copy is drawn like any method call, the bracket is punctuation and the letter keeps the accessor colour
            assertEquals(listOf("copy" to javaCall, "(" to brackets, "v" to accessorKey), segments)
        }
    }

    @Test
    fun segmentsFor_associateChain_functionNamesInCallColourItInParameterColourPropertyInPropertyColour() {
        runInEdtAndWait {
            // GIVEN - a scheme where the Java call key, the property key, the parameter key, the dot and the braces all differ
            val scheme = schemeWithDistinctColours()
            val propertyKey = DefaultLanguageHighlighterColors.INSTANCE_FIELD
            scheme.setAttributes(propertyKey, TextAttributes(Color(0x44, 0x88, 0xcc), null, null, null, Font.PLAIN))
            val dot = DefaultLanguageHighlighterColors.DOT
            val braces = DefaultLanguageHighlighterColors.BRACES
            val javaCall = DefaultLanguageHighlighterColors.FUNCTION_CALL
            val parameter = DefaultLanguageHighlighterColors.PARAMETER

            // WHEN - the pieces of the placeholders of `collect(toMap(...))` are looked up
            val associateBy = PlaceholderWords.segmentsFor(".associateBy { it.id }", scheme, inInterpolation = false)
            val keepFirst = PlaceholderWords.segmentsFor(".distinctBy { it.id }.associate { it.id to it.region }", scheme, inInterpolation = false)
            val identityKey = PlaceholderWords.segmentsFor(".distinct().associateWith { it.amount }", scheme, inInterpolation = false)

            // THEN - the function names are drawn like method calls, `it` as a lambda parameter, the property as a property
            assertEquals(
                listOf("." to dot, "associateBy " to javaCall, "{ " to braces, "it" to parameter, "." to dot, "id " to propertyKey, "}" to braces),
                associateBy,
            )
            assertEquals(
                listOf(
                    "." to dot, "distinctBy " to javaCall, "{ " to braces, "it" to parameter, "." to dot, "id " to propertyKey, "}" to braces,
                    "." to dot, "associate " to javaCall, "{ " to braces, "it" to parameter, "." to dot, "id " to propertyKey,
                    "to " to javaCall, "it" to parameter, "." to dot, "region " to propertyKey, "}" to braces,
                ),
                keepFirst,
            )
            assertEquals(
                listOf(
                    "." to dot, "distinct" to javaCall, "()" to DefaultLanguageHighlighterColors.PARENTHESES,
                    "." to dot, "associateWith " to javaCall, "{ " to braces, "it" to parameter, "." to dot, "amount " to propertyKey, "}" to braces,
                ),
                identityKey,
            )
        }
    }

    @Test
    fun segmentsFor_templateFragments_entriesInEntryColourStringTextInStringColour() {
        runInEdtAndWait {
            // GIVEN - fragments of interpolated strings and logger folds
            val scheme = schemeWithDistinctColours()
            val entry = DefaultLanguageHighlighterColors.VALID_STRING_ESCAPE
            val string = DefaultLanguageHighlighterColors.STRING
            val text = HighlighterColors.TEXT
            val parentheses = DefaultLanguageHighlighterColors.PARENTHESES
            val expected = mapOf(
                "$" to listOf("$" to entry),
                "\${" to listOf("\${" to entry),
                ", Age: $" to listOf(", Age: " to string, "$" to entry),
                "\"$" to listOf("\"" to string, "$" to entry),
                "(\"$" to listOf("(" to parentheses, "\"" to string, "$" to entry),
                "\$name" to listOf("$" to entry, "name" to text),
                "\${data.name}" to listOf("\${" to entry, "data.name" to text, "}" to entry),
                "}, log:\${" to listOf("}" to entry, ", log:" to string, "\${" to entry),
                "}    $\")" to listOf("}" to entry, "    $\"" to string, ")" to parentheses),
                "\\\"$" to listOf("\\\"" to string, "$" to entry),
                "})\"" to listOf("}" to entry, ")\"" to string),
                "} (\${" to listOf("}" to entry, " (" to string, "\${" to entry),
            )

            // WHEN / THEN - each fragment is cut where the token class changes, and no character is lost
            expected.forEach { (placeholder, pieces) ->
                assertEquals(pieces, PlaceholderWords.segmentsFor(placeholder, scheme, inInterpolation = true), "'$placeholder'")
            }
        }
    }

    @Test
    fun segmentsFor_closingBraceAlone_templateEntryOnlyInAnInterpolation() {
        runInEdtAndWait {
            // GIVEN - a lone `}` and a `}"`: a lambda brace in most folds, the end of a template entry in an interpolation
            val scheme = schemeWithDistinctColours()

            // WHEN / THEN - only the interpolation cuts them into template pieces
            assertNull(PlaceholderWords.segmentsFor("}", scheme, inInterpolation = false))
            assertNull(PlaceholderWords.segmentsFor("}\"", scheme, inInterpolation = false))
            assertEquals(
                listOf("}" to DefaultLanguageHighlighterColors.VALID_STRING_ESCAPE, "\"" to DefaultLanguageHighlighterColors.STRING),
                PlaceholderWords.segmentsFor("}\"", scheme, inInterpolation = true),
            )
        }
    }

    @Test
    fun segmentsFor_codeFragments_eachTokenInItsRealCodeColour() {
        runInEdtAndWait {
            // GIVEN - the keyword-and-punctuation placeholders of the Kotlin-style folds
            val scheme = schemeWithDistinctColours()
            val keyword = JavaHighlightingColors.KEYWORD
            val function = PlaceholderWords.keyFor("let", scheme)!!
            val closureParameter = PlaceholderWords.keyFor("it", scheme)!!
            val parentheses = DefaultLanguageHighlighterColors.PARENTHESES
            val operator = DefaultLanguageHighlighterColors.OPERATION_SIGN
            val braces = DefaultLanguageHighlighterColors.BRACES
            val expected = mapOf(
                "if (" to listOf("if " to keyword, "(" to parentheses),
                " if (" to listOf(" if " to keyword, "(" to parentheses),
                " ?: return null" to listOf(" ?: " to operator, "return null" to keyword),
                "?.let { return it }" to listOf(
                    "?." to operator, "let " to function, "{ " to braces, "return " to keyword, "it " to closureParameter, "}" to braces,
                ),
                " by lazy " to listOf(" by " to keyword, "lazy " to function),
                "(key, value) in" to listOf(
                    "(" to parentheses, "key" to DefaultLanguageHighlighterColors.LOCAL_VARIABLE, ", " to DefaultLanguageHighlighterColors.COMMA,
                    "value" to DefaultLanguageHighlighterColors.LOCAL_VARIABLE, ") " to parentheses, "in" to keyword,
                ),
                " -> return" to listOf(" -> " to operator, "return" to keyword),
                "val (" to listOf("val " to keyword, "(" to parentheses),
                ".apply {" to listOf("." to DefaultLanguageHighlighterColors.DOT, "apply " to function, "{" to braces),
                " ?: throw " to listOf(" ?: " to operator, "throw " to keyword),
                "?: error" to listOf("?: " to operator, "error" to function),
                ") step " to listOf(") " to parentheses, "step " to function),
                "default const" to listOf("default const" to keyword),
                " rethrow as " to listOf(" rethrow as " to keyword),
            )

            // WHEN / THEN - each placeholder is cut where the token class changes, and no character is lost
            expected.forEach { (placeholder, pieces) ->
                val segments = PlaceholderWords.segmentsFor(placeholder, scheme, inInterpolation = false)
                assertEquals(pieces, segments, "'$placeholder'")
                assertEquals(placeholder, segments!!.joinToString(separator = "") { it.first })
            }
        }
    }

    @Test
    fun segmentsFor_operandCopiedIntoThePlaceholderOrBareDeclarationWord_hasNoPieces() {
        runInEdtAndWait {
            // GIVEN - placeholders that carry a source expression, a word it does not know, or a word coloured by its own fold group
            val scheme = scheme()
            val placeholders = listOf(" in admins", " !in banned", "Customer(String name, int age)", "' = 10,'", "val", "var", "?:", " ", "}", " }")

            // WHEN / THEN - none of them is painted piece by piece
            placeholders.forEach { placeholder ->
                assertNull(PlaceholderWords.segmentsFor(placeholder, scheme, inInterpolation = false), "'$placeholder'")
            }
        }
    }
}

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
    fun keyFor_stdlibFunctionWords_kotlinExtensionCallKeyWhenSchemeDefinesItElseFunctionCall() {
        runInEdtAndWait {
            // GIVEN - a scheme that gives the Kotlin extension-call key its own attributes
            val scheme = scheme()
            val kotlinKey = TextAttributesKey.find("KOTLIN_EXTENSION_FUNCTION_CALL")
            scheme.setAttributes(kotlinKey, TextAttributes(Color(0x11, 0x22, 0x33), null, null, null, Font.PLAIN))

            // WHEN - the function words are looked up
            val keys = listOf("repeat", "let", "with", "run", "apply", "also", "lazy").map { PlaceholderWords.keyFor(it, scheme) }

            // THEN - they take that key
            assertEquals(List(7) { kotlinKey }, keys)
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
            assertNotNull(scheme.getAttributes(HighlighterColors.TEXT).foregroundColor)
        }
    }

    @Test
    fun keyFor_annotationShapedPlaceholders_annotationNameKeyArgumentsIncluded() {
        runInEdtAndWait {
            // GIVEN - the pseudo-annotation and generated constraint placeholders the plugin folds to
            val scheme = scheme()
            val annotations = listOf(
                "@Getter", "@Setter ", "@Getter @Setter", "@Constructor(private)", "@Constructor(4-3,protected) ",
                "@Getter(wrapper, lazy)", "(@Min(1) ", " @NotBlank ", "@SneakyThrows(IllegalArgumentException)", "@Min(1)", "@Size(min = 4, max = 12)",
                "@HasBuilder(ClassWithBuilder) @Getter @Setter @Serial ",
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
}

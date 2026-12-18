package com.intellij.advancedExpressionFolding.inlay

import com.intellij.advancedExpressionFolding.folding.BaseTest
import com.intellij.ide.highlighter.JavaHighlightingColors
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.FoldRegion
import com.intellij.openapi.editor.HighlighterColors
import com.intellij.openapi.editor.FoldingGroup
import com.intellij.openapi.editor.colors.EditorColors
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.editor.ex.EditorEx
import com.intellij.openapi.editor.ex.FoldingModelEx
import com.intellij.openapi.editor.ex.RangeHighlighterEx
import com.intellij.openapi.editor.ex.util.EditorUtil
import com.intellij.openapi.editor.markup.HighlighterLayer
import com.intellij.openapi.editor.markup.HighlighterTargetArea
import com.intellij.openapi.editor.markup.TextAttributes
import com.intellij.testFramework.EditorTestUtil
import com.intellij.testFramework.runInEdtAndWait
import org.intellij.lang.annotations.Language
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.awt.Color
import java.awt.Font
import java.awt.Rectangle
import java.awt.image.BufferedImage

class PlaceholderColourTest : BaseTest() {

    @Language("JAVA")
    private val source = """
        class Shop {
            void checkout() {
                final String customer = "Acme";
                int items = 3;
                items++;
            }
        }
    """.trimIndent()

    private companion object {
        const val GLYPH_COLOUR_TOLERANCE = 40
        val DISTINCT_KEYWORD = Color(0xcc, 0x78, 0x32)
        const val PLUGIN_GROUP = "com.intellij.advancedExpressionFolding.PlaceholderColourTest"
        val QUICK_RETURN_SOURCE = """
            class Order { String label() { return "x"; } }
            class Shop {
                Order find(long id) { return new Order(); }
                String checkout(long id) {
                    Order order = find(id);
                    if (order == null) {
                        return null;
                    }
                    return order.label();
                }
            }
        """.trimIndent()
    }

    @Test
    fun sync_collapsedVarValFolds_placeholdersPaintedInKeywordColourNotFoldedGrey() {
        runInEdtAndWait {
            // GIVEN - `val` and `var` folds of two declarations, collapsed
            val editor = foldedEditor(keywordColour = true)

            // WHEN - the editor is painted
            val keyword = editor.colorsScheme.getAttributes(JavaHighlightingColors.KEYWORD).foregroundColor.rgb
            val foldedGrey = editor.colorsScheme.getAttributes(EditorColors.FOLDED_TEXT_ATTRIBUTES).foregroundColor.rgb
            val paintedColours = declarationFolds(editor).map { fold -> pixelCounts(editor, fold) }

            // THEN - each placeholder shows keyword-coloured glyphs and no folded-text grey
            paintedColours.forEach { colours ->
                assertTrue(colours.near(keyword) > colours.near(foldedGrey), "not drawn in the keyword colour: $colours")
            }
        }
    }

    @Test
    fun sync_collapsedVarValFolds_textAfterThePlaceholderKeepsItsOwnColour() {
        runInEdtAndWait {
            // GIVEN - a collapsed `val` fold followed by the variable name and initializer
            val editor = foldedEditor(keywordColour = true)
            val fold = declarationFolds(editor).first()
            val nameStart = editor.offsetToXY(fold.endOffset + 1).x
            val lineEnd = editor.offsetToXY(editor.document.getLineEndOffset(editor.document.getLineNumber(fold.endOffset))).x

            // WHEN - the editor is painted
            val keyword = editor.colorsScheme.getAttributes(JavaHighlightingColors.KEYWORD).foregroundColor.rgb
            val colours = pixelCounts(editor, fold, nameStart, lineEnd)

            // THEN - nothing after the placeholder is keyword-coloured
            assertEquals(null, colours[keyword and 0xffffff], "keyword colour leaked past the fold: $colours")
        }
    }

    @Test
    fun foldingListener_expandThenCollapse_highlightersFollowTheFolds() {
        runInEdtAndWait {
            // GIVEN - two collapsed declaration folds with their keyword highlighters
            val editor = foldedEditor(keywordColour = true)
            VirtualLines.install(editor)
            assertEquals(2, keywordHighlighters(editor).size)

            // WHEN - the folds are expanded
            setExpanded(editor, true)

            // THEN - no highlighter is left to colour the real `final String`
            assertEquals(0, keywordHighlighters(editor).size)

            // WHEN - the folds are collapsed again
            setExpanded(editor, false)

            // THEN - each fold is coloured again
            assertEquals(2, keywordHighlighters(editor).size)
        }
    }

    @Test
    fun sync_colourOptionOff_foldsStayGrey() {
        runInEdtAndWait {
            // GIVEN - the same folds built with the colour option off
            val editor = foldedEditor(keywordColour = false)

            // WHEN - the highlighters are synced with the collapsed folds
            VirtualLines.sync(editor)

            // THEN - the folds exist and nothing is coloured
            assertEquals(listOf("val", "var"), declarationFolds(editor).map(FoldRegion::getPlaceholderText))
            assertEquals(0, keywordHighlighters(editor).size)
        }
    }

    @Test
    fun sync_placeholderWithPunctuation_isNotColoured() {
        runInEdtAndWait {
            // GIVEN - a coloured group whose placeholder is a keyword plus a bracket, and one that is a bare keyword
            assignState()
            fixture.configureByText("Shop.java", source)
            val editor = fixture.editor
            val keywordGroup = VirtualLines.colouredGroup("keyword", JavaHighlightingColors.KEYWORD)
            val bracketGroup = VirtualLines.colouredGroup("bracket", JavaHighlightingColors.KEYWORD)
            val foldingModel = editor.foldingModel as FoldingModelEx
            foldingModel.runBatchFoldingOperation {
                foldingModel.createFoldRegion(0, 5, "val", keywordGroup, false)!!.isExpanded = false
                foldingModel.createFoldRegion(6, 10, "val (", bracketGroup, false)!!.isExpanded = false
            }

            // WHEN - the highlighters are synced with the collapsed folds
            VirtualLines.sync(editor)

            // THEN - only the bare keyword is drawn in the keyword colour
            assertEquals(listOf(0 to 5), keywordHighlighters(editor).map { it.startOffset to it.endOffset })
        }
    }

    @Test
    fun sync_quickReturnNull_oneFoldWithReturnNullInKeywordColourAndElvisNotGrey() {
        runInEdtAndWait {
            // GIVEN - a null guard folded into `?: return null`, collapsed, with the word colours on
            assignState(state::kotlinQuickReturn, state::foldedWordColours)
            fixture.configureByText("Shop.java", QUICK_RETURN_SOURCE)
            val editor = fixture.editor
            EditorTestUtil.buildInitialFoldingsInBackground(editor)
            setExpanded(editor, false)
            VirtualLines.sync(editor)
            val guard = declarationFolds(editor).singleOrNull { it.placeholderText == " ?: return null" }
                ?: error("no ' ?: return null' fold in ${declarationFolds(editor).map { it.placeholderText }}")
            val charWidth = EditorUtil.getPlainSpaceWidth(editor)
            editor.colorsScheme.setAttributes(JavaHighlightingColors.KEYWORD, TextAttributes(DISTINCT_KEYWORD, null, null, null, Font.PLAIN))

            // WHEN - the editor is painted
            val keyword = DISTINCT_KEYWORD.rgb
            val foldedGrey = editor.colorsScheme.getAttributes(EditorColors.FOLDED_TEXT_ATTRIBUTES).foregroundColor.rgb
            val start = editor.offsetToXY(guard.startOffset).x
            val elvis = pixelCounts(editor, guard, start, start + 4 * charWidth)
            val returnNull = pixelCounts(editor, guard, start + 4 * charWidth, editor.offsetToXY(guard.endOffset).x)

            // THEN - `return null` is keyword-coloured, `?:` is not, and `return null` is not the grey of folded text
            // (antialiased edges of dark glyphs can land near a mid grey, so the grey of `?:` is not asserted)
            assertTrue(returnNull.near(keyword) > 0, "return null not keyword: $returnNull")
            assertEquals(0, returnNull.near(foldedGrey), "return null still grey: $returnNull")
            // the cell edge can sit a pixel inside `return`, so a few keyword pixels are tolerated
            assertTrue(elvis.near(keyword) * 5 < returnNull.near(keyword), "elvis took the keyword colour: $elvis")
        }
    }

    @Test
    fun foldedText_colourOptionOff_quickReturnIsOneGreyFold() {
        runInEdtAndWait {
            // GIVEN - the same null guard with the word colours off
            assignState(state::kotlinQuickReturn)
            fixture.configureByText("Shop.java", QUICK_RETURN_SOURCE)
            val editor = fixture.editor
            EditorTestUtil.buildInitialFoldingsInBackground(editor)

            // WHEN - the folds are collapsed and synced
            setExpanded(editor, false)
            VirtualLines.sync(editor)

            // THEN - `?: return null` is one placeholder and nothing paints it
            assertEquals(listOf(" ?: return null"), declarationFolds(editor).map(FoldRegion::getPlaceholderText))
            assertEquals(0, editor.markupModel.allHighlighters.count { PlaceholderPainter.segmentsOf(it) != null })
        }
    }

    @Test
    fun paint_schemeDefinesOwnKeywordAttributes_placeholderFollowsSchemeAndItsChanges() {
        runInEdtAndWait {
            // GIVEN - collapsed val/var folds, and a scheme that gives JAVA_KEYWORD its own bold colour
            val editor = foldedEditor(keywordColour = true)
            val schemeKeyword = Color(0x12, 0x34, 0x56)
            editor.colorsScheme.setAttributes(JavaHighlightingColors.KEYWORD, TextAttributes(schemeKeyword, null, null, null, Font.BOLD))

            // WHEN - the editor is painted
            val foldedGrey = editor.colorsScheme.getAttributes(EditorColors.FOLDED_TEXT_ATTRIBUTES).foregroundColor.rgb
            val colours = declarationFolds(editor).map { fold -> pixelCounts(editor, fold) }

            // THEN - the placeholders are drawn in the scheme's colour, and the highlighter resolves the scheme's bold
            colours.forEach { painted -> assertTrue(painted.near(schemeKeyword.rgb) > painted.near(foldedGrey), "scheme colour missing: $painted") }
            val resolved = keywordHighlighters(editor).map { it.getTextAttributes(editor.colorsScheme)!! }
            resolved.forEach { attributes ->
                assertEquals(schemeKeyword, attributes.foregroundColor)
                assertEquals(Font.BOLD, attributes.fontType)
            }

            // WHEN - the scheme changes after the folds were synced
            val changedKeyword = Color(0x65, 0x43, 0x21)
            editor.colorsScheme.setAttributes(JavaHighlightingColors.KEYWORD, TextAttributes(changedKeyword, null, null, null, Font.PLAIN))
            val changedColours = declarationFolds(editor).map { fold -> pixelCounts(editor, fold) }

            // THEN - the placeholders follow without any re-sync
            changedColours.forEach { painted ->
                assertTrue(painted.near(changedKeyword.rgb) > painted.near(schemeKeyword.rgb), "changed scheme colour missing: $painted")
            }
        }
    }

    @Test
    fun paint_boldKeywordKey_placeholderDrawnBolderAndGreyBoxStays() {
        runInEdtAndWait {
            // GIVEN - collapsed val/var folds and a scheme whose keyword key is regular
            val editor = foldedEditor(keywordColour = true)
            val keywordColour = Color(0xcc, 0x78, 0x32)
            val foldedBackground = editor.colorsScheme.getAttributes(EditorColors.FOLDED_TEXT_ATTRIBUTES).backgroundColor
            editor.colorsScheme.setAttributes(JavaHighlightingColors.KEYWORD, TextAttributes(keywordColour, null, null, null, Font.PLAIN))
            val folds = declarationFolds(editor)
            val regularInk = folds.map { fold -> pixelCounts(editor, fold).near(keywordColour.rgb) }
            val regularBox = folds.map { fold -> pixelCounts(editor, fold)[foldedBackground.rgb and 0xffffff] ?: 0 }

            // WHEN - the scheme makes keywords bold and the editor is painted again
            editor.colorsScheme.setAttributes(JavaHighlightingColors.KEYWORD, TextAttributes(keywordColour, null, null, null, Font.BOLD))
            val boldInk = folds.map { fold -> pixelCounts(editor, fold).near(keywordColour.rgb) }
            val boldBox = folds.map { fold -> pixelCounts(editor, fold)[foldedBackground.rgb and 0xffffff] ?: 0 }

            // THEN - every placeholder has more keyword-coloured ink, and the grey box is as large as before
            regularInk.zip(boldInk).forEach { (regular, bold) -> assertTrue(bold > regular, "not bolder: regular=$regularInk bold=$boldInk") }
            assertEquals(regularBox, boldBox)
        }
    }

    @Test
    fun sync_wordFolds_highlighterGetsEachSchemeKeyAttributesBoldIncluded() {
        runInEdtAndWait {
            // GIVEN - a scheme with distinct attributes for the keyword, function, infix and parameter keys, and four collapsed word folds
            assignState(state::foldedWordColours)
            fixture.configureByText("Shop.java", listOf("aaaaaaaa", "bbbbbbbb", "cccccccc", "dddddddd").joinToString(separator = "\n"))
            val editor = fixture.editor
            val kotlinFunctionKey = TextAttributesKey.find("KOTLIN_EXTENSION_FUNCTION_CALL")
            val infixKey = TextAttributesKey.find("CUSTOM_KOTLIN_INFIX_FUN")
            val parameterKey = TextAttributesKey.find("KOTLIN_CLOSURE_DEFAULT_PARAMETER")
            val expected = mapOf(
                "in" to (JavaHighlightingColors.KEYWORD to TextAttributes(Color(0xcc, 0x78, 0x32), null, null, null, Font.BOLD)),
                "let" to (kotlinFunctionKey to TextAttributes(Color(0x21, 0x9e, 0x5c), null, null, null, Font.PLAIN)),
                "step" to (infixKey to TextAttributes(Color(0xff, 0xc6, 0x6d), null, null, null, Font.PLAIN)),
                "it" to (parameterKey to TextAttributes(Color(0x9d, 0x4e, 0xdd), null, null, null, Font.ITALIC)),
            )
            expected.values.forEach { (key, attributes) -> editor.colorsScheme.setAttributes(key, attributes) }
            val foldingModel = editor.foldingModel as FoldingModelEx
            foldingModel.runBatchFoldingOperation {
                expected.keys.forEachIndexed { line, word ->
                    val start = editor.document.getLineStartOffset(line)
                    foldingModel.createFoldRegion(start, start + 5, word, null, false)!!.isExpanded = false
                }
            }

            // WHEN - the highlighters are synced and the editor is painted
            VirtualLines.sync(editor)
            val folds = foldingModel.allFoldRegions.sortedBy { it.startOffset }
            val painted = folds.associate { fold -> fold.placeholderText to pixelCounts(editor, fold) }

            // THEN - each placeholder's highlighter resolves the attributes of its key, bold or italic included, and the colour is painted
            folds.forEach { fold ->
                val (key, attributes) = expected.getValue(fold.placeholderText)
                val highlighter = editor.markupModel.allHighlighters.filterIsInstance<RangeHighlighterEx>()
                    .single { it.isVisibleIfFolded && it.startOffset == fold.startOffset }
                assertEquals(key, highlighter.textAttributesKey, fold.placeholderText)
                val resolved = highlighter.getTextAttributes(editor.colorsScheme)!!
                assertEquals(attributes.foregroundColor, resolved.foregroundColor, fold.placeholderText)
                assertEquals(attributes.fontType, resolved.fontType, fold.placeholderText)
                assertTrue((painted.getValue(fold.placeholderText)[attributes.foregroundColor.rgb and 0xffffff] ?: 0) > 0, "not painted: ${fold.placeholderText}")
            }
        }
    }

    @Test
    fun sync_inOperatorFold_placeholderInKeywordColourOnlyWhileTheOptionIsOn() {
        runInEdtAndWait {
            // GIVEN - a range check folded into `age in 18..65`, collapsed, with the word colours on
            assignState(state::inOperator, state::foldedWordColours)
            fixture.configureByText("Shop.java", "class Shop { boolean adult(int age) { return age >= 18 && age <= 65; } }")
            val editor = fixture.editor
            EditorTestUtil.buildInitialFoldingsInBackground(editor)
            setExpanded(editor, false)
            val inFold = editor.foldingModel.allFoldRegions.single { it.placeholderText == "in" }

            // WHEN - the editor is painted
            VirtualLines.sync(editor)
            val keyword = editor.colorsScheme.getAttributes(JavaHighlightingColors.KEYWORD).foregroundColor.rgb
            val foldedGrey = editor.colorsScheme.getAttributes(EditorColors.FOLDED_TEXT_ATTRIBUTES).foregroundColor.rgb
            val withOption = pixelCounts(editor, inFold)

            // THEN - `in` is keyword-coloured, not grey
            assertTrue((withOption[keyword and 0xffffff] ?: 0) > 0, "in not keyword: $withOption")
            assertEquals(null, withOption[foldedGrey and 0xffffff], "in still grey: $withOption")

            // WHEN - the option is switched off and the folds are synced again
            state.foldedWordColours = false
            VirtualLines.sync(editor)
            val withoutOption = pixelCounts(editor, inFold)

            // THEN - the placeholder is the grey of folded text again
            assertTrue((withoutOption[foldedGrey and 0xffffff] ?: 0) > 0, "in not grey: $withoutOption")
            assertEquals(null, withoutOption[keyword and 0xffffff], "in still keyword: $withoutOption")
        }
    }

    @Test
    fun sync_annotationShapedFolds_paintedInAnnotationColourWholePlaceholderAndOnlyWhileTheOptionIsOn() {
        runInEdtAndWait {
            // GIVEN - two collapsed folds with annotation placeholders, one with an argument, and the word colours on
            assignState(state::foldedWordColours)
            fixture.configureByText("Shop.java", listOf("aaaaaaaaaaaaaaaaaaaa", "bbbbbbbbbbbbbbbbbbbb").joinToString(separator = "\n"))
            val editor = fixture.editor
            val foldingModel = editor.foldingModel as FoldingModelEx
            foldingModel.runBatchFoldingOperation {
                listOf("@Getter", "@Constructor(private)").forEachIndexed { line, placeholder ->
                    val start = editor.document.getLineStartOffset(line)
                    foldingModel.createFoldRegion(start, start + 20, placeholder, null, false)!!.isExpanded = false
                }
            }
            val folds = foldingModel.allFoldRegions.sortedBy { it.startOffset }

            // WHEN - the editor is painted
            VirtualLines.sync(editor)
            val annotation = editor.colorsScheme.getAttributes(JavaHighlightingColors.ANNOTATION_NAME_ATTRIBUTES).foregroundColor.rgb
            val foldedGrey = editor.colorsScheme.getAttributes(EditorColors.FOLDED_TEXT_ATTRIBUTES).foregroundColor.rgb
            val withOption = folds.map { fold -> pixelCounts(editor, fold) }

            // THEN - both placeholders, argument included, show annotation-coloured glyphs and no folded-text grey
            withOption.forEach { colours ->
                assertTrue(colours.near(annotation) > colours.near(foldedGrey), "not drawn in the annotation colour: $colours")
            }

            // WHEN - the option is switched off and the folds are synced again
            state.foldedWordColours = false
            VirtualLines.sync(editor)
            val withoutOption = folds.map { fold -> pixelCounts(editor, fold) }

            // THEN - the placeholders are the grey of folded text again
            withoutOption.forEach { colours ->
                assertTrue(colours.near(foldedGrey) > colours.near(annotation), "not grey: $colours")
            }
        }
    }

    @Test
    fun sync_interpolationAndGetterFolds_eachTokenInItsEditorKeyAndTextStaysReal() {
        runInEdtAndWait {
            // GIVEN - a string concatenation and a getter call folded, with every key the tokens can take coloured in the scheme
            assignState(state::concatenationExpressionsCollapse, state::getSetExpressionsCollapse, state::foldedWordColours)
            fixture.configureByText(
                "Shop.java",
                "class Customer { String getName() { return \"x\"; } }\n" +
                    "class Shop { void greet(Customer customer, String name) {\n" +
                    "    System.out.println(\"Hello, \" + name);\n" +
                    "    String own = customer.getName();\n" +
                    "} }",
            )
            val editor = fixture.editor
                        val methodCall = TextAttributesKey.find("JAVA_METHOD_CALL")
            listOf(DefaultLanguageHighlighterColors.STRING, methodCall).forEachIndexed { index, key ->
                editor.colorsScheme.setAttributes(key, TextAttributes(Color(0x20 * (index + 1), 0x80, 0x40), null, null, null, Font.PLAIN))
            }
            EditorTestUtil.buildInitialFoldingsInBackground(editor)
            setExpanded(editor, false)

            // WHEN - the highlighters are synced with the collapsed folds
            VirtualLines.sync(editor)

            // THEN - `$` is a template entry, the closing `")` is string, the getter's letter is a method call
            val keyByPlaceholder = editor.foldingModel.allFoldRegions.filter { !it.isExpanded }.associate { fold ->
                fold.placeholderText to keyOf(editor, fold)
            }
            assertEquals(DefaultLanguageHighlighterColors.VALID_STRING_ESCAPE, keyByPlaceholder["$"], "$keyByPlaceholder")
            assertEquals(DefaultLanguageHighlighterColors.STRING, keyByPlaceholder["\")"], "$keyByPlaceholder")
            assertEquals(methodCall, keyByPlaceholder["n"], "$keyByPlaceholder")
            // the text between the folds is not part of any placeholder highlighter
            val covered = editor.markupModel.allHighlighters.filterIsInstance<RangeHighlighterEx>()
                .filter { it.isVisibleIfFolded }.map { editor.document.getText(com.intellij.openapi.util.TextRange(it.startOffset, it.endOffset)) }
            assertTrue(covered.none { text -> text.contains("Hello") || text == "name" }, "real text coloured: $covered")
        }
    }

    @Test
    fun sync_foldOfAnotherSource_tokenPlaceholdersStayGrey() {
        runInEdtAndWait {
            // GIVEN - a collapsed fold with a token placeholder (`?.`) that does not belong to this plugin
            assignState(state::foldedWordColours)
            fixture.configureByText("Shop.java", source)
            val editor = fixture.editor
            val foldingModel = editor.foldingModel as FoldingModelEx
            foldingModel.runBatchFoldingOperation {
                foldingModel.createFoldRegion(0, 5, "?.", null, false)!!.isExpanded = false
            }

            // WHEN - the highlighters are synced with the collapsed folds
            VirtualLines.sync(editor)

            // THEN - nothing is coloured
            assertEquals(0, editor.markupModel.allHighlighters.filterIsInstance<RangeHighlighterEx>().count { it.isVisibleIfFolded })
        }
    }

    @Test
    fun sync_tokenColoursOff_tokenFoldsStayGrey() {
        runInEdtAndWait {
            // GIVEN - a collapsed string concatenation, with the word colours switched off
            assignState(state::concatenationExpressionsCollapse)
            state.foldedWordColours = false
            fixture.configureByText("Shop.java", "class Shop { void greet(String name) { System.out.println(\"Hello, \" + name); } }")
            val editor = fixture.editor
            EditorTestUtil.buildInitialFoldingsInBackground(editor)
            setExpanded(editor, false)

            // WHEN - the highlighters are synced with the collapsed folds
            VirtualLines.sync(editor)

            // THEN - the `$` fold exists and nothing is coloured
            assertEquals(true, editor.foldingModel.allFoldRegions.any { it.placeholderText == "$" })
            assertEquals(0, editor.markupModel.allHighlighters.filterIsInstance<RangeHighlighterEx>().count { it.isVisibleIfFolded })
        }
    }

    private fun keyOf(editor: Editor, fold: FoldRegion): TextAttributesKey? = editor.markupModel.allHighlighters
        .filterIsInstance<RangeHighlighterEx>()
        .singleOrNull { it.isVisibleIfFolded && it.startOffset == fold.startOffset && it.endOffset == fold.endOffset }
        ?.textAttributesKey

    @Test
    fun paint_tokenPlaceholderWhoseKeyIsPlainText_keepsTheFoldedTextBoxFillAndDrawsPlainTextColour() {
        runInEdtAndWait {
            // GIVEN - a Darcula-like scheme: plain text has its own background, the operator key has no colour; a collapsed `+` fold
            assignState(state::foldedWordColours)
            fixture.configureByText("Shop.java", source)
            val editor = fixture.editor
            val scheme = editor.colorsScheme
            val plainText = Color(0xdd, 0x11, 0xee)
            scheme.setAttributes(HighlighterColors.TEXT, TextAttributes(plainText, scheme.defaultBackground, null, null, Font.PLAIN))
            scheme.setAttributes(DefaultLanguageHighlighterColors.OPERATION_SIGN, TextAttributes())
            val foldingModel = editor.foldingModel as FoldingModelEx
            foldingModel.runBatchFoldingOperation {
                val group = FoldingGroup.newGroup("com.intellij.advancedExpressionFolding.test")
                foldingModel.createFoldRegion(0, 5, " + ", group, false)!!.isExpanded = false
            }
            val fold = foldingModel.allFoldRegions.single()

            // WHEN - the editor is painted without and with the token colours
            state.foldedWordColours = false
            VirtualLines.sync(editor)
            val greyBox = pixelCounts(editor, fold)
            state.foldedWordColours = true
            VirtualLines.sync(editor)
            val colouredBox = pixelCounts(editor, fold)

            // THEN - the box fill has as many pixels as before, and the glyphs are drawn in the plain text colour
            val boxKey = greyBox.maxByOrNull { it.value }!!.key
            assertTrue((greyBox[boxKey] ?: 0) > 100, "no box fill without colours: $greyBox")
            assertEquals(greyBox[boxKey], colouredBox[boxKey], "box fill changed: $greyBox -> $colouredBox")
            assertTrue(colouredBox.near(plainText.rgb) > 0, "glyphs not in plain text colour: $colouredBox")
        }
    }

    @Test
    fun paint_tokenPlaceholderWhoseKeyHasItsOwnBackgroundOrEffect_onlyItsForegroundIsTaken() {
        runInEdtAndWait {
            // GIVEN - a scheme whose operator key has a foreground, a background and an underline; a collapsed `+` fold
            assignState(state::foldedWordColours)
            fixture.configureByText("Shop.java", source)
            val editor = fixture.editor
            val scheme = editor.colorsScheme
            val operator = Color(0xaa, 0x33, 0x33)
            scheme.setAttributes(
                DefaultLanguageHighlighterColors.OPERATION_SIGN,
                TextAttributes(operator, Color(0x11, 0x99, 0x11), Color.RED, com.intellij.openapi.editor.markup.EffectType.LINE_UNDERSCORE, Font.PLAIN),
            )
            val foldingModel = editor.foldingModel as FoldingModelEx
            foldingModel.runBatchFoldingOperation {
                val group = FoldingGroup.newGroup("com.intellij.advancedExpressionFolding.test")
                foldingModel.createFoldRegion(0, 5, " + ", group, false)!!.isExpanded = false
            }
            val fold = foldingModel.allFoldRegions.single()

            // WHEN - the editor is painted without and with the token colours
            state.foldedWordColours = false
            VirtualLines.sync(editor)
            val greyBox = pixelCounts(editor, fold)
            state.foldedWordColours = true
            VirtualLines.sync(editor)
            val painted = pixelCounts(editor, fold)

            // THEN - the box keeps the folded-text fill, the glyphs the key's foreground, and the key's own background is not painted
            val boxKey = greyBox.maxByOrNull { it.value }!!.key
            assertTrue((painted[boxKey] ?: 0) > 100, "box fill lost: $greyBox -> $painted")
            assertTrue(painted.near(operator.rgb) > 0, "operator colour missing: $painted")
            assertEquals(null, painted[0x119911], "the key's background leaked into the box: $painted")
        }
    }

    @Test
    fun sync_valFoldsWithBothColourOptions_oneHighlighterEach() {
        runInEdtAndWait {
            // GIVEN - collapsed `val` and `var` folds with the keyword colour and the word colours both on
            assignState(state::varExpressionsCollapse, state::varKeywordColour, state::foldedWordColours)
            fixture.configureByText("Shop.java", source)
            val editor = fixture.editor
            EditorTestUtil.buildInitialFoldingsInBackground(editor)
            setExpanded(editor, false)

            // WHEN - the highlighters are synced
            VirtualLines.sync(editor)

            // THEN - each declaration has the keyword highlighter only, not a second one of the token colours
            val highlighters = editor.markupModel.allHighlighters.filterIsInstance<RangeHighlighterEx>().filter { it.isVisibleIfFolded }
            assertEquals(declarationFolds(editor).size, highlighters.size)
            assertEquals(List(highlighters.size) { JavaHighlightingColors.KEYWORD }, highlighters.map { it.textAttributesKey })
        }
    }

    @Test
    fun sync_valFoldsWithoutKeywordColour_stayGreyEvenWithTheWordColoursOn() {
        runInEdtAndWait {
            // GIVEN - collapsed `val` and `var` folds with the keyword colour off and the word colours on
            assignState(state::varExpressionsCollapse, state::foldedWordColours)
            fixture.configureByText("Shop.java", source)
            val editor = fixture.editor
            EditorTestUtil.buildInitialFoldingsInBackground(editor)
            setExpanded(editor, false)

            // WHEN - the highlighters are synced
            VirtualLines.sync(editor)

            // THEN - the declaration placeholders are not coloured
            assertEquals(listOf("val", "var"), declarationFolds(editor).map(FoldRegion::getPlaceholderText))
            assertEquals(0, editor.markupModel.allHighlighters.filterIsInstance<RangeHighlighterEx>().count { it.isVisibleIfFolded })
        }
    }

    @Test
    fun paint_annotationInParameterList_bracketPlainAndAnnotationYellow() {
        runInEdtAndWait {
            // GIVEN - a collapsed `(@Min(1) ` placeholder with the word colours on
            val (editor, fold) = foldedLine("(@Min(1) ")
            val charWidth = EditorUtil.getPlainSpaceWidth(editor)
            val annotation = editor.colorsScheme.getAttributes(JavaHighlightingColors.ANNOTATION_NAME_ATTRIBUTES).foregroundColor.rgb

            // WHEN - the editor is painted
            val start = editor.offsetToXY(fold.startOffset).x
            val bracket = pixelCounts(editor, fold, start, start + charWidth)
            val annotations = pixelCounts(editor, fold, start + charWidth, editor.offsetToXY(fold.endOffset).x)

            // THEN - the `(` has no annotation colour, the rest has
            assertEquals(0, bracket.near(annotation), "bracket took the annotation colour: $bracket")
            assertTrue(annotations.near(annotation) > 0, "annotation not painted: $annotations")
        }
    }

    @Test
    fun paint_templateFragment_entryInEntryColourTextInStringColour() {
        runInEdtAndWait {
            // GIVEN - a collapsed `", Age: $` fragment of an interpolated string
            val (editor, fold) = foldedLine("\", Age: $")
            val charWidth = EditorUtil.getPlainSpaceWidth(editor)
            val entry = editor.colorsScheme.getAttributes(DefaultLanguageHighlighterColors.VALID_STRING_ESCAPE).foregroundColor.rgb
            val string = editor.colorsScheme.getAttributes(DefaultLanguageHighlighterColors.STRING).foregroundColor.rgb

            // WHEN - the editor is painted
            val start = editor.offsetToXY(fold.startOffset).x
            val text = pixelCounts(editor, fold, start, start + 8 * charWidth)
            val dollar = pixelCounts(editor, fold, start + 8 * charWidth, editor.offsetToXY(fold.endOffset).x)

            // THEN - the text is string-coloured, the `$` entry-coloured
            assertTrue(text.near(string) > 0, "text not string-coloured: $text")
            assertEquals(0, text.near(entry), "text took the entry colour: $text")
            assertTrue(dollar.near(entry) > 0, "dollar not entry-coloured: $dollar")
            assertEquals(0, dollar.near(string), "dollar took the string colour: $dollar")
        }
    }

    @Test
    fun paint_ifOfSingleExpressionBody_keywordBoldBracketPlain() {
        runInEdtAndWait {
            // GIVEN - a collapsed `if (` placeholder and a scheme with bold keywords
            val (editor, fold) = foldedLine("if (", keywordBold = true)
            val charWidth = EditorUtil.getPlainSpaceWidth(editor)
            val keywordAttributes = editor.colorsScheme.getAttributes(JavaHighlightingColors.KEYWORD)
            val keyword = keywordAttributes.foregroundColor.rgb
            val start = editor.offsetToXY(fold.startOffset).x

            // WHEN - the editor is painted, and the same keyword is painted regular
            val keywordCell = pixelCounts(editor, fold, start, start + 2 * charWidth)
            val end = editor.offsetToXY(fold.endOffset).x
            val bracketCell = pixelCounts(editor, fold, end - charWidth, end)
            val boldInk = keywordCell.near(keyword)
            editor.colorsScheme.setAttributes(
                JavaHighlightingColors.KEYWORD, TextAttributes(keywordAttributes.foregroundColor, null, null, null, Font.PLAIN),
            )
            val regularInk = pixelCounts(editor, fold, start, start + 2 * charWidth).near(keyword)

            // THEN - `if` is keyword-coloured and bolder than regular, the `(` is hardly keyword-coloured at all
            assertTrue(boldInk > regularInk && regularInk > 0, "if not bold: bold=$boldInk regular=$regularInk")
            assertTrue(bracketCell.near(keyword) < boldInk, "bracket took the keyword colour: $bracketCell, keyword cell: $keywordCell")
        }
    }

    @Test
    fun paint_mixedPlaceholder_boxAndItsEdgeStayTheEditorsAndItsOwnTextIsHidden() {
        runInEdtAndWait {
            // GIVEN - a collapsed mixed placeholder, painted by the editor alone (no highlighter) and then with the painter
            val (editor, fold) = foldedLine("(@Min(1) ")
            editor.markupModel.allHighlighters.filterIsInstance<RangeHighlighterEx>()
                .filter { PlaceholderPainter.segmentsOf(it) != null }
                .forEach(editor.markupModel::removeHighlighter)
            val editorOnly = render(editor)
            VirtualLines.sync(editor)

            // WHEN - the editor is painted with the painter
            val withPainter = render(editor)

            // THEN - the box edge (outline or underline of folded text) is the editor's, its grey text is gone, the segments are painted
            val box = cell(editor, fold)
            val edge = box.edgePixels()
            assertEquals(edge.map { (x, y) -> editorOnly.getRGB(x, y) }, edge.map { (x, y) -> withPainter.getRGB(x, y) })
            val foldedGrey = editor.colorsScheme.getAttributes(EditorColors.FOLDED_TEXT_ATTRIBUTES).foregroundColor.rgb
            val annotation = editor.colorsScheme.getAttributes(JavaHighlightingColors.ANNOTATION_NAME_ATTRIBUTES).foregroundColor.rgb
            val greyInk = editorOnly.countNear(box, foldedGrey)
            assertTrue(greyInk > 0, "editor did not paint its grey text")
            assertTrue(withPainter.countNear(box, foldedGrey) * 10 < greyInk, "the editor's grey text shows through")
            assertTrue(withPainter.countNear(box, annotation) > 0, "annotation segment not painted")
        }
    }

    @Test
    fun paint_foldWithoutOwnBoxOnHighlightedLine_takesTheLineColourInsteadOfLeavingAHole() {
        runInEdtAndWait {
            // GIVEN - a collapsed keyword fold whose folded text has no box (as in a diff editor), on a line a highlighter colours
            val (editor, fold) = foldedLine("default const")
            val scheme = editor.colorsScheme
            scheme.setAttributes(HighlighterColors.TEXT, TextAttributes(scheme.defaultForeground, scheme.defaultBackground, null, null, Font.PLAIN))
            scheme.setAttributes(EditorColors.FOLDED_TEXT_ATTRIBUTES, TextAttributes(Color.GRAY, null, null, null, Font.PLAIN))
            (editor as EditorEx).reinitSettings()
            val addedLines = Color(0x33, 0x99, 0x55)
            highlightLines(editor, addedLines)

            // WHEN - the editor is painted
            val painted = render(editor)

            // THEN - the placeholder sits on the line colour, not on a hole in it
            val box = cell(editor, fold)
            assertTrue(painted.countNear(box, addedLines.rgb) > box.width * box.height / 2, "hole in the highlighted line")
        }
    }

    @Test
    fun paint_foldWithItsOwnBoxOnHighlightedLine_keepsTheBox() {
        runInEdtAndWait {
            // GIVEN - a collapsed keyword fold whose folded text has a visible box, on a line a highlighter colours
            val (editor, fold) = foldedLine("default const")
            val box = Color(0x99, 0x33, 0x99)
            editor.colorsScheme.setAttributes(EditorColors.FOLDED_TEXT_ATTRIBUTES, TextAttributes(Color.BLACK, box, null, null, Font.PLAIN))
            (editor as EditorEx).reinitSettings()
            val addedLines = Color(0x33, 0x99, 0x55)
            highlightLines(editor, addedLines)

            // WHEN - the editor is painted
            val painted = render(editor)

            // THEN - the box is the editor's and the line colour does not show inside it
            val cell = cell(editor, fold)
            assertTrue(painted.countNear(cell, box.rgb) > cell.width * cell.height / 2, "box lost")
            assertEquals(0, painted.countNear(cell, addedLines.rgb), "line colour painted over the box")
        }
    }

    private fun highlightLines(editor: Editor, colour: Color) {
        editor.markupModel.addRangeHighlighter(
            0, editor.document.textLength, HighlighterLayer.SELECTION - 1, TextAttributes(null, colour, null, null, Font.PLAIN),
            HighlighterTargetArea.LINES_IN_RANGE,
        )
    }

    @Test
    fun uninstall_colouredFolds_removesTheHighlighters() {
        runInEdtAndWait {
            // GIVEN - collapsed declaration folds with their keyword highlighters
            val editor = foldedEditor(keywordColour = true)
            VirtualLines.install(editor)

            // WHEN - the plugin is taken off the editor
            VirtualLines.uninstall(editor)

            // THEN - no highlighter is left
            assertEquals(0, keywordHighlighters(editor).size)
        }
    }

    /** One line of `a`s with its first 20 characters collapsed to [placeholder], the word colours on. */
    private fun foldedLine(placeholder: String, keywordBold: Boolean = false): Pair<Editor, FoldRegion> {
        assignState(state::foldedWordColours)
        fixture.configureByText("Shop.java", "a".repeat(40))
        val editor = fixture.editor
        // a colour far from black antialiasing, so a pixel near it is the keyword's
        editor.colorsScheme.setAttributes(
            JavaHighlightingColors.KEYWORD, TextAttributes(DISTINCT_KEYWORD, null, null, null, if (keywordBold) Font.BOLD else Font.PLAIN),
        )
        val foldingModel = editor.foldingModel as FoldingModelEx
        foldingModel.runBatchFoldingOperation {
            // pieces are painted only for this plugin's own folds, which the editor knows by their group's name
            foldingModel.createFoldRegion(0, 20, placeholder, FoldingGroup.newGroup(PLUGIN_GROUP), false)!!.isExpanded = false
        }
        VirtualLines.sync(editor)
        return editor to foldingModel.allFoldRegions.single()
    }

    private fun cell(editor: Editor, fold: FoldRegion): Rectangle {
        val start = editor.offsetToXY(fold.startOffset)
        return Rectangle(start.x, start.y, editor.offsetToXY(fold.endOffset).x - start.x, editor.lineHeight)
    }

    private fun Rectangle.edgePixels(): List<Pair<Int, Int>> =
        (x until x + width).flatMap { column -> listOf(column to y, column to y + height - 1) } +
            (y until y + height).flatMap { row -> listOf(x to row, x + width - 1 to row) }

    private fun BufferedImage.countNear(area: Rectangle, colour: Int): Int =
        (area.x until area.x + area.width).sumOf { x ->
            (area.y until area.y + area.height).count { y -> colourDistance(getRGB(x, y) and 0xffffff, colour and 0xffffff) <= GLYPH_COLOUR_TOLERANCE }
        }

    private fun render(editor: Editor): BufferedImage {
        val image = BufferedImage(900, 400, BufferedImage.TYPE_INT_RGB)
        val graphics = image.createGraphics()
        editor.contentComponent.setSize(image.width, image.height)
        editor.contentComponent.paint(graphics)
        graphics.dispose()
        return image
    }

    private fun foldedEditor(keywordColour: Boolean): Editor {
        if (keywordColour) {
            assignState(state::varExpressionsCollapse, state::varKeywordColour)
        } else {
            assignState(state::varExpressionsCollapse)
        }
        fixture.configureByText("Shop.java", source)
        val editor = fixture.editor
        EditorTestUtil.buildInitialFoldingsInBackground(editor)
        VirtualLines.sync(editor)
        return editor
    }

    private fun declarationFolds(editor: Editor): List<FoldRegion> =
        editor.foldingModel.allFoldRegions.filter { it.group != null && !it.isExpanded }.sortedBy { it.startOffset }

    private fun keywordHighlighters(editor: Editor) = editor.markupModel.allHighlighters
        .filterIsInstance<RangeHighlighterEx>()
        .filter { it.isVisibleIfFolded && it.textAttributesKey == JavaHighlightingColors.KEYWORD }

    private fun setExpanded(editor: Editor, expanded: Boolean) {
        val foldingModel = editor.foldingModel as FoldingModelEx
        foldingModel.runBatchFoldingOperation {
            foldingModel.allFoldRegions.filter { it.group != null }.forEach { it.isExpanded = expanded }
        }
    }

    /** How many pixels of each non-background colour the editor paints between [xFrom] and [xTo] on the fold's line. */
    private fun pixelCounts(
        editor: Editor,
        fold: FoldRegion,
        xFrom: Int = editor.offsetToXY(fold.startOffset).x,
        xTo: Int = editor.offsetToXY(fold.endOffset).x,
    ): Map<Int, Int> {
        val image = render(editor)
        val background = editor.colorsScheme.defaultBackground.rgb
        val top = editor.offsetToXY(fold.startOffset).y
        val counts = HashMap<Int, Int>()
        for (x in xFrom until xTo) {
            for (y in top until top + editor.lineHeight) {
                val rgb = image.getRGB(x, y)
                if (rgb != background) counts.merge(rgb and 0xffffff, 1, Int::plus)
            }
        }
        return counts
    }

    // Subpixel antialiasing (CI) blends glyph pixels into the background, so the exact scheme colour may never be painted;
    // a tolerance still tells it from a colour far away, such as the folded grey.
    private fun Map<Int, Int>.near(colour: Int): Int =
        filterKeys { painted -> colourDistance(painted, colour) <= GLYPH_COLOUR_TOLERANCE }.values.sum()

    private fun colourDistance(first: Int, second: Int): Double {
        fun channel(rgb: Int, shift: Int) = (rgb shr shift) and 0xff
        return listOf(16, 8, 0).sumOf { shift ->
            val difference = channel(first, shift) - channel(second, shift)
            (difference * difference).toDouble()
        }.let { squared -> Math.sqrt(squared) }
    }
}

package com.intellij.advancedExpressionFolding.inlay

import com.intellij.advancedExpressionFolding.FoldingService
import com.intellij.advancedExpressionFolding.folding.BaseTest
import com.intellij.advancedExpressionFolding.folding.util.TestDynamicDataProvider
import com.intellij.advancedExpressionFolding.processor.methodcall.MethodCallFactory
import com.intellij.codeInsight.folding.CodeFoldingManager
import com.intellij.ide.highlighter.JavaHighlightingColors
import com.intellij.openapi.editor.Editor
import com.intellij.testFramework.EditorTestUtil
import com.intellij.testFramework.PlatformTestUtil
import com.intellij.testFramework.runInEdtAndWait
import org.intellij.lang.annotations.Language
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.awt.image.BufferedImage

/** Class-level pseudo-annotations are drawn on a virtual line above the class declaration, never in front of it. */
class ClassAnnotationLineTest : BaseTest() {

    @Language("JAVA")
    private val loggerClassAtColumnZero = """
        import java.util.logging.Logger;

        /** Base converter. */
        abstract class BaseConverter {
            private static final Logger log = Logger.getLogger("BaseConverter");

            abstract String convert(String value);
        }
    """.trimIndent()

    @Test
    fun sync_classAtColumnZeroWithJavadocAndLogger_annotationLineBetweenJavadocAndClass() {
        runInEdtAndWait {
            // GIVEN - a column-0 abstract class with a Javadoc and a logger field
            val editor = foldedEditor(loggerClassAtColumnZero)

            // WHEN - the virtual lines are synced with the collapsed folds
            VirtualLines.sync(editor)

            // THEN - `@Log` has its own line right above the class, which keeps its text and its first letter
            assertEquals(
                """
                /** Base converter. */
                [@Log]
                abstract class BaseConverter {
                """.trimIndent(),
                dump(editor).lines().drop(2).take(3).joinToString("\n"),
            )
            assertNoPlaceholderInFrontOfDeclaration(editor, "abstract class BaseConverter")
        }
    }

    @Test
    fun sync_classAtColumnZeroWithJavadocAndLogger_hiddenLoggerFieldStillFolded() {
        runInEdtAndWait {
            // GIVEN - the same class
            val editor = foldedEditor(loggerClassAtColumnZero)

            // WHEN - the virtual lines are synced with the collapsed folds
            VirtualLines.sync(editor)

            // THEN - the logger field is folded away entirely
            val loggerStart = loggerClassAtColumnZero.indexOf("private static final Logger log")
            assertTrue(
                editor.foldingModel.allFoldRegions.any {
                    !it.isExpanded && it.placeholderText.isEmpty() && it.endOffset > loggerStart &&
                        it.endOffset == loggerClassAtColumnZero.indexOf(";", loggerStart) + 1
                },
                "logger field not folded: " + editor.foldingModel.allFoldRegions.joinToString { "${it.textRange}/${it.placeholderText}" },
            )
        }
    }

    @Language("JAVA")
    private val nestedPrivateConstructorClass = """
        class Gateways {
            /** Talks to one endpoint. */
            private static final class Gateway {
                private final String endpoint;

                private Gateway(String endpoint) {
                    this.endpoint = endpoint;
                }

                String describe() {
                    return "gateway " + endpoint;
                }
            }
        }
    """.trimIndent()

    @Test
    fun sync_nestedClassWithLonePrivateConstructor_annotationLineAtTheClassIndent() {
        runInEdtAndWait {
            // GIVEN - a nested class whose only constructor is private and takes its single final field
            val editor = foldedEditor(nestedPrivateConstructorClass)

            // WHEN - the virtual lines are synced with the collapsed folds
            VirtualLines.sync(editor)

            // THEN - the line sits under the Javadoc above `private static final class`, one indent level in
            assertEquals(
                """
                    /** Talks to one endpoint. */
                [@RequiredArgsConstructor(private)]
                    private static final class Gateway {
                """.trimIndent(),
                dump(editor).lines().drop(1).take(3).joinToString("\n"),
            )
            val annotationLine = editor.inlayModel
                .getBlockElementsInRange(0, nestedPrivateConstructorClass.length, VirtualLines.LineRenderer::class.java)
                .map { it.renderer }.single()
            assertEquals(4, annotationLine.column)
            assertNoPlaceholderInFrontOfDeclaration(editor, "private static final class Gateway")
        }
    }

    @Language("JAVA")
    private val severalAnnotationsClass = """
        import java.util.logging.Logger;

        @Deprecated
        public class Invoice {
            private static final Logger log = Logger.getLogger("Invoice");

            private final String id;
            private final int amount;

            public Invoice(String id, int amount) {
                this.id = id;
                this.amount = amount;
            }

            public String getId() {
                return id;
            }

            public int getAmount() {
                return amount;
            }
        }
    """.trimIndent()

    @Test
    fun sync_classWithRealAnnotationAndSeveralPseudoAnnotations_oneLineBelowTheRealAnnotation() {
        runInEdtAndWait {
            // GIVEN - a class with a real `@Deprecated`, a logger, an all-final-fields constructor and getters
            val editor = foldedEditor(severalAnnotationsClass)

            // WHEN - the virtual lines are synced with the collapsed folds
            VirtualLines.sync(editor)

            // THEN - one line with every pseudo-annotation, between `@Deprecated` and the class line
            assertEquals(
                """
                @Deprecated
                [@Log @RequiredArgsConstructor @Getter]
                public class Invoice {
                """.trimIndent(),
                dump(editor).lines().drop(2).take(3).joinToString("\n"),
            )
            assertNoPlaceholderInFrontOfDeclaration(editor, "public class Invoice")
        }
    }

    @Test
    fun sync_annotationLine_drawnInTheAnnotationColour() {
        runInEdtAndWait {
            // GIVEN - a class with a pseudo-annotation line
            val editor = foldedEditor(loggerClassAtColumnZero)

            // WHEN - the virtual lines are synced with the collapsed folds
            VirtualLines.sync(editor)

            // THEN - the line's only segment uses the annotation key, so it is painted yellow like a real annotation
            val line = editor.inlayModel
                .getBlockElementsInRange(0, loggerClassAtColumnZero.length, VirtualLines.LineRenderer::class.java)
                .map { it.renderer }.single()
            assertEquals(
                listOf("@Log" to JavaHighlightingColors.ANNOTATION_NAME_ATTRIBUTES),
                line.line.segments,
            )
        }
    }

    @Language("JAVA")
    private val reportedBuilderClasses = """
        public class Shape {
            private String name;

            public static class Builder {
                private String name;

                public Builder name(String name) {
                    this.name = name;
                    return this;
                }
            }

            static class Corner {
                private int angle;

                static class CornerBuilder {
                    private int angle;

                    CornerBuilder angle(int angle) {
                        this.angle = angle;
                        return this;
                    }
                }
            }
        }
    """.trimIndent()

    @Test
    fun sync_classAtColumnZeroWithOnlyReportedBuilder_annotationLineAboveUntouchedDeclaration() {
        runInEdtAndWait {
            // GIVEN - a column-0 class whose only pseudo-annotation reports a hand-written builder and hides no code
            val editor = foldedEditor(reportedBuilderClasses)

            // WHEN - the virtual lines are synced with the collapsed folds
            VirtualLines.sync(editor)

            // THEN - `@HasBuilder(Builder)` has its own line in the annotation colour, the class line reads as written
            assertEquals(
                """
                [@HasBuilder(Builder)]
                public class Shape {
                """.trimIndent(),
                dump(editor).lines().take(2).joinToString("\n"),
                { foldsAndLines(editor) },
            )
            assertEquals(
                listOf("@HasBuilder(Builder)" to JavaHighlightingColors.ANNOTATION_NAME_ATTRIBUTES),
                annotationLineAbove(editor, "public class Shape").line.segments,
            )
            assertDeclarationLineReadsAsWritten(editor, "public class Shape")
        }
    }

    @Test
    fun sync_nestedClassWithOnlyReportedBuilder_annotationLineAtTheClassIndent() {
        runInEdtAndWait {
            // GIVEN - a nested class whose only pseudo-annotation reports a hand-written builder and hides no code
            val editor = foldedEditor(reportedBuilderClasses)

            // WHEN - the virtual lines are synced with the collapsed folds
            VirtualLines.sync(editor)

            // THEN - the line sits above `static class Corner` at its indent, the class line reads as written
            val annotationLine = annotationLineAbove(editor, "static class Corner")
            assertEquals(listOf("@HasBuilder" to JavaHighlightingColors.ANNOTATION_NAME_ATTRIBUTES), annotationLine.line.segments)
            assertEquals(4, annotationLine.column)
            assertDeclarationLineReadsAsWritten(editor, "static class Corner")
        }
    }

    @Test
    fun paint_classWithOnlyReportedBuilder_blankAfterKeywordHasNoFoldedTextBox() {
        runInEdtAndWait {
            // GIVEN - the column-0 class with a reported builder
            val editor = foldedEditor(reportedBuilderClasses)
            VirtualLines.sync(editor)
            val blankAfterPublic = reportedBuilderClasses.indexOf("public class Shape") + "public".length

            // WHEN - the editor is painted
            val image = render(editor)

            // THEN - the blank between `public` and `class` looks like the plain blank between `class` and `Shape`
            fun pixels(offset: Int): Set<Int> {
                val start = editor.offsetToXY(offset)
                val end = editor.offsetToXY(offset + 1)
                return (start.x until end.x).flatMap { x ->
                    (start.y until start.y + editor.lineHeight).map { y -> image.getRGB(x, y) and 0xffffff }
                }.toSet()
            }
            val blankAfterClass = blankAfterPublic + " class".length
            assertEquals(
                pixels(blankAfterClass).map(Integer::toHexString),
                pixels(blankAfterPublic).map(Integer::toHexString),
                "the blank under the carrier fold is painted differently from a plain blank",
            )
        }
    }

    @Test
    fun openFile_classWithOnlyReportedBuilder_carrierFoldStaysExpanded() {
        // GIVEN - the column-0 class with a reported builder, not yet folded
        val editor = unfoldedEditor(reportedBuilderClasses)

        // WHEN - the editor does its fold passes and collapses the plugin folds that appeared in them
        runInEdtAndWait {
            CodeFoldingManager.getInstance(fixture.project).updateFoldRegions(editor)
            PlatformTestUtil.dispatchAllInvocationEventsInIdeEventQueue()
        }

        // THEN - the carrier fold after `public` stays expanded, so it draws no folded-text box
        runInEdtAndWait { assertCarrierExpanded(editor, "public class Shape") }
    }

    @Test
    fun collapseAllPluginFolds_classWithOnlyReportedBuilder_carrierFoldStaysExpanded() {
        runInEdtAndWait {
            // GIVEN - the column-0 class with a reported builder, folded
            val editor = foldedEditor(reportedBuilderClasses)

            // WHEN - every plugin fold is collapsed at once
            FoldingService.get().fold(editor, true)

            // THEN - the carrier fold after `public` stays expanded
            assertCarrierExpanded(editor, "public class Shape")
        }
    }

    @Language("JAVA")
    private val fieldAnnotationClass = """
        class Order {
            private String id;
            private String note;

            public String getId() {
                return id;
            }
        }
    """.trimIndent()

    @Test
    fun sync_fieldLevelAnnotation_stayInlineWithNoVirtualLine() {
        runInEdtAndWait {
            // GIVEN - a class where only one field has a getter, so `@Getter` belongs to that field
            val editor = foldedEditor(fieldAnnotationClass)

            // WHEN - the virtual lines are synced with the collapsed folds
            VirtualLines.sync(editor)

            // THEN - the annotation is an inline placeholder at the field, and no line is added anywhere
            assertTrue(
                editor.foldingModel.allFoldRegions.any { !it.isExpanded && it.placeholderText.contains("@Getter") },
                "no inline @Getter: " + editor.foldingModel.allFoldRegions.joinToString { "${it.textRange}/${it.placeholderText}" },
            )
            assertEquals(fieldAnnotationClass, dump(editor))
        }
    }

    private fun assertNoPlaceholderInFrontOfDeclaration(editor: Editor, declaration: String) {
        val declarationStart = editor.document.text.indexOf(declaration)
        val inFront = editor.foldingModel.allFoldRegions.filter {
            !it.isExpanded && it.startOffset <= declarationStart && it.endOffset > declarationStart - 2 && it.placeholderText.isNotEmpty()
        }
        assertTrue(inFront.isEmpty(), "placeholder at the declaration: " + inFront.joinToString { "${it.textRange}/${it.placeholderText}" })
    }

    private fun annotationLineAbove(editor: Editor, declaration: String): VirtualLines.LineRenderer {
        val visualLine = editor.offsetToVisualPosition(editor.document.text.indexOf(declaration)).line
        return editor.inlayModel.getBlockElementsForVisualLine(visualLine, true)
            .mapNotNull { it.renderer as? VirtualLines.LineRenderer }
            .singleOrNull() ?: error("no single annotation line above '$declaration':\n${dump(editor)}")
    }

    /** A placeholder in front of the keyword, or one that swallows a letter of it, changes what the line shows. */
    private fun assertDeclarationLineReadsAsWritten(editor: Editor, declaration: String) {
        val document = editor.document
        val line = document.getLineNumber(document.text.indexOf(declaration))
        val lineStart = document.getLineStartOffset(line)
        val lineEnd = document.getLineEndOffset(line)
        val changingText = editor.foldingModel.allFoldRegions.filter {
            !it.isExpanded && it.startOffset >= lineStart && it.endOffset <= lineEnd &&
                it.placeholderText != document.getText(it.textRange)
        }
        assertTrue(
            changingText.isEmpty(),
            "declaration line shows other text than written: " + changingText.joinToString { "${it.textRange}/'${it.placeholderText}'" },
        )
    }

    private fun assertCarrierExpanded(editor: Editor, declaration: String) {
        val blankAfterKeyword = editor.document.text.indexOf(declaration) + declaration.substringBefore(' ').length
        val carrier = editor.foldingModel.allFoldRegions
            .singleOrNull { it.startOffset == blankAfterKeyword && it.endOffset == blankAfterKeyword + 1 }
        assertTrue(carrier?.isExpanded == true, "carrier fold missing or collapsed:\n${foldsAndLines(editor)}")
    }

    private fun foldsAndLines(editor: Editor): String {
        val document = editor.document
        val folds = editor.foldingModel.allFoldRegions.joinToString("\n") {
            "fold ${it.textRange} '${document.getText(it.textRange)}' -> '${it.placeholderText}' expanded=${it.isExpanded} group=${it.group}"
        }
        val lines = editor.inlayModel.getBlockElementsInRange(0, document.textLength, VirtualLines.LineRenderer::class.java)
            .joinToString("\n") { "line at ${it.offset} above=${it.renderer.above}: ${it.renderer.line.segments}" }
        return "$folds\n$lines"
    }

    private fun render(editor: Editor): BufferedImage {
        val image = BufferedImage(900, 400, BufferedImage.TYPE_INT_RGB)
        val graphics = image.createGraphics()
        editor.contentComponent.setSize(image.width, image.height)
        editor.contentComponent.paint(graphics)
        graphics.dispose()
        return image
    }

    private fun foldedEditor(text: String): Editor {
        val editor = unfoldedEditor(text)
        EditorTestUtil.buildInitialFoldingsInBackground(editor)
        return editor
    }

    private fun unfoldedEditor(text: String): Editor {
        assignState(state::lombok)
        MethodCallFactory.initialize(TestDynamicDataProvider())
        fixture.configureByText("Shop.java", text)
        return fixture.editor
    }

    /** The document with the virtual lines above a line as `[text]` lines. */
    private fun dump(editor: Editor): String {
        val document = editor.document
        val inlays = editor.inlayModel
        return (0 until document.lineCount).joinToString("\n") { line ->
            val start = document.getLineStartOffset(line)
            val end = document.getLineEndOffset(line)
            val visualLine = editor.offsetToVisualPosition(start).line
            val above = inlays.getBlockElementsForVisualLine(visualLine, true).mapNotNull { it.renderer as? VirtualLines.LineRenderer }
            (above.map { "[${it.line.segments.joinToString("") { segment -> segment.first }}]" } +
                document.charsSequence.subSequence(start, end).toString()).joinToString("\n")
        }
    }
}

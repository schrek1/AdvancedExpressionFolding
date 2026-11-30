package com.intellij.advancedExpressionFolding.inlay

import com.intellij.advancedExpressionFolding.folding.BaseTest
import com.intellij.advancedExpressionFolding.folding.util.TestDynamicDataProvider
import com.intellij.advancedExpressionFolding.processor.methodcall.MethodCallFactory
import com.intellij.ide.highlighter.JavaHighlightingColors
import com.intellij.openapi.editor.Editor
import com.intellij.testFramework.EditorTestUtil
import com.intellij.testFramework.runInEdtAndWait
import org.intellij.lang.annotations.Language
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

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

    private fun foldedEditor(text: String): Editor {
        assignState(state::lombok)
        MethodCallFactory.initialize(TestDynamicDataProvider())
        fixture.configureByText("Shop.java", text)
        val editor = fixture.editor
        EditorTestUtil.buildInitialFoldingsInBackground(editor)
        return editor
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

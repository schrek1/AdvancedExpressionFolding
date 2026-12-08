package com.intellij.advancedExpressionFolding.unit

import com.intellij.advancedExpressionFolding.folding.base.folding.FoldingFeatureTestCase
import com.intellij.advancedExpressionFolding.isAdvancedExpressionFoldingGroup
import com.intellij.codeInsight.folding.CodeFoldingManager
import com.intellij.openapi.editor.FoldRegion
import com.intellij.testFramework.PlatformTestUtil
import com.intellij.testFramework.runInEdtAndWait
import org.intellij.lang.annotations.Language
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test

/**
 * A spread `*.accessor()` is two folds: `.map` to `*.accessor` and the hidden method reference between the real
 * parentheses. They share one fold group, so a click into the spread reveals the whole `.map(Type::accessor)`.
 */
class SpreadFoldGroupTest : FoldingFeatureTestCase() {

    @Language("JAVA")
    private val source = """
        import java.util.List;

        class Shop {
            List<Long> customers(List<Order> orders) {
                return orders.stream().map(Order::getCustomerId).toList();
            }

            List<Long> items(List<Order> orders) {
                return orders.stream().flatMap(Order::getItemIds).toList();
            }

            record Order(Long customerId, List<Long> itemIds) {
                Long getCustomerId() { return customerId; }
                java.util.stream.Stream<Long> getItemIds() { return itemIds.stream(); }
            }
        }
    """.trimIndent()

    @Test
    fun open_streamMap_foldsMapAndMethodReferenceInOneGroup() {
        // GIVEN - a map spread and a flatMap spread, both folded
        // WHEN - the file opens
        open()

        // THEN - each spread's two folds share one group
        assertEquals("*.customerId", singleGroupOfSpreadAt("Order::getCustomerId").first)
        assertEquals("**.itemIds", singleGroupOfSpreadAt("Order::getItemIds").first)
    }

    private fun open() {
        assignState(state::streamSpread)
        rebuildMethodCallFactory()
        fixture.configureByText("Shop.java", source)
        runInEdtAndWait {
            CodeFoldingManager.getInstance(fixture.project).updateFoldRegions(fixture.editor)
            PlatformTestUtil.dispatchAllInvocationEventsInIdeEventQueue()
        }
    }

    /** The spread's placeholder and its fold group, failing unless exactly two plugin folds around [reference] share it. */
    private fun singleGroupOfSpreadAt(reference: String): Pair<String, Any> {
        var spread = emptyList<FoldRegion>()
        runInEdtAndWait {
            val text = fixture.editor.document.text
            val referenceEnd = text.indexOf(reference) + reference.length
            val spreadStart = text.lastIndexOf(".stream()", referenceEnd) + ".stream()".length
            spread = fixture.editor.foldingModel.allFoldRegions.filter { region ->
                region.isAdvancedExpressionFoldingGroup && region.startOffset >= spreadStart && region.endOffset <= referenceEnd
            }
        }
        assertEquals(2, spread.size, spread.joinToString { region -> "'${region.placeholderText}'" })
        val group = spread.mapNotNull(FoldRegion::getGroup).distinct()
        assertNotNull(group.singleOrNull(), "spread folds must share one group, got ${group.size}")
        return spread.first { region -> region.placeholderText != "" }.placeholderText to group.single()
    }
}

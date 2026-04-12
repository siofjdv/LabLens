package edu.illinois.cs.cs124.ay2026.project

import edu.illinois.cs.cs124.ay2026.project.db.SavedItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BatchDeleteTest {

    private fun item(id: String) = SavedItem(
        id = id,
        title = "Title $id",
        authors = "Author",
        abstractText = "",
        publicationDate = "2024-01-01",
        source = "arXiv",
        url = "https://example.com/$id"
    )

    // ---- toggleSelection ----

    @Test
    fun toggleSelectionAddsIdWhenNotSelected() {
        val result = toggleSelection(emptySet(), "a")
        assertTrue("a" in result)
    }

    @Test
    fun toggleSelectionRemovesIdWhenAlreadySelected() {
        val result = toggleSelection(setOf("a"), "a")
        assertFalse("a" in result)
    }

    @Test
    fun toggleSelectionPreservesOtherIds() {
        val result = toggleSelection(setOf("a", "b"), "a")
        assertTrue("b" in result)
        assertFalse("a" in result)
    }

    @Test
    fun toggleSelectionAddsToNonEmptySet() {
        val result = toggleSelection(setOf("a"), "b")
        assertTrue("a" in result)
        assertTrue("b" in result)
    }

    @Test
    fun toggleSelectionReturnsNewSet() {
        val original = setOf("a")
        val result = toggleSelection(original, "b")
        assertEquals(1, original.size) // original unchanged
        assertEquals(2, result.size)
    }

    // ---- applyBatchDelete ----

    @Test
    fun applyBatchDeleteEmptySelectionReturnsAllItems() {
        val items = listOf(item("a"), item("b"), item("c"))
        assertEquals(items, applyBatchDelete(items, emptySet()))
    }

    @Test
    fun applyBatchDeleteRemovesSingleSelectedItem() {
        val a = item("a")
        val b = item("b")
        val result = applyBatchDelete(listOf(a, b), setOf("a"))
        assertEquals(listOf(b), result)
    }

    @Test
    fun applyBatchDeleteRemovesMultipleSelectedItems() {
        val items = listOf(item("a"), item("b"), item("c"))
        val result = applyBatchDelete(items, setOf("a", "c"))
        assertEquals(1, result.size)
        assertEquals("b", result[0].id)
    }

    @Test
    fun applyBatchDeleteAllSelectedReturnsEmpty() {
        val items = listOf(item("a"), item("b"))
        assertTrue(applyBatchDelete(items, setOf("a", "b")).isEmpty())
    }

    @Test
    fun applyBatchDeleteEmptyListReturnsEmpty() {
        assertTrue(applyBatchDelete(emptyList(), setOf("a")).isEmpty())
    }

    @Test
    fun applyBatchDeleteIgnoresIdNotInList() {
        val items = listOf(item("a"), item("b"))
        val result = applyBatchDelete(items, setOf("z"))
        assertEquals(items, result)
    }

    @Test
    fun applyBatchDeletePreservesOrder() {
        val items = listOf(item("a"), item("b"), item("c"), item("d"))
        val result = applyBatchDelete(items, setOf("b"))
        assertEquals(listOf("a", "c", "d"), result.map { it.id })
    }
}

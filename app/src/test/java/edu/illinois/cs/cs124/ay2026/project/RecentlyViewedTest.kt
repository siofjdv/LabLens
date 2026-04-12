package edu.illinois.cs.cs124.ay2026.project

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecentlyViewedTest {

    private fun item(id: String, title: String = "Title $id") = RecentlyViewedItem(
        id = id,
        title = title,
        authors = "Author",
        abstractText = "Abstract",
        publicationDate = "2024-01-01",
        source = "arXiv",
        url = "https://example.com/$id"
    )

    // ---- addToRecentlyViewed ----

    @Test
    fun addToEmptyHistoryReturnsSingleItem() {
        val result = addToRecentlyViewed(emptyList(), item("a"))
        assertEquals(1, result.size)
        assertEquals("a", result[0].id)
    }

    @Test
    fun addedItemAppearsFirst() {
        val existing = listOf(item("a"), item("b"))
        val result = addToRecentlyViewed(existing, item("c"))
        assertEquals("c", result[0].id)
    }

    @Test
    fun previousItemsPreservedInOrder() {
        val existing = listOf(item("a"), item("b"))
        val result = addToRecentlyViewed(existing, item("c"))
        assertEquals("a", result[1].id)
        assertEquals("b", result[2].id)
    }

    @Test
    fun duplicateIdMovesToFront() {
        val existing = listOf(item("a"), item("b"), item("c"))
        val result = addToRecentlyViewed(existing, item("b"))
        assertEquals("b", result[0].id)
    }

    @Test
    fun duplicateRemovedFromOriginalPosition() {
        val existing = listOf(item("a"), item("b"), item("c"))
        val result = addToRecentlyViewed(existing, item("b"))
        assertEquals(3, result.size)
        assertEquals(listOf("b", "a", "c"), result.map { it.id })
    }

    @Test
    fun duplicateUpdatesItemData() {
        val existing = listOf(item("a", title = "Old Title"))
        val updated = item("a", title = "New Title")
        val result = addToRecentlyViewed(existing, updated)
        assertEquals("New Title", result[0].title)
    }

    @Test
    fun cappedAtMaxSize() {
        val existing = (1..10).map { item("item$it") }
        val result = addToRecentlyViewed(existing, item("new"))
        assertEquals(10, result.size)
    }

    @Test
    fun oldestItemDroppedWhenFull() {
        val existing = (1..10).map { item("item$it") }
        val result = addToRecentlyViewed(existing, item("new"))
        assertTrue(result.none { it.id == "item10" })
        assertEquals("new", result[0].id)
    }

    @Test
    fun customMaxSizeRespected() {
        val existing = listOf(item("a"), item("b"), item("c"))
        val result = addToRecentlyViewed(existing, item("d"), maxSize = 3)
        assertEquals(3, result.size)
        assertEquals("d", result[0].id)
        assertTrue(result.none { it.id == "c" })
    }

    @Test
    fun addingSameItemToFullListKeepsSameSize() {
        val existing = (1..10).map { item("item$it") }
        val result = addToRecentlyViewed(existing, item("item5"))
        assertEquals(10, result.size)
        assertEquals("item5", result[0].id)
    }

    @Test
    fun singleItemHistoryAddNewItemGivesTwo() {
        val result = addToRecentlyViewed(listOf(item("a")), item("b"))
        assertEquals(2, result.size)
        assertEquals("b", result[0].id)
        assertEquals("a", result[1].id)
    }

    // ---- RecentlyViewedItem fields ----

    @Test
    fun itemFieldsPreserved() {
        val original = RecentlyViewedItem(
            id = "arxiv_123",
            title = "Quantum Gravity",
            authors = "Feynman, R.",
            abstractText = "Abstract text here",
            publicationDate = "2023-06-01",
            source = "arXiv",
            url = "https://arxiv.org/abs/123"
        )
        val result = addToRecentlyViewed(emptyList(), original)
        val stored = result[0]
        assertEquals("arxiv_123", stored.id)
        assertEquals("Quantum Gravity", stored.title)
        assertEquals("Feynman, R.", stored.authors)
        assertEquals("Abstract text here", stored.abstractText)
        assertEquals("2023-06-01", stored.publicationDate)
        assertEquals("arXiv", stored.source)
        assertEquals("https://arxiv.org/abs/123", stored.url)
    }
}

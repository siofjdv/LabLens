package edu.illinois.cs.cs124.ay2026.project

import edu.illinois.cs.cs124.ay2026.project.db.SavedItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CollectionUtilsTest {

    private fun item(id: String, collection: String = "") = SavedItem(
        id = id,
        title = "Title $id",
        authors = "Author",
        abstractText = "",
        publicationDate = "2024-01-01",
        source = "arXiv",
        url = "https://example.com/$id",
        collection = collection
    )

    // ---- normalizeCollection ----

    @Test
    fun normalizeTrimsSurroundingWhitespace() {
        assertEquals("Thesis", normalizeCollection("  Thesis  "))
    }

    @Test
    fun normalizePreservesCase() {
        assertEquals("My Research", normalizeCollection("My Research"))
    }

    @Test
    fun normalizeBlankReturnsEmpty() {
        assertEquals("", normalizeCollection("   "))
    }

    @Test
    fun normalizeEmptyReturnsEmpty() {
        assertEquals("", normalizeCollection(""))
    }

    // ---- allCollections ----

    @Test
    fun allCollectionsEmptyItemsReturnsEmpty() {
        assertEquals(emptyList<String>(), allCollections(emptyList()))
    }

    @Test
    fun allCollectionsIgnoresItemsWithNoCollection() {
        val items = listOf(item("1", ""), item("2", ""))
        assertEquals(emptyList<String>(), allCollections(items))
    }

    @Test
    fun allCollectionsReturnsSortedUniqueNames() {
        val items = listOf(
            item("1", "Thesis"),
            item("2", "Papers"),
            item("3", "Thesis")
        )
        assertEquals(listOf("Papers", "Thesis"), allCollections(items))
    }

    @Test
    fun allCollectionsMixedWithAndWithoutCollection() {
        val items = listOf(item("1", "Thesis"), item("2", ""), item("3", "Papers"))
        assertEquals(listOf("Papers", "Thesis"), allCollections(items))
    }

    @Test
    fun allCollectionsSingleCollection() {
        val items = listOf(item("1", "Reading List"), item("2", "Reading List"))
        assertEquals(listOf("Reading List"), allCollections(items))
    }

    // ---- filterByCollection ----

    @Test
    fun filterByCollectionBlankReturnsAllItems() {
        val items = listOf(item("1", "Thesis"), item("2", "Papers"), item("3", ""))
        assertEquals(items, filterByCollection(items, ""))
    }

    @Test
    fun filterByCollectionEmptyListReturnsEmpty() {
        assertEquals(emptyList<SavedItem>(), filterByCollection(emptyList(), "Thesis"))
    }

    @Test
    fun filterByCollectionReturnsMatchingItems() {
        val match1 = item("1", "Thesis")
        val match2 = item("2", "Thesis")
        val noMatch = item("3", "Papers")
        val result = filterByCollection(listOf(match1, match2, noMatch), "Thesis")
        assertEquals(listOf(match1, match2), result)
    }

    @Test
    fun filterByCollectionNoMatchReturnsEmpty() {
        val items = listOf(item("1", "Thesis"), item("2", "Papers"))
        assertTrue(filterByCollection(items, "Reading List").isEmpty())
    }

    @Test
    fun filterByCollectionIsExactMatch() {
        val items = listOf(item("1", "Thesis Research"))
        assertTrue(filterByCollection(items, "Thesis").isEmpty())
    }

    @Test
    fun filterByCollectionIsCaseSensitive() {
        val items = listOf(item("1", "Thesis"))
        assertTrue(filterByCollection(items, "thesis").isEmpty())
    }

    @Test
    fun filterByCollectionExcludesUncollectedItems() {
        val inCollection = item("1", "Thesis")
        val uncollected = item("2", "")
        val result = filterByCollection(listOf(inCollection, uncollected), "Thesis")
        assertEquals(listOf(inCollection), result)
    }
}

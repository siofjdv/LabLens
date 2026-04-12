package edu.illinois.cs.cs124.ay2026.project

import edu.illinois.cs.cs124.ay2026.project.db.SavedItem
import org.junit.Assert.assertEquals
import org.junit.Test

class SavedItemSortOrderTest {

    private fun item(
        id: String,
        title: String = "Title",
        source: String = "arXiv",
        dateSaved: Long = 0L
    ) = SavedItem(
        id = id,
        title = title,
        authors = "Author",
        abstractText = "",
        publicationDate = "2024-01-01",
        source = source,
        url = "https://example.com/$id",
        dateSaved = dateSaved
    )

    // ---- DATE_SAVED_NEWEST ----

    @Test
    fun dateSavedNewestPutsRecentFirst() {
        val older = item("a", dateSaved = 1000L)
        val newer = item("b", dateSaved = 2000L)
        val sorted = SavedItemSortOrder.DATE_SAVED_NEWEST.apply(listOf(older, newer))
        assertEquals("b", sorted[0].id)
        assertEquals("a", sorted[1].id)
    }

    @Test
    fun dateSavedNewestAlreadyInOrderUnchanged() {
        val newest = item("a", dateSaved = 3000L)
        val oldest = item("b", dateSaved = 1000L)
        val sorted = SavedItemSortOrder.DATE_SAVED_NEWEST.apply(listOf(newest, oldest))
        assertEquals("a", sorted[0].id)
        assertEquals("b", sorted[1].id)
    }

    @Test
    fun dateSavedNewestOnEmptyListReturnsEmpty() {
        assertEquals(emptyList<SavedItem>(), SavedItemSortOrder.DATE_SAVED_NEWEST.apply(emptyList()))
    }

    @Test
    fun dateSavedNewestSingleItemReturnedUnchanged() {
        val single = item("x", dateSaved = 5000L)
        assertEquals(listOf(single), SavedItemSortOrder.DATE_SAVED_NEWEST.apply(listOf(single)))
    }

    @Test
    fun dateSavedNewestThreeItemsSortedCorrectly() {
        val items = listOf(
            item("mid", dateSaved = 2000L),
            item("old", dateSaved = 1000L),
            item("new", dateSaved = 3000L)
        )
        val sorted = SavedItemSortOrder.DATE_SAVED_NEWEST.apply(items)
        assertEquals(listOf("new", "mid", "old"), sorted.map { it.id })
    }

    // ---- TITLE_AZ ----

    @Test
    fun titleAzSortsAlphabetically() {
        val b = item("2", title = "Banana")
        val a = item("1", title = "Apple")
        val sorted = SavedItemSortOrder.TITLE_AZ.apply(listOf(b, a))
        assertEquals("Apple", sorted[0].title)
        assertEquals("Banana", sorted[1].title)
    }

    @Test
    fun titleAzIsCaseInsensitive() {
        val lower = item("1", title = "apple")
        val upper = item("2", title = "Banana")
        val sorted = SavedItemSortOrder.TITLE_AZ.apply(listOf(upper, lower))
        assertEquals("apple", sorted[0].title)
        assertEquals("Banana", sorted[1].title)
    }

    @Test
    fun titleAzOnEmptyListReturnsEmpty() {
        assertEquals(emptyList<SavedItem>(), SavedItemSortOrder.TITLE_AZ.apply(emptyList()))
    }

    @Test
    fun titleAzSingleItemReturnedUnchanged() {
        val single = item("x", title = "Zinc Studies")
        assertEquals(listOf(single), SavedItemSortOrder.TITLE_AZ.apply(listOf(single)))
    }

    @Test
    fun titleAzThreeItemsAllSorted() {
        val items = listOf(
            item("3", title = "Zinc"),
            item("1", title = "Alpha"),
            item("2", title = "Mango")
        )
        val sorted = SavedItemSortOrder.TITLE_AZ.apply(items)
        assertEquals(listOf("Alpha", "Mango", "Zinc"), sorted.map { it.title })
    }

    // ---- SOURCE ----

    @Test
    fun sourceSortsAlphabetically() {
        val pubmed = item("1", source = "PubMed")
        val arxiv = item("2", source = "arXiv")
        val sorted = SavedItemSortOrder.SOURCE.apply(listOf(pubmed, arxiv))
        assertEquals("arXiv", sorted[0].source)
        assertEquals("PubMed", sorted[1].source)
    }

    @Test
    fun sourceGroupsSameSourceTogether() {
        val arxiv1 = item("1", source = "arXiv")
        val pubmed = item("2", source = "PubMed")
        val arxiv2 = item("3", source = "arXiv")
        val sorted = SavedItemSortOrder.SOURCE.apply(listOf(arxiv1, pubmed, arxiv2))
        assertEquals("arXiv", sorted[0].source)
        assertEquals("arXiv", sorted[1].source)
        assertEquals("PubMed", sorted[2].source)
    }

    @Test
    fun sourceOnEmptyListReturnsEmpty() {
        assertEquals(emptyList<SavedItem>(), SavedItemSortOrder.SOURCE.apply(emptyList()))
    }

    @Test
    fun sourceSingleItemReturnedUnchanged() {
        val single = item("x", source = "PubMed")
        assertEquals(listOf(single), SavedItemSortOrder.SOURCE.apply(listOf(single)))
    }
}

package edu.illinois.cs.cs124.ay2026.project

import edu.illinois.cs.cs124.ay2026.project.db.SavedItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SearchStatsTest {

    private fun item(id: String, source: String) = SavedItem(
        id = id,
        title = "Title",
        authors = "Author",
        abstractText = "",
        publicationDate = "2024-01-01",
        source = source,
        url = "https://example.com/$id"
    )

    // ---- computeSearchStats: totalSearches ----

    @Test
    fun totalSearchesReflectsCount() {
        val stats = computeSearchStats(emptyList(), totalSearches = 7)
        assertEquals(7, stats.totalSearches)
    }

    @Test
    fun totalSearchesZero() {
        val stats = computeSearchStats(emptyList(), totalSearches = 0)
        assertEquals(0, stats.totalSearches)
    }

    // ---- computeSearchStats: totalSaved ----

    @Test
    fun totalSavedReflectsItemCount() {
        val items = listOf(item("1", "arXiv"), item("2", "PubMed"), item("3", "arXiv"))
        val stats = computeSearchStats(items, totalSearches = 0)
        assertEquals(3, stats.totalSaved)
    }

    @Test
    fun totalSavedIsZeroForEmptyList() {
        val stats = computeSearchStats(emptyList(), totalSearches = 0)
        assertEquals(0, stats.totalSaved)
    }

    // ---- computeSearchStats: mostUsedSource ----

    @Test
    fun mostUsedSourceNullWhenNoItems() {
        val stats = computeSearchStats(emptyList(), totalSearches = 0)
        assertNull(stats.mostUsedSource)
    }

    @Test
    fun mostUsedSourceSingleItem() {
        val stats = computeSearchStats(listOf(item("1", "arXiv")), totalSearches = 0)
        assertEquals("arXiv", stats.mostUsedSource)
    }

    @Test
    fun mostUsedSourcePicksDominantSource() {
        val items = listOf(
            item("1", "arXiv"),
            item("2", "PubMed"),
            item("3", "arXiv"),
            item("4", "arXiv")
        )
        val stats = computeSearchStats(items, totalSearches = 0)
        assertEquals("arXiv", stats.mostUsedSource)
    }

    @Test
    fun mostUsedSourceAllSameSource() {
        val items = listOf(item("1", "PubMed"), item("2", "PubMed"), item("3", "PubMed"))
        val stats = computeSearchStats(items, totalSearches = 0)
        assertEquals("PubMed", stats.mostUsedSource)
    }

    @Test
    fun mostUsedSourceMaterialsProject() {
        val items = listOf(
            item("1", "Materials Project"),
            item("2", "arXiv"),
            item("3", "Materials Project")
        )
        val stats = computeSearchStats(items, totalSearches = 0)
        assertEquals("Materials Project", stats.mostUsedSource)
    }

    @Test
    fun mostUsedSourceThreeSourcesTiedReturnsSomeSource() {
        val items = listOf(
            item("1", "arXiv"),
            item("2", "PubMed"),
            item("3", "Materials Project")
        )
        val stats = computeSearchStats(items, totalSearches = 0)
        // Any source is valid on a three-way tie; we just want a non-null answer
        assert(stats.mostUsedSource in setOf("arXiv", "PubMed", "Materials Project"))
    }

    @Test
    fun mostUsedSourceTwoWayTieReturnsOneOfThem() {
        val items = listOf(
            item("1", "arXiv"),
            item("2", "PubMed"),
            item("3", "arXiv"),
            item("4", "PubMed")
        )
        val stats = computeSearchStats(items, totalSearches = 0)
        assert(stats.mostUsedSource in setOf("arXiv", "PubMed"))
    }
}

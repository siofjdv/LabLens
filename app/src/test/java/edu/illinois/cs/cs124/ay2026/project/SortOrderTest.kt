package edu.illinois.cs.cs124.ay2026.project

import edu.illinois.cs.cs124.ay2026.project.model.SearchResult
import org.junit.Assert.assertEquals
import org.junit.Test

class SortOrderTest {

    private fun result(source: SearchResult.Source, date: String, id: String = "${source.name}_$date") =
        SearchResult(id, "Title", "Author", "Abstract", date, "https://example.com", source)

    // ---- RELEVANCE ----

    @Test
    fun relevancePreservesInputOrder() {
        val results = listOf(
            result(SearchResult.Source.PUBMED, "2021 Jan", "p"),
            result(SearchResult.Source.ARXIV, "2024-06-15", "a"),
            result(SearchResult.Source.MATERIALS_PROJECT, "", "m"),
        )
        assertEquals(results, SortOrder.RELEVANCE.apply(results))
    }

    @Test
    fun relevanceOnEmptyListReturnsEmpty() {
        assertEquals(emptyList<SearchResult>(), SortOrder.RELEVANCE.apply(emptyList()))
    }

    // ---- DATE_NEWEST ----

    @Test
    fun dateNewestPutsNewerArxivFirst() {
        val older = result(SearchResult.Source.ARXIV, "2022-01-01", "old")
        val newer = result(SearchResult.Source.ARXIV, "2024-06-15", "new")
        val sorted = SortOrder.DATE_NEWEST.apply(listOf(older, newer))
        assertEquals("new", sorted[0].id)
        assertEquals("old", sorted[1].id)
    }

    @Test
    fun dateNewestPutsNewerPubMedFirst() {
        val older = result(SearchResult.Source.PUBMED, "2021 Mar", "old")
        val newer = result(SearchResult.Source.PUBMED, "2023 Nov", "new")
        val sorted = SortOrder.DATE_NEWEST.apply(listOf(older, newer))
        assertEquals("new", sorted[0].id)
        assertEquals("old", sorted[1].id)
    }

    @Test
    fun dateNewestComparesArxivAndPubMedCorrectly() {
        // Both formats start with YYYY so lexicographic ordering is year-correct
        val arxiv2022 = result(SearchResult.Source.ARXIV, "2022-06-15", "arxiv")
        val pubmed2023 = result(SearchResult.Source.PUBMED, "2023 Jan", "pubmed")
        val sorted = SortOrder.DATE_NEWEST.apply(listOf(arxiv2022, pubmed2023))
        assertEquals("pubmed", sorted[0].id)
        assertEquals("arxiv", sorted[1].id)
    }

    @Test
    fun dateNewestEmptyDateSortsLast() {
        val withDate = result(SearchResult.Source.ARXIV, "2023-01-01", "dated")
        val noDate = result(SearchResult.Source.MATERIALS_PROJECT, "", "undated")
        val sorted = SortOrder.DATE_NEWEST.apply(listOf(noDate, withDate))
        assertEquals("dated", sorted[0].id)
        assertEquals("undated", sorted[1].id)
    }

    @Test
    fun dateNewestAllEmptyDatesReturnsSameSize() {
        val r1 = result(SearchResult.Source.MATERIALS_PROJECT, "", "r1")
        val r2 = result(SearchResult.Source.MATERIALS_PROJECT, "", "r2")
        assertEquals(2, SortOrder.DATE_NEWEST.apply(listOf(r1, r2)).size)
    }

    @Test
    fun dateNewestSingleItemReturnedUnchanged() {
        val r = result(SearchResult.Source.ARXIV, "2024-01-01")
        assertEquals(listOf(r), SortOrder.DATE_NEWEST.apply(listOf(r)))
    }

    @Test
    fun dateNewestOnEmptyListReturnsEmpty() {
        assertEquals(emptyList<SearchResult>(), SortOrder.DATE_NEWEST.apply(emptyList()))
    }

    // ---- BY_SOURCE ----

    @Test
    fun bySourceOrdersArxivThenPubMedThenMaterials() {
        val materials = result(SearchResult.Source.MATERIALS_PROJECT, "")
        val pubmed = result(SearchResult.Source.PUBMED, "2022 Jan")
        val arxiv = result(SearchResult.Source.ARXIV, "2023-01-01")
        val sorted = SortOrder.BY_SOURCE.apply(listOf(materials, pubmed, arxiv))
        assertEquals(SearchResult.Source.ARXIV, sorted[0].source)
        assertEquals(SearchResult.Source.PUBMED, sorted[1].source)
        assertEquals(SearchResult.Source.MATERIALS_PROJECT, sorted[2].source)
    }

    @Test
    fun bySourceGroupsSameSourceTogether() {
        val arxiv1 = result(SearchResult.Source.ARXIV, "2023-01-01", "a1")
        val pubmed = result(SearchResult.Source.PUBMED, "2022 Jan", "p1")
        val arxiv2 = result(SearchResult.Source.ARXIV, "2024-06-15", "a2")
        val sorted = SortOrder.BY_SOURCE.apply(listOf(arxiv1, pubmed, arxiv2))
        assertEquals(SearchResult.Source.ARXIV, sorted[0].source)
        assertEquals(SearchResult.Source.ARXIV, sorted[1].source)
        assertEquals(SearchResult.Source.PUBMED, sorted[2].source)
    }

    @Test
    fun bySourceOnEmptyListReturnsEmpty() {
        assertEquals(emptyList<SearchResult>(), SortOrder.BY_SOURCE.apply(emptyList()))
    }

    @Test
    fun bySourceSingleItemReturnedUnchanged() {
        val r = result(SearchResult.Source.PUBMED, "2022 Jan")
        assertEquals(listOf(r), SortOrder.BY_SOURCE.apply(listOf(r)))
    }
}

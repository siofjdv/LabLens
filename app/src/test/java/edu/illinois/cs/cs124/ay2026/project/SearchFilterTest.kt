package edu.illinois.cs.cs124.ay2026.project

import edu.illinois.cs.cs124.ay2026.project.model.SearchResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchFilterTest {

    // ---- helpers ----

    private fun result(source: SearchResult.Source, date: String = "") =
        SearchResult("id_${source.name}", "Title", "Author", "Abstract", date, "https://example.com", source)

    private val arxiv2023 = result(SearchResult.Source.ARXIV, "2023-06-15")
    private val pubmed2021 = result(SearchResult.Source.PUBMED, "2021 Mar")
    private val materials = result(SearchResult.Source.MATERIALS_PROJECT, "")
    private val all = listOf(arxiv2023, pubmed2021, materials)

    // ---- empty filter ----

    @Test
    fun emptyFilterPassesAllResults() {
        assertEquals(all, SearchFilter().apply(all))
    }

    @Test
    fun emptyFilterOnEmptyListReturnsEmpty() {
        assertEquals(emptyList<SearchResult>(), SearchFilter().apply(emptyList()))
    }

    @Test
    fun isActiveReturnsFalseForEmptyFilter() {
        assertFalse(SearchFilter().isActive())
    }

    // ---- source filter ----

    @Test
    fun sourceFilterKeepsOnlyMatchingSource() {
        val filter = SearchFilter(sources = setOf(SearchResult.Source.ARXIV))
        assertEquals(listOf(arxiv2023), filter.apply(all))
    }

    @Test
    fun sourceFilterWithMultipleSources() {
        val filter = SearchFilter(sources = setOf(SearchResult.Source.ARXIV, SearchResult.Source.PUBMED))
        assertEquals(listOf(arxiv2023, pubmed2021), filter.apply(all))
    }

    @Test
    fun sourceFilterExcludesNonMatchingSources() {
        val filter = SearchFilter(sources = setOf(SearchResult.Source.MATERIALS_PROJECT))
        val result = filter.apply(all)
        assertFalse(arxiv2023 in result)
        assertFalse(pubmed2021 in result)
        assertTrue(materials in result)
    }

    @Test
    fun sourceFilterNoMatchReturnsEmpty() {
        val filter = SearchFilter(sources = setOf(SearchResult.Source.ARXIV))
        assertEquals(emptyList<SearchResult>(), filter.apply(listOf(pubmed2021, materials)))
    }

    @Test
    fun isActiveReturnsTrueWithSourceFilter() {
        assertTrue(SearchFilter(sources = setOf(SearchResult.Source.ARXIV)).isActive())
    }

    // ---- year filters ----

    @Test
    fun yearFromExcludesOlderResults() {
        val filter = SearchFilter(yearFrom = 2022)
        val result = filter.apply(all)
        assertTrue(arxiv2023 in result)     // 2023 >= 2022
        assertFalse(pubmed2021 in result)   // 2021 < 2022
    }

    @Test
    fun yearToExcludesNewerResults() {
        val filter = SearchFilter(yearTo = 2022)
        val result = filter.apply(all)
        assertFalse(arxiv2023 in result)    // 2023 > 2022
        assertTrue(pubmed2021 in result)    // 2021 <= 2022
    }

    @Test
    fun yearRangeKeepsResultsWithinBounds() {
        val filter = SearchFilter(yearFrom = 2020, yearTo = 2022)
        val result = filter.apply(all)
        assertFalse(arxiv2023 in result)    // 2023 out of range
        assertTrue(pubmed2021 in result)    // 2021 in range
    }

    @Test
    fun yearFromInclusiveBoundary() {
        val filter = SearchFilter(yearFrom = 2023)
        assertTrue(arxiv2023 in filter.apply(all))
    }

    @Test
    fun yearToInclusiveBoundary() {
        val filter = SearchFilter(yearTo = 2021)
        assertTrue(pubmed2021 in filter.apply(all))
    }

    @Test
    fun resultWithEmptyDateAlwaysIncludedWhenYearFilterActive() {
        val filter = SearchFilter(yearFrom = 2020, yearTo = 2022)
        // Materials Project has empty date — include rather than exclude
        assertTrue(materials in filter.apply(all))
    }

    @Test
    fun resultWithUnparseableDateIsIncluded() {
        val badDate = result(SearchResult.Source.ARXIV, "unknown-date")
        val filter = SearchFilter(yearFrom = 2020, yearTo = 2022)
        assertTrue(badDate in filter.apply(listOf(badDate)))
    }

    @Test
    fun isActiveReturnsTrueWithYearFrom() {
        assertTrue(SearchFilter(yearFrom = 2020).isActive())
    }

    @Test
    fun isActiveReturnsTrueWithYearTo() {
        assertTrue(SearchFilter(yearTo = 2024).isActive())
    }

    // ---- combined filters ----

    @Test
    fun sourceAndYearFromCombined() {
        val filter = SearchFilter(
            sources = setOf(SearchResult.Source.PUBMED),
            yearFrom = 2020
        )
        val result = filter.apply(all)
        assertEquals(listOf(pubmed2021), result)
    }

    @Test
    fun sourceAndYearToCombined() {
        val filter = SearchFilter(
            sources = setOf(SearchResult.Source.ARXIV),
            yearTo = 2022
        )
        // arXiv 2023 is excluded by yearTo
        assertEquals(emptyList<SearchResult>(), filter.apply(all))
    }
}

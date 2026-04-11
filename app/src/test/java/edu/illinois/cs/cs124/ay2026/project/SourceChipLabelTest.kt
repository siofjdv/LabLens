package edu.illinois.cs.cs124.ay2026.project

import edu.illinois.cs.cs124.ay2026.project.model.SearchResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SourceChipLabelTest {

    private fun result(source: SearchResult.Source, id: String = source.name) =
        SearchResult(id, "Title", "Author", "Abstract", "2024-01-01", "https://example.com", source)

    private val mixed = listOf(
        result(SearchResult.Source.ARXIV, "a1"),
        result(SearchResult.Source.ARXIV, "a2"),
        result(SearchResult.Source.ARXIV, "a3"),
        result(SearchResult.Source.PUBMED, "p1"),
        result(SearchResult.Source.PUBMED, "p2"),
        result(SearchResult.Source.MATERIALS_PROJECT, "m1")
    )

    // ---- count is shown when results are loaded ----

    @Test
    fun arxivLabelShowsCount() {
        assertEquals("arXiv (3)", sourceChipLabel(SearchResult.Source.ARXIV, mixed))
    }

    @Test
    fun pubmedLabelShowsCount() {
        assertEquals("PubMed (2)", sourceChipLabel(SearchResult.Source.PUBMED, mixed))
    }

    @Test
    fun materialsLabelShowsCount() {
        assertEquals("Materials Project (1)", sourceChipLabel(SearchResult.Source.MATERIALS_PROJECT, mixed))
    }

    @Test
    fun zeroCountIsShownWhenSourceAbsent() {
        val arxivOnly = listOf(result(SearchResult.Source.ARXIV))
        assertEquals("PubMed (0)", sourceChipLabel(SearchResult.Source.PUBMED, arxivOnly))
    }

    // ---- plain label when no results yet (loading state) ----

    @Test
    fun emptyListReturnsPlainArxivLabel() {
        assertEquals("arXiv", sourceChipLabel(SearchResult.Source.ARXIV, emptyList()))
    }

    @Test
    fun emptyListReturnsPlainPubmedLabel() {
        assertEquals("PubMed", sourceChipLabel(SearchResult.Source.PUBMED, emptyList()))
    }

    @Test
    fun emptyListReturnsPlainMaterialsLabel() {
        assertEquals("Materials Project", sourceChipLabel(SearchResult.Source.MATERIALS_PROJECT, emptyList()))
    }

    // ---- label format ----

    @Test
    fun labelContainsDisplayName() {
        assertTrue(sourceChipLabel(SearchResult.Source.ARXIV, mixed).startsWith("arXiv"))
    }

    @Test
    fun labelContainsCountInParentheses() {
        val label = sourceChipLabel(SearchResult.Source.ARXIV, mixed)
        assertTrue(label.contains("(3)"))
    }

    @Test
    fun labelDoesNotContainEnumName() {
        // Should show "arXiv", not "ARXIV"
        assertFalse(sourceChipLabel(SearchResult.Source.ARXIV, mixed).contains("ARXIV"))
        assertFalse(sourceChipLabel(SearchResult.Source.PUBMED, mixed).contains("PUBMED"))
        assertFalse(sourceChipLabel(SearchResult.Source.MATERIALS_PROJECT, mixed).contains("MATERIALS_PROJECT"))
    }

    // ---- single-source result list ----

    @Test
    fun singleResultCountsCorrectly() {
        val one = listOf(result(SearchResult.Source.ARXIV))
        assertEquals("arXiv (1)", sourceChipLabel(SearchResult.Source.ARXIV, one))
    }

    @Test
    fun largeCountFormatsCorrectly() {
        val many = List(25) { result(SearchResult.Source.PUBMED, "p$it") }
        assertEquals("PubMed (25)", sourceChipLabel(SearchResult.Source.PUBMED, many))
    }
}

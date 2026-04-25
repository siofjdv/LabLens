package edu.illinois.cs.cs124.ay2026.project

import edu.illinois.cs.cs124.ay2026.project.model.SearchResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchResultPreviewTest {

    private fun makeResult(
        id: String = "test-1",
        title: String = "Test Title",
        authors: String = "Smith J, Jones A",
        abstractText: String = "This is the abstract.",
        publicationDate: String = "2024-01",
        source: SearchResult.Source = SearchResult.Source.ARXIV
    ) = SearchResult(id, title, authors, abstractText, publicationDate, "https://example.com", source)

    // ---- basic field mapping ----

    @Test
    fun titleIsCopiedFromResult() {
        val preview = buildPreview(makeResult(title = "Quantum Computing Review"))
        assertEquals("Quantum Computing Review", preview.title)
    }

    @Test
    fun sourceMatchesSourceLabel() {
        val preview = buildPreview(makeResult(source = SearchResult.Source.PUBMED))
        assertEquals("PubMed", preview.source)
    }

    @Test
    fun authorsAreCopiedFromResult() {
        val preview = buildPreview(makeResult(authors = "Doe J, Roe A"))
        assertEquals("Doe J, Roe A", preview.authors)
    }

    @Test
    fun dateIsCopiedFromResult() {
        val preview = buildPreview(makeResult(publicationDate = "2023-11"))
        assertEquals("2023-11", preview.date)
    }

    // ---- abstract summary ----

    @Test
    fun shortAbstractIsReturnedInFull() {
        val text = "Short abstract."
        val preview = buildPreview(makeResult(abstractText = text))
        assertEquals(summarizeAbstract(text), preview.abstractSummary)
    }

    @Test
    fun longAbstractIsSummarized() {
        val sentences = (1..10).map { "Sentence $it about science and research and results." }
        val text = sentences.joinToString(" ")
        val preview = buildPreview(makeResult(abstractText = text))
        assertEquals(summarizeAbstract(text), preview.abstractSummary)
        assertTrue(
            "Summary should be shorter than full text",
            preview.abstractSummary.length < text.length
        )
    }

    @Test
    fun emptyAbstractProducesEmptySummary() {
        val preview = buildPreview(makeResult(abstractText = ""))
        assertEquals("", preview.abstractSummary)
    }

    // ---- reading time ----

    @Test
    fun readingTimeMatchesEstimate() {
        val text = "This is an abstract with some words in it."
        val preview = buildPreview(makeResult(abstractText = text))
        assertEquals(estimateReadingTime(text), preview.readingTime)
    }

    @Test
    fun emptyAbstractProducesEmptyReadingTime() {
        val preview = buildPreview(makeResult(abstractText = ""))
        assertEquals("", preview.readingTime)
    }

    // ---- source labels for all sources ----

    @Test
    fun arxivSourceLabel() {
        val preview = buildPreview(makeResult(source = SearchResult.Source.ARXIV))
        assertEquals("arXiv", preview.source)
    }

    @Test
    fun materialsProjectSourceLabel() {
        val preview = buildPreview(makeResult(source = SearchResult.Source.MATERIALS_PROJECT))
        assertEquals("Materials Project", preview.source)
    }
}

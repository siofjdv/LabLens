package edu.illinois.cs.cs124.ay2026.project

import edu.illinois.cs.cs124.ay2026.project.model.SearchResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SharePayloadTest {

    private fun makeResult(
        title: String = "Test Paper",
        authors: String = "Smith J",
        date: String = "2024-01",
        source: SearchResult.Source = SearchResult.Source.ARXIV,
        url: String = "https://arxiv.org/abs/1234.5678"
    ) = SearchResult("id-1", title, authors, "Abstract.", date, url, source)

    // ---- subject is always the title ----

    @Test
    fun subjectIsTitle() {
        val result = makeResult(title = "Quantum Computing Review")
        assertEquals("Quantum Computing Review", buildSharePayload(result).subject)
    }

    @Test
    fun subjectIsExactTitleNoExtraWhitespace() {
        val result = makeResult(title = "  My Title  ")
        assertEquals("  My Title  ", buildSharePayload(result).subject)
    }

    // ---- text when URL is present ----

    @Test
    fun textContainsTitleWhenUrlPresent() {
        val result = makeResult(title = "Neural Networks", url = "https://arxiv.org/abs/1")
        assertTrue(buildSharePayload(result).text.contains("Neural Networks"))
    }

    @Test
    fun textContainsUrlWhenUrlPresent() {
        val result = makeResult(url = "https://arxiv.org/abs/9876.5432")
        assertTrue(buildSharePayload(result).text.contains("https://arxiv.org/abs/9876.5432"))
    }

    @Test
    fun textFormatIsTitleNewlineUrl() {
        val result = makeResult(title = "My Paper", url = "https://example.com/paper")
        assertEquals("My Paper\nhttps://example.com/paper", buildSharePayload(result).text)
    }

    @Test
    fun urlAppearsOnSeparateLineFromTitle() {
        val result = makeResult(title = "Title", url = "https://example.com")
        val lines = buildSharePayload(result).text.lines()
        assertEquals(2, lines.size)
        assertEquals("Title", lines[0])
        assertEquals("https://example.com", lines[1])
    }

    // ---- text when URL is empty ----

    @Test
    fun textIsTitleAloneWhenNoUrl() {
        val result = makeResult(title = "No URL Paper", url = "")
        assertEquals("No URL Paper", buildSharePayload(result).text)
    }

    @Test
    fun textDoesNotContainNewlineWhenNoUrl() {
        val result = makeResult(url = "")
        assertFalse(buildSharePayload(result).text.contains("\n"))
    }

    // ---- hasUrl helper ----

    @Test
    fun hasUrlReturnsTrueWhenUrlPresent() {
        val result = makeResult(url = "https://example.com")
        assertTrue(buildSharePayload(result).hasUrl)
    }

    @Test
    fun hasUrlReturnsFalseWhenUrlEmpty() {
        val result = makeResult(url = "")
        assertFalse(buildSharePayload(result).hasUrl)
    }

    // ---- different sources don't affect subject or URL ----

    @Test
    fun pubmedResultFormatsCorrectly() {
        val result = makeResult(
            title = "A Study",
            url = "https://pubmed.ncbi.nlm.nih.gov/123",
            source = SearchResult.Source.PUBMED
        )
        val payload = buildSharePayload(result)
        assertEquals("A Study", payload.subject)
        assertEquals("A Study\nhttps://pubmed.ncbi.nlm.nih.gov/123", payload.text)
    }
}

package edu.illinois.cs.cs124.ay2026.project

import edu.illinois.cs.cs124.ay2026.project.model.SearchResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchCacheTest {

    private fun result(
        id: String,
        source: SearchResult.Source = SearchResult.Source.ARXIV,
        title: String = "Title $id",
        authors: String = "Author A",
        abstract: String = "Abstract text",
        date: String = "2024-01-15",
        url: String = "https://example.com/$id"
    ) = SearchResult(id, title, authors, abstract, date, url, source)

    // ---- round-trip ----

    @Test
    fun queryIsPreservedAfterRoundTrip() {
        val json = SearchCache.serialize("quantum computing", listOf(result("1")))
        val loaded = SearchCache.deserialize(json)
        assertEquals("quantum computing", loaded?.first)
    }

    @Test
    fun singleResultRoundTrips() {
        val original = result("arxiv_001")
        val json = SearchCache.serialize("cancer", listOf(original))
        val results = SearchCache.deserialize(json)!!.second
        assertEquals(1, results.size)
        assertEquals("arxiv_001", results[0].id)
    }

    @Test
    fun multipleResultsPreservedInOrder() {
        val originals = listOf(result("1"), result("2"), result("3"))
        val json = SearchCache.serialize("test", originals)
        val results = SearchCache.deserialize(json)!!.second
        assertEquals(3, results.size)
        assertEquals(listOf("1", "2", "3"), results.map { it.id })
    }

    @Test
    fun allFieldsPreservedAfterRoundTrip() {
        val original = SearchResult(
            "pubmed_99", "A Great Study", "Smith J, Jones A",
            "This paper examines...", "2023 Nov",
            "https://pubmed.ncbi.nlm.nih.gov/99", SearchResult.Source.PUBMED
        )
        val json = SearchCache.serialize("study", listOf(original))
        val r = SearchCache.deserialize(json)!!.second[0]
        assertEquals("pubmed_99", r.id)
        assertEquals("A Great Study", r.title)
        assertEquals("Smith J, Jones A", r.authors)
        assertEquals("This paper examines...", r.abstractText)
        assertEquals("2023 Nov", r.publicationDate)
        assertEquals("https://pubmed.ncbi.nlm.nih.gov/99", r.url)
        assertEquals(SearchResult.Source.PUBMED, r.source)
    }

    @Test
    fun allThreeSourceEnumsRoundTrip() {
        val results = listOf(
            result("a", SearchResult.Source.ARXIV),
            result("p", SearchResult.Source.PUBMED),
            result("m", SearchResult.Source.MATERIALS_PROJECT)
        )
        val loaded = SearchCache.deserialize(SearchCache.serialize("test", results))!!.second
        assertEquals(SearchResult.Source.ARXIV, loaded[0].source)
        assertEquals(SearchResult.Source.PUBMED, loaded[1].source)
        assertEquals(SearchResult.Source.MATERIALS_PROJECT, loaded[2].source)
    }

    @Test
    fun emptyResultListRoundTrips() {
        val json = SearchCache.serialize("nothing", emptyList())
        val loaded = SearchCache.deserialize(json)!!
        assertEquals("nothing", loaded.first)
        assertTrue(loaded.second.isEmpty())
    }

    @Test
    fun emptyQueryRoundTrips() {
        val json = SearchCache.serialize("", listOf(result("1")))
        assertEquals("", SearchCache.deserialize(json)?.first)
    }

    // ---- invalid input ----

    @Test
    fun deserializeEmptyStringReturnsNull() {
        assertNull(SearchCache.deserialize(""))
    }

    @Test
    fun deserializeInvalidJsonReturnsNull() {
        assertNull(SearchCache.deserialize("not json at all"))
    }

    @Test
    fun deserializeMissingFieldsReturnsNull() {
        assertNull(SearchCache.deserialize("{\"foo\":\"bar\"}"))
    }
}

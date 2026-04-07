package edu.illinois.cs.cs124.ay2026.project.api

import edu.illinois.cs.cs124.ay2026.project.model.SearchResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PubMedApiTest {

    // Use null client — tests call parseIds/parseSummaries directly, never touching HTTP
    private val api = PubMedApi(null)

    // ---- parseIds ----

    @Test
    fun parseIdsReturnsListOfIds() {
        val body = """{"esearchresult":{"idlist":["12345","67890","11111"]}}"""
        assertEquals(listOf("12345", "67890", "11111"), api.parseIds(body))
    }

    @Test
    fun parseIdsEmptyIdlistReturnsEmpty() {
        val body = """{"esearchresult":{"idlist":[]}}"""
        assertEquals(emptyList<String>(), api.parseIds(body))
    }

    @Test
    fun parseIdsMissingIdlistReturnsEmpty() {
        // Regression: previously crashed with NPE when idlist key was absent
        val body = """{"esearchresult":{"count":"0"}}"""
        assertEquals(emptyList<String>(), api.parseIds(body))
    }

    @Test
    fun parseIdsMissingEsearchresultReturnsEmpty() {
        val body = """{"header":{"type":"esearch"}}"""
        assertEquals(emptyList<String>(), api.parseIds(body))
    }

    // ---- parseSummaries ----

    @Test
    fun parseSummariesBasicEntry() {
        val body = """{"result":{
            "12345":{"title":"Cancer Genomics Study","pubdate":"2022 Jan",
                "authors":[{"name":"Smith J"},{"name":"Jones A"}]}
        }}"""
        val results = api.parseSummaries(body, listOf("12345"))
        assertEquals(1, results.size)
        val r = results[0]
        assertEquals("pubmed_12345", r.id)
        assertEquals("Cancer Genomics Study", r.title)
        assertEquals("2022 Jan", r.publicationDate)
        assertEquals(SearchResult.Source.PUBMED, r.source)
    }

    @Test
    fun parseSummariesJoinsMultipleAuthors() {
        val body = """{"result":{
            "1":{"title":"Paper","pubdate":"2023 Mar",
                "authors":[{"name":"Alice B"},{"name":"Carol D"},{"name":"Eve F"}]}
        }}"""
        val results = api.parseSummaries(body, listOf("1"))
        assertEquals("Alice B, Carol D, Eve F", results[0].authors)
    }

    @Test
    fun parseSummariesSingleAuthor() {
        val body = """{"result":{
            "2":{"title":"Solo Paper","pubdate":"2021 Jun",
                "authors":[{"name":"Solo Author"}]}
        }}"""
        assertEquals("Solo Author", api.parseSummaries(body, listOf("2"))[0].authors)
    }

    @Test
    fun parseSummariesNoAuthorsDefaultsToEmpty() {
        val body = """{"result":{"3":{"title":"No Authors","pubdate":"2020 Jan"}}}"""
        assertEquals("", api.parseSummaries(body, listOf("3"))[0].authors)
    }

    @Test
    fun parseSummariesMissingTitleDefaultsToEmpty() {
        val body = """{"result":{"4":{"pubdate":"2022 Jan","authors":[]}}}"""
        assertEquals("", api.parseSummaries(body, listOf("4"))[0].title)
    }

    @Test
    fun parseSummariesMissingPubdateDefaultsToEmpty() {
        val body = """{"result":{"5":{"title":"No Date Paper","authors":[]}}}"""
        assertEquals("", api.parseSummaries(body, listOf("5"))[0].publicationDate)
    }

    @Test
    fun parseSummariesUrlContainsPubMedId() {
        val body = """{"result":{"99999":{"title":"T","pubdate":"2022 Jan","authors":[]}}}"""
        assertTrue(api.parseSummaries(body, listOf("99999"))[0].url.contains("99999"))
    }

    @Test
    fun parseSummariesSkipsIdNotInResponse() {
        // If the API omits an ID from its result map, that item is skipped gracefully
        val body = """{"result":{"12345":{"title":"Present","pubdate":"2022 Jan","authors":[]}}}"""
        val results = api.parseSummaries(body, listOf("12345", "99999"))
        assertEquals(1, results.size)
        assertEquals("pubmed_12345", results[0].id)
    }

    @Test
    fun parseSummariesMissingResultKeyReturnsEmpty() {
        // Regression: would previously NPE if "result" key absent
        val body = """{"header":{"type":"esummary"}}"""
        assertEquals(emptyList<SearchResult>(), api.parseSummaries(body, listOf("1")))
    }

    @Test
    fun parseSummariesAbstractIsAlwaysEmpty() {
        // PubMed esummary doesn't include abstracts; this should always be ""
        val body = """{"result":{"1":{"title":"T","pubdate":"2022 Jan","authors":[]}}}"""
        assertEquals("", api.parseSummaries(body, listOf("1"))[0].abstractText)
    }
}

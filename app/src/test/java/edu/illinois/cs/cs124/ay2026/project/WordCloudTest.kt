package edu.illinois.cs.cs124.ay2026.project

import edu.illinois.cs.cs124.ay2026.project.model.SearchResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WordCloudTest {

    private fun result(title: String, abstract: String = "") = SearchResult(
        "id-$title", title, "Author", abstract, "2024-01-01",
        "https://example.com", SearchResult.Source.ARXIV
    )

    // ---- empty / trivial inputs ----

    @Test
    fun emptyResultsReturnsEmpty() {
        assertEquals(emptyList<KeywordCount>(), topKeywords(emptyList()))
    }

    @Test
    fun allStopWordsReturnsEmpty() {
        val results = listOf(result("the is of and to a"))
        assertEquals(emptyList<KeywordCount>(), topKeywords(results))
    }

    @Test
    fun singleWordTitleReturnsThatWord() {
        val results = listOf(result("Graphene"))
        val kw = topKeywords(results)
        assertEquals(1, kw.size)
        assertEquals("graphene", kw[0].word)
        assertEquals(1, kw[0].count)
    }

    // ---- counting ----

    @Test
    fun countsWordAcrossTitleAndAbstract() {
        val results = listOf(result("Graphene study", "Graphene is remarkable."))
        val kw = topKeywords(results)
        val graphene = kw.first { it.word == "graphene" }
        assertEquals(2, graphene.count)
    }

    @Test
    fun countingIsCaseInsensitive() {
        val results = listOf(result("GRAPHENE graphene Graphene"))
        val kw = topKeywords(results)
        assertEquals(1, kw.size)
        assertEquals(3, kw[0].count)
    }

    @Test
    fun countsAcrossMultipleResults() {
        val results = listOf(
            result("Graphene properties"),
            result("Graphene synthesis"),
            result("Carbon materials")
        )
        val kw = topKeywords(results)
        val graphene = kw.first { it.word == "graphene" }
        assertEquals(2, graphene.count)
    }

    @Test
    fun aggregatesAcrossTitleAndAbstractOfMultipleResults() {
        val results = listOf(
            result("Graphene carbon layers", "Graphene has carbon atoms"),
            result("Carbon graphene study", "Graphene properties")
        )
        val kw = topKeywords(results)
        assertEquals("graphene", kw[0].word)
        assertEquals(4, kw[0].count)
        assertEquals("carbon", kw[1].word)
        assertEquals(3, kw[1].count)
    }

    // ---- filtering ----

    @Test
    fun filtersStopWords() {
        val results = listOf(result("the graphene is remarkable and useful"))
        val words = topKeywords(results).map { it.word }
        assertTrue("graphene" in words)
        assertTrue("the" !in words)
        assertTrue("is" !in words)
        assertTrue("and" !in words)
    }

    @Test
    fun filtersShortWords() {
        // words shorter than 3 chars should be excluded
        val results = listOf(result("ai ml graphene study"))
        val words = topKeywords(results).map { it.word }
        assertTrue("graphene" in words)
        assertTrue("ai" !in words)
        assertTrue("ml" !in words)
    }

    @Test
    fun filtersNonAlphaTokens() {
        // punctuation and numbers should not appear as keywords
        val results = listOf(result("Graphene 2024 study! Results: 99% improvement."))
        val words = topKeywords(results).map { it.word }
        assertTrue("graphene" in words)
        assertTrue("2024" !in words)
        assertTrue("99" !in words)
    }

    // ---- ordering ----

    @Test
    fun sortedByCountDescending() {
        val results = listOf(
            result("neural networks classify images neural networks accuracy")
        )
        val kw = topKeywords(results)
        // "neural" and "networks" each appear twice; others once
        for (i in 0 until kw.size - 1) {
            assertTrue(kw[i].count >= kw[i + 1].count)
        }
    }

    @Test
    fun tiesbrokenAlphabetically() {
        // "apple" and "zebra" each appear once — apple should come first
        val results = listOf(result("apple zebra study"))
        val kw = topKeywords(results)
        val words = kw.map { it.word }
        val appleIdx = words.indexOf("apple")
        val zebraIdx = words.indexOf("zebra")
        assertTrue(appleIdx >= 0 && zebraIdx >= 0)
        assertTrue(appleIdx < zebraIdx)
    }

    // ---- limit ----

    @Test
    fun respectsLimitParameter() {
        val results = listOf(
            result("alpha beta gamma delta epsilon zeta eta theta iota kappa lambda")
        )
        val kw = topKeywords(results, limit = 5)
        assertEquals(5, kw.size)
    }

    @Test
    fun defaultLimitIsTen() {
        // 15 distinct content words — should return exactly 10
        val results = listOf(
            result("alpha beta gamma delta epsilon zeta eta theta iota kappa lambda " +
                "mu nu xi omicron")
        )
        val kw = topKeywords(results)
        assertEquals(10, kw.size)
    }

    @Test
    fun returnsFewerThanLimitWhenNotEnoughWords() {
        val results = listOf(result("graphene study"))
        val kw = topKeywords(results, limit = 10)
        assertEquals(2, kw.size)
    }
}

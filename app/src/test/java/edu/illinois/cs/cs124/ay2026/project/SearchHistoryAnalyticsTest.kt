package edu.illinois.cs.cs124.ay2026.project

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchHistoryAnalyticsTest {

    // ---- empty / trivial inputs ----

    @Test
    fun emptyQueriesReturnsEmpty() {
        assertEquals(emptyList<SearchTermFrequency>(), topSearchTerms(emptyList()))
    }

    @Test
    fun allBlankEntriesReturnsEmpty() {
        assertEquals(emptyList<SearchTermFrequency>(), topSearchTerms(listOf("", "  ", "\t")))
    }

    @Test
    fun singleQueryCountedOnce() {
        val result = topSearchTerms(listOf("graphene"))
        assertEquals(1, result.size)
        assertEquals("graphene", result[0].query)
        assertEquals(1, result[0].count)
    }

    // ---- counting ----

    @Test
    fun repeatedQueryCountedCorrectly() {
        val result = topSearchTerms(listOf("graphene", "graphene", "graphene"))
        assertEquals(1, result.size)
        assertEquals(3, result[0].count)
    }

    @Test
    fun multipleDistinctQueriesAllCounted() {
        val result = topSearchTerms(listOf("graphene", "carbon", "polymer"))
        assertEquals(3, result.size)
        val queries = result.map { it.query }
        assertTrue("graphene" in queries)
        assertTrue("carbon" in queries)
        assertTrue("polymer" in queries)
    }

    @Test
    fun countsCorrectAcrossMixedHistory() {
        val history = listOf("graphene", "carbon", "graphene", "polymer", "graphene", "carbon")
        val result = topSearchTerms(history)
        assertEquals("graphene", result[0].query)
        assertEquals(3, result[0].count)
        assertEquals("carbon", result[1].query)
        assertEquals(2, result[1].count)
        assertEquals("polymer", result[2].query)
        assertEquals(1, result[2].count)
    }

    @Test
    fun blankEntriesAreSkipped() {
        val history = listOf("graphene", "", "graphene", "  ", "carbon")
        val result = topSearchTerms(history)
        val queries = result.map { it.query }
        assertTrue("graphene" in queries)
        assertTrue("carbon" in queries)
        assertTrue("" !in queries)
    }

    // ---- ordering ----

    @Test
    fun sortedByCountDescending() {
        val history = listOf("c", "b", "b", "a", "a", "a")
        val result = topSearchTerms(history)
        for (i in 0 until result.size - 1) {
            assertTrue(result[i].count >= result[i + 1].count)
        }
    }

    @Test
    fun tiesbrokenAlphabetically() {
        // "apple" and "zebra" both appear once — apple comes first alphabetically
        val result = topSearchTerms(listOf("zebra", "apple", "mango"))
        val queries = result.map { it.query }
        val appleIdx = queries.indexOf("apple")
        val mangoIdx = queries.indexOf("mango")
        val zebraIdx = queries.indexOf("zebra")
        assertTrue(appleIdx < mangoIdx)
        assertTrue(mangoIdx < zebraIdx)
    }

    @Test
    fun queriesAreCaseSensitive() {
        // "Graphene" and "graphene" are treated as distinct queries
        val result = topSearchTerms(listOf("graphene", "Graphene", "graphene"))
        val map = result.associate { it.query to it.count }
        assertEquals(2, map["graphene"])
        assertEquals(1, map["Graphene"])
    }

    // ---- limit ----

    @Test
    fun respectsLimitParameter() {
        val history = List(10) { i -> "query$i" }
        val result = topSearchTerms(history, limit = 3)
        assertEquals(3, result.size)
    }

    @Test
    fun defaultLimitIsFive() {
        val history = List(10) { i -> "query$i" }
        val result = topSearchTerms(history)
        assertEquals(5, result.size)
    }

    @Test
    fun returnsFewerThanLimitWhenNotEnoughDistinctTerms() {
        val result = topSearchTerms(listOf("graphene", "carbon"), limit = 5)
        assertEquals(2, result.size)
    }
}

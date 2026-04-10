package edu.illinois.cs.cs124.ay2026.project

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SuggestionFilterTest {

    private val history = listOf(
        "cancer genomics",
        "quantum computing",
        "CRISPR gene editing",
        "machine learning",
        "cancer treatment"
    )

    // ---- empty / blank query returns full history ----

    @Test
    fun emptyQueryReturnsAllHistory() {
        assertEquals(history, filterSuggestions(history, ""))
    }

    @Test
    fun blankQueryReturnsAllHistory() {
        assertEquals(history, filterSuggestions(history, "   "))
    }

    // ---- prefix matching ----

    @Test
    fun prefixMatchReturnsMatchingEntries() {
        val result = filterSuggestions(history, "cancer")
        assertEquals(listOf("cancer genomics", "cancer treatment"), result)
    }

    // ---- substring matching (not just prefix) ----

    @Test
    fun substringInMiddleIsMatched() {
        val result = filterSuggestions(history, "genomics")
        assertEquals(listOf("cancer genomics"), result)
    }

    @Test
    fun substringAtEndIsMatched() {
        val result = filterSuggestions(history, "editing")
        assertEquals(listOf("CRISPR gene editing"), result)
    }

    @Test
    fun wordInMiddleOfMultiWordQueryIsMatched() {
        val result = filterSuggestions(history, "gene")
        assertEquals(listOf("CRISPR gene editing"), result)
    }

    // ---- case insensitivity ----

    @Test
    fun uppercaseQueryMatchesLowercaseEntry() {
        val result = filterSuggestions(history, "CANCER")
        assertEquals(listOf("cancer genomics", "cancer treatment"), result)
    }

    @Test
    fun lowercaseQueryMatchesUppercaseEntry() {
        val result = filterSuggestions(history, "crispr")
        assertEquals(listOf("CRISPR gene editing"), result)
    }

    @Test
    fun mixedCaseQueryMatchesEntry() {
        val result = filterSuggestions(history, "Quantum")
        assertEquals(listOf("quantum computing"), result)
    }

    // ---- no match ----

    @Test
    fun noMatchReturnsEmptyList() {
        val result = filterSuggestions(history, "protein folding")
        assertTrue(result.isEmpty())
    }

    // ---- ordering ----

    @Test
    fun originalHistoryOrderIsPreserved() {
        // "cancer" matches index 0 before index 4 — order must be preserved
        val result = filterSuggestions(history, "cancer")
        assertEquals("cancer genomics", result[0])
        assertEquals("cancer treatment", result[1])
    }

    // ---- edge cases ----

    @Test
    fun emptyHistoryReturnsEmpty() {
        assertTrue(filterSuggestions(emptyList(), "cancer").isEmpty())
    }

    @Test
    fun singleCharacterQueryMatchesCorrectly() {
        val result = filterSuggestions(history, "q")
        assertEquals(listOf("quantum computing"), result)
    }

    @Test
    fun exactFullMatchReturnsEntry() {
        val result = filterSuggestions(history, "machine learning")
        assertEquals(listOf("machine learning"), result)
    }
}

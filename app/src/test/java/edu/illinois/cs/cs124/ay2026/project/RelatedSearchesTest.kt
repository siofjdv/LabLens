package edu.illinois.cs.cs124.ay2026.project

import edu.illinois.cs.cs124.ay2026.project.model.SearchResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RelatedSearchesTest {

    private fun result(title: String) = SearchResult(
        title, title, "", "", "", "", SearchResult.Source.ARXIV
    )

    // ---- empty / no results ----

    @Test
    fun emptyResultsReturnsEmptyList() {
        assertEquals(emptyList<String>(), relatedSearches("graphene", emptyList()))
    }

    @Test
    fun blankQueryReturnsEmptyList() {
        val results = listOf(result("Graphene Oxide Properties"))
        assertEquals(emptyList<String>(), relatedSearches("", results))
    }

    // ---- count ----

    @Test
    fun returnsAtMostThreeSuggestions() {
        val results = listOf(
            result("Graphene Oxide Properties"),
            result("Graphene Synthesis Methods"),
            result("Graphene Applications Review"),
            result("Graphene Band Structure")
        )
        assertTrue(relatedSearches("graphene", results).size <= 3)
    }

    @Test
    fun returnsSuggestionsWhenEnoughDistinctWords() {
        val results = listOf(
            result("Graphene Oxide Properties"),
            result("Graphene Synthesis Methods"),
            result("Graphene Applications Review"),
            result("Graphene Band Structure")
        )
        assertEquals(3, relatedSearches("graphene", results).size)
    }

    // ---- format ----

    @Test
    fun eachSuggestionStartsWithQuery() {
        val results = listOf(
            result("Graphene Oxide Properties"),
            result("Graphene Synthesis Methods"),
            result("Graphene Applications Review")
        )
        val suggestions = relatedSearches("graphene", results)
        assertTrue(suggestions.all { it.startsWith("graphene ") })
    }

    @Test
    fun suggestionsAreDistinct() {
        val results = listOf(
            result("Graphene Oxide Properties"),
            result("Graphene Synthesis Methods"),
            result("Graphene Applications Review"),
            result("Graphene Band Structure")
        )
        val suggestions = relatedSearches("graphene", results)
        assertEquals(suggestions.size, suggestions.toSet().size)
    }

    // ---- word selection ----

    @Test
    fun picksHighFrequencyWordFromTitles() {
        // "synthesis" appears in 4 out of 4 titles and should be the top suggestion
        val results = listOf(
            result("Graphene Synthesis Review"),
            result("Graphene Synthesis Methods"),
            result("Graphene Synthesis Optimization"),
            result("Graphene Synthesis Pathway")
        )
        val suggestions = relatedSearches("graphene", results)
        assertTrue(suggestions.any { it.contains("synthesis") })
    }

    @Test
    fun queryWordNotUsedAsSuggestionSuffix() {
        // "graphene" itself should not appear as the added word
        val results = listOf(
            result("Graphene Oxide Properties"),
            result("Graphene Synthesis Methods"),
            result("Graphene Applications Review")
        )
        val suggestions = relatedSearches("graphene", results)
        // none of the suggestions should be "graphene graphene"
        assertFalse(suggestions.any { it == "graphene graphene" })
    }

    @Test
    fun stopWordsNotUsedAsSuggestions() {
        val results = listOf(
            result("The Graphene and the Oxide"),
            result("Graphene in Applications"),
            result("Graphene of Synthesis")
        )
        val suggestions = relatedSearches("graphene", results)
        val forbidden = setOf("the", "and", "in", "of", "a", "an")
        assertTrue(suggestions.none { s -> forbidden.any { w -> s == "graphene $w" } })
    }

    @Test
    fun shortWordsNotUsedAsSuggestions() {
        // single and two-letter words should be excluded
        val results = listOf(
            result("Graphene UV IR Spectroscopy"),
            result("Graphene AB CD Synthesis"),
            result("Graphene Oxide Properties")
        )
        val suggestions = relatedSearches("graphene", results)
        assertTrue(suggestions.none { s ->
            val suffix = s.removePrefix("graphene ").trim()
            suffix.length <= 2
        })
    }

    @Test
    fun suggestionsAreLowercase() {
        val results = listOf(
            result("Graphene OXIDE Properties"),
            result("Graphene SYNTHESIS Methods"),
            result("Graphene APPLICATIONS Review")
        )
        val suggestions = relatedSearches("graphene", results)
        assertTrue(suggestions.all { it == it.lowercase() })
    }
}

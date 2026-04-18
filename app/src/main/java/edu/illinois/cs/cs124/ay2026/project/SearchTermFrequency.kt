package edu.illinois.cs.cs124.ay2026.project

/** A search query and how many times the user has run it. */
data class SearchTermFrequency(val query: String, val count: Int)

/**
 * Returns the [limit] most-searched queries from [queries], sorted by count descending
 * with ties broken alphabetically. Blank entries are ignored.
 */
fun topSearchTerms(queries: List<String>, limit: Int = 5): List<SearchTermFrequency> =
    queries.filter { it.isNotBlank() }
        .groupingBy { it }
        .eachCount()
        .entries
        .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
        .take(limit)
        .map { SearchTermFrequency(it.key, it.value) }

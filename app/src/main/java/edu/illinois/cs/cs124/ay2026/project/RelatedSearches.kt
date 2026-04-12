package edu.illinois.cs.cs124.ay2026.project

import edu.illinois.cs.cs124.ay2026.project.model.SearchResult

private val STOP_WORDS = setOf(
    "a", "an", "the", "and", "or", "but", "in", "on", "at", "to", "for",
    "of", "with", "by", "from", "is", "are", "was", "were", "be", "been",
    "has", "have", "had", "its", "via", "into", "as", "using", "based"
)

private const val MIN_WORD_LENGTH = 3
private const val SUGGESTION_COUNT = 3

/**
 * Returns up to [SUGGESTION_COUNT] related search terms derived from the
 * titles of [results].
 *
 * Each suggestion is "{query} {word}" where the words are the most frequent
 * significant tokens found across all result titles, excluding stop words,
 * short words, and words already present in the query itself.
 *
 * Returns an empty list when [query] is blank or [results] is empty.
 */
fun relatedSearches(query: String, results: List<SearchResult>): List<String> {
    if (query.isBlank() || results.isEmpty()) return emptyList()

    val queryTokens = query.lowercase().split(Regex("\\s+")).toSet()

    val wordFrequency = mutableMapOf<String, Int>()
    for (result in results) {
        result.title
            .lowercase()
            .split(Regex("[^a-z]+"))
            .filter { word ->
                word.length >= MIN_WORD_LENGTH &&
                    word !in STOP_WORDS &&
                    word !in queryTokens
            }
            .forEach { word -> wordFrequency[word] = (wordFrequency[word] ?: 0) + 1 }
    }

    return wordFrequency.entries
        .sortedByDescending { it.value }
        .take(SUGGESTION_COUNT)
        .map { "${query.lowercase()} ${it.key}" }
}

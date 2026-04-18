package edu.illinois.cs.cs124.ay2026.project

import edu.illinois.cs.cs124.ay2026.project.model.SearchResult

/** A keyword and how many times it appears across the current result set. */
data class KeywordCount(val word: String, val count: Int)

private val WORD_CLOUD_STOP_WORDS = setOf(
    "a", "an", "the", "is", "are", "was", "were", "be", "been", "being",
    "have", "has", "had", "do", "does", "did", "will", "would", "could",
    "should", "may", "might", "can", "to", "of", "in", "on", "at", "by",
    "for", "with", "as", "and", "but", "or", "not", "that", "this",
    "these", "those", "it", "its", "we", "our", "their", "they", "from",
    "which", "also", "such", "both", "than", "more", "other", "all",
    "via", "into", "here", "over"
)

private val WORD_TOKEN = Regex("[a-zA-Z]+")

/**
 * Returns the [limit] most frequent content words across all result titles and abstracts,
 * sorted by count descending with ties broken alphabetically.
 * Words shorter than 3 characters and stop words are excluded.
 */
fun topKeywords(results: List<SearchResult>, limit: Int = 10): List<KeywordCount> {
    val freq = mutableMapOf<String, Int>()
    results
        .flatMap { listOf(it.title, it.abstractText) }
        .flatMap { WORD_TOKEN.findAll(it).toList() }
        .map { it.value.lowercase() }
        .filter { it.length >= 3 && it !in WORD_CLOUD_STOP_WORDS }
        .forEach { word -> freq[word] = (freq[word] ?: 0) + 1 }
    return freq.entries
        .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
        .take(limit)
        .map { KeywordCount(it.key, it.value) }
}

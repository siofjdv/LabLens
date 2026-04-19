package edu.illinois.cs.cs124.ay2026.project

import edu.illinois.cs.cs124.ay2026.project.model.SearchResult

private val SIMILARITY_STOP_WORDS = setOf(
    "a", "an", "the", "is", "are", "was", "were", "be", "been", "being",
    "have", "has", "had", "do", "does", "did", "will", "would", "could",
    "should", "may", "might", "can", "to", "of", "in", "on", "at", "by",
    "for", "with", "as", "and", "but", "or", "not", "that", "this",
    "these", "those", "it", "its", "we", "our", "their", "they", "from",
    "which", "also", "such", "both", "than", "more", "other", "all",
    "via", "here", "over", "into"
)

private val ALPHA_TOKEN = Regex("[a-zA-Z]+")

/** Extracts the set of significant lowercase words from [title] and [abstract]. */
private fun keywordSet(title: String, abstract: String): Set<String> =
    ALPHA_TOKEN.findAll("$title $abstract")
        .map { it.value.lowercase() }
        .filter { it.length >= 3 && it !in SIMILARITY_STOP_WORDS }
        .toSet()

/**
 * Returns a Jaccard similarity score (0–100) between [a] and [b] based on the
 * shared significant keywords in their titles and abstracts.
 * A score of 100 means identical keyword sets; 0 means no overlap at all.
 */
fun similarityScore(a: SearchResult, b: SearchResult): Int {
    val setA = keywordSet(a.title, a.abstractText)
    val setB = keywordSet(b.title, b.abstractText)
    val union = (setA + setB)
    if (union.isEmpty()) return 0
    val intersection = setA.intersect(setB)
    return (intersection.size * 100.0 / union.size).roundToInt()
}

private fun Double.roundToInt(): Int = kotlin.math.round(this).toInt()

/**
 * Returns a human-readable label for a similarity [score] (0–100):
 * "High" (≥75), "Medium" (40–74), "Low" (1–39), or "None" (0).
 */
fun similarityLabel(score: Int): String = when {
    score >= 75 -> "High"
    score >= 40 -> "Medium"
    score >= 1  -> "Low"
    else        -> "None"
}

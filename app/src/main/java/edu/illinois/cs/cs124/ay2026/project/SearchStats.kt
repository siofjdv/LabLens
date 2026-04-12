package edu.illinois.cs.cs124.ay2026.project

import edu.illinois.cs.cs124.ay2026.project.db.SavedItem

data class SearchStats(
    val totalSearches: Int,
    val totalSaved: Int,
    val mostUsedSource: String?
)

/**
 * Computes search statistics from the current saved-items list and the
 * all-time search count stored in preferences.
 */
fun computeSearchStats(items: List<SavedItem>, totalSearches: Int): SearchStats {
    val mostUsed = items
        .groupingBy { it.source }
        .eachCount()
        .maxByOrNull { it.value }
        ?.key
    return SearchStats(
        totalSearches = totalSearches,
        totalSaved = items.size,
        mostUsedSource = mostUsed
    )
}

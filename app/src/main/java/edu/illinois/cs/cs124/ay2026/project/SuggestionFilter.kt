package edu.illinois.cs.cs124.ay2026.project

/**
 * Returns the entries in [history] whose text contains [query] as a case-insensitive substring.
 * If [query] is blank, all entries are returned in their original order.
 * Order from [history] is always preserved.
 */
fun filterSuggestions(history: List<String>, query: String): List<String> {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return history
    val lower = trimmed.lowercase()
    return history.filter { it.lowercase().contains(lower) }
}

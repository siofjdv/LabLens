package edu.illinois.cs.cs124.ay2026.project

/**
 * Removes [query] from [history], returning the remaining entries in their original order.
 * If [query] is not present the list is returned unchanged. Case-sensitive.
 */
fun deleteHistoryEntry(history: List<String>, query: String): List<String> =
    history.filter { it != query }

/**
 * Returns an empty history list.
 * The caller is responsible for persisting the result.
 */
fun clearHistory(history: List<String>): List<String> = emptyList()

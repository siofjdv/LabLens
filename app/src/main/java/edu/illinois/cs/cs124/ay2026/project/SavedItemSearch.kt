package edu.illinois.cs.cs124.ay2026.project

import edu.illinois.cs.cs124.ay2026.project.db.SavedItem

/**
 * Filters saved items by a text query matched against title and authors.
 * The match is case-insensitive substring search. A blank query returns all items.
 */
fun searchSavedItems(items: List<SavedItem>, query: String): List<SavedItem> {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return items
    val needle = trimmed.lowercase()
    return items.filter { item ->
        item.title.lowercase().contains(needle) || item.authors.lowercase().contains(needle)
    }
}

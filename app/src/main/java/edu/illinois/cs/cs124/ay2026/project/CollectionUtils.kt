package edu.illinois.cs.cs124.ay2026.project

import edu.illinois.cs.cs124.ay2026.project.db.SavedItem

/**
 * Trims surrounding whitespace from a collection name.
 * Returns an empty string if the input is blank (meaning "no collection").
 */
fun normalizeCollection(raw: String): String = raw.trim()

/**
 * Returns a sorted list of every distinct non-empty collection name across [items].
 */
fun allCollections(items: List<SavedItem>): List<String> =
    items.map { it.collection }
        .filter { it.isNotEmpty() }
        .distinct()
        .sorted()

/**
 * Returns items that belong to [collection] (exact match).
 * If [collection] is blank, all items are returned.
 */
fun filterByCollection(items: List<SavedItem>, collection: String): List<SavedItem> {
    if (collection.isBlank()) return items
    return items.filter { it.collection == collection }
}

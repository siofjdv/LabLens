package edu.illinois.cs.cs124.ay2026.project

import edu.illinois.cs.cs124.ay2026.project.db.SavedItem

/**
 * Parses a comma-separated tag string into a sorted, deduplicated, lowercased list.
 * Blank entries and surrounding whitespace are discarded.
 */
fun parseTags(raw: String): List<String> =
    raw.split(",")
        .map { it.trim().lowercase() }
        .filter { it.isNotEmpty() }
        .distinct()
        .sorted()

/**
 * Serializes a tag list back to the comma-separated format used for storage.
 */
fun serializeTags(tags: List<String>): String = tags.joinToString(",")

/**
 * Returns items that contain [tag] (case-insensitive exact match within their tag list).
 * If [tag] is blank, all items are returned.
 */
fun filterByTag(items: List<SavedItem>, tag: String): List<SavedItem> {
    if (tag.isBlank()) return items
    val needle = tag.lowercase()
    return items.filter { needle in parseTags(it.tags) }
}

/**
 * Returns a sorted list of every distinct tag that appears across all [items].
 */
fun allTags(items: List<SavedItem>): List<String> =
    items.flatMap { parseTags(it.tags) }.distinct().sorted()

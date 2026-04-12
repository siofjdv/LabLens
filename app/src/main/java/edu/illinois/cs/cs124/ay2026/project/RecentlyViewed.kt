package edu.illinois.cs.cs124.ay2026.project

/** A paper the user has opened in the detail screen, stored for the home-screen history list. */
data class RecentlyViewedItem(
    val id: String,
    val title: String,
    val authors: String,
    val abstractText: String,
    val publicationDate: String,
    val source: String,
    val url: String
)

/**
 * Returns a new list with [item] at the front, any previous entry with the same id removed,
 * and the total length capped at [maxSize].
 */
fun addToRecentlyViewed(
    history: List<RecentlyViewedItem>,
    item: RecentlyViewedItem,
    maxSize: Int = 10
): List<RecentlyViewedItem> =
    (listOf(item) + history.filter { it.id != item.id }).take(maxSize)

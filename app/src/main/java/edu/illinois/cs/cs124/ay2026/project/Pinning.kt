package edu.illinois.cs.cs124.ay2026.project

import edu.illinois.cs.cs124.ay2026.project.db.SavedItem

/**
 * Sorts [items] so that pinned items always appear first, then unpinned items follow.
 * Within each group the requested [order] is applied independently.
 */
fun applyWithPinning(items: List<SavedItem>, order: SavedItemSortOrder): List<SavedItem> {
    val pinned   = order.apply(items.filter { it.pinned })
    val unpinned = order.apply(items.filter { !it.pinned })
    return pinned + unpinned
}

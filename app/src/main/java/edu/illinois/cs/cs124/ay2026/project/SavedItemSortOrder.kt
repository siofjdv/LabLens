package edu.illinois.cs.cs124.ay2026.project

import edu.illinois.cs.cs124.ay2026.project.db.SavedItem

enum class SavedItemSortOrder {
    DATE_SAVED_NEWEST,
    TITLE_AZ,
    SOURCE;

    fun apply(items: List<SavedItem>): List<SavedItem> = when (this) {
        DATE_SAVED_NEWEST -> items.sortedByDescending { it.dateSaved }
        TITLE_AZ -> items.sortedBy { it.title.lowercase() }
        SOURCE -> items.sortedBy { it.source.lowercase() }
    }
}

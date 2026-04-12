package edu.illinois.cs.cs124.ay2026.project

import edu.illinois.cs.cs124.ay2026.project.db.SavedItem

/** Returns a new set with [id] added if absent, or removed if already present. */
fun toggleSelection(selectedIds: Set<String>, id: String): Set<String> =
    if (id in selectedIds) selectedIds - id else selectedIds + id

/** Returns [items] with any item whose id is in [selectedIds] removed. */
fun applyBatchDelete(items: List<SavedItem>, selectedIds: Set<String>): List<SavedItem> =
    items.filter { it.id !in selectedIds }

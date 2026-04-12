package edu.illinois.cs.cs124.ay2026.project

import edu.illinois.cs.cs124.ay2026.project.db.SavedItem

/**
 * Formats a list of saved items as a plain-text string.
 * Each item includes title, authors, date, source, and notes (if any).
 * Items are separated by a blank line.
 */
fun exportSavedItems(items: List<SavedItem>): String {
    if (items.isEmpty()) return ""
    return items.joinToString("\n\n") { item ->
        buildString {
            appendLine("Title: ${item.title}")
            appendLine("Authors: ${item.authors}")
            appendLine("Date: ${item.publicationDate}")
            append("Source: ${item.source}")
            if (item.note.isNotBlank()) {
                appendLine()
                append("Notes: ${item.note}")
            }
        }
    }
}

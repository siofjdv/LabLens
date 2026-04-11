package edu.illinois.cs.cs124.ay2026.project

/**
 * Formats a simplified APA-style citation for a paper.
 *
 * Format: Authors. (Year). Title. Source. URL
 *
 * Fields that are empty are omitted gracefully so the citation
 * never contains stray punctuation like "()" or leading dots.
 */
fun formatApaCitation(
    title: String,
    authors: String,
    date: String,
    source: String,
    url: String
): String {
    val year = date.take(4).takeIf { it.length == 4 && it.all(Char::isDigit) }

    val parts = buildList {
        if (authors.isNotEmpty()) add(authors)
        if (year != null) add("($year).")
        add("$title.")
        add("$source.")
        if (url.isNotEmpty()) add(url)
    }
    return parts.joinToString(" ")
}

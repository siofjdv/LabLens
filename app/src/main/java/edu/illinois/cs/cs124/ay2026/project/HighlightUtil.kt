package edu.illinois.cs.cs124.ay2026.project

import android.graphics.Typeface
import android.text.SpannableString
import android.text.style.StyleSpan

/**
 * Returns the character ranges within [text] where [query] appears (case-insensitive).
 * Used to determine which parts of a title should be bolded in search results.
 */
fun findHighlightRanges(text: String, query: String): List<IntRange> {
    if (query.isEmpty() || text.isEmpty()) return emptyList()
    val lowerText = text.lowercase()
    val lowerQuery = query.lowercase()
    val ranges = mutableListOf<IntRange>()
    var start = lowerText.indexOf(lowerQuery)
    while (start >= 0) {
        ranges.add(start until start + lowerQuery.length)
        start = lowerText.indexOf(lowerQuery, start + 1)
    }
    return ranges
}

/**
 * Returns a [SpannableString] with every occurrence of [query] in [text] rendered in bold.
 * If there are no matches the original text is returned unchanged.
 */
fun highlightQuery(text: String, query: String): SpannableString {
    val spannable = SpannableString(text)
    findHighlightRanges(text, query).forEach { range ->
        spannable.setSpan(StyleSpan(Typeface.BOLD), range.first, range.last + 1, 0)
    }
    return spannable
}

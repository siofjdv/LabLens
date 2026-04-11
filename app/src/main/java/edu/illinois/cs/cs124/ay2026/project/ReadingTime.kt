package edu.illinois.cs.cs124.ay2026.project

private const val WORDS_PER_MINUTE = 200

/**
 * Returns an estimated reading time label for the given abstract text,
 * e.g. "~2 min read". Returns an empty string when the abstract is blank.
 *
 * Assumes an average reading speed of 200 words per minute and rounds up
 * so the estimate is never lower than what the reader will actually need.
 */
fun estimateReadingTime(abstract: String): String {
    val wordCount = abstract.trim().split(Regex("\\s+")).count { it.isNotEmpty() }
    if (wordCount == 0) return ""
    val minutes = (wordCount + WORDS_PER_MINUTE - 1) / WORDS_PER_MINUTE
    return "~$minutes min read"
}

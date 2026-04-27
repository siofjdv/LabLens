package edu.illinois.cs.cs124.ay2026.project

private const val MAX_STARS = 5

/** Returns true if [rating] is a legal value: 0 (unrated) or 1–5. */
fun isValidRating(rating: Int): Boolean = rating in 0..MAX_STARS

/**
 * Converts [rating] to a 5-character star string using filled (★) and empty (☆) stars.
 * Returns an empty string for 0 (unrated) so callers can hide the view entirely.
 */
fun ratingToStars(rating: Int): String {
    if (rating == 0) return ""
    return "★".repeat(rating) + "☆".repeat(MAX_STARS - rating)
}

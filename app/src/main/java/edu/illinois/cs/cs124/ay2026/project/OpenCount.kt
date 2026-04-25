package edu.illinois.cs.cs124.ay2026.project

/**
 * Returns a human-readable label for [count] detail-screen opens,
 * or null when [count] is zero or negative (nothing to display yet).
 * Uses proper singular/plural: "Viewed 1 time" vs "Viewed N times".
 */
fun formatOpenCount(count: Int): String? {
    if (count <= 0) return null
    return if (count == 1) "Viewed 1 time" else "Viewed $count times"
}

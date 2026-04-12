package edu.illinois.cs.cs124.ay2026.project

/** Minimum number of saves for a result to earn the "Popular" badge. */
const val POPULAR_THRESHOLD = 3

/**
 * Returns true if [saveCount] meets or exceeds the popularity threshold.
 */
fun isPopular(saveCount: Int): Boolean = saveCount >= POPULAR_THRESHOLD

/**
 * Given a map of result ID → all-time save count, returns the subset of
 * IDs that are popular (i.e. saved [POPULAR_THRESHOLD] or more times).
 */
fun popularIds(saveCounts: Map<String, Int>): Set<String> =
    saveCounts.filter { (_, count) -> isPopular(count) }.keys.toSet()

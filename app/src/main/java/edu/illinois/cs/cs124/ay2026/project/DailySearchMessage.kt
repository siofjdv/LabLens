package edu.illinois.cs.cs124.ay2026.project

/**
 * Returns a motivational message for the settings screen based on how many
 * searches the user has performed today.
 *
 * Tiers:
 *   0       → prompt to start
 *   1–9     → "keep exploring"
 *   10+     → "great work"
 */
fun dailySearchMessage(count: Int): String {
    if (count == 0) return "No searches yet today — start exploring!"
    val times = if (count == 1) "1 time today" else "$count times today"
    val suffix = if (count >= 10) "great work!" else "keep exploring!"
    return "You've searched $times — $suffix"
}

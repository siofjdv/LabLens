package edu.illinois.cs.cs124.ay2026.project

/** User-selectable network timeout shown in Settings. */
enum class NetworkTimeoutPreference { FIVE, TEN, THIRTY }

/** Returns the timeout duration in seconds for the given preference. */
fun timeoutSeconds(pref: NetworkTimeoutPreference): Long = when (pref) {
    NetworkTimeoutPreference.FIVE    -> 5L
    NetworkTimeoutPreference.TEN     -> 10L
    NetworkTimeoutPreference.THIRTY  -> 30L
}

/** Returns the display label shown on the Settings toggle button. */
fun timeoutLabel(pref: NetworkTimeoutPreference): String = when (pref) {
    NetworkTimeoutPreference.FIVE    -> "5s"
    NetworkTimeoutPreference.TEN     -> "10s"
    NetworkTimeoutPreference.THIRTY  -> "30s"
}

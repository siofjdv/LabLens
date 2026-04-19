package edu.illinois.cs.cs124.ay2026.project

/** Actions that can trigger haptic feedback. */
enum class HapticEvent { SAVE, COPY_CITATION }

// Raw HapticFeedbackConstants values (avoid importing android.view.HapticFeedbackConstants
// so this file stays testable without the Android framework).
private const val VIRTUAL_KEY = 1  // HapticFeedbackConstants.VIRTUAL_KEY  (API 1+)
private const val CLOCK_TICK  = 4  // HapticFeedbackConstants.CLOCK_TICK   (API 21+)

/**
 * Returns the `HapticFeedbackConstants` int to pass to `View.performHapticFeedback()`,
 * or `null` if haptic feedback is disabled.
 *
 * - [HapticEvent.SAVE] → a firm confirmation tap (VIRTUAL_KEY = 1)
 * - [HapticEvent.COPY_CITATION] → a light acknowledgement tick (CLOCK_TICK = 4)
 */
fun hapticConstant(event: HapticEvent, enabled: Boolean): Int? {
    if (!enabled) return null
    return when (event) {
        HapticEvent.SAVE          -> VIRTUAL_KEY
        HapticEvent.COPY_CITATION -> CLOCK_TICK
    }
}

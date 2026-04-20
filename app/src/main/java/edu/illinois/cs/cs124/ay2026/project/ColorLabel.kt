package edu.illinois.cs.cs124.ay2026.project

/**
 * A personal color label the user can attach to a saved item for organization.
 * [NONE] means no label is assigned.
 */
enum class ColorLabel {
    NONE, RED, YELLOW, GREEN, BLUE;

    companion object {
        /** Parses a stored name back to a [ColorLabel], returning [NONE] for blank or unknown. */
        fun fromName(name: String): ColorLabel =
            entries.firstOrNull { it.name == name } ?: NONE
    }
}

/**
 * Returns the ARGB color int for [label], or `null` for [ColorLabel.NONE].
 * Uses raw ARGB literals so this stays testable without the Android framework.
 */
fun colorLabelArgb(label: ColorLabel): Int? = when (label) {
    ColorLabel.NONE   -> null
    ColorLabel.RED    -> 0xFFEF5350.toInt()   // Material Red 400
    ColorLabel.YELLOW -> 0xFFFFD54F.toInt()   // Material Amber 300
    ColorLabel.GREEN  -> 0xFF66BB6A.toInt()   // Material Green 400
    ColorLabel.BLUE   -> 0xFF42A5F5.toInt()   // Material Blue 400
}

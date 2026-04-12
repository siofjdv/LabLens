package edu.illinois.cs.cs124.ay2026.project

/** Maximum number of characters allowed in a saved-item note. */
const val MAX_NOTE_LENGTH = 500

/**
 * Normalizes a note before it is persisted: trims leading/trailing whitespace
 * and truncates to [MAX_NOTE_LENGTH] characters. Returns an empty string for
 * blank input so callers can treat "" as "no note".
 */
fun normalizeNote(raw: String): String = raw.trim().take(MAX_NOTE_LENGTH)

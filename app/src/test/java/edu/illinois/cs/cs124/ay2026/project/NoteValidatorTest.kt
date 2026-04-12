package edu.illinois.cs.cs124.ay2026.project

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteValidatorTest {

    // ---- blank / empty input ----

    @Test
    fun emptyNoteNormalizesToEmpty() {
        assertEquals("", normalizeNote(""))
    }

    @Test
    fun blankNoteNormalizesToEmpty() {
        assertEquals("", normalizeNote("   "))
    }

    @Test
    fun newlineOnlyNoteNormalizesToEmpty() {
        assertEquals("", normalizeNote("\n\t\n"))
    }

    // ---- whitespace trimming ----

    @Test
    fun leadingWhitespaceIsTrimmed() {
        assertEquals("hello", normalizeNote("   hello"))
    }

    @Test
    fun trailingWhitespaceIsTrimmed() {
        assertEquals("hello", normalizeNote("hello   "))
    }

    @Test
    fun bothEndsAreTrimmed() {
        assertEquals("hello world", normalizeNote("  hello world  "))
    }

    @Test
    fun internalWhitespaceIsPreserved() {
        assertEquals("line one\nline two", normalizeNote("line one\nline two"))
    }

    // ---- max length enforcement ----

    @Test
    fun noteExactlyAtMaxLengthIsUnchanged() {
        val note = "a".repeat(MAX_NOTE_LENGTH)
        assertEquals(note, normalizeNote(note))
    }

    @Test
    fun noteLongerThanMaxIsTruncated() {
        val note = "a".repeat(MAX_NOTE_LENGTH + 50)
        val result = normalizeNote(note)
        assertEquals(MAX_NOTE_LENGTH, result.length)
    }

    @Test
    fun truncatedNoteHasCorrectContent() {
        val note = "a".repeat(MAX_NOTE_LENGTH) + "extra"
        assertEquals("a".repeat(MAX_NOTE_LENGTH), normalizeNote(note))
    }

    @Test
    fun shortNoteIsNotTruncated() {
        val note = "Short research note."
        assertEquals(note, normalizeNote(note))
    }

    // ---- combined trim + truncate ----

    @Test
    fun trimmingHappensBeforeTruncation() {
        // After trimming, should not be truncated
        val note = "  " + "a".repeat(MAX_NOTE_LENGTH - 5) + "  "
        val result = normalizeNote(note)
        assertTrue(result.length <= MAX_NOTE_LENGTH)
        assertEquals("a".repeat(MAX_NOTE_LENGTH - 5), result)
    }

    // ---- result is never longer than max ----

    @Test
    fun resultNeverExceedsMaxLength() {
        val longNote = "x".repeat(MAX_NOTE_LENGTH * 2)
        assertTrue(normalizeNote(longNote).length <= MAX_NOTE_LENGTH)
    }
}

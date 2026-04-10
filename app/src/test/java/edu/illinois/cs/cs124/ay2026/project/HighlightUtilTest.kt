package edu.illinois.cs.cs124.ay2026.project

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HighlightUtilTest {

    // ---- basic matching ----

    @Test
    fun singleMatchReturnsCorrectRange() {
        val ranges = findHighlightRanges("Cancer Genomics Study", "Genomics")
        assertEquals(listOf(7..14), ranges)
    }

    @Test
    fun matchAtStartOfString() {
        val ranges = findHighlightRanges("cancer research", "cancer")
        assertEquals(listOf(0..5), ranges)
    }

    @Test
    fun matchAtEndOfString() {
        val ranges = findHighlightRanges("study of cancer", "cancer")
        assertEquals(listOf(9..14), ranges)
    }

    @Test
    fun multipleMatchesReturnAllRanges() {
        val ranges = findHighlightRanges("cat and catfish and caterpillar", "cat")
        assertEquals(listOf(0..2, 8..10, 20..22), ranges)
    }

    // ---- case insensitivity ----

    @Test
    fun matchIsCaseInsensitive() {
        val ranges = findHighlightRanges("CANCER research", "cancer")
        assertEquals(listOf(0..5), ranges)
    }

    @Test
    fun queryUpperCaseMatchesLowerTitle() {
        val ranges = findHighlightRanges("cancer research", "CANCER")
        assertEquals(listOf(0..5), ranges)
    }

    @Test
    fun mixedCaseQueryAndTitle() {
        val ranges = findHighlightRanges("Quantum Computing Study", "quantum")
        assertEquals(listOf(0..6), ranges)
    }

    // ---- no match ----

    @Test
    fun noMatchReturnsEmptyList() {
        val ranges = findHighlightRanges("Cancer Genomics Study", "physics")
        assertTrue(ranges.isEmpty())
    }

    // ---- edge cases ----

    @Test
    fun emptyQueryReturnsEmptyList() {
        val ranges = findHighlightRanges("Cancer Genomics Study", "")
        assertTrue(ranges.isEmpty())
    }

    @Test
    fun emptyTitleReturnsEmptyList() {
        val ranges = findHighlightRanges("", "cancer")
        assertTrue(ranges.isEmpty())
    }

    @Test
    fun queryLongerThanTitleReturnsEmpty() {
        val ranges = findHighlightRanges("hi", "hello world")
        assertTrue(ranges.isEmpty())
    }

    @Test
    fun exactFullTitleMatch() {
        val ranges = findHighlightRanges("cancer", "cancer")
        assertEquals(listOf(0..5), ranges)
    }
}

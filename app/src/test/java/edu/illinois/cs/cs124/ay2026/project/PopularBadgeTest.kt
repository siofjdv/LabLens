package edu.illinois.cs.cs124.ay2026.project

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PopularBadgeTest {

    // ---- isPopular threshold ----

    @Test
    fun notPopularWithZeroSaves() {
        assertFalse(isPopular(0))
    }

    @Test
    fun notPopularWithOneSave() {
        assertFalse(isPopular(1))
    }

    @Test
    fun notPopularWithTwoSaves() {
        assertFalse(isPopular(2))
    }

    @Test
    fun popularAtExactlyThreeSaves() {
        assertTrue(isPopular(3))
    }

    @Test
    fun popularAboveThreshold() {
        assertTrue(isPopular(10))
    }

    // ---- popularIds ----

    @Test
    fun popularIdsEmptyMapReturnsEmptySet() {
        assertEquals(emptySet<String>(), popularIds(emptyMap()))
    }

    @Test
    fun popularIdsAllBelowThresholdReturnsEmpty() {
        val counts = mapOf("a" to 0, "b" to 1, "c" to 2)
        assertEquals(emptySet<String>(), popularIds(counts))
    }

    @Test
    fun popularIdsReturnsOnlyIdsAtOrAboveThreshold() {
        val counts = mapOf("a" to 1, "b" to 3, "c" to 5, "d" to 2)
        assertEquals(setOf("b", "c"), popularIds(counts))
    }

    @Test
    fun popularIdsExactlyAtThresholdIsIncluded() {
        val counts = mapOf("x" to 3)
        assertEquals(setOf("x"), popularIds(counts))
    }

    @Test
    fun popularIdsAllAboveThresholdReturnsAll() {
        val counts = mapOf("p" to 4, "q" to 7, "r" to 3)
        assertEquals(setOf("p", "q", "r"), popularIds(counts))
    }
}

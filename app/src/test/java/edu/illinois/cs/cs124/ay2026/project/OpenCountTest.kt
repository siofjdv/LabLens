package edu.illinois.cs.cs124.ay2026.project

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OpenCountTest {

    // ---- zero opens: nothing shown ----

    @Test
    fun zeroOpensReturnsNull() {
        assertNull(formatOpenCount(0))
    }

    // ---- singular: exactly one open ----

    @Test
    fun oneOpenReturnsSingularLabel() {
        assertEquals("Viewed 1 time", formatOpenCount(1))
    }

    @Test
    fun oneOpenDoesNotUsePluralWord() {
        val label = formatOpenCount(1) ?: ""
        assertTrue("Should say 'time', not 'times'", label.contains("time") && !label.contains("times"))
    }

    // ---- plural: two or more opens ----

    @Test
    fun twoOpensReturnsPluralLabel() {
        assertEquals("Viewed 2 times", formatOpenCount(2))
    }

    @Test
    fun threeOpensReturnsPluralLabel() {
        assertEquals("Viewed 3 times", formatOpenCount(3))
    }

    @Test
    fun tenOpensReturnsPluralLabel() {
        assertEquals("Viewed 10 times", formatOpenCount(10))
    }

    @Test
    fun largeCountFormatsCorrectly() {
        assertEquals("Viewed 100 times", formatOpenCount(100))
    }

    // ---- label always contains the count ----

    @Test
    fun labelContainsCount() {
        for (n in 1..20) {
            val label = formatOpenCount(n) ?: ""
            assertTrue("Label for $n should contain '$n'", label.contains(n.toString()))
        }
    }

    // ---- label always starts with "Viewed" ----

    @Test
    fun labelStartsWithViewed() {
        for (n in 1..5) {
            val label = formatOpenCount(n) ?: ""
            assertTrue("Label should start with 'Viewed'", label.startsWith("Viewed"))
        }
    }

    // ---- plural boundary: two uses "times" ----

    @Test
    fun twoUsesTimesNotTime() {
        val label = formatOpenCount(2) ?: ""
        assertTrue(label.contains("times"))
    }

    // ---- negative guard (defensive) ----

    @Test
    fun negativeCountReturnsNull() {
        assertNull(formatOpenCount(-1))
    }
}

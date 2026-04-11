package edu.illinois.cs.cs124.ay2026.project

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReadingTimeTest {

    // ---- empty / blank abstract ----

    @Test
    fun emptyAbstractReturnsEmpty() {
        assertEquals("", estimateReadingTime(""))
    }

    @Test
    fun blankAbstractReturnsEmpty() {
        assertEquals("", estimateReadingTime("   "))
    }

    // ---- short abstracts (< 1 min at 200 wpm) ----

    @Test
    fun singleWordReturnsOneMin() {
        assertEquals("~1 min read", estimateReadingTime("hello"))
    }

    @Test
    fun oneHundredWordsReturnsOneMin() {
        val abstract = List(100) { "word" }.joinToString(" ")
        assertEquals("~1 min read", estimateReadingTime(abstract))
    }

    @Test
    fun oneNinetyNineWordsReturnsOneMin() {
        val abstract = List(199) { "word" }.joinToString(" ")
        assertEquals("~1 min read", estimateReadingTime(abstract))
    }

    // ---- boundary at 200 words ----

    @Test
    fun exactlyTwoHundredWordsReturnsOneMin() {
        // 200 words at 200 wpm = exactly 1 minute → rounds up to 1
        val abstract = List(200) { "word" }.joinToString(" ")
        assertEquals("~1 min read", estimateReadingTime(abstract))
    }

    @Test
    fun twoHundredOneWordsReturnsTwoMin() {
        val abstract = List(201) { "word" }.joinToString(" ")
        assertEquals("~2 min read", estimateReadingTime(abstract))
    }

    // ---- typical abstract lengths ----

    @Test
    fun threeHundredWordsReturnsTwoMin() {
        val abstract = List(300) { "word" }.joinToString(" ")
        assertEquals("~2 min read", estimateReadingTime(abstract))
    }

    @Test
    fun fourHundredWordsReturnsTwoMin() {
        val abstract = List(400) { "word" }.joinToString(" ")
        assertEquals("~2 min read", estimateReadingTime(abstract))
    }

    @Test
    fun fourHundredOneWordsReturnsThreeMin() {
        val abstract = List(401) { "word" }.joinToString(" ")
        assertEquals("~3 min read", estimateReadingTime(abstract))
    }

    // ---- format ----

    @Test
    fun labelStartsWithTilde() {
        val abstract = List(50) { "word" }.joinToString(" ")
        assertTrue(estimateReadingTime(abstract).startsWith("~"))
    }

    @Test
    fun labelEndsWithMinRead() {
        val abstract = List(50) { "word" }.joinToString(" ")
        assertTrue(estimateReadingTime(abstract).endsWith("min read"))
    }
}

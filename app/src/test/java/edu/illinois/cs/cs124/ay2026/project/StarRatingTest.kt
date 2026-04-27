package edu.illinois.cs.cs124.ay2026.project

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StarRatingTest {

    // ---- isValidRating ----

    @Test
    fun zeroIsValid() {
        assertTrue(isValidRating(0))
    }

    @Test
    fun oneIsValid() {
        assertTrue(isValidRating(1))
    }

    @Test
    fun fiveIsValid() {
        assertTrue(isValidRating(5))
    }

    @Test
    fun allValuesOneToFiveAreValid() {
        for (n in 1..5) assertTrue("$n should be valid", isValidRating(n))
    }

    @Test
    fun negativeIsInvalid() {
        assertFalse(isValidRating(-1))
    }

    @Test
    fun sixIsInvalid() {
        assertFalse(isValidRating(6))
    }

    @Test
    fun largeValueIsInvalid() {
        assertFalse(isValidRating(100))
    }

    // ---- ratingToStars: unrated ----

    @Test
    fun zeroRatingReturnsEmptyString() {
        assertEquals("", ratingToStars(0))
    }

    // ---- ratingToStars: filled star count ----

    @Test
    fun oneStarHasOneFilledStar() {
        assertEquals(1, ratingToStars(1).count { it == '★' })
    }

    @Test
    fun twoStarsHasTwoFilledStars() {
        assertEquals(2, ratingToStars(2).count { it == '★' })
    }

    @Test
    fun threeStarsHasThreeFilledStars() {
        assertEquals(3, ratingToStars(3).count { it == '★' })
    }

    @Test
    fun fourStarsHasFourFilledStars() {
        assertEquals(4, ratingToStars(4).count { it == '★' })
    }

    @Test
    fun fiveStarsHasFiveFilledStars() {
        assertEquals(5, ratingToStars(5).count { it == '★' })
    }

    // ---- ratingToStars: empty star count ----

    @Test
    fun oneStarHasFourEmptyStars() {
        assertEquals(4, ratingToStars(1).count { it == '☆' })
    }

    @Test
    fun threeStarsHasTwoEmptyStars() {
        assertEquals(2, ratingToStars(3).count { it == '☆' })
    }

    @Test
    fun fiveStarsHasNoEmptyStars() {
        assertEquals(0, ratingToStars(5).count { it == '☆' })
    }

    // ---- ratingToStars: total length always 5 for rated ----

    @Test
    fun eachRatedValueHasFiveCharacters() {
        for (n in 1..5) {
            assertEquals("Rating $n should produce 5 chars", 5, ratingToStars(n).length)
        }
    }

    // ---- ratingToStars: exact strings ----

    @Test
    fun oneStarExactString() {
        assertEquals("★☆☆☆☆", ratingToStars(1))
    }

    @Test
    fun threeStarsExactString() {
        assertEquals("★★★☆☆", ratingToStars(3))
    }

    @Test
    fun fiveStarsExactString() {
        assertEquals("★★★★★", ratingToStars(5))
    }

    // ---- ratingToStars: filled stars precede empty stars ----

    @Test
    fun filledStarsAlwaysComeFirst() {
        for (n in 1..4) {
            val s = ratingToStars(n)
            val lastFilled = s.lastIndexOf('★')
            val firstEmpty = s.indexOf('☆')
            assertTrue("Filled stars should all precede empty stars for rating $n",
                lastFilled < firstEmpty)
        }
    }
}

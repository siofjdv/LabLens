package edu.illinois.cs.cs124.ay2026.project

import edu.illinois.cs.cs124.ay2026.project.model.SearchResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SimilarityScoreTest {

    private fun result(title: String, abstract: String = "") = SearchResult(
        "id-$title", title, "Author", abstract, "2024-01-01",
        "https://example.com", SearchResult.Source.ARXIV
    )

    // ---- boundary cases ----

    @Test
    fun identicalResultsReturnOneHundred() {
        val r = result("graphene carbon silicon", "layers study properties")
        assertEquals(100, similarityScore(r, r))
    }

    @Test
    fun disjointKeywordsReturnZero() {
        val a = result("graphene carbon layers")
        val b = result("polymer synthesis biology")
        assertEquals(0, similarityScore(a, b))
    }

    @Test
    fun bothEmptyReturnZero() {
        val a = result("")
        val b = result("")
        assertEquals(0, similarityScore(a, b))
    }

    @Test
    fun oneEmptyReturnZero() {
        val a = result("graphene carbon")
        val b = result("")
        assertEquals(0, similarityScore(a, b))
        assertEquals(0, similarityScore(b, a))
    }

    // ---- correct Jaccard calculation ----

    @Test
    fun knownJaccardTwoOutOfFive() {
        // A keywords: graphene, carbon, layers  (3 words)
        // B keywords: graphene, carbon, silicon, material  (4 words)
        // intersection = {graphene, carbon} = 2
        // union        = {graphene, carbon, layers, silicon, material} = 5
        // score = round(2/5 * 100) = 40
        val a = result("graphene carbon layers")
        val b = result("graphene carbon silicon material")
        assertEquals(40, similarityScore(a, b))
    }

    @Test
    fun knownJaccardOneOutOfThree() {
        // A: {alpha, beta}  B: {beta, gamma}
        // intersection=1, union=3  →  33
        val a = result("alpha beta")
        val b = result("beta gamma")
        assertEquals(33, similarityScore(a, b))
    }

    @Test
    fun fullOverlapReturnsOneHundred() {
        // Same keyword sets even if text differs
        val a = result("graphene carbon")
        val b = result("carbon graphene")
        assertEquals(100, similarityScore(a, b))
    }

    // ---- stop words and short words don't inflate the score ----

    @Test
    fun stopWordsNotCounted() {
        // Stop words like "the", "is", "of", "and" must not be treated as shared keywords
        val a = result("the graphene is useful")
        val b = result("the polymer is useful and stable")
        // After filtering: a={graphene, useful}, b={polymer, useful, stable}
        // intersection={useful}=1, union={graphene, useful, polymer, stable}=4  →  25
        assertEquals(25, similarityScore(a, b))
    }

    @Test
    fun shortWordsNotCounted() {
        // 1- and 2-letter tokens must be excluded
        val a = result("ai ml graphene")
        val b = result("ai ml polymer")
        // After filtering short words: a={graphene}, b={polymer}
        // intersection=0, union=2  →  0
        assertEquals(0, similarityScore(a, b))
    }

    // ---- words from title AND abstract both contribute ----

    @Test
    fun abstractWordsContributeToScore() {
        // Overlap only in the abstract
        val a = result("graphene study", "carbon atoms are present")
        val b = result("polymer research", "carbon atoms found here")
        // a={graphene, study, carbon, atoms, present}
        // b={polymer, research, carbon, atoms, found, here}  — "here" is stop word, skip
        // intersection={carbon, atoms}=2
        // union={graphene, study, carbon, atoms, present, polymer, research, found}=8
        // score = round(2/8*100) = 25
        assertEquals(25, similarityScore(a, b))
    }

    @Test
    fun titleAndAbstractCombinedAsOneBag() {
        // The keyword SET is built from title+abstract combined — duplicates don't double-count
        val a = result("graphene graphene", "graphene layers")
        val b = result("graphene carbon")
        // a unique keywords: {graphene, layers}
        // b unique keywords: {graphene, carbon}
        // intersection={graphene}=1, union={graphene, layers, carbon}=3  →  33
        assertEquals(33, similarityScore(a, b))
    }

    // ---- symmetry and range ----

    @Test
    fun scoreIsSymmetric() {
        val a = result("graphene carbon study", "layers properties")
        val b = result("graphene silicon material", "carbon nanotube")
        assertEquals(similarityScore(a, b), similarityScore(b, a))
    }

    @Test
    fun scoreIsInValidRange() {
        val a = result("graphene carbon layers study properties")
        val b = result("graphene silicon polymer biology chemistry")
        val score = similarityScore(a, b)
        assertTrue(score in 0..100)
    }

    // ---- similarityLabel: human-readable description of the score ----

    @Test
    fun labelForHighScore() {
        // >= 75 should be "High"
        assertEquals("High", similarityLabel(75))
        assertEquals("High", similarityLabel(100))
    }

    @Test
    fun labelForMediumScore() {
        // 40–74 should be "Medium"
        assertEquals("Medium", similarityLabel(40))
        assertEquals("Medium", similarityLabel(74))
    }

    @Test
    fun labelForLowScore() {
        // 1–39 should be "Low"
        assertEquals("Low", similarityLabel(1))
        assertEquals("Low", similarityLabel(39))
    }

    @Test
    fun labelForZeroScore() {
        assertEquals("None", similarityLabel(0))
    }

    @Test
    fun labelBoundaryAt75IsHigh() {
        assertEquals("High", similarityLabel(75))
        assertEquals("Medium", similarityLabel(74))
    }

    @Test
    fun labelBoundaryAt40IsMedium() {
        assertEquals("Medium", similarityLabel(40))
        assertEquals("Low", similarityLabel(39))
    }
}

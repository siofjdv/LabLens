package edu.illinois.cs.cs124.ay2026.project

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AbstractSummarizerTest {

    // ---- empty / trivial inputs ----

    @Test
    fun summarizeEmptyReturnsEmpty() {
        assertEquals("", summarizeAbstract(""))
    }

    @Test
    fun summarizeBlankReturnsEmpty() {
        assertEquals("", summarizeAbstract("   "))
    }

    @Test
    fun summarizeSingleSentenceReturnsThat() {
        val text = "Graphene is a remarkable two-dimensional material."
        assertEquals(text, summarizeAbstract(text))
    }

    // ---- short texts — return all sentences unchanged ----

    @Test
    fun summarizeTwoSentencesReturnsBoth() {
        val text = "Graphene conducts electricity efficiently. It has high thermal conductivity."
        assertEquals(text, summarizeAbstract(text))
    }

    @Test
    fun summarizeExactlyMaxSentencesReturnsAll() {
        val text = "First sentence here. Second sentence here. Third sentence here."
        assertEquals(text, summarizeAbstract(text))
    }

    // ---- extraction from longer texts ----

    @Test
    fun summarizeLongTextReturnsAtMostMaxSentences() {
        val text = "We present new research. Methods were applied. Results were obtained. " +
            "Discussion follows. Conclusions are drawn."
        val result = summarizeAbstract(text)
        val count = result.split(Regex("(?<=[.!?])\\s+(?=[A-Z])")).size
        assertTrue(count <= 3)
    }

    @Test
    fun summarizeCustomMaxSentences() {
        val text = "Sentence one. Sentence two. Sentence three. Sentence four."
        val result = summarizeAbstract(text, maxSentences = 2)
        val count = result.split(Regex("(?<=[.!?])\\s+(?=[A-Z])")).size
        assertEquals(2, count)
    }

    @Test
    fun summarizeReturnsNonEmptyForNonEmptyInput() {
        val text = "Alpha sentence. Beta sentence. Gamma sentence. Delta sentence."
        assertTrue(summarizeAbstract(text).isNotEmpty())
    }

    // ---- scoring: high-frequency words drive selection ----

    @Test
    fun summarizeSelectsHighFrequencyWordSentences() {
        // "graphene" appears in s1 and s3 — those should be preferred
        val s1 = "Graphene is studied in this paper."
        val s2 = "Temperature measurement was performed."
        val s3 = "Graphene shows remarkable electrical properties."
        val s4 = "Equipment calibration was completed."
        val text = "$s1 $s2 $s3 $s4"
        val result = summarizeAbstract(text, maxSentences = 2)
        assertTrue(result.contains("Graphene"))
    }

    @Test
    fun summarizePicksDomainWordSentencesOverGenericOnes() {
        val s1 = "Neural networks classify images with high accuracy."
        val s2 = "The data was collected carefully."
        val s3 = "Neural networks outperform traditional methods."
        val s4 = "Future work may extend these findings."
        val text = "$s1 $s2 $s3 $s4"
        val result = summarizeAbstract(text, maxSentences = 2)
        assertTrue(result.lowercase().contains("neural"))
    }

    // ---- ordering: selected sentences appear in original text order ----

    @Test
    fun summarizePreservesOriginalOrder() {
        // s1 and s4 both contain "graphene" three times — highest score
        val s1 = "Graphene graphene graphene is studied in detail."
        val s2 = "Temperature was measured using a thermocouple."
        val s3 = "Voltage readings were taken at intervals."
        val s4 = "Graphene graphene graphene shows unique properties."
        val text = "$s1 $s2 $s3 $s4"
        val result = summarizeAbstract(text, maxSentences = 2)
        val idx1 = result.indexOf("is studied in detail")
        val idx4 = result.indexOf("shows unique properties")
        assertTrue(idx1 >= 0)
        assertTrue(idx4 >= 0)
        assertTrue("s1 should appear before s4 in summary", idx1 < idx4)
    }

    // ---- punctuation variety ----

    @Test
    fun summarizeHandlesExclamationAndQuestion() {
        val text = "Is graphene conductive? Yes, graphene is highly conductive! " +
            "It has many electronics applications. Further study is needed."
        val result = summarizeAbstract(text)
        assertTrue(result.isNotEmpty())
    }
}

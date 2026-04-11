package edu.illinois.cs.cs124.ay2026.project

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ApaCitationTest {

    // ---- full citation ----

    @Test
    fun fullCitationContainsTitle() {
        val citation = formatApaCitation(
            title = "Deep Learning for Materials Discovery",
            authors = "Smith, J., & Jones, M.",
            date = "2024-01-15",
            source = "arXiv",
            url = "https://arxiv.org/abs/2401.00001"
        )
        assertTrue(citation.contains("Deep Learning for Materials Discovery"))
    }

    @Test
    fun fullCitationContainsAuthors() {
        val citation = formatApaCitation(
            title = "Deep Learning for Materials Discovery",
            authors = "Smith, J., & Jones, M.",
            date = "2024-01-15",
            source = "arXiv",
            url = "https://arxiv.org/abs/2401.00001"
        )
        assertTrue(citation.contains("Smith, J., & Jones, M."))
    }

    @Test
    fun fullCitationContainsYearInParentheses() {
        val citation = formatApaCitation(
            title = "Deep Learning for Materials Discovery",
            authors = "Smith, J., & Jones, M.",
            date = "2024-01-15",
            source = "arXiv",
            url = "https://arxiv.org/abs/2401.00001"
        )
        assertTrue(citation.contains("(2024)"))
    }

    @Test
    fun fullCitationContainsSource() {
        val citation = formatApaCitation(
            title = "Deep Learning for Materials Discovery",
            authors = "Smith, J., & Jones, M.",
            date = "2024-01-15",
            source = "arXiv",
            url = "https://arxiv.org/abs/2401.00001"
        )
        assertTrue(citation.contains("arXiv"))
    }

    @Test
    fun fullCitationContainsUrl() {
        val citation = formatApaCitation(
            title = "Deep Learning for Materials Discovery",
            authors = "Smith, J., & Jones, M.",
            date = "2024-01-15",
            source = "arXiv",
            url = "https://arxiv.org/abs/2401.00001"
        )
        assertTrue(citation.contains("https://arxiv.org/abs/2401.00001"))
    }

    @Test
    fun fullCitationFormat() {
        val citation = formatApaCitation(
            title = "Deep Learning for Materials Discovery",
            authors = "Smith, J., & Jones, M.",
            date = "2024-01-15",
            source = "arXiv",
            url = "https://arxiv.org/abs/2401.00001"
        )
        val expected = "Smith, J., & Jones, M. (2024). Deep Learning for Materials Discovery." +
            " arXiv. https://arxiv.org/abs/2401.00001"
        assertEquals(expected, citation)
    }

    // ---- year extraction from different date formats ----

    @Test
    fun pubmedDateFormatExtractsYear() {
        val citation = formatApaCitation(
            title = "Protein Folding Study",
            authors = "Lee, K.",
            date = "2023 Mar",
            source = "PubMed",
            url = "https://pubmed.ncbi.nlm.nih.gov/12345678"
        )
        assertTrue(citation.contains("(2023)"))
    }

    @Test
    fun fullDateFormatExtractsYear() {
        val citation = formatApaCitation(
            title = "Crystal Structure Analysis",
            authors = "Chen, W.",
            date = "2022-07-30",
            source = "Materials Project",
            url = "https://materialsproject.org/materials/mp-123"
        )
        assertTrue(citation.contains("(2022)"))
    }

    // ---- missing fields ----

    @Test
    fun emptyAuthorsOmitsAuthorSegment() {
        val citation = formatApaCitation(
            title = "Untitled Study",
            authors = "",
            date = "2024-01-01",
            source = "arXiv",
            url = "https://arxiv.org/abs/2401.00001"
        )
        assertFalse(citation.startsWith("."))
        assertTrue(citation.contains("(2024)"))
        assertTrue(citation.contains("Untitled Study"))
    }

    @Test
    fun emptyDateOmitsYearSegment() {
        val citation = formatApaCitation(
            title = "Material XYZ",
            authors = "Wang, L.",
            date = "",
            source = "Materials Project",
            url = "https://materialsproject.org/materials/mp-456"
        )
        assertFalse(citation.contains("()"))
        assertTrue(citation.contains("Wang, L."))
        assertTrue(citation.contains("Material XYZ"))
    }

    @Test
    fun emptyUrlOmitsUrlSegment() {
        val citation = formatApaCitation(
            title = "A Study",
            authors = "Doe, J.",
            date = "2024-05-01",
            source = "arXiv",
            url = ""
        )
        assertFalse(citation.endsWith(" "))
        assertTrue(citation.contains("Doe, J."))
        assertTrue(citation.contains("A Study"))
    }
}

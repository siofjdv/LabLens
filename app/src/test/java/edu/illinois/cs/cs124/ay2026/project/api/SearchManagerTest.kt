package edu.illinois.cs.cs124.ay2026.project.api

import edu.illinois.cs.cs124.ay2026.project.model.SearchResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class SearchManagerTest {

    // ---- stub factories ----

    private fun arxivStub(vararg results: SearchResult) = object : ArxivApi(null) {
        override fun search(query: String) = results.toList()
    }

    private fun pubmedStub(vararg results: SearchResult) = object : PubMedApi(null) {
        override fun search(query: String) = results.toList()
    }

    private fun materialsStub(vararg results: SearchResult) = object : MaterialsProjectApi(null, "test-key") {
        override fun search(query: String) = results.toList()
    }

    private fun arxivFailing() = object : ArxivApi(null) {
        override fun search(query: String): List<SearchResult> = throw IOException("arXiv network error")
    }

    private fun pubmedFailing() = object : PubMedApi(null) {
        override fun search(query: String): List<SearchResult> = throw IOException("PubMed network error")
    }

    private fun materialsFailing() = object : MaterialsProjectApi(null, "test-key") {
        override fun search(query: String): List<SearchResult> = throw IOException("Materials network error")
    }

    // ---- sample results ----

    private fun arxivResult() = SearchResult(
        "arxiv_1", "Quantum Gravity", "A. Author", "Abstract text",
        "2023-01-15", "https://arxiv.org/abs/1", SearchResult.Source.ARXIV
    )

    private fun pubmedResult() = SearchResult(
        "pubmed_1", "Cancer Genomics", "B. Researcher", "",
        "2022 Mar", "https://pubmed.ncbi.nlm.nih.gov/1/", SearchResult.Source.PUBMED
    )

    private fun materialsResult() = SearchResult(
        "mp_1", "Fe2O3", "", "Fe2O3 — material ID: mp-1",
        "", "https://next-gen.materialsproject.org/materials/mp-1", SearchResult.Source.MATERIALS_PROJECT
    )

    // ---- basic merging ----

    @Test
    fun allEnabledSourcesReturnMergedResults() {
        val manager = SearchManager(
            arxivStub(arxivResult()),
            pubmedStub(pubmedResult()),
            materialsStub(materialsResult())
        )
        val results = manager.search("test")
        assertEquals(3, results.results.size)
        assertFalse(results.hasErrors())
    }

    @Test
    fun emptyQueryReturnsResultsFromAllSources() {
        val manager = SearchManager(
            arxivStub(arxivResult()),
            pubmedStub(pubmedResult()),
            materialsStub(materialsResult())
        )
        assertEquals(3, manager.search("").results.size)
    }

    @Test
    fun resultsContainCorrectSources() {
        val manager = SearchManager(
            arxivStub(arxivResult()),
            pubmedStub(pubmedResult()),
            materialsStub(materialsResult())
        )
        val sources = manager.search("test").results.map { it.source }.toSet()
        assertTrue(SearchResult.Source.ARXIV in sources)
        assertTrue(SearchResult.Source.PUBMED in sources)
        assertTrue(SearchResult.Source.MATERIALS_PROJECT in sources)
    }

    // ---- source enabling/disabling ----

    @Test
    fun disabledArxivExcludesItsResults() {
        val manager = SearchManager(
            arxivStub(arxivResult()),
            pubmedStub(pubmedResult()),
            materialsStub(materialsResult())
        )
        manager.setArxivEnabled(false)
        val results = manager.search("test")
        assertEquals(2, results.results.size)
        assertTrue(results.results.none { it.source == SearchResult.Source.ARXIV })
    }

    @Test
    fun disabledPubMedExcludesItsResults() {
        val manager = SearchManager(
            arxivStub(arxivResult()),
            pubmedStub(pubmedResult()),
            materialsStub(materialsResult())
        )
        manager.setPubMedEnabled(false)
        val results = manager.search("test")
        assertEquals(2, results.results.size)
        assertTrue(results.results.none { it.source == SearchResult.Source.PUBMED })
    }

    @Test
    fun disabledMaterialsExcludesItsResults() {
        val manager = SearchManager(
            arxivStub(arxivResult()),
            pubmedStub(pubmedResult()),
            materialsStub(materialsResult())
        )
        manager.setMaterialsProjectEnabled(false)
        val results = manager.search("test")
        assertEquals(2, results.results.size)
        assertTrue(results.results.none { it.source == SearchResult.Source.MATERIALS_PROJECT })
    }

    @Test
    fun allSourcesDisabledReturnsEmptyWithNoErrors() {
        val manager = SearchManager(
            arxivStub(arxivResult()),
            pubmedStub(pubmedResult()),
            materialsStub(materialsResult())
        )
        manager.setArxivEnabled(false)
        manager.setPubMedEnabled(false)
        manager.setMaterialsProjectEnabled(false)
        val results = manager.search("test")
        assertTrue(results.results.isEmpty())
        assertFalse(results.hasErrors())
    }

    @Test
    fun materialsSkippedWhenApiKeyEmpty() {
        val noKeyMaterials = object : MaterialsProjectApi(null, "") {
            override fun search(query: String): List<SearchResult> =
                throw AssertionError("Materials API should not be called when key is empty")
        }
        val manager = SearchManager(arxivStub(arxivResult()), pubmedStub(pubmedResult()), noKeyMaterials)
        val results = manager.search("test")
        assertEquals(2, results.results.size)
        assertFalse(results.hasErrors())
    }

    // ---- error handling ----

    @Test
    fun failingArxivRecordsErrorButReturnsOtherResults() {
        val manager = SearchManager(
            arxivFailing(),
            pubmedStub(pubmedResult()),
            materialsStub(materialsResult())
        )
        val results = manager.search("test")
        assertEquals(2, results.results.size)
        assertTrue(results.hasErrors())
        assertEquals(1, results.errors.size)
        assertTrue(results.errors[0].startsWith("ARXIV"))
    }

    @Test
    fun failingPubMedRecordsErrorButReturnsOtherResults() {
        val manager = SearchManager(
            arxivStub(arxivResult()),
            pubmedFailing(),
            materialsStub(materialsResult())
        )
        val results = manager.search("test")
        assertEquals(2, results.results.size)
        assertTrue(results.hasErrors())
        assertTrue(results.errors[0].startsWith("PUBMED"))
    }

    @Test
    fun failingMaterialsRecordsErrorButReturnsOtherResults() {
        val manager = SearchManager(
            arxivStub(arxivResult()),
            pubmedStub(pubmedResult()),
            materialsFailing()
        )
        val results = manager.search("test")
        assertEquals(2, results.results.size)
        assertTrue(results.hasErrors())
        assertTrue(results.errors[0].startsWith("MATERIALS_PROJECT"))
    }

    @Test
    fun allSourcesFailReturnEmptyResultsWithThreeErrors() {
        val manager = SearchManager(arxivFailing(), pubmedFailing(), materialsFailing())
        val results = manager.search("test")
        assertTrue(results.results.isEmpty())
        assertEquals(3, results.errors.size)
        assertTrue(results.hasErrors())
    }

    @Test
    fun partialFailurePreservesSuccessfulSourceResults() {
        val manager = SearchManager(
            arxivFailing(),
            pubmedStub(pubmedResult()),
            materialsStub(materialsResult())
        )
        val results = manager.search("test")
        assertTrue(results.results.any { it.source == SearchResult.Source.PUBMED })
        assertTrue(results.results.any { it.source == SearchResult.Source.MATERIALS_PROJECT })
        assertFalse(results.results.any { it.source == SearchResult.Source.ARXIV })
    }

    @Test
    fun errorMessageContainsSourceName() {
        val manager = SearchManager(arxivFailing(), pubmedFailing(), materialsFailing())
        val errors = manager.search("test").errors
        assertTrue(errors.any { it.startsWith("ARXIV") })
        assertTrue(errors.any { it.startsWith("PUBMED") })
        assertTrue(errors.any { it.startsWith("MATERIALS_PROJECT") })
    }

    // ---- SearchResults model ----

    @Test
    fun hasErrorsReturnsFalseWhenNoErrors() {
        val sr = SearchResult.SearchResults(listOf(arxivResult()), emptyList())
        assertFalse(sr.hasErrors())
    }

    @Test
    fun hasErrorsReturnsTrueWhenErrorsPresent() {
        val sr = SearchResult.SearchResults(emptyList(), listOf("ARXIV: connection failed"))
        assertTrue(sr.hasErrors())
    }
}

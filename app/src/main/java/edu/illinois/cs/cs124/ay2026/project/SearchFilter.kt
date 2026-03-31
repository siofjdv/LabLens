package edu.illinois.cs.cs124.ay2026.project

import edu.illinois.cs.cs124.ay2026.project.model.SearchResult

/** Holds the active filter state and applies it to a list of results. */
data class SearchFilter(
    val sources: Set<SearchResult.Source> = emptySet(),
    val yearFrom: Int? = null,
    val yearTo: Int? = null
) {
    fun isActive() = sources.isNotEmpty() || yearFrom != null || yearTo != null

    fun apply(results: List<SearchResult>): List<SearchResult> = results.filter { matches(it) }

    private fun matches(result: SearchResult): Boolean {
        if (sources.isNotEmpty() && result.source !in sources) return false
        if (yearFrom != null || yearTo != null) {
            val year = result.publicationDate.take(4).toIntOrNull()
            // If date is missing or unparseable, include the result anyway
            if (year != null) {
                if (yearFrom != null && year < yearFrom) return false
                if (yearTo != null && year > yearTo) return false
            }
        }
        return true
    }
}

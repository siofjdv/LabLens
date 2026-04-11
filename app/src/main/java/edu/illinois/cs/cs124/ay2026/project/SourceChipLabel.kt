package edu.illinois.cs.cs124.ay2026.project

import edu.illinois.cs.cs124.ay2026.project.model.SearchResult

/**
 * Returns the display label for a source filter chip.
 *
 * While results are still loading ([results] is empty) the plain source name is returned
 * so chips don't show "(0)" during the loading state. Once results are available the count
 * of results from that source is appended in parentheses, e.g. "arXiv (12)".
 */
fun sourceChipLabel(source: SearchResult.Source, results: List<SearchResult>): String {
    val name = when (source) {
        SearchResult.Source.ARXIV -> "arXiv"
        SearchResult.Source.PUBMED -> "PubMed"
        SearchResult.Source.MATERIALS_PROJECT -> "Materials Project"
    }
    if (results.isEmpty()) return name
    val count = results.count { it.source == source }
    return "$name ($count)"
}

package edu.illinois.cs.cs124.ay2026.project

import edu.illinois.cs.cs124.ay2026.project.model.SearchResult

/** Key details extracted from a [SearchResult] for display in a preview bottom sheet. */
data class SearchResultPreview(
    val title: String,
    val source: String,
    val authors: String,
    val date: String,
    val abstractSummary: String,
    val readingTime: String
)

/** Builds a [SearchResultPreview] from a [SearchResult]. */
fun buildPreview(result: SearchResult): SearchResultPreview = SearchResultPreview(
    title = result.title,
    source = result.sourceLabel,
    authors = result.authors,
    date = result.publicationDate,
    abstractSummary = summarizeAbstract(result.abstractText),
    readingTime = estimateReadingTime(result.abstractText)
)

package edu.illinois.cs.cs124.ay2026.project

import edu.illinois.cs.cs124.ay2026.project.model.SearchResult

/** The subject line and body text used when sharing a search result via Android's share sheet. */
data class SharePayload(
    val subject: String,
    val text: String,
    val hasUrl: Boolean
)

/** Builds a [SharePayload] for [result], matching the format used in DetailActivity. */
fun buildSharePayload(result: SearchResult): SharePayload {
    val text = if (result.url.isNotEmpty()) "${result.title}\n${result.url}" else result.title
    return SharePayload(
        subject = result.title,
        text = text,
        hasUrl = result.url.isNotEmpty()
    )
}

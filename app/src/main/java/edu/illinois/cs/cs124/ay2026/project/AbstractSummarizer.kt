package edu.illinois.cs.cs124.ay2026.project

private val STOP_WORDS = setOf(
    "a", "an", "the", "is", "are", "was", "were", "be", "been", "being",
    "have", "has", "had", "do", "does", "did", "will", "would", "could",
    "should", "may", "might", "can", "to", "of", "in", "on", "at", "by",
    "for", "with", "as", "and", "but", "or", "not", "that", "this",
    "these", "those", "it", "its", "we", "our", "their", "they", "from",
    "which", "also", "such", "both", "than", "more", "other", "all"
)

private val SENTENCE_BOUNDARY = Regex("(?<=[.!?])\\s+(?=[A-Z])")

/**
 * Extracts the [maxSentences] most important sentences from [text] using
 * word-frequency scoring. Sentences are returned in their original order.
 * Returns the full text if it has [maxSentences] or fewer sentences.
 */
fun summarizeAbstract(text: String, maxSentences: Int = 3): String {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return ""

    val sentences = trimmed.split(SENTENCE_BOUNDARY).filter { it.isNotBlank() }
    if (sentences.size <= maxSentences) return trimmed

    // Count how often each content word appears across all sentences.
    val wordFreq = mutableMapOf<String, Int>()
    for (sentence in sentences) {
        for (word in sentence.split(Regex("\\W+"))) {
            val w = word.lowercase()
            if (w.isNotEmpty() && w !in STOP_WORDS) {
                wordFreq[w] = (wordFreq[w] ?: 0) + 1
            }
        }
    }

    // Score each sentence as the sum of its content-word frequencies.
    val scores = sentences.map { sentence ->
        sentence.split(Regex("\\W+"))
            .sumOf { word ->
                val w = word.lowercase()
                if (w.isNotEmpty() && w !in STOP_WORDS) wordFreq[w] ?: 0 else 0
            }
    }

    // Pick the top-scoring sentence indices, then return them in original order.
    val topIndices = scores.indices
        .sortedByDescending { scores[it] }
        .take(maxSentences)
        .toSortedSet()

    return sentences.filterIndexed { i, _ -> i in topIndices }.joinToString(" ")
}

package edu.illinois.cs.cs124.ay2026.project

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.temporal.ChronoUnit
import java.util.Locale

/** How fresh a result's publication date is relative to today. */
enum class FreshnessLevel { NEW, RECENT, NONE }

private const val NEW_DAYS = 30L
private const val RECENT_DAYS = 365L

// arXiv: "2024-04-20"
private val ISO_DATE = DateTimeFormatter.ISO_LOCAL_DATE

// PubMed full: "2024 Apr 15"
private val PUBMED_FULL = DateTimeFormatter.ofPattern("yyyy MMM d", Locale.ENGLISH)

// PubMed year+month: "2024 Apr"
private val PUBMED_MONTH = DateTimeFormatter.ofPattern("yyyy MMM", Locale.ENGLISH)

/**
 * Parses [date] using all known source formats, returning a [LocalDate] or null if
 * the string is empty, unrecognised, or represents a season rather than a month.
 */
private fun parseDate(date: String): LocalDate? {
    if (date.isBlank()) return null

    // ISO: "2024-04-20"
    runCatching { return LocalDate.parse(date, ISO_DATE) }

    // PubMed full: "2024 Apr 15"
    runCatching { return LocalDate.parse(date, PUBMED_FULL) }

    // PubMed year+month: "2024 Apr" → use first day of that month
    runCatching {
        val ym = java.time.YearMonth.parse(date, PUBMED_MONTH)
        return ym.atDay(1)
    }

    // PubMed year-only: "2024" → use January 1
    runCatching {
        val year = date.trim().toInt()
        if (year in 1900..2100) return LocalDate.of(year, 1, 1)
    }

    return null
}

/**
 * Returns the [FreshnessLevel] of a result given its [publicationDate] string and the
 * reference [today] date (defaults to the current date, injectable for testing).
 */
fun freshnessLevel(publicationDate: String, today: LocalDate = LocalDate.now()): FreshnessLevel {
    val published = parseDate(publicationDate) ?: return FreshnessLevel.NONE
    val days = ChronoUnit.DAYS.between(published, today)
    return when {
        days <= NEW_DAYS -> FreshnessLevel.NEW
        days <= RECENT_DAYS -> FreshnessLevel.RECENT
        else -> FreshnessLevel.NONE
    }
}

/**
 * Returns the display label for [level], or null when no badge should be shown.
 * Null means the UI should hide the badge entirely.
 */
fun freshnessLabel(level: FreshnessLevel): String? = when (level) {
    FreshnessLevel.NEW -> "New"
    FreshnessLevel.RECENT -> "Recent"
    FreshnessLevel.NONE -> null
}

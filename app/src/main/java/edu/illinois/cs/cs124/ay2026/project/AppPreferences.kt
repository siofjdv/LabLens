package edu.illinois.cs.cs124.ay2026.project

import android.content.Context
import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.google.gson.reflect.TypeToken
import edu.illinois.cs.cs124.ay2026.project.model.SearchResult

/** Persists user preferences across sessions using SharedPreferences. */
class AppPreferences(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var arxivEnabled: Boolean
        get() = prefs.getBoolean(KEY_ARXIV, true)
        set(value) = prefs.edit().putBoolean(KEY_ARXIV, value).apply()

    var pubmedEnabled: Boolean
        get() = prefs.getBoolean(KEY_PUBMED, true)
        set(value) = prefs.edit().putBoolean(KEY_PUBMED, value).apply()

    var materialsEnabled: Boolean
        get() = prefs.getBoolean(KEY_MATERIALS, true)
        set(value) = prefs.edit().putBoolean(KEY_MATERIALS, value).apply()

    /** Returns the set of sources the user has enabled. All three on by default. */
    fun enabledSources(): Set<SearchResult.Source> = buildSet {
        if (arxivEnabled) add(SearchResult.Source.ARXIV)
        if (pubmedEnabled) add(SearchResult.Source.PUBMED)
        if (materialsEnabled) add(SearchResult.Source.MATERIALS_PROJECT)
    }

    /**
     * Most-recent-first list of past queries, capped at [MAX_HISTORY] entries.
     * Stored as a newline-delimited string so order is preserved.
     */
    var searchHistory: List<String>
        get() {
            val raw = prefs.getString(KEY_HISTORY, "") ?: ""
            return if (raw.isEmpty()) emptyList() else raw.split("\n")
        }
        private set(value) {
            prefs.edit().putString(KEY_HISTORY, value.joinToString("\n")).apply()
        }

    /** Adds [query] to the top of the history, removing any duplicate and capping at 10. */
    fun addToHistory(query: String) {
        val updated = (listOf(query) + searchHistory.filter { it != query }).take(MAX_HISTORY)
        searchHistory = updated
    }

    /** Removes [query] from history. No-op if not present. */
    fun removeFromHistory(query: String) {
        searchHistory = deleteHistoryEntry(searchHistory, query)
    }

    /** Removes all entries from search history. */
    fun clearSearchHistory() {
        searchHistory = clearHistory(searchHistory)
    }

    /** Returns how many times [id] has ever been saved (persists across unsave/re-save). */
    fun getSaveCount(id: String): Int = prefs.getInt("$KEY_SAVE_COUNT_PREFIX$id", 0)

    /** Increments the all-time save count for [id] by 1. */
    fun incrementSaveCount(id: String) {
        prefs.edit().putInt("$KEY_SAVE_COUNT_PREFIX$id", getSaveCount(id) + 1).apply()
    }

    /** Returns how many times the detail screen for [id] has been opened. */
    fun getOpenCount(id: String): Int = prefs.getInt("$KEY_OPEN_COUNT_PREFIX$id", 0)

    /** Increments the open count for [id] by 1 and returns the new total. */
    fun incrementOpenCount(id: String): Int {
        val next = getOpenCount(id) + 1
        prefs.edit().putInt("$KEY_OPEN_COUNT_PREFIX$id", next).apply()
        return next
    }

    /** The last 10 items the user opened in the detail screen, most-recent first. */
    var recentlyViewed: List<RecentlyViewedItem>
        get() {
            val json = prefs.getString(KEY_RECENTLY_VIEWED, null) ?: return emptyList()
            return try {
                val type = object : TypeToken<List<RecentlyViewedItem>>() {}.type
                gson.fromJson(json, type) ?: emptyList()
            } catch (_: JsonParseException) {
                emptyList()
            }
        }
        private set(value) {
            prefs.edit().putString(KEY_RECENTLY_VIEWED, gson.toJson(value)).apply()
        }

    /** Records that the user opened [item] in the detail screen. */
    fun recordRecentlyViewed(item: RecentlyViewedItem) {
        recentlyViewed = addToRecentlyViewed(recentlyViewed, item)
    }

    /** Total number of searches the user has ever performed. */
    var totalSearchCount: Int
        get() = prefs.getInt(KEY_TOTAL_SEARCHES, 0)
        private set(value) = prefs.edit().putInt(KEY_TOTAL_SEARCHES, value).apply()

    /** Records that a search was performed (updates both lifetime total and today's count). */
    fun recordSearch() {
        totalSearchCount = totalSearchCount + 1
        val today = java.time.LocalDate.now().toString()
        val storedDate = prefs.getString(KEY_DAILY_DATE, null)
        val current = if (storedDate == today) prefs.getInt(KEY_DAILY_COUNT, 0) else 0
        prefs.edit()
            .putString(KEY_DAILY_DATE, today)
            .putInt(KEY_DAILY_COUNT, current + 1)
            .apply()
    }

    /** Returns the number of searches performed today (resets at midnight). */
    val todaySearchCount: Int
        get() {
            val today = java.time.LocalDate.now().toString()
            val storedDate = prefs.getString(KEY_DAILY_DATE, null)
            return if (storedDate == today) prefs.getInt(KEY_DAILY_COUNT, 0) else 0
        }

    /**
     * Full query log (with repetitions) used for frequency analytics, capped at [MAX_QUERY_LOG].
     * Stored as a newline-delimited string; blank lines are ignored on read.
     */
    private var queryLog: List<String>
        get() {
            val raw = prefs.getString(KEY_QUERY_LOG, "") ?: ""
            return if (raw.isEmpty()) emptyList() else raw.split("\n").filter { it.isNotBlank() }
        }
        set(value) {
            prefs.edit().putString(KEY_QUERY_LOG, value.joinToString("\n")).apply()
        }

    /** Appends [query] to the frequency log, preserving up to [MAX_QUERY_LOG] entries. */
    fun recordSearchQuery(query: String) {
        if (query.isBlank()) return
        queryLog = (queryLog + query).takeLast(MAX_QUERY_LOG)
    }

    /** Returns the top [limit] most-frequent search terms from the stored log. */
    fun topSearchTerms(limit: Int = 5): List<SearchTermFrequency> =
        topSearchTerms(queryLog, limit)

    /** Whether haptic feedback fires on save and copy-citation actions. Defaults to true. */
    var hapticFeedbackEnabled: Boolean
        get() = prefs.getBoolean(KEY_HAPTIC, true)
        set(value) = prefs.edit().putBoolean(KEY_HAPTIC, value).apply()

    /** The user's preferred network timeout. Defaults to TEN (10 seconds). */
    var networkTimeoutPreference: NetworkTimeoutPreference
        get() {
            val name = prefs.getString(KEY_NETWORK_TIMEOUT, NetworkTimeoutPreference.TEN.name)
                ?: NetworkTimeoutPreference.TEN.name
            return try { NetworkTimeoutPreference.valueOf(name) } catch (_: IllegalArgumentException) {
                NetworkTimeoutPreference.TEN
            }
        }
        set(value) = prefs.edit().putString(KEY_NETWORK_TIMEOUT, value.name).apply()

    /** The user's preferred text size. Defaults to MEDIUM (matches original layout sizes). */
    var fontSizePreference: FontSizePreference
        get() {
            val name = prefs.getString(KEY_FONT_SIZE, FontSizePreference.MEDIUM.name)
                ?: FontSizePreference.MEDIUM.name
            return try { FontSizePreference.valueOf(name) } catch (_: IllegalArgumentException) {
                FontSizePreference.MEDIUM
            }
        }
        set(value) = prefs.edit().putString(KEY_FONT_SIZE, value.name).apply()

    companion object {
        private const val PREFS_NAME = "lablens_prefs"
        private const val KEY_ARXIV = "source_arxiv"
        private const val KEY_PUBMED = "source_pubmed"
        private const val KEY_MATERIALS = "source_materials"
        private const val KEY_HISTORY = "search_history"
        private const val KEY_SAVE_COUNT_PREFIX = "save_count_"
        private const val KEY_OPEN_COUNT_PREFIX = "open_count_"
        private const val KEY_TOTAL_SEARCHES = "total_search_count"
        private const val KEY_RECENTLY_VIEWED = "recently_viewed"
        private const val KEY_QUERY_LOG = "query_log"
        private const val KEY_DAILY_DATE = "daily_search_date"
        private const val KEY_DAILY_COUNT = "daily_search_count"
        private const val KEY_FONT_SIZE = "font_size_preference"
        private const val KEY_NETWORK_TIMEOUT = "network_timeout_preference"
        private const val KEY_HAPTIC = "haptic_feedback_enabled"
        private const val MAX_HISTORY = 10
        private const val MAX_QUERY_LOG = 200
        private val gson = Gson()
    }
}

package edu.illinois.cs.cs124.ay2026.project

import android.content.Context
import com.google.gson.Gson
import com.google.gson.JsonParseException
import edu.illinois.cs.cs124.ay2026.project.model.SearchResult

/**
 * Persists the most recent search (query + results) so it can be shown immediately
 * on next launch before the live network response arrives.
 *
 * Storage is backed by SharedPreferences; serialization uses the companion-object
 * serialize/deserialize functions which are pure (no Android dependency) and testable.
 */
class SearchCache(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** Saves [query] and its [results] to persistent storage. */
    fun save(query: String, results: List<SearchResult>) {
        prefs.edit().putString(KEY_CACHE, serialize(query, results)).apply()
    }

    /**
     * Returns the cached query and results, or null if nothing has been cached yet
     * or the stored data is invalid.
     */
    fun load(): Pair<String, List<SearchResult>>? {
        val json = prefs.getString(KEY_CACHE, null) ?: return null
        return deserialize(json)
    }

    /** Removes any stored cache entry. */
    fun clear() {
        prefs.edit().remove(KEY_CACHE).apply()
    }

    // ---- DTOs used only for serialization ----

    private data class CachedEntry(val query: String, val results: List<CachedResult>)

    private data class CachedResult(
        val id: String,
        val title: String,
        val authors: String,
        val abstractText: String,
        val publicationDate: String,
        val url: String,
        val source: String
    )

    companion object {
        private const val PREFS_NAME = "lablens_search_cache"
        private const val KEY_CACHE = "last_search"
        private val gson = Gson()

        /** Serializes a query + result list to a JSON string. */
        fun serialize(query: String, results: List<SearchResult>): String {
            val dto = CachedEntry(
                query = query,
                results = results.map { r ->
                    CachedResult(
                        id = r.id,
                        title = r.title,
                        authors = r.authors,
                        abstractText = r.abstractText,
                        publicationDate = r.publicationDate,
                        url = r.url,
                        source = r.source.name
                    )
                }
            )
            return gson.toJson(dto)
        }

        /**
         * Parses a JSON string produced by [serialize] back into a query/results pair.
         * Returns null if the string is empty, malformed, or missing required fields.
         */
        fun deserialize(json: String): Pair<String, List<SearchResult>>? {
            if (json.isBlank()) return null
            return try {
                val entry = gson.fromJson(json, CachedEntry::class.java) ?: return null
                if (entry.query == null || entry.results == null) return null
                val results = entry.results.map { r ->
                    SearchResult(
                        r.id,
                        r.title,
                        r.authors,
                        r.abstractText,
                        r.publicationDate,
                        r.url,
                        SearchResult.Source.valueOf(r.source)
                    )
                }
                Pair(entry.query, results)
            } catch (_: JsonParseException) {
                null
            } catch (_: IllegalArgumentException) {
                // valueOf() throws if enum name is unrecognised
                null
            } catch (_: NullPointerException) {
                null
            }
        }
    }
}

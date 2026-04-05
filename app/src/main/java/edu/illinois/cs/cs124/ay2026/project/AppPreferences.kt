package edu.illinois.cs.cs124.ay2026.project

import android.content.Context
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

    companion object {
        private const val PREFS_NAME = "lablens_prefs"
        private const val KEY_ARXIV = "source_arxiv"
        private const val KEY_PUBMED = "source_pubmed"
        private const val KEY_MATERIALS = "source_materials"
    }
}

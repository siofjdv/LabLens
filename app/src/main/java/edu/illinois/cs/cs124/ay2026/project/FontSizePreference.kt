package edu.illinois.cs.cs124.ay2026.project

/** User-selectable text size preference shown in Settings. */
enum class FontSizePreference { SMALL, MEDIUM, LARGE }

// ---- Search-result list card (item_search_result.xml) ----

/** Title size (sp) for result cards. Medium matches the current layout default of 15sp. */
fun listTitleTextSizeSp(pref: FontSizePreference): Float = when (pref) {
    FontSizePreference.SMALL  -> 13f
    FontSizePreference.MEDIUM -> 15f
    FontSizePreference.LARGE  -> 18f
}

/** Abstract snippet size (sp) for result cards. Medium matches the layout default of 13sp. */
fun listAbstractTextSizeSp(pref: FontSizePreference): Float = when (pref) {
    FontSizePreference.SMALL  -> 11f
    FontSizePreference.MEDIUM -> 13f
    FontSizePreference.LARGE  -> 16f
}

// ---- Detail screen (activity_detail.xml) ----

/** Title size (sp) for the detail screen. Medium matches the layout default of 20sp. */
fun detailTitleTextSizeSp(pref: FontSizePreference): Float = when (pref) {
    FontSizePreference.SMALL  -> 17f
    FontSizePreference.MEDIUM -> 20f
    FontSizePreference.LARGE  -> 24f
}

/** Abstract size (sp) for the detail screen. Medium matches the layout default of 16sp. */
fun detailAbstractTextSizeSp(pref: FontSizePreference): Float = when (pref) {
    FontSizePreference.SMALL  -> 14f
    FontSizePreference.MEDIUM -> 16f
    FontSizePreference.LARGE  -> 20f
}

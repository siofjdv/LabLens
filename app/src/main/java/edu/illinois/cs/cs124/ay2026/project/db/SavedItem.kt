package edu.illinois.cs.cs124.ay2026.project.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/** A search result the user has saved locally. */
@Entity(tableName = "saved_items")
data class SavedItem(
    @PrimaryKey val id: String,
    val title: String,
    val authors: String,
    val abstractText: String,
    val publicationDate: String,
    val source: String,
    val url: String,
    val dateSaved: Long = System.currentTimeMillis(),
    val note: String = "",
    val tags: String = "",
    val collection: String = "",
    val pinned: Boolean = false,
    val colorLabel: String = "",
    val reminderTime: Long = 0L,
    val rating: Int = 0
)

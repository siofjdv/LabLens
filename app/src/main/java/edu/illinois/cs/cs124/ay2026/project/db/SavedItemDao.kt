package edu.illinois.cs.cs124.ay2026.project.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

// Each function maps to a distinct, single-column database operation; splitting this DAO would
// add unnecessary indirection without improving clarity.
@Suppress("TooManyFunctions")
@Dao
interface SavedItemDao {
    @Query("SELECT * FROM saved_items ORDER BY dateSaved DESC")
    fun getAll(): List<SavedItem>

    @Query("SELECT COUNT(*) FROM saved_items WHERE id = :id")
    fun isSaved(id: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(item: SavedItem)

    @Query("SELECT * FROM saved_items WHERE id = :id LIMIT 1")
    fun getById(id: String): SavedItem?

    @Query("UPDATE saved_items SET note = :note WHERE id = :id")
    fun updateNote(id: String, note: String)

    @Query("UPDATE saved_items SET tags = :tags WHERE id = :id")
    fun updateTags(id: String, tags: String)

    @Query("UPDATE saved_items SET collection = :collection WHERE id = :id")
    fun updateCollection(id: String, collection: String)

    @Query("UPDATE saved_items SET pinned = :pinned WHERE id = :id")
    fun updatePinned(id: String, pinned: Boolean)

    @Query("UPDATE saved_items SET colorLabel = :colorLabel WHERE id = :id")
    fun updateColorLabel(id: String, colorLabel: String)

    @Query("UPDATE saved_items SET reminderTime = :reminderTime WHERE id = :id")
    fun updateReminderTime(id: String, reminderTime: Long)

    @Query("UPDATE saved_items SET rating = :rating WHERE id = :id")
    fun updateRating(id: String, rating: Int)

    @Query("DELETE FROM saved_items WHERE id = :id")
    fun delete(id: String)

    @Query("DELETE FROM saved_items")
    fun deleteAll()
}

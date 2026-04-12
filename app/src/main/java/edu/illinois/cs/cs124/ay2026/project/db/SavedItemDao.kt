package edu.illinois.cs.cs124.ay2026.project.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface SavedItemDao {
    @Query("SELECT * FROM saved_items ORDER BY dateSaved DESC")
    fun getAll(): List<SavedItem>

    @Query("SELECT COUNT(*) FROM saved_items WHERE id = :id")
    fun isSaved(id: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(item: SavedItem)

    @Query("SELECT note FROM saved_items WHERE id = :id")
    fun getNote(id: String): String?

    @Query("UPDATE saved_items SET note = :note WHERE id = :id")
    fun updateNote(id: String, note: String)

    @Query("SELECT tags FROM saved_items WHERE id = :id")
    fun getTags(id: String): String?

    @Query("UPDATE saved_items SET tags = :tags WHERE id = :id")
    fun updateTags(id: String, tags: String)

    @Query("DELETE FROM saved_items WHERE id = :id")
    fun delete(id: String)

    @Query("DELETE FROM saved_items")
    fun deleteAll()
}

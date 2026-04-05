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

    @Query("DELETE FROM saved_items WHERE id = :id")
    fun delete(id: String)

    @Query("DELETE FROM saved_items")
    fun deleteAll()
}

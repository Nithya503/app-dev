package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedIdeaDao {
    @Query("SELECT * FROM saved_ideas ORDER BY timestamp DESC")
    fun getAllSavedIdeas(): Flow<List<SavedIdeaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedIdea(idea: SavedIdeaEntity)

    @Update
    suspend fun updateSavedIdea(idea: SavedIdeaEntity)

    @Query("DELETE FROM saved_ideas WHERE id = :id")
    suspend fun deleteSavedIdea(id: Int)

    @Query("SELECT * FROM saved_ideas WHERE title = :title LIMIT 1")
    suspend fun getSavedIdeaByTitle(title: String): SavedIdeaEntity?
}

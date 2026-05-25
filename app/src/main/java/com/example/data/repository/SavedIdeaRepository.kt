package com.example.data.repository

import com.example.data.local.SavedIdeaDao
import com.example.data.local.SavedIdeaEntity
import kotlinx.coroutines.flow.Flow

class SavedIdeaRepository(private val savedIdeaDao: SavedIdeaDao) {
    val allSavedIdeas: Flow<List<SavedIdeaEntity>> = savedIdeaDao.getAllSavedIdeas()

    suspend fun insert(idea: SavedIdeaEntity) {
        savedIdeaDao.insertSavedIdea(idea)
    }

    suspend fun update(idea: SavedIdeaEntity) {
        savedIdeaDao.updateSavedIdea(idea)
    }

    suspend fun delete(id: Int) {
        savedIdeaDao.deleteSavedIdea(id)
    }

    suspend fun getSavedIdeaByTitle(title: String): SavedIdeaEntity? {
        return savedIdeaDao.getSavedIdeaByTitle(title)
    }
}

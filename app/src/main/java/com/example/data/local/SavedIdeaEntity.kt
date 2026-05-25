package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_ideas")
data class SavedIdeaEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val tagline: String,
    val description: String,
    val category: String,
    val targetAudience: String,
    val complexity: String,
    val monetization: String,
    val demandScore: Int,
    val demandTrend: String,
    val featuresString: String, // Newline separated
    val techStackString: String, // Newline separated
    val developerNotes: String = "",
    val completedChecklistJson: String = "[]", // JSON/String list representing completed steps (e.g. "ui,models,room,retrofit")
    val timestamp: Long = System.currentTimeMillis()
)

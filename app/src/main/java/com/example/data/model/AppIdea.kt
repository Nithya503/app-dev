package com.example.data.model

import com.squareup.moshi.JsonClass

enum class IdeaCategory(val displayName: String, val iconName: String) {
    AI_AUTOMATION("AI & Productivity", "smart_toy"),
    GREEN_TECH("Susty & GreenTech", "eco"),
    LOCAL_COMMUNITY("Local P2P Exchange", "group"),
    ED_TECH("Micro-Learning Accelerator", "school"),
    FIN_TECH("Smart Personal Finance", "payments"),
    HEALTH_WELLNESS("Privacy Health & Habits", "favorite")
}

@JsonClass(generateAdapter = true)
data class AppIdea(
    val title: String,
    val tagline: String,
    val description: String,
    val category: IdeaCategory,
    val targetAudience: String,
    val complexity: String, // Easy, Medium, Hard
    val monetization: String,
    val demandScore: Int, // e.g. 92 (out of 100)
    val demandTrend: String, // e.g. "+42% YoY growth"
    val features: List<String>,
    val techStack: List<String>
)

package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.api.Content
import com.example.data.api.GeminiRequest
import com.example.data.api.GenerationConfig
import com.example.data.api.Part
import com.example.data.api.RetrofitClient
import com.example.data.local.AppDatabase
import com.example.data.local.SavedIdeaEntity
import com.example.data.model.AppIdea
import com.example.data.model.IdeaCategory
import com.example.data.repository.SavedIdeaRepository
import com.squareup.moshi.JsonAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface GeneratorUiState {
    object Idle : GeneratorUiState
    object Loading : GeneratorUiState
    data class Success(val idea: AppIdea) : GeneratorUiState
    data class Error(val message: String) : GeneratorUiState
}

class AppIdeaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SavedIdeaRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = SavedIdeaRepository(database.savedIdeaDao())
    }

    // Bookmarked ideas list observed reactively from Room DB
    val savedIdeas: StateFlow<List<SavedIdeaEntity>> = repository.allSavedIdeas
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Current screen layout selections
    private val _selectedTab = MutableStateFlow(0) // 0: Explore, 1: AI Generator, 2: Bookmarked Vault
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _selectedPresetCategory = MutableStateFlow<IdeaCategory?>(null) // null means show all
    val selectedPresetCategory: StateFlow<IdeaCategory?> = _selectedPresetCategory.asStateFlow()

    private val _selectedDetailIdeaName = MutableStateFlow<String?>(null) // To view details of an idea
    val selectedDetailIdeaName: StateFlow<String?> = _selectedDetailIdeaName.asStateFlow()

    // Form states for AI Generator
    val generatorCategory = MutableStateFlow(IdeaCategory.AI_AUTOMATION)
    val generatorAudience = MutableStateFlow("General Enthusiasts")
    val generatorComplexity = MutableStateFlow("Medium")

    // UI state for Gemini Generator API
    private val _generatorUiState = MutableStateFlow<GeneratorUiState>(GeneratorUiState.Idle)
    val generatorUiState: StateFlow<GeneratorUiState> = _generatorUiState.asStateFlow()

    fun selectTab(tab: Int) {
        _selectedTab.value = tab
        _selectedDetailIdeaName.value = null // Clear detail view when switching tab
    }

    fun selectPresetCategory(category: IdeaCategory?) {
        _selectedPresetCategory.value = category
    }

    fun viewIdeaDetail(title: String?) {
        _selectedDetailIdeaName.value = title
    }

    // Check if an idea title is currently bookmarked
    fun isBookmarked(title: String): Boolean {
        return savedIdeas.value.any { it.title.equals(title, ignoreCase = true) }
    }

    // Bookmark / Unbookmark an idea
    fun toggleBookmark(idea: AppIdea) {
        viewModelScope.launch {
            val existing = repository.getSavedIdeaByTitle(idea.title)
            if (existing != null) {
                repository.delete(existing.id)
            } else {
                val entity = SavedIdeaEntity(
                    title = idea.title,
                    tagline = idea.tagline,
                    description = idea.description,
                    category = idea.category.name,
                    targetAudience = idea.targetAudience,
                    complexity = idea.complexity,
                    monetization = idea.monetization,
                    demandScore = idea.demandScore,
                    demandTrend = idea.demandTrend,
                    featuresString = idea.features.joinToString("\n"),
                    techStackString = idea.techStack.joinToString("\n")
                )
                repository.insert(entity)
            }
        }
    }

    // Toggle a step inside the bookmark's local developer checklist
    fun toggleChecklistItem(entityId: Int, step: String) {
        viewModelScope.launch {
            val allList = savedIdeas.value
            val entity = allList.find { it.id == entityId } ?: return@launch
            
            val currentSteps = entity.completedChecklistJson
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .toMutableList()

            if (currentSteps.contains(step)) {
                currentSteps.remove(step)
            } else {
                currentSteps.add(step)
            }

            val updatedEntity = entity.copy(
                completedChecklistJson = currentSteps.joinToString(",")
            )
            repository.update(updatedEntity)
        }
    }

    // Save customized development notes
    fun updateDeveloperNotes(entityId: Int, notes: String) {
        viewModelScope.launch {
            val allList = savedIdeas.value
            val entity = allList.find { it.id == entityId } ?: return@launch
            val updatedEntity = entity.copy(developerNotes = notes)
            repository.update(updatedEntity)
        }
    }

    // Delete a bookmark outright
    fun deleteSavedIdea(entityId: Int) {
        viewModelScope.launch {
            repository.delete(entityId)
            _selectedDetailIdeaName.value = null // Go back if viewing details
        }
    }

    // Quick reset the generator UI state
    fun resetGenerator() {
        _generatorUiState.value = GeneratorUiState.Idle
    }

    // Trigger Gemini-3.5-Flash to generate a tailored app idea
    fun generateCustomAppIdea() {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            _generatorUiState.value = GeneratorUiState.Error(
                "Gemini API key is not configured yet. Please configure GEMINI_API_KEY securely in your AI Studio Secrets Panel, or explore the preset high-demand app concepts!"
            )
            return
        }

        viewModelScope.launch {
            _generatorUiState.value = GeneratorUiState.Loading
            
            val category = generatorCategory.value
            val audience = generatorAudience.value
            val complexity = generatorComplexity.value

            val prompt = """
                Generate a highly innovative, buildable app idea in high demand.
                The app category is: ${category.displayName} (${category.name})
                The target audience is: $audience
                Maximum difficulty complexity is: $complexity
                
                You must provide an answer strictly in a valid JSON format matching this schema closely:
                {
                  "title": "A short, memorable app name",
                  "tagline": "A compelling, distinct 1-sentence sales pitch",
                  "description": "Comprehensive explanation of what the app does, why it is needed, and how it solves real problems.",
                  "category": "${category.name}",
                  "targetAudience": "Explicit description of who this is built for",
                  "complexity": "$complexity",
                  "monetization": "Actionable monetization plans (e.g., local ads, freemium API tiers, licensing, one-time items)",
                  "demandScore": 92,
                  "demandTrend": "A tangible market trajectory statistic (e.g. +48% YoY growth in secure on-device analytics)",
                  "features": [
                    "A unique, primary core user feature",
                    "A data local aggregation or visualization milestone",
                    "An offline-friendly accessibility or utility sync layer",
                    "An automated custom reporting, sharing or trust metric tool"
                  ],
                  "techStack": [
                    "Jetpack Compose for responsive layouts",
                    "Room persistence database",
                    "Coroutines & Flow streams",
                    "A relevant API or parsing library matching the app concept",
                    "A styling or dynamic visualization library"
                  ]
                }
                Instructions:
                - Do not include any HTML styles or markdown tags.
                - Do not use markdown triple-backtick blockers like ```json or ```. Just raw plain JSON.
                - Keep the JSON syntactically flawless. Ensure commas and string escapes are handled perfectly.
            """.trimIndent()

            try {
                val systemInstruction = "You are a senior Product Manager and technical software architect specialized in modern high-demand Android mobile apps."
                val request = GeminiRequest(
                    contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                    generationConfig = GenerationConfig(
                        responseMimeType = "application/json",
                        temperature = 0.82f
                    ),
                    systemInstruction = Content(parts = listOf(Part(text = systemInstruction)))
                )

                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.service.generateContent(apiKey, request)
                }

                val rawText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (rawText != null) {
                    // Try to parse the result
                    val parsedIdea = withContext(Dispatchers.Default) {
                        tryParseAppIdea(rawText, category)
                    }
                    if (parsedIdea != null) {
                        _generatorUiState.value = GeneratorUiState.Success(parsedIdea)
                    } else {
                        _generatorUiState.value = GeneratorUiState.Error("Failed to parse the response layout from Gemini. Please try again.")
                    }
                } else {
                    _generatorUiState.value = GeneratorUiState.Error("No content candidates returned from Gemini API. Check your limits and try again.")
                }

            } catch (e: Exception) {
                _generatorUiState.value = GeneratorUiState.Error("Network error: ${e.message ?: "Unknown API exception"}")
            }
        }
    }

    private fun tryParseAppIdea(rawJson: String, defaultCategory: IdeaCategory): AppIdea? {
        val clean = cleanRawJsonString(rawJson)
        return try {
            val adapter: JsonAdapter<AppIdea> = RetrofitClient.moshiParser.adapter(AppIdea::class.java)
            adapter.fromJson(clean)
        } catch (e: Exception) {
            // Fallback parsing just in case of slight enum or layout parsing mismatches
            try {
                // Let's print or log parsing failure for debugging context if needed
                // Strip fields and parse manually, or try relaxed parsing
                tryRelaxedParsing(clean, defaultCategory)
            } catch (ex: Exception) {
                null
            }
        }
    }

    private fun cleanRawJsonString(input: String): String {
        var clean = input.trim()
        if (clean.startsWith("```json")) {
            clean = clean.substringAfter("```json")
        } else if (clean.startsWith("```")) {
            clean = clean.substringAfter("```")
        }
        if (clean.endsWith("```")) {
            clean = clean.substringBeforeLast("```")
        }
        return clean.trim()
    }

    private fun tryRelaxedParsing(json: String, defaultCategory: IdeaCategory): AppIdea? {
        // Quick extraction in case Moshi adapter fails owing to JSON string escaping issues or missing enum types
        val title = findJsonField(json, "title") ?: "AI Tailored App Concept"
        val tagline = findJsonField(json, "tagline") ?: "A dynamic high-demand solution generated on the fly."
        val description = findJsonField(json, "description") ?: "An adaptive concept incorporating specialized user tools."
        val audience = findJsonField(json, "targetAudience") ?: "Smart mobile application users."
        val complexity = findJsonField(json, "complexity") ?: "Medium"
        val monetization = findJsonField(json, "monetization") ?: "Freemium & in-app customizations."
        val score = findJsonField(json, "demandScore")?.toIntOrNull() ?: 90
        val trend = findJsonField(json, "demandTrend") ?: "+35% YoY market interest uptick"
        
        // Simple regex extracts for arrays
        val features = extractArrayFields(json, "features")
        val techStack = extractArrayFields(json, "techStack")

        return AppIdea(
            title = title,
            tagline = tagline,
            description = description,
            category = defaultCategory,
            targetAudience = audience,
            complexity = complexity,
            monetization = monetization,
            demandScore = score,
            demandTrend = trend,
            features = features.ifEmpty { listOf("Advanced interactive workflows", "Sleek Compose interface") },
            techStack = techStack.ifEmpty { listOf("Jetpack Compose", "Room DB", "Coroutines Flow") }
        )
    }

    private fun findJsonField(json: String, fieldName: String): String? {
        val pattern = "\"$fieldName\"\\s*:\\s*\"([^\"]*)\"".toRegex()
        return pattern.find(json)?.groupValues?.getOrNull(1) ?: "\"$fieldName\"\\s*:\\s*(\\d+)".toRegex().find(json)?.groupValues?.getOrNull(1)
    }

    private fun extractArrayFields(json: String, fieldName: String): List<String> {
        val pattern = "\"$fieldName\"\\s*:\\s*\\[([^\\]]*)\\]".toRegex()
        val match = pattern.find(json)?.groupValues?.getOrNull(1) ?: return emptyList()
        return match.split(",")
            .map { it.trim().trim('\"').trim() }
            .filter { it.isNotEmpty() }
    }
}

class AppIdeaViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AppIdeaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AppIdeaViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.SavedIdeaEntity
import com.example.data.model.AppIdea
import com.example.data.model.IdeaCategory
import com.example.data.model.PresetIdeas
import kotlinx.coroutines.delay

// Beautiful Dark Color Palette Theme (Dev Slate Edition)
val SlateBackground = Color(0xFF0F172A) // Slate 900
val SlateSurface = Color(0xFF1E293B) // Slate 800
val SlateSurfaceLight = Color(0xFF334155) // Slate 700
val AccentEmerald = Color(0xFF10B981) // Emerald 500
val AccentSky = Color(0xFF0EA5E9) // Sky 500
val AccentAmber = Color(0xFFF59E0B) // Amber 400
val TextSlateLight = Color(0xFF94A3B8) // Slate 400
val TextSlateWhite = Color(0xFFF8FAFC) // Slate 50
val ErrorRed = Color(0xFFEF4444) // Red 500

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppIdeaDashboard(viewModel: AppIdeaViewModel) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val savedIdeas by viewModel.savedIdeas.collectAsStateWithLifecycle()
    val selectedDetailIdeaName by viewModel.selectedDetailIdeaName.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = SlateBackground,
        bottomBar = {
            NavigationBar(
                containerColor = SlateSurface,
                tonalElevation = 8.dp,
                modifier = Modifier.navigationBarsPadding()
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { viewModel.selectTab(0) },
                    icon = { Icon(Icons.Default.Search, contentDescription = "Explore Preset Ideas") },
                    label = { Text("Trend Explore", fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AccentEmerald,
                        selectedTextColor = AccentEmerald,
                        indicatorColor = SlateSurfaceLight,
                        unselectedIconColor = TextSlateLight,
                        unselectedTextColor = TextSlateLight
                    ),
                    modifier = Modifier.testTag("tab_explore")
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { viewModel.selectTab(1) },
                    icon = { Icon(Icons.Default.Refresh, contentDescription = "AI Idea Generator") },
                    label = { Text("AI Generator", fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AccentSky,
                        selectedTextColor = AccentSky,
                        indicatorColor = SlateSurfaceLight,
                        unselectedIconColor = TextSlateLight,
                        unselectedTextColor = TextSlateLight
                    ),
                    modifier = Modifier.testTag("tab_generator")
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { viewModel.selectTab(2) },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (savedIdeas.isNotEmpty()) {
                                    Badge(containerColor = AccentAmber) {
                                        Text(
                                            savedIdeas.size.toString(),
                                            color = SlateBackground,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Favorite, contentDescription = "Developer Bookmarks Vault")
                        }
                    },
                    label = { Text("Dev Vault", fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AccentAmber,
                        selectedTextColor = AccentAmber,
                        indicatorColor = SlateSurfaceLight,
                        unselectedIconColor = TextSlateLight,
                        unselectedTextColor = TextSlateLight
                    ),
                    modifier = Modifier.testTag("tab_vault")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Screen transitions
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
                },
                label = "main_screen_tabs"
            ) { tab ->
                when (tab) {
                    0 -> ExplorePresetScreen(viewModel, savedIdeas, selectedDetailIdeaName)
                    1 -> AIModelGeneratorScreen(viewModel, savedIdeas)
                    2 -> DevVaultScreen(viewModel, savedIdeas, selectedDetailIdeaName)
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------------------------
// TAB 0: EXPLORE PRESETS SCREEN
// -----------------------------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExplorePresetScreen(
    viewModel: AppIdeaViewModel,
    savedIdeas: List<SavedIdeaEntity>,
    selectedDetailIdeaName: String?
) {
    val selectedCategory by viewModel.selectedPresetCategory.collectAsStateWithLifecycle()
    val presets = PresetIdeas.list

    val filteredPresets = if (selectedCategory == null) {
        presets
    } else {
        presets.filter { it.category == selectedCategory }
    }

    if (selectedDetailIdeaName != null) {
        val selectedIdea = presets.find { it.title == selectedDetailIdeaName }
        if (selectedIdea != null) {
            PresetIdeaDetailView(
                idea = selectedIdea,
                isBookmarked = savedIdeas.any { it.title.equals(selectedIdea.title, ignoreCase = true) },
                onBack = { viewModel.viewIdeaDetail(null) },
                onToggleBookmark = { viewModel.toggleBookmark(selectedIdea) }
            )
        } else {
            viewModel.viewIdeaDetail(null)
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = AccentEmerald,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "App Trend Radar",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSlateWhite
                    )
                    Text(
                        text = "Vetted, high-demand app ideas optimized for launch in 2026",
                        fontSize = 12.sp,
                        color = TextSlateLight
                    )
                }
            }

            // Scrollable category filter row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { viewModel.selectPresetCategory(null) },
                        label = { Text("All Sectors") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AccentEmerald,
                            selectedLabelColor = SlateBackground,
                            containerColor = SlateSurface,
                            labelColor = TextSlateLight
                        )
                    )
                }
                items(IdeaCategory.values()) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { viewModel.selectPresetCategory(category) },
                        label = { Text(category.displayName) },
                        leadingIcon = {
                            Icon(
                                imageVector = getCategoryIcon(category),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AccentEmerald,
                            selectedLabelColor = SlateBackground,
                            containerColor = SlateSurface,
                            labelColor = TextSlateLight
                        )
                    )
                }
            }

            // Presets List
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize().testTag("presets_list")
            ) {
                items(filteredPresets) { idea ->
                    PresetIdeaCard(
                        idea = idea,
                        isBookmarked = savedIdeas.any { it.title.equals(idea.title, ignoreCase = true) },
                        onClick = { viewModel.viewIdeaDetail(idea.title) },
                        onToggleBookmark = { viewModel.toggleBookmark(idea) }
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(30.dp))
                }
            }
        }
    }
}

@Composable
fun PresetIdeaCard(
    idea: AppIdea,
    isBookmarked: Boolean,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("preset_card_${idea.title.replace(" ", "_").lowercase()}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Top Row (Category and Demand Gauge Indicator)
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Category Chip Tag
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(SlateSurfaceLight, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = getCategoryIcon(idea.category),
                        contentDescription = null,
                        tint = AccentEmerald,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = idea.category.displayName,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSlateWhite
                    )
                }

                // Demand Score Ring & Trend Badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(AccentEmerald.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Demand: ${idea.demandScore}/100",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentEmerald
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = AccentEmerald,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Title
            Text(
                text = idea.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextSlateWhite
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Tagline
            Text(
                text = idea.tagline,
                fontSize = 13.sp,
                color = TextSlateLight,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Market Trajectory snippet
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SlateBackground.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = AccentSky,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = idea.demandTrend,
                    fontSize = 11.sp,
                    color = AccentSky,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Bottom Buttons
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Key metrics: Complexity & Monetization
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column {
                        Text("COMPLEXITY", fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = TextSlateLight)
                        Text(
                            text = idea.complexity,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (idea.complexity == "Easy") AccentEmerald else if (idea.complexity == "Medium") AccentSky else AccentAmber
                        )
                    }
                    Column {
                        Text("MONETIZATION", fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = TextSlateLight)
                        Text(
                            text = "Freemium & Licenses",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSlateWhite
                        )
                    }
                }

                // Bookmark Icon Button
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier
                        .background(
                            if (isBookmarked) AccentAmber.copy(alpha = 0.15f) else SlateSurfaceLight,
                            CircleShape
                        )
                        .size(36.dp)
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Save",
                        tint = if (isBookmarked) AccentAmber else TextSlateLight,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PresetIdeaDetailView(
    idea: AppIdea,
    isBookmarked: Boolean,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Back Navigation Row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .background(SlateSurface, CircleShape)
                    .size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Return",
                    tint = TextSlateWhite
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Back to Explore",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextSlateLight
            )
        }

        // Details Panel
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SlateSurface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Top Category & Save FAB Row
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(SlateSurfaceLight, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = getCategoryIcon(idea.category),
                            contentDescription = null,
                            tint = AccentEmerald,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = idea.category.displayName,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSlateWhite
                        )
                    }

                    Button(
                        onClick = onToggleBookmark,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isBookmarked) AccentAmber else AccentEmerald
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = null,
                            tint = SlateBackground,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isBookmarked) "Bookmarked" else "Save Concept",
                            fontSize = 12.sp,
                            color = SlateBackground,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Title & Tagline
                Text(
                    text = idea.title,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSlateWhite
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = idea.tagline,
                    fontSize = 14.sp,
                    color = AccentSky,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Market Demand metrics box
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SlateBackground, RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Small circular arc for demand
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(54.dp)
                            .drawBehind {
                                drawArc(
                                    color = SlateSurfaceLight,
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = AccentEmerald,
                                    startAngle = -90f,
                                    sweepAngle = (idea.demandScore / 100f) * 360f,
                                    useCenter = false,
                                    style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                    ) {
                        Text(
                            text = "${idea.demandScore}%",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentEmerald
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = "Market Viability Rate",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSlateWhite
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = idea.demandTrend,
                            fontSize = 12.sp,
                            color = TextSlateLight
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Concept Paragraph
                Text("MARKET CASE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSlateLight, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = idea.description,
                    fontSize = 14.sp,
                    color = TextSlateWhite,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Target Audience
                Text("TARGET DEMOGRAPHIC", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSlateLight, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Info, null, tint = AccentSky, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = idea.targetAudience,
                        fontSize = 13.sp,
                        color = TextSlateWhite
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Business Model
                Text("MONETIZATION BLUEPRINT", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSlateLight, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Info, null, tint = AccentAmber, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = idea.monetization,
                        fontSize = 13.sp,
                        color = TextSlateWhite
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Features Required (Milestones)
                Text("CORE MVP REQUIREMENTS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSlateLight, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(8.dp))
                idea.features.forEach { feature ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .size(6.dp)
                                .background(AccentEmerald, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = feature,
                            fontSize = 13.sp,
                            color = TextSlateWhite,
                            lineHeight = 18.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Recommended Tech Tooling (Horizontal Scrollable Row rather than FlowRow to prevent experimental layout compilation errors)
                Text("DEVELOPER TECH STACK", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSlateLight, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    idea.techStack.forEach { tech ->
                        Box(
                            modifier = Modifier
                                .background(SlateBackground, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = tech,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                color = AccentSky
                            )
                        }
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------------------------
// TAB 1: AI GENERATOR SCREEN
// -----------------------------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AIModelGeneratorScreen(viewModel: AppIdeaViewModel, savedIdeas: List<SavedIdeaEntity>) {
    val category by viewModel.generatorCategory.collectAsStateWithLifecycle()
    val audience by viewModel.generatorAudience.collectAsStateWithLifecycle()
    val complexity by viewModel.generatorComplexity.collectAsStateWithLifecycle()
    val uiState by viewModel.generatorUiState.collectAsStateWithLifecycle()

    var customAudienceText by remember { mutableStateOf("") }
    val presetAudiences = listOf("Gig Workers", "Local Neighborhoods", "Students", "Small Businesses", "Privacy Advocates")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // AI Generator Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null,
                tint = AccentSky,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "AI Custom Idea Generator",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSlateWhite
                )
                Text(
                    text = "Configure custom demographics to synthesize blueprints",
                    fontSize = 12.sp,
                    color = TextSlateLight
                )
            }
        }

        // Animated content transition based on API state
        AnimatedContent(
            targetState = uiState,
            transitionSpec = {
                fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
            },
            label = "generator_state_transition"
        ) { state ->
            when (state) {
                is GeneratorUiState.Idle -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = SlateSurface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            // Category Form Selection
                            Text(
                                "1. SELECT MARKET SECTOR",
                                fontSize = 11.sp,
                                color = TextSlateLight,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                            ) {
                                items(IdeaCategory.values()) { cat ->
                                    FilterChip(
                                        selected = category == cat,
                                        onClick = { viewModel.generatorCategory.value = cat },
                                        label = { Text(cat.displayName) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = getCategoryIcon(cat),
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = AccentSky,
                                            selectedLabelColor = SlateBackground,
                                            containerColor = SlateBackground,
                                            labelColor = TextSlateLight
                                        )
                                    )
                                }
                            }

                            // Audience Entry
                            Text(
                                "2. TARGET AUDIENCE DEMOGRAPHIC",
                                fontSize = 11.sp,
                                color = TextSlateLight,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = customAudienceText,
                                onValueChange = {
                                    customAudienceText = it
                                    viewModel.generatorAudience.value = it.ifEmpty { "General Enthusiasts" }
                                },
                                placeholder = { Text("E.g., Freelancers, remote travelers...") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_audience"),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AccentSky,
                                    unfocusedBorderColor = SlateSurfaceLight,
                                    focusedLabelColor = AccentSky,
                                    cursorColor = AccentSky,
                                    unfocusedTextColor = TextSlateWhite,
                                    focusedTextColor = TextSlateWhite
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Suggestions chips for audience (Row scrollable instead of FlowRow)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(bottom = 16.dp)
                            ) {
                                presetAudiences.forEach { preset ->
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                if (customAudienceText.equals(preset, ignoreCase = true)) AccentSky.copy(alpha = 0.15f) else SlateBackground,
                                                RoundedCornerShape(8.dp)
                                            )
                                            .border(
                                                1.dp,
                                                if (customAudienceText.equals(preset, ignoreCase = true)) AccentSky else Color.Transparent,
                                                RoundedCornerShape(8.dp)
                                            )
                                            .clickable {
                                                customAudienceText = preset
                                                viewModel.generatorAudience.value = preset
                                            }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(preset, fontSize = 11.sp, color = if (customAudienceText.equals(preset, ignoreCase = true)) AccentSky else TextSlateLight)
                                    }
                                }
                            }

                            // Complexity Selection
                            Text(
                                "3. DEVELOPMENT COMPLEXITY LEVEL",
                                fontSize = 11.sp,
                                color = TextSlateLight,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(SlateBackground, RoundedCornerShape(12.dp))
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf("Easy", "Medium", "Hard").forEach { level ->
                                    val isSelected = complexity == level
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSelected) SlateSurfaceLight else Color.Transparent)
                                            .clickable { viewModel.generatorComplexity.value = level }
                                            .padding(vertical = 10.dp)
                                    ) {
                                        Text(
                                            text = level,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) {
                                                if (level == "Easy") AccentEmerald else if (level == "Medium") AccentSky else AccentAmber
                                            } else TextSlateLight
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(26.dp))

                            // Generate Button
                            Button(
                                onClick = { viewModel.generateCustomAppIdea() },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentSky),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("generate_button")
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, tint = SlateBackground)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Synthesize Custom App Blueprint",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SlateBackground
                                )
                            }
                        }
                    }
                }

                is GeneratorUiState.Loading -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = SlateSurface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            val infiniteTransition = rememberInfiniteTransition(label = "rotating_wheel")
                            val angle by infiniteTransition.animateFloat(
                                initialValue = 0f,
                                targetValue = 360f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(2000, easing = LinearEasing),
                                    repeatMode = RepeatMode.Restart
                                ),
                                label = "rotating_wheel_angle"
                            )

                            // Loading circular ring
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(80.dp)
                                    .drawBehind {
                                        drawArc(
                                            color = SlateBackground,
                                            startAngle = 0f,
                                            sweepAngle = 360f,
                                            useCenter = false,
                                            style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                        drawArc(
                                            color = AccentSky,
                                            startAngle = angle,
                                            sweepAngle = 120f,
                                            useCenter = false,
                                            style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                    }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    tint = AccentSky,
                                    modifier = Modifier.size(34.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            var statusTxt by remember { mutableStateOf("Contacting market telemetry servers...") }
                            LaunchedEffect(Unit) {
                                delay(2000)
                                statusTxt = "Loading industrial demand parameters..."
                                delay(2500)
                                statusTxt = "Synthesizing custom developer stack maps..."
                            }

                            Text(
                                text = "Synthesizing Idea Map",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSlateWhite
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = statusTxt,
                                fontSize = 12.sp,
                                color = TextSlateLight,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                is GeneratorUiState.Success -> {
                    val idea = state.idea
                    val isBookmarked = savedIdeas.any { it.title.equals(idea.title, ignoreCase = true) }

                    Column {
                        // Return button
                        OutlinedButton(
                            onClick = { viewModel.resetGenerator() },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentSky),
                            border = BorderStroke(1.dp, AccentSky),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 14.dp)
                        ) {
                            Icon(Icons.Default.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Configure Another Concept", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        // Code Blueprint Detail
                        Card(
                            modifier = Modifier.fillMaxWidth().testTag("generated_idea_card"),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = SlateSurface)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp)
                            ) {
                                // Save toggle action
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .background(AccentSky.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "Demand Score: ${idea.demandScore}",
                                            fontSize = 11.sp,
                                            color = AccentSky,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Button(
                                        onClick = { viewModel.toggleBookmark(idea) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isBookmarked) AccentAmber else AccentSky
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isBookmarked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                            contentDescription = null,
                                            tint = SlateBackground,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            if (isBookmarked) "Saved to Vault!" else "Save Blueprint",
                                            fontSize = 11.sp,
                                            color = SlateBackground,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Title text
                                Text(
                                    text = idea.title,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextSlateWhite
                                )
                                Text(
                                    text = idea.tagline,
                                    fontSize = 13.sp,
                                    color = AccentEmerald,
                                    fontWeight = FontWeight.SemiBold,
                                    lineHeight = 18.sp
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Demand details
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(SlateBackground.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                        .padding(10.dp)
                                ) {
                                    Icon(Icons.Default.CheckCircle, null, tint = AccentEmerald, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = idea.demandTrend,
                                        fontSize = 12.sp,
                                        color = TextSlateWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Text("CONCEPT ESSENCE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextSlateLight, letterSpacing = 1.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = idea.description,
                                    fontSize = 13.sp,
                                    color = TextSlateWhite,
                                    lineHeight = 20.sp
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                Text("TARGET DEMOGRAPHIC", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextSlateLight, letterSpacing = 1.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = idea.targetAudience,
                                    fontSize = 13.sp,
                                    color = TextSlateWhite
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                Text("MONETIZATION CASE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextSlateLight, letterSpacing = 1.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = idea.monetization,
                                    fontSize = 13.sp,
                                    color = TextSlateWhite
                                )

                                Spacer(modifier = Modifier.height(18.dp))

                                Text("CORE MVP BLUEPRINTS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextSlateLight, letterSpacing = 1.sp)
                                Spacer(modifier = Modifier.height(6.dp))
                                idea.features.forEach { feature ->
                                    Row(
                                        verticalAlignment = Alignment.Top,
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 4.dp)
                                                .size(5.dp)
                                                .background(AccentSky, CircleShape)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(feature, fontSize = 13.sp, color = TextSlateWhite, lineHeight = 18.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.height(18.dp))

                                // Tech Stack row horizontally scrollable
                                Text("SUGGESTED TECH MATRIX", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextSlateLight, letterSpacing = 1.sp)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                ) {
                                    idea.techStack.forEach { tech ->
                                        Box(
                                            modifier = Modifier
                                                .background(SlateBackground, RoundedCornerShape(6.dp))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                tech,
                                                fontSize = 11.sp,
                                                fontFamily = FontFamily.Monospace,
                                                color = AccentSky,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                is GeneratorUiState.Error -> {
                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("generator_error_card"),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = SlateSurface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = ErrorRed,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Setup Required",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSlateWhite
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = state.message,
                                fontSize = 13.sp,
                                color = TextSlateLight,
                                lineHeight = 20.sp
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            Text(
                                text = "How to Configure Secure Secrets:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentSky
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            val instructions = listOf(
                                "1. Open the Secrets panel inside the Google AI Studio UI.",
                                "2. Enter target key name: GEMINI_API_KEY",
                                "3. Paste secure API Key token retrieved from standard console accounts.",
                                "4. Simply rerun the builder triggers here instantly!"
                            )
                            instructions.forEach { instruct ->
                                Text(
                                    text = instruct,
                                    fontSize = 12.sp,
                                    color = TextSlateLight,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { viewModel.resetGenerator() },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSlateLight),
                                    border = BorderStroke(1.dp, SlateSurfaceLight),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Back to Specs")
                                }
                                Button(
                                    onClick = { viewModel.generateCustomAppIdea() },
                                    colors = ButtonDefaults.buttonColors(containerColor = AccentSky),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Retry Connection", color = SlateBackground, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------------------------
// TAB 2: DEV VAULT & CHECKLISTS SCREEN
// -----------------------------------------------------------------------------------------------

@Composable
fun DevVaultScreen(
    viewModel: AppIdeaViewModel,
    savedIdeas: List<SavedIdeaEntity>,
    selectedDetailIdeaName: String?
) {
    if (selectedDetailIdeaName != null) {
        val selectedEntity = savedIdeas.find { it.title == selectedDetailIdeaName }
        if (selectedEntity != null) {
            SavedIdeaWorkshopView(
                entity = selectedEntity,
                onBack = { viewModel.viewIdeaDetail(null) },
                onDelete = { viewModel.deleteSavedIdea(selectedEntity.id) },
                onToggleStep = { step -> viewModel.toggleChecklistItem(selectedEntity.id, step) },
                onSaveNotes = { notes -> viewModel.updateDeveloperNotes(selectedEntity.id, notes) }
            )
        } else {
            viewModel.viewIdeaDetail(null)
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = AccentAmber,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Developer Notes Vault",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSlateWhite
                    )
                    Text(
                        text = "Track milestone checklists, save local architecture plans",
                        fontSize = 12.sp,
                        color = TextSlateLight
                    )
                }
            }

            // Bookmarks empty state
            if (savedIdeas.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FavoriteBorder,
                            contentDescription = null,
                            tint = SlateSurfaceLight,
                            modifier = Modifier.size(80.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Vault is Empty",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSlateLight
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Bookmark premium app ideas from 'Trend Explore' or generate your own dynamically with AI to start mapping development milestones here!",
                            fontSize = 13.sp,
                            color = TextSlateLight.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize().testTag("saved_ideas_list")
                ) {
                    items(savedIdeas) { entity ->
                        SavedIdeaCard(
                            entity = entity,
                            onClick = { viewModel.viewIdeaDetail(entity.title) },
                            onDelete = { viewModel.deleteSavedIdea(entity.id) }
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(30.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun SavedIdeaCard(
    entity: SavedIdeaEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val completedSteps = entity.completedChecklistJson
        .split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
    val progressPercent = (completedSteps.size / 5f) * 100f

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("saved_card_${entity.title.replace(" ", "_").lowercase()}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SlateSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Category & Progress Row
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Category Chip Badge
                Box(
                    modifier = Modifier
                        .background(SlateSurfaceLight, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = entity.category.replace("_", " "),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSlateWhite
                    )
                }

                // Progress Indicator
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(AccentAmber.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Build: ${progressPercent.toInt()}%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentAmber
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Title
            Text(
                text = entity.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextSlateWhite
            )

            // Tagline
            Text(
                text = entity.tagline,
                fontSize = 13.sp,
                color = TextSlateLight,
                lineHeight = 18.sp,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(SlateBackground, RoundedCornerShape(3.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = progressPercent / 100f)
                        .height(6.dp)
                        .background(AccentAmber, RoundedCornerShape(3.dp))
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Bottom controls
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = TextSlateLight,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (entity.developerNotes.isNotEmpty()) "Notes Added" else "No Notes Added Yet",
                        fontSize = 11.sp,
                        color = TextSlateLight
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .background(ErrorRed.copy(alpha = 0.12f), CircleShape)
                        .size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = ErrorRed,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SavedIdeaWorkshopView(
    entity: SavedIdeaEntity,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    onToggleStep: (String) -> Unit,
    onSaveNotes: (String) -> Unit
) {
    var rawNotesText by remember(entity.developerNotes) { mutableStateOf(entity.developerNotes) }
    var notesSavedMessageVisible by remember { mutableStateOf(false) }

    val milestones = listOf(
        "ui" to "Phase 1: Wireframing & Responsive UI Layouts",
        "room" to "Phase 2: Database Modeling (Room DB Schemas)",
        "retrofit" to "Phase 3: Network Bindings & APIs Setup",
        "viewmodel" to "Phase 4: State Flow & State Machine Setup",
        "testing" to "Phase 5: Performance Profiling & Testing Passes"
    )

    val completedSteps = entity.completedChecklistJson
        .split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }

    val completionRate = (completedSteps.size / 5f) * 100f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Back row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .background(SlateSurface, CircleShape)
                        .size(40.dp)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Return", tint = TextSlateWhite)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text("Workshop", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextSlateLight)
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .background(ErrorRed.copy(alpha = 0.15f), CircleShape)
                    .size(36.dp)
            ) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = ErrorRed, modifier = Modifier.size(18.dp))
            }
        }

        // Workshop Info Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SlateSurface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Title
                Text(
                    text = entity.title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSlateWhite
                )
                Text(
                    text = entity.tagline,
                    fontSize = 13.sp,
                    color = AccentAmber,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Build Roadmap Progress section
                Text(
                    text = "BUILD ROADMAP PROGRESS: ${completionRate.toInt()}%",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSlateLight,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .background(SlateBackground, RoundedCornerShape(5.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = completionRate / 100f)
                            .height(10.dp)
                            .background(
                                Brush.horizontalGradient(listOf(AccentAmber, AccentEmerald)),
                                RoundedCornerShape(5.dp)
                            )
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Interactive Milestones
                milestones.forEach { (stepKey, stepLabel) ->
                    val isChecked = completedSteps.contains(stepKey)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .background(
                                if (isChecked) AccentEmerald.copy(alpha = 0.04f) else Color.Transparent,
                                RoundedCornerShape(8.dp)
                            )
                            .border(
                                1.dp,
                                if (isChecked) AccentEmerald.copy(alpha = 0.25f) else SlateSurfaceLight,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { onToggleStep(stepKey) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = { onToggleStep(stepKey) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = AccentEmerald,
                                uncheckedColor = TextSlateLight,
                                checkmarkColor = SlateBackground
                            )
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stepLabel,
                            fontSize = 13.sp,
                            fontWeight = if (isChecked) FontWeight.Bold else FontWeight.Normal,
                            color = if (isChecked) TextSlateWhite else TextSlateLight
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Developer custom notes editor
                Text(
                    text = "SPECIFICATIONS & CUSTOM DEV NOTES",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSlateLight,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = rawNotesText,
                    onValueChange = { rawNotesText = it },
                    placeholder = { Text("Log your design patterns, schema keys, and custom ideas here...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .testTag("input_dev_notes"),
                    maxLines = 6,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentAmber,
                        unfocusedBorderColor = SlateSurfaceLight,
                        cursorColor = AccentAmber,
                        unfocusedTextColor = TextSlateWhite,
                        focusedTextColor = TextSlateWhite
                    ),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Save Notes Button
                Button(
                    onClick = {
                        onSaveNotes(rawNotesText)
                        notesSavedMessageVisible = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentAmber),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.align(Alignment.End).testTag("save_notes_button")
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = SlateBackground)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save Notes", color = SlateBackground, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                // Temporary Auto-fade confirmation message
                AnimatedVisibility(
                    visible = notesSavedMessageVisible,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    LaunchedEffect(notesSavedMessageVisible) {
                        if (notesSavedMessageVisible) {
                            delay(2000)
                            notesSavedMessageVisible = false
                        }
                    }
                    Text(
                        text = "Notes saved securely inside SQLite Room DB!",
                        fontSize = 12.sp,
                        color = AccentEmerald,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Specifications segments
                Text("RECOMMENDED MVP ARCHITECTURE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSlateLight)
                Spacer(modifier = Modifier.height(8.dp))
                entity.techStackString.split("\n").filter { it.isNotEmpty() }.forEach { tech ->
                    Row(
                        modifier = Modifier.padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Info, null, tint = AccentSky, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(tech, fontSize = 13.sp, color = TextSlateWhite, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------------------------
// UTILITIES
// -----------------------------------------------------------------------------------------------

private fun getCategoryIcon(category: IdeaCategory): ImageVector {
    return when (category) {
        IdeaCategory.AI_AUTOMATION -> Icons.Default.Star
        IdeaCategory.GREEN_TECH -> Icons.Default.Info
        IdeaCategory.LOCAL_COMMUNITY -> Icons.Default.Home
        IdeaCategory.ED_TECH -> Icons.Default.PlayArrow
        IdeaCategory.FIN_TECH -> Icons.Default.Settings
        IdeaCategory.HEALTH_WELLNESS -> Icons.Default.Favorite
    }
}

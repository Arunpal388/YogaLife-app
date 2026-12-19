package com.example.presentation.yoga

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.models.FavoriteItem
import com.example.domain.models.YogaSession
import com.example.localization.LocalAppStrings
import com.example.presentation.components.DifficultyBadge
import com.example.presentation.components.DurationPill
import com.example.presentation.components.EmptyStateCard
import com.example.presentation.components.FavoriteIconButton
import com.example.presentation.components.GuidedVisualDemoPlayer
import com.example.presentation.components.WellnessImage

private enum class SessionSort(val label: String) {
    POPULAR("Popular"),
    DURATION_ASC("Shortest First"),
    DURATION_DESC("Longest First"),
    DIFFICULTY("Difficulty")
}

@Composable
fun YogaLibraryScreen(
    sessions: List<YogaSession>,
    categories: List<String>,
    favorites: List<FavoriteItem>,
    onOpenSession: (String) -> Unit,
    onToggleFavorite: (YogaSession) -> Unit,
    onOpenAsanas: () -> Unit,
    onOpenNutrition: () -> Unit,
    onOpenSleep: () -> Unit
) {
    val strings = LocalAppStrings.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var favoritesOnly by remember { mutableStateOf(false) }
    var sortOption by remember { mutableStateOf(SessionSort.POPULAR) }
    var showSortMenu by remember { mutableStateOf(false) }

    val favoriteIds = remember(favorites) {
        favorites.filter { it.itemType == "YOGA" }.map { it.itemId }.toSet()
    }

    val filteredSessions = remember(sessions, searchQuery, selectedCategory, favoritesOnly, sortOption, favoriteIds) {
        sessions.filter { session ->
            val matchCategory = selectedCategory == "All" || session.category.equals(selectedCategory, true)
            val matchQuery = searchQuery.isBlank() ||
                session.title.contains(searchQuery, true) ||
                session.category.contains(searchQuery, true) ||
                session.focusTag.contains(searchQuery, true)
            val matchFav = !favoritesOnly || session.id in favoriteIds
            matchCategory && matchQuery && matchFav
        }.let { list ->
            when (sortOption) {
                SessionSort.POPULAR -> list.sortedByDescending { it.popular }
                SessionSort.DURATION_ASC -> list.sortedBy { it.durationMinutes }
                SessionSort.DURATION_DESC -> list.sortedByDescending { it.durationMinutes }
                SessionSort.DIFFICULTY -> list.sortedBy { it.difficulty.ordinal }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.yogaLibrary, style = MaterialTheme.typography.headlineLarge)
                Box {
                    IconButton(
                        onClick = { showSortMenu = true },
                        modifier = Modifier.testTag("sort_yoga_button")
                    ) {
                        Icon(Icons.Filled.SwapVert, contentDescription = "Sort yoga sessions")
                    }
                    DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                        SessionSort.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label) },
                                onClick = {
                                    sortOption = option
                                    showSortMenu = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // Explore Hub Shortcuts (Asanas, Nutrition, Sleep)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    onClick = onOpenAsanas,
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("explore_asanas_card")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(strings.yogaAsanas, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("12+ Poses", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Card(
                    onClick = onOpenNutrition,
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("explore_nutrition_card")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(strings.nutritionWellness, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("Recipes & Tips", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Card(
                    onClick = onOpenSleep,
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("explore_sleep_card")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(strings.sleepRelaxation, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("Deep Rest", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // Search input
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.searchPlaceholder) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("yoga_search_input")
            )
        }

        // Category chips + Favorites filter
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = favoritesOnly,
                        onClick = { favoritesOnly = !favoritesOnly },
                        label = { Text("Saved (${favoriteIds.size})") },
                        modifier = Modifier.testTag("filter_favorites_chip")
                    )
                }
                items(categories) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category) }
                    )
                }
            }
        }

        if (filteredSessions.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No matching yoga sessions",
                    subtitle = "Try clearing your search or choosing another category."
                )
            }
        } else {
            items(filteredSessions, key = { it.id }) { session ->
                val isFav = session.id in favoriteIds
                Card(
                    onClick = { onOpenSession(session.id) },
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("yoga_session_card_${session.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        WellnessImage(
                            fallbackRes = session.imageRes,
                            imageUrl = session.imageUrl,
                            contentDescription = session.title,
                            modifier = Modifier
                                .size(92.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                DifficultyBadge(session.difficulty)
                                DurationPill(session.durationMinutes, strings.minutesShort)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = session.title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${session.category} • ${session.focusTag}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        FavoriteIconButton(
                            isFavorite = isFav,
                            onToggle = { onToggleFavorite(session) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YogaSessionDetailScreen(
    session: YogaSession,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onStartTimer: (title: String, durationMinutes: Int, itemId: String) -> Unit
) {
    val strings = LocalAppStrings.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(session.category, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("session_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    FavoriteIconButton(isFavorite = isFavorite, onToggle = onToggleFavorite)
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            WellnessImage(
                fallbackRes = session.imageRes,
                imageUrl = session.imageUrl,
                contentDescription = session.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(24.dp))
            )

            Column {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DifficultyBadge(session.difficulty)
                    DurationPill(session.durationMinutes, strings.minutesShort)
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = session.focusTag,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(session.title, style = MaterialTheme.typography.headlineLarge)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = session.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = { onStartTimer(session.title, session.durationMinutes, session.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("start_yoga_session_button"),
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${strings.startPractice} (${session.durationMinutes} ${strings.minutesShort})",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            GuidedVisualDemoPlayer(
                title = session.title,
                steps = session.steps,
                videoUrl = session.videoUrl
            )

            // Breathing instructions
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Filled.Air, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(strings.breathingGuide, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(session.breathingInstructions, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            // Step-by-step instructions
            Text(strings.steps, style = MaterialTheme.typography.headlineSmall)
            session.steps.forEachIndexed { idx, step ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = step,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Benefits
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(strings.benefits, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    session.benefits.forEach { benefit ->
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(benefit, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            // Precautions
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.precautions, style = MaterialTheme.typography.titleMedium)
                    }
                    session.precautions.forEach { caution ->
                        Text("• $caution", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

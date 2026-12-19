package com.example.presentation.nutrition

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.unit.dp
import com.example.domain.models.FavoriteItem
import com.example.domain.models.WellnessArticle
import com.example.localization.LocalAppStrings
import com.example.presentation.components.FavoriteIconButton
import com.example.presentation.components.WellnessImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutritionWellnessScreen(
    articles: List<WellnessArticle>,
    favorites: List<FavoriteItem>,
    hydrationCups: Int,
    onUpdateHydration: (Int) -> Unit,
    onToggleFavorite: (WellnessArticle) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val categories = remember(articles) {
        listOf("All") + articles.map { it.category }.distinct()
    }
    var selectedCategory by remember { mutableStateOf("All") }
    var expandedId by remember { mutableStateOf<String?>(articles.firstOrNull()?.id) }

    val favIds = remember(favorites) {
        favorites.filter { it.itemType == "ARTICLE" }.map { it.itemId }.toSet()
    }

    val filtered = remember(articles, selectedCategory) {
        if (selectedCategory == "All") articles
        else articles.filter { it.category.equals(selectedCategory, true) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.nutritionWellness) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("nutrition_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Daily Hydration Tracker Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.WaterDrop,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("Daily Hydration", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "$hydrationCups / 8 glasses today",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                FilledTonalIconButton(
                                    onClick = { onUpdateHydration((hydrationCups - 1).coerceAtLeast(0)) },
                                    modifier = Modifier.testTag("hydration_minus_button")
                                ) {
                                    Icon(Icons.Filled.Remove, contentDescription = "Decrease water cup")
                                }
                                FilledTonalIconButton(
                                    onClick = { onUpdateHydration((hydrationCups + 1).coerceAtMost(16)) },
                                    modifier = Modifier.testTag("hydration_plus_button")
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = "Add water cup")
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { (hydrationCups / 8f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape)
                        )
                    }
                }
            }

            // Category Filters
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }

            items(filtered, key = { it.id }) { article ->
                val isExpanded = expandedId == article.id
                Card(
                    onClick = { expandedId = if (isExpanded) null else article.id },
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("article_card_${article.id}")
                ) {
                    Column {
                        WellnessImage(
                            fallbackRes = article.imageRes,
                            contentDescription = article.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                        )
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${article.category} • ${article.readTimeMinutes} min read",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    FavoriteIconButton(
                                        isFavorite = article.id in favIds,
                                        onToggle = { onToggleFavorite(article) }
                                    )
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                        contentDescription = if (isExpanded) "Collapse" else "Expand"
                                    )
                                }
                            }
                            Text(article.title, style = MaterialTheme.typography.titleLarge)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = article.summary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            AnimatedVisibility(visible = isExpanded) {
                                Column(
                                    modifier = Modifier.padding(top = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    article.keyPoints.forEach { pt ->
                                        Row(verticalAlignment = Alignment.Top) {
                                            Icon(
                                                Icons.Filled.CheckCircle,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(pt, style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }

                                    if (article.recipeIngredients.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text("Ingredients", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        article.recipeIngredients.forEach { ing ->
                                            Text("• $ing", style = MaterialTheme.typography.bodySmall)
                                        }
                                    }

                                    if (article.recipeSteps.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text("Preparation", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        article.recipeSteps.forEachIndexed { idx, step ->
                                            Text("${idx + 1}. $step", style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

package com.example.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.YogaCatalogSeed
import com.example.domain.models.MeditationSession
import com.example.domain.models.YogaAsana
import com.example.domain.models.YogaSession
import com.example.localization.LocalAppStrings
import com.example.presentation.ProgressAnalytics
import com.example.presentation.components.DifficultyBadge
import com.example.presentation.components.DurationPill
import com.example.presentation.components.SectionHeader
import com.example.presentation.components.WellnessImage
import java.util.Calendar

private data class QuickModuleItem(
    val title: String,
    val icon: ImageVector,
    val tag: String,
    val onClick: () -> Unit
)

@Composable
fun HomeDashboardScreen(
    userName: String,
    analytics: ProgressAnalytics,
    recommendedSessions: List<YogaSession>,
    popularSessions: List<YogaSession>,
    meditations: List<MeditationSession>,
    asanas: List<YogaAsana>,
    isAdmin: Boolean,
    onOpenSession: (String) -> Unit,
    onOpenAsana: (String) -> Unit,
    onOpenYogaLibrary: () -> Unit,
    onOpenAsanasList: () -> Unit,
    onOpenMeditation: () -> Unit,
    onOpenPranayama: () -> Unit,
    onOpenPlans: () -> Unit,
    onOpenTimer: () -> Unit,
    onOpenNutrition: () -> Unit,
    onOpenSleep: () -> Unit,
    onOpenPersonalized: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenAdmin: () -> Unit
) {
    val strings = LocalAppStrings.current
    val greeting = remember(strings) {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 4..11 -> strings.goodMorning
            in 12..16 -> strings.goodAfternoon
            else -> strings.goodEvening
        }
    }
    val dayOfYear = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    val dailyQuote = YogaCatalogSeed.dailyQuotes[dayOfYear % YogaCatalogSeed.dailyQuotes.size]
    val dailyTip = YogaCatalogSeed.dailyWellnessTips[dayOfYear % YogaCatalogSeed.dailyWellnessTips.size]
    val heroSession = recommendedSessions.firstOrNull() ?: popularSessions.first()
    val dailyMeditation = meditations.firstOrNull()

    val quickModules = buildList {
        add(QuickModuleItem(strings.yogaLibrary, Icons.Filled.SelfImprovement, "module_yoga", onOpenYogaLibrary))
        add(QuickModuleItem(strings.yogaAsanas, Icons.Filled.Spa, "module_asanas", onOpenAsanasList))
        add(QuickModuleItem(strings.meditation, Icons.Filled.WbSunny, "module_meditation", onOpenMeditation))
        add(QuickModuleItem(strings.pranayama, Icons.Filled.Air, "module_pranayama", onOpenPranayama))
        add(QuickModuleItem(strings.challengesPlans, Icons.Filled.CalendarMonth, "module_plans", onOpenPlans))
        add(QuickModuleItem(strings.workoutTimer, Icons.Filled.Timer, "module_timer", onOpenTimer))
        add(QuickModuleItem(strings.nutritionWellness, Icons.Filled.Restaurant, "module_nutrition", onOpenNutrition))
        add(QuickModuleItem(strings.sleepRelaxation, Icons.Filled.Bedtime, "module_sleep", onOpenSleep))
        add(QuickModuleItem(strings.personalizedPlan, Icons.Filled.AutoAwesome, "module_personalized", onOpenPersonalized))
        add(QuickModuleItem(strings.reminders, Icons.Filled.NotificationsActive, "module_reminders", onOpenReminders))
        if (isAdmin) {
            add(QuickModuleItem(strings.adminPanel, Icons.Filled.AdminPanelSettings, "module_admin", onOpenAdmin))
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Greeting & Streak header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = userName.substringBefore(" ").ifBlank { "Practitioner" },
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.LocalFireDepartment,
                            contentDescription = "Current streak",
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${analytics.currentStreakDays} ${strings.days}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
        }

        // Daily Yoga Recommendation Hero Card
        item {
            SectionHeader(
                title = strings.dailyRecommendation,
                actionLabel = strings.personalizedPlan,
                onActionClick = onOpenPersonalized
            )
            Spacer(modifier = Modifier.height(10.dp))
            Card(
                shape = RoundedCornerShape(26.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(228.dp)
                    .clickable { onOpenSession(heroSession.id) }
                    .testTag("daily_recommendation_card")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    WellnessImage(
                        fallbackRes = heroSession.imageRes,
                        imageUrl = heroSession.imageUrl,
                        contentDescription = heroSession.title,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.08f),
                                        Color(0xFF0E2A20).copy(alpha = 0.85f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DifficultyBadge(heroSession.difficulty)
                            Surface(
                                color = Color.White.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "${heroSession.durationMinutes} ${strings.minutesShort}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = heroSession.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = heroSession.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { onOpenSession(heroSession.id) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                modifier = Modifier.testTag("hero_start_practice_button")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.startPractice, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }

        // Quick Modules Carousel
        item {
            SectionHeader(title = strings.quickModules)
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(quickModules) { mod ->
                    Card(
                        onClick = mod.onClick,
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ),
                        modifier = Modifier
                            .width(108.dp)
                            .testTag(mod.tag)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        mod.icon,
                                        contentDescription = mod.title,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = mod.title,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Continue Your Practice + Weekly Activity Summary
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(strings.weeklySummary, style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "${analytics.totalMinutes} ${strings.minutesShort} • ${analytics.totalSessions} ${strings.sessionsCompleted}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    val maxMin = (analytics.weeklyPoints.maxOfOrNull { it.minutes } ?: 20).coerceAtLeast(20)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(74.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        analytics.weeklyPoints.forEach { pt ->
                            val frac = (pt.minutes.toFloat() / maxMin.toFloat()).coerceIn(0.12f, 1f)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(18.dp)
                                        .height((48 * frac).dp)
                                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                        .background(
                                            if (pt.minutes > 0) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.outlineVariant
                                        )
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = pt.dayLabel.take(2),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Continue Your Practice Banner
        item {
            Card(
                onClick = onOpenPlans,
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("continue_practice_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Filled.CalendarMonth,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.continuePractice,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "7-Day, 21-Day & 30-Day guided yoga challenges",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                    Icon(
                        Icons.Filled.PlayArrow,
                        contentDescription = "Continue challenge",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Popular Yoga Sessions
        item {
            SectionHeader(
                title = strings.popularSessions,
                actionLabel = "View All",
                onActionClick = onOpenYogaLibrary
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(popularSessions, key = { it.id }) { session ->
                    Card(
                        onClick = { onOpenSession(session.id) },
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .width(236.dp)
                            .testTag("popular_session_${session.id}")
                    ) {
                        Column {
                            WellnessImage(
                                fallbackRes = session.imageRes,
                                imageUrl = session.imageUrl,
                                contentDescription = session.title,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(126.dp)
                            )
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    DifficultyBadge(session.difficulty)
                                    DurationPill(session.durationMinutes, strings.minutesShort)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = session.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = session.category,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Daily Meditation Featured Card
        if (dailyMeditation != null) {
            item {
                SectionHeader(
                    title = strings.dailyMeditation,
                    actionLabel = "All Audio",
                    onActionClick = onOpenMeditation
                )
                Spacer(modifier = Modifier.height(10.dp))
                Card(
                    onClick = onOpenMeditation,
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        WellnessImage(
                            fallbackRes = dailyMeditation.imageRes,
                            contentDescription = dailyMeditation.title,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = dailyMeditation.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = dailyMeditation.ambientLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.78f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            DurationPill(dailyMeditation.durationMinutes, strings.minutesShort)
                        }
                    }
                }
            }
        }

        // Recommended Yoga Poses
        item {
            SectionHeader(
                title = strings.recommendedPoses,
                actionLabel = "All 12+",
                onActionClick = onOpenAsanasList
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(asanas.take(6), key = { it.id }) { asana ->
                    Card(
                        onClick = { onOpenAsana(asana.id) },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        modifier = Modifier
                            .width(164.dp)
                            .testTag("home_asana_${asana.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            DifficultyBadge(asana.difficulty)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = asana.sanskritName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${asana.englishName} • ${asana.hindiName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Daily Wellness Tip & Quote
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = strings.dailyWellnessTip,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = dailyTip,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Icon(
                        Icons.Filled.FormatQuote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primaryContainer
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "\"${dailyQuote.first}\"",
                        style = MaterialTheme.typography.headlineSmall,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "— ${dailyQuote.second}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primaryContainer
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

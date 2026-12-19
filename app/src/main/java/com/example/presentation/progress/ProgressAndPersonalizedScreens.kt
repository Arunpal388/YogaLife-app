package com.example.presentation.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.models.ProgressLog
import com.example.domain.models.UserProfile
import com.example.domain.models.YogaSession
import com.example.localization.LocalAppStrings
import com.example.presentation.ProgressAnalytics
import com.example.presentation.components.DifficultyBadge
import com.example.presentation.components.DurationPill
import com.example.presentation.components.EmptyStateCard
import com.example.presentation.components.SectionHeader

@Composable
fun ProgressScreen(
    analytics: ProgressAnalytics,
    logs: List<ProgressLog>,
    onOpenPersonalized: () -> Unit,
    onOpenTimer: () -> Unit
) {
    val strings = LocalAppStrings.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.outlineVariant

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.navProgress, style = MaterialTheme.typography.headlineLarge)
                Button(
                    onClick = onOpenPersonalized,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("open_personalized_plan_btn")
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("My Plan", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // KPI Metric Grid (2x2)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricStatCard(
                    label = strings.sessionsCompleted,
                    value = "${analytics.totalSessions}",
                    icon = Icons.Filled.SelfImprovement,
                    modifier = Modifier.weight(1f)
                )
                MetricStatCard(
                    label = strings.totalMinutes,
                    value = "${analytics.totalMinutes}",
                    icon = Icons.Filled.Schedule,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricStatCard(
                    label = strings.currentStreak,
                    value = "${analytics.currentStreakDays} ${strings.days}",
                    icon = Icons.Filled.LocalFireDepartment,
                    modifier = Modifier.weight(1f)
                )
                MetricStatCard(
                    label = "30-Day / Plans",
                    value = "${analytics.monthlySessions} / ${analytics.completedChallenges}",
                    icon = Icons.Filled.EmojiEvents,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Weekly Activity Chart Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(strings.weeklySummary, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Minutes practiced over the past 7 days (cloud synced)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    val points = analytics.weeklyPoints
                    val maxMinutes = (points.maxOfOrNull { it.minutes } ?: 30).coerceAtLeast(30)

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(124.dp)
                    ) {
                        if (points.isEmpty()) return@Canvas
                        val slotW = size.width / points.size
                        val barW = slotW * 0.46f
                        points.forEachIndexed { idx, pt ->
                            val left = idx * slotW + (slotW - barW) / 2f
                            // Background pill track
                            drawRoundRect(
                                color = trackColor.copy(alpha = 0.45f),
                                topLeft = Offset(left, 0f),
                                size = Size(barW, size.height),
                                cornerRadius = CornerRadius(12f, 12f)
                            )
                            val frac = (pt.minutes.toFloat() / maxMinutes.toFloat()).coerceIn(0f, 1f)
                            if (frac > 0f) {
                                val h = (size.height * frac).coerceAtLeast(12f)
                                drawRoundRect(
                                    color = primaryColor,
                                    topLeft = Offset(left, size.height - h),
                                    size = Size(barW, h),
                                    cornerRadius = CornerRadius(12f, 12f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        points.forEach { pt ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(pt.dayLabel, style = MaterialTheme.typography.labelSmall)
                                Text(
                                    text = "${pt.minutes}m",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Practice History
        item {
            SectionHeader(
                title = "Practice History",
                actionLabel = "Log Session",
                onActionClick = onOpenTimer
            )
        }

        if (logs.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "Begin Your Streak Today",
                    subtitle = "Complete a yoga session, meditation, pranayama, or timer practice to see your cloud-synced activity history here."
                )
            }
        } else {
            items(logs.take(25), key = { it.id }) { log ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(log.itemTitle, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${log.itemType} • ${log.dateKey}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "${log.durationMinutes} min",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricStatCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.height(10.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PersonalizedPlanScreen(
    profile: UserProfile?,
    recommendedSessions: List<YogaSession>,
    onBack: () -> Unit,
    onSavePreferences: (level: String, minutes: Int, time: String, goals: List<String>) -> Unit,
    onOpenSession: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    var level by remember(profile) { mutableStateOf(profile?.experienceLevel ?: "BEGINNER") }
    var dailyMin by remember(profile) { mutableIntStateOf(profile?.dailyMinutesGoal?.toInt() ?: 20) }
    var prefTime by remember(profile) { mutableStateOf(profile?.preferredTime ?: "MORNING") }
    val selectedGoals = remember(profile) {
        mutableStateListOf<String>().apply {
            addAll(profile?.wellnessGoals?.ifEmpty { listOf("Flexibility", "Stress Relief") } ?: listOf("Flexibility", "Stress Relief"))
        }
    }

    val goalOptions = listOf(
        "Flexibility", "Stress Relief", "Better Sleep",
        "Morning Energy", "Core Strength", "Mindful Breath", "Posture"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.personalizedPlan) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("personalized_back_button")) {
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
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text("Your Practice Preferences", style = MaterialTheme.typography.titleLarge)

                        Text("Experience Level", style = MaterialTheme.typography.titleSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("BEGINNER", "INTERMEDIATE", "ADVANCED").forEach { item ->
                                FilterChip(
                                    selected = level == item,
                                    onClick = { level = item },
                                    label = { Text(item.lowercase().replaceFirstChar { it.uppercase() }) }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Available Daily Time", style = MaterialTheme.typography.titleSmall)
                            Text("$dailyMin min", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        Slider(
                            value = dailyMin.toFloat(),
                            onValueChange = { dailyMin = (it / 5f).toInt() * 5 },
                            valueRange = 10f..60f,
                            steps = 9
                        )

                        Text("Preferred Time of Day", style = MaterialTheme.typography.titleSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("MORNING", "AFTERNOON", "EVENING", "BEDTIME").forEach { t ->
                                FilterChip(
                                    selected = prefTime == t,
                                    onClick = { prefTime = t },
                                    label = { Text(t.lowercase().replaceFirstChar { it.uppercase() }) }
                                )
                            }
                        }

                        Text("Wellness Goals", style = MaterialTheme.typography.titleSmall)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            goalOptions.forEach { goal ->
                                val active = goal in selectedGoals
                                FilterChip(
                                    selected = active,
                                    onClick = {
                                        if (active && selectedGoals.size > 1) selectedGoals.remove(goal)
                                        else if (!active && selectedGoals.size < 8) selectedGoals.add(goal)
                                    },
                                    leadingIcon = if (active) {
                                        { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                    } else null,
                                    label = { Text(goal) }
                                )
                            }
                        }

                        Button(
                            onClick = { onSavePreferences(level, dailyMin, prefTime, selectedGoals.toList()) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("save_personalized_plan_button"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Update Personalized Routine")
                        }

                        Text(
                            text = "Note: Recommendations are tailored for general wellness and mindful movement, and do not diagnose, treat, or cure any medical condition.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Text("Recommended Routine For You", style = MaterialTheme.typography.headlineSmall)
            }

            items(recommendedSessions, key = { it.id }) { session ->
                Card(
                    onClick = { onOpenSession(session.id) },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DifficultyBadge(session.difficulty)
                            DurationPill(session.durationMinutes, strings.minutesShort)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(session.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = session.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

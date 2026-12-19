package com.example.presentation.challenges

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.audio.WellnessAudioEngine
import com.example.domain.models.ChallengeProgress
import com.example.domain.models.PlanDay
import com.example.domain.models.YogaPlan
import com.example.localization.LocalAppStrings
import com.example.presentation.components.DifficultyBadge
import com.example.presentation.components.SectionHeader
import com.example.presentation.components.WellnessImage
import kotlinx.coroutines.delay

@Composable
fun PracticeHubScreen(
    plans: List<YogaPlan>,
    challengeProgress: List<ChallengeProgress>,
    onOpenTimer: () -> Unit,
    onOpenMeditation: () -> Unit,
    onOpenPranayama: () -> Unit,
    onOpenPlanDetail: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val progressByPlanId = remember(challengeProgress) {
        challengeProgress.associateBy { it.challengeId }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(strings.navPractice, style = MaterialTheme.typography.headlineLarge)
        }

        // Practice Tools Row: Timer, Meditation, Pranayama
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PracticeStudioTile(
                    title = strings.workoutTimer,
                    subtitle = "Countdown & Rest",
                    icon = Icons.Filled.Timer,
                    tag = "practice_tile_timer",
                    onClick = onOpenTimer,
                    modifier = Modifier.weight(1f)
                )
                PracticeStudioTile(
                    title = strings.meditation,
                    subtitle = "Guided Audio",
                    icon = Icons.Filled.WbSunny,
                    tag = "practice_tile_meditation",
                    onClick = onOpenMeditation,
                    modifier = Modifier.weight(1f)
                )
                PracticeStudioTile(
                    title = strings.pranayama,
                    subtitle = "Breath Guide",
                    icon = Icons.Filled.Air,
                    tag = "practice_tile_pranayama",
                    onClick = onOpenPranayama,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            SectionHeader(title = strings.challengesPlans)
        }

        items(plans, key = { it.id }) { plan ->
            val prog = progressByPlanId[plan.id]
            val doneCount = prog?.completedDays?.size ?: 0
            val fraction = (doneCount.toFloat() / plan.totalDays.coerceAtLeast(1)).coerceIn(0f, 1f)

            Card(
                onClick = { onOpenPlanDetail(plan.id) },
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("plan_card_${plan.id}")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        WellnessImage(
                            fallbackRes = plan.imageRes,
                            contentDescription = plan.title,
                            modifier = Modifier
                                .size(74.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                DifficultyBadge(plan.difficulty)
                                Text(
                                    text = "${plan.totalDays} ${strings.days}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(plan.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = plan.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (prog?.completed == true) "Completed!" else "$doneCount / ${plan.totalDays} days completed",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${(fraction * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { fraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
private fun PracticeStudioTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = modifier.testTag(tag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.labelLarge, maxLines = 1)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanDetailScreen(
    plan: YogaPlan,
    progress: ChallengeProgress?,
    onBack: () -> Unit,
    onMarkDayComplete: (YogaPlan, PlanDay) -> Unit,
    onStartDayTimer: (title: String, durationMinutes: Int, itemId: String) -> Unit
) {
    val completedSet = remember(progress) {
        progress?.completedDays?.map { it.toInt() }?.toSet() ?: emptySet()
    }
    val fraction = (completedSet.size.toFloat() / plan.totalDays.coerceAtLeast(1)).coerceIn(0f, 1f)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(plan.title, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("plan_detail_back")) {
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                WellnessImage(
                    fallbackRes = plan.imageRes,
                    contentDescription = plan.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(24.dp))
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(plan.description, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${completedSet.size} of ${plan.totalDays} days done", style = MaterialTheme.typography.titleSmall)
                    Text("${(fraction * 100).toInt()}%", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                )
            }

            items(plan.days, key = { it.dayNumber }) { day ->
                val done = day.dayNumber in completedSet
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (done) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                        else MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("plan_day_${day.dayNumber}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (done) MaterialTheme.colorScheme.primary
                            else if (day.restDay) MaterialTheme.colorScheme.tertiaryContainer
                            else MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (done) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = "Completed", tint = MaterialTheme.colorScheme.onPrimary)
                                } else {
                                    Text("${day.dayNumber}", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = day.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (day.restDay) "Rest & Mindful Recovery • ${day.durationMinutes} min"
                                else "${day.durationMinutes} min guided session",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (!done) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = { onStartDayTimer(day.title, day.durationMinutes, "${plan.id}_d${day.dayNumber}") },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text("Timer", style = MaterialTheme.typography.labelSmall)
                                }
                                Button(
                                    onClick = { onMarkDayComplete(plan, day) },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("complete_day_${day.dayNumber}_button")
                                ) {
                                    Text("Done", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private enum class TimerStage(val label: String) {
    IDLE("Ready to Practice"),
    COUNTDOWN("Get Ready"),
    PRACTICE("Practice Flow"),
    REST("Mindful Rest"),
    COMPLETED("Practice Complete!")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YogaTimerScreen(
    initialTitle: String,
    initialDurationMinutes: Int,
    initialItemId: String,
    soundEnabled: Boolean,
    onBack: () -> Unit,
    onLogCompleted: (itemId: String, title: String, durationMinutes: Int) -> Unit
) {
    val strings = LocalAppStrings.current
    val audioEngine = remember { WellnessAudioEngine() }

    var practiceMinutes by remember(initialDurationMinutes) { mutableIntStateOf(initialDurationMinutes.coerceIn(1, 60)) }
    var restSeconds by remember { mutableIntStateOf(30) }
    var totalRounds by remember { mutableIntStateOf(1) }
    var currentRound by remember { mutableIntStateOf(1) }
    var stage by remember { mutableStateOf(TimerStage.IDLE) }
    var isRunning by remember { mutableStateOf(false) }
    var secondsLeft by remember(practiceMinutes) { mutableIntStateOf(practiceMinutes * 60) }
    var totalStageSeconds by remember(practiceMinutes) { mutableIntStateOf(practiceMinutes * 60) }
    var logged by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose { audioEngine.release() }
    }

    LaunchedEffect(isRunning, stage) {
        while (isRunning && stage != TimerStage.IDLE && stage != TimerStage.COMPLETED) {
            delay(1000L)
            if (secondsLeft > 1) {
                secondsLeft--
            } else {
                when (stage) {
                    TimerStage.COUNTDOWN -> {
                        if (soundEnabled) audioEngine.playSingingBowlChime(528f, 600)
                        stage = TimerStage.PRACTICE
                        totalStageSeconds = practiceMinutes * 60
                        secondsLeft = totalStageSeconds
                    }
                    TimerStage.PRACTICE -> {
                        if (currentRound < totalRounds) {
                            if (soundEnabled) audioEngine.playSingingBowlChime(396f, 500)
                            stage = TimerStage.REST
                            totalStageSeconds = restSeconds
                            secondsLeft = restSeconds
                        } else {
                            if (soundEnabled) audioEngine.playSingingBowlChime(528f, 950)
                            stage = TimerStage.COMPLETED
                            isRunning = false
                            if (!logged) {
                                logged = true
                                onLogCompleted(initialItemId, initialTitle, (practiceMinutes * totalRounds).coerceAtLeast(1))
                            }
                        }
                    }
                    TimerStage.REST -> {
                        currentRound++
                        if (soundEnabled) audioEngine.playSingingBowlChime(528f, 500)
                        stage = TimerStage.PRACTICE
                        totalStageSeconds = practiceMinutes * 60
                        secondsLeft = totalStageSeconds
                    }
                    else -> isRunning = false
                }
            }
        }
    }

    val progress = if (totalStageSeconds > 0 && stage != TimerStage.IDLE) {
        (secondsLeft.toFloat() / totalStageSeconds.toFloat()).coerceIn(0f, 1f)
    } else 1f

    val ringColor = when (stage) {
        TimerStage.COUNTDOWN -> MaterialTheme.colorScheme.tertiary
        TimerStage.REST -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.primary
    }
    val trackColor = MaterialTheme.colorScheme.outlineVariant

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.workoutTimer) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("timer_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = initialTitle,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
            Text(
                text = "${stage.label} • Round $currentRound / $totalRounds",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )

            // Circular Countdown Dial
            Box(
                modifier = Modifier.size(236.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = stroke
                    )
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        style = stroke
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (stage == TimerStage.COMPLETED) {
                        Icon(
                            Icons.Filled.EmojiEvents,
                            contentDescription = "Session completed",
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(strings.sessionComplete, style = MaterialTheme.typography.titleMedium)
                    } else {
                        val m = secondsLeft / 60
                        val s = secondsLeft % 60
                        Text(
                            text = "%02d:%02d".format(m, s),
                            style = MaterialTheme.typography.displayLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (stage == TimerStage.COUNTDOWN) "Prepare on your mat" else "Breathe steadily",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Control buttons: Reset, Start/Pause/Resume, Complete
            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        isRunning = false
                        stage = TimerStage.IDLE
                        currentRound = 1
                        totalStageSeconds = practiceMinutes * 60
                        secondsLeft = practiceMinutes * 60
                        logged = false
                    },
                    shape = CircleShape,
                    modifier = Modifier.testTag("timer_reset_button")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Reset timer")
                }

                FilledIconButton(
                    onClick = {
                        if (stage == TimerStage.IDLE || stage == TimerStage.COMPLETED) {
                            logged = false
                            currentRound = 1
                            stage = TimerStage.COUNTDOWN
                            totalStageSeconds = 5
                            secondsLeft = 5
                            isRunning = true
                        } else {
                            isRunning = !isRunning
                        }
                    },
                    modifier = Modifier
                        .size(68.dp)
                        .testTag("timer_play_pause_button")
                ) {
                    Icon(
                        imageVector = if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isRunning) "Pause timer" else "Start or resume timer",
                        modifier = Modifier.size(34.dp)
                    )
                }

                Button(
                    onClick = {
                        isRunning = false
                        stage = TimerStage.COMPLETED
                        if (soundEnabled) audioEngine.playSingingBowlChime(528f, 800)
                        if (!logged) {
                            logged = true
                            onLogCompleted(initialItemId, initialTitle, practiceMinutes.coerceAtLeast(1))
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("timer_finish_now_button")
                ) {
                    Text(strings.logSession)
                }
            }

            // Timer Setup Card (active when idle)
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Practice Duration (min)", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5, 10, 15, 20, 30).forEach { m ->
                            FilterChip(
                                selected = practiceMinutes == m,
                                onClick = {
                                    isRunning = false
                                    stage = TimerStage.IDLE
                                    practiceMinutes = m
                                    secondsLeft = m * 60
                                    totalStageSeconds = m * 60
                                },
                                label = { Text("${m}m") }
                            )
                        }
                    }

                    Text("Rest Interval Between Rounds", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(15, 30, 60).forEach { r ->
                            FilterChip(
                                selected = restSeconds == r,
                                onClick = { restSeconds = r },
                                label = { Text("${r}s") }
                            )
                        }
                    }

                    Text("Rounds", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1, 2, 3, 4).forEach { rd ->
                            FilterChip(
                                selected = totalRounds == rd,
                                onClick = { totalRounds = rd },
                                label = { Text("$rd") }
                            )
                        }
                    }
                }
            }
        }
    }
}

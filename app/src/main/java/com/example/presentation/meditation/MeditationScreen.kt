package com.example.presentation.meditation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.audio.WellnessAudioEngine
import com.example.domain.models.FavoriteItem
import com.example.domain.models.MeditationSession
import com.example.domain.models.ProgressLog
import com.example.localization.LocalAppStrings
import com.example.presentation.components.DurationPill
import com.example.presentation.components.FavoriteIconButton
import com.example.presentation.components.WellnessImage
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeditationScreen(
    sessions: List<MeditationSession>,
    favorites: List<FavoriteItem>,
    historyLogs: List<ProgressLog>,
    soundEnabled: Boolean,
    initialSleepFilter: Boolean = false,
    onBack: (() -> Unit)? = null,
    onToggleFavorite: (MeditationSession) -> Unit,
    onLogCompleted: (MeditationSession, Int) -> Unit
) {
    val strings = LocalAppStrings.current
    val audioEngine = remember { WellnessAudioEngine() }

    val categories = remember(sessions) {
        listOf("All") + sessions.map { it.category }.distinct()
    }
    var selectedCategory by remember {
        mutableStateOf(if (initialSleepFilter) "Sleep Meditation" else "All")
    }
    var activeSession by remember(sessions) {
        mutableStateOf(
            if (initialSleepFilter) sessions.firstOrNull { it.sleepFocused } ?: sessions.first()
            else sessions.first()
        )
    }
    var totalSeconds by remember(activeSession) { mutableIntStateOf(activeSession.durationMinutes * 60) }
    var remainingSeconds by remember(activeSession) { mutableIntStateOf(activeSession.durationMinutes * 60) }
    var isPlaying by remember { mutableStateOf(false) }
    var audioMuted by remember { mutableStateOf(!soundEnabled) }
    var completedBanner by remember { mutableStateOf(false) }

    val favIds = remember(favorites) {
        favorites.filter { it.itemType == "MEDITATION" }.map { it.itemId }.toSet()
    }
    val meditationHistory = remember(historyLogs) {
        historyLogs.filter { it.itemType == "MEDITATION" }.take(5)
    }

    DisposableEffect(Unit) {
        onDispose {
            audioEngine.release()
        }
    }

    LaunchedEffect(isPlaying, audioMuted, activeSession) {
        if (isPlaying && !audioMuted) {
            audioEngine.startAmbientDrone(activeSession.ambientToneHz)
        } else {
            audioEngine.stopAmbientDrone()
        }
    }

    LaunchedEffect(isPlaying) {
        while (isPlaying && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
            if (remainingSeconds == 0) {
                isPlaying = false
                audioEngine.stopAmbientDrone()
                if (!audioMuted) audioEngine.playSingingBowlChime(528f)
                completedBanner = true
                onLogCompleted(activeSession, (totalSeconds / 60).coerceAtLeast(1))
            }
        }
    }

    val infinite = rememberInfiniteTransition(label = "meditation_orb")
    val orbPulse by infinite.animateFloat(
        initialValue = 0.86f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_scale"
    )
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary

    val elapsedRatio = if (totalSeconds > 0) 1f - (remainingSeconds.toFloat() / totalSeconds) else 0f
    val cueIndex = ((elapsedRatio * activeSession.scriptCues.size).toInt())
        .coerceIn(0, (activeSession.scriptCues.size - 1).coerceAtLeast(0))

    val filtered = remember(sessions, selectedCategory) {
        if (selectedCategory == "All") sessions
        else sessions.filter { it.category.equals(selectedCategory, true) }
    }

    Scaffold(
        topBar = {
            if (onBack != null) {
                TopAppBar(
                    title = { Text(if (initialSleepFilter) strings.sleepRelaxation else strings.meditation) },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("meditation_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (onBack == null) {
                item {
                    Text(strings.meditation, style = MaterialTheme.typography.headlineLarge)
                }
            }

            // Active Audio Meditation Player Card
            item {
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activeSession.category,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = activeSession.title,
                                    style = MaterialTheme.typography.headlineMedium
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = { audioMuted = !audioMuted },
                                    modifier = Modifier.testTag("meditation_mute_button")
                                ) {
                                    Icon(
                                        imageVector = if (audioMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = if (audioMuted) "Unmute ambient audio" else "Mute ambient audio"
                                    )
                                }
                                FavoriteIconButton(
                                    isFavorite = activeSession.id in favIds,
                                    onToggle = { onToggleFavorite(activeSession) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Box(
                            modifier = Modifier.size(168.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val scale = if (isPlaying) orbPulse else 0.92f
                                val r = (size.minDimension / 2f) * 0.85f * scale
                                drawCircle(
                                    color = primaryColor.copy(alpha = 0.14f),
                                    radius = r * 1.15f,
                                    center = Offset(size.width / 2f, size.height / 2f)
                                )
                                drawCircle(
                                    color = secondaryColor.copy(alpha = 0.28f),
                                    radius = r,
                                    center = Offset(size.width / 2f, size.height / 2f)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                val mins = remainingSeconds / 60
                                val secs = remainingSeconds % 60
                                Text(
                                    text = "%02d:%02d".format(mins, secs),
                                    style = MaterialTheme.typography.displayMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = activeSession.ambientLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Guided meditation cue
                        if (activeSession.scriptCues.isNotEmpty()) {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = activeSession.scriptCues[cueIndex],
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Duration chips
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(5, 10, 15, 20).forEach { min ->
                                FilterChip(
                                    selected = totalSeconds == min * 60,
                                    onClick = {
                                        isPlaying = false
                                        totalSeconds = min * 60
                                        remainingSeconds = min * 60
                                        completedBanner = false
                                    },
                                    label = { Text("$min m") }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Play/Pause & Reset controls
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    isPlaying = false
                                    remainingSeconds = totalSeconds
                                    completedBanner = false
                                },
                                shape = CircleShape,
                                modifier = Modifier.testTag("meditation_reset_button")
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = "Reset meditation timer")
                            }

                            FilledIconButton(
                                onClick = {
                                    completedBanner = false
                                    if (!isPlaying && !audioMuted) {
                                        audioEngine.playSingingBowlChime(activeSession.ambientToneHz)
                                    }
                                    isPlaying = !isPlaying
                                },
                                modifier = Modifier
                                    .size(62.dp)
                                    .testTag("meditation_play_pause_button")
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (isPlaying) "Pause meditation" else "Start meditation",
                                    modifier = Modifier.size(30.dp)
                                )
                            }

                            Button(
                                onClick = {
                                    isPlaying = false
                                    val practicedMins = ((totalSeconds - remainingSeconds) / 60).coerceAtLeast(1)
                                    onLogCompleted(activeSession, practicedMins)
                                    completedBanner = true
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.testTag("meditation_finish_button")
                            ) {
                                Text("Log")
                            }
                        }

                        if (completedBanner) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Meditation logged to your progress!", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            // Category filter chips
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

            // Meditation Library List
            items(filtered, key = { it.id }) { item ->
                val selected = item.id == activeSession.id
                Card(
                    onClick = {
                        isPlaying = false
                        activeSession = item
                        totalSeconds = item.durationMinutes * 60
                        remainingSeconds = item.durationMinutes * 60
                        completedBanner = false
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("meditation_card_${item.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        WellnessImage(
                            fallbackRes = item.imageRes,
                            contentDescription = item.title,
                            modifier = Modifier
                                .size(68.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = item.guideSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            DurationPill(item.durationMinutes, strings.minutesShort)
                        }
                        FavoriteIconButton(
                            isFavorite = item.id in favIds,
                            onToggle = { onToggleFavorite(item) }
                        )
                    }
                }
            }

            // Meditation History
            if (meditationHistory.isNotEmpty()) {
                item {
                    Text("Recent Meditation History", style = MaterialTheme.typography.titleLarge)
                }
                items(meditationHistory, key = { it.id }) { log ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(log.itemTitle, style = MaterialTheme.typography.titleSmall)
                                Text(log.dateKey, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                text = "${log.durationMinutes} min",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

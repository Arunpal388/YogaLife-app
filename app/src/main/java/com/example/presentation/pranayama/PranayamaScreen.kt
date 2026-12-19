package com.example.presentation.pranayama

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.WellnessAudioEngine
import com.example.domain.models.PranayamaExercise
import com.example.localization.LocalAppStrings
import com.example.presentation.components.DifficultyBadge
import kotlinx.coroutines.delay

private enum class BreathPhase(val label: String) {
    READY("Ready"),
    INHALE("Inhale Gently"),
    SOFT_PAUSE("Soft Pause"),
    EXHALE("Exhale Slowly"),
    REST("Rest Naturally")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PranayamaScreen(
    exercises: List<PranayamaExercise>,
    soundEnabled: Boolean,
    onBack: (() -> Unit)? = null,
    onLogPractice: (PranayamaExercise, Int) -> Unit
) {
    val strings = LocalAppStrings.current
    val audioEngine = remember { WellnessAudioEngine() }

    var selected by remember(exercises) { mutableStateOf(exercises.first()) }
    var running by remember { mutableStateOf(false) }
    var phase by remember { mutableStateOf(BreathPhase.READY) }
    var phaseCountdown by remember { mutableIntStateOf(0) }
    var completedRounds by remember { mutableIntStateOf(0) }

    DisposableEffect(Unit) {
        onDispose { audioEngine.release() }
    }

    LaunchedEffect(running, selected) {
        if (!running) {
            phase = BreathPhase.READY
            phaseCountdown = 0
            return@LaunchedEffect
        }
        while (running) {
            // Safe gentle inhale
            phase = BreathPhase.INHALE
            if (soundEnabled) audioEngine.playSingingBowlChime(528f, 350)
            for (s in selected.inhaleSeconds downTo 1) {
                phaseCountdown = s
                delay(1000L)
            }

            if (selected.softPauseSeconds > 0) {
                phase = BreathPhase.SOFT_PAUSE
                for (s in selected.softPauseSeconds downTo 1) {
                    phaseCountdown = s
                    delay(1000L)
                }
            }

            // Smooth exhale
            phase = BreathPhase.EXHALE
            if (soundEnabled) audioEngine.playSingingBowlChime(396f, 350)
            for (s in selected.exhaleSeconds downTo 1) {
                phaseCountdown = s
                delay(1000L)
            }

            if (selected.restSeconds > 0) {
                phase = BreathPhase.REST
                for (s in selected.restSeconds downTo 1) {
                    phaseCountdown = s
                    delay(1000L)
                }
            }
            completedRounds++
        }
    }

    val targetRadiusFraction = when (phase) {
        BreathPhase.INHALE -> 0.92f
        BreathPhase.SOFT_PAUSE -> 0.94f
        BreathPhase.EXHALE -> 0.45f
        BreathPhase.REST, BreathPhase.READY -> 0.52f
    }
    val animDuration = when (phase) {
        BreathPhase.INHALE -> selected.inhaleSeconds * 900
        BreathPhase.EXHALE -> selected.exhaleSeconds * 900
        else -> 600
    }
    val animatedScale by animateFloatAsState(
        targetValue = targetRadiusFraction,
        animationSpec = tween(durationMillis = animDuration.coerceAtLeast(350)),
        label = "breath_orb_scale"
    )
    val primaryColor = MaterialTheme.colorScheme.primary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary

    Scaffold(
        topBar = {
            if (onBack != null) {
                TopAppBar(
                    title = { Text(strings.pranayama) },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("pranayama_back_button")) {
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
                    Text(strings.pranayama, style = MaterialTheme.typography.headlineLarge)
                }
            }

            // Pranayama selector chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(exercises, key = { it.id }) { ex ->
                        FilterChip(
                            selected = selected.id == ex.id,
                            onClick = {
                                running = false
                                completedRounds = 0
                                selected = ex
                            },
                            label = { Text(ex.name) },
                            modifier = Modifier.testTag("pranayama_chip_${ex.id}")
                        )
                    }
                }
            }

            // Animated Breathing Guide Card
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
                                Text(selected.name, style = MaterialTheme.typography.headlineMedium)
                                Text(
                                    text = selected.sanskritSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            DifficultyBadge(selected.difficulty)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Box(
                            modifier = Modifier.size(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val maxR = size.minDimension / 2f
                                val currentR = maxR * animatedScale
                                drawCircle(
                                    color = primaryColor.copy(alpha = 0.10f),
                                    radius = maxR * 0.96f,
                                    center = Offset(size.width / 2f, size.height / 2f)
                                )
                                drawCircle(
                                    color = primaryColor.copy(alpha = 0.22f),
                                    radius = currentR,
                                    center = Offset(size.width / 2f, size.height / 2f)
                                )
                                drawCircle(
                                    color = tertiaryColor.copy(alpha = 0.24f),
                                    radius = currentR * 0.72f,
                                    center = Offset(size.width / 2f, size.height / 2f)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = phase.label,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (running && phaseCountdown > 0) {
                                    Text(
                                        text = "$phaseCountdown s",
                                        style = MaterialTheme.typography.displaySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                } else {
                                    Text(
                                        text = "${selected.inhaleSeconds}s In • ${selected.exhaleSeconds}s Out",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "Rounds: $completedRounds • Safe ${selected.safeDurationMinutes} min",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = { running = !running },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("pranayama_start_pause_button"),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(
                                    imageVector = if (running) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (running) "Pause Guide" else "Start Breathing")
                            }
                            OutlinedButton(
                                onClick = {
                                    running = false
                                    onLogPractice(selected, selected.safeDurationMinutes)
                                },
                                modifier = Modifier
                                    .height(50.dp)
                                    .testTag("pranayama_log_button"),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text("Log")
                            }
                        }
                    }
                }
            }

            // Instructions & Benefits
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(strings.steps, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Text(selected.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        selected.steps.forEachIndexed { idx, step ->
                            Text("${idx + 1}. $step", style = MaterialTheme.typography.bodyMedium)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(strings.benefits, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        selected.benefits.forEach { b ->
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(b, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            // Safety Precautions Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Safe Breathing Precautions", style = MaterialTheme.typography.titleMedium)
                        }
                        selected.precautions.forEach { caution ->
                            Text("• $caution", style = MaterialTheme.typography.bodyMedium)
                        }
                        Text(
                            text = "• Always breathe gently and comfortably—never force or prolong breath retention.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
        }
    }
}

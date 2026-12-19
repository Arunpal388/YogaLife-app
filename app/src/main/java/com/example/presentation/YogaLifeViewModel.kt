package com.example.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.local.LocalAppPreferences
import com.example.data.local.PreferencesManager
import com.example.data.local.YogaCatalogSeed
import com.example.data.repository.YogaCloudRepository
import com.example.domain.models.ChallengeProgress
import com.example.domain.models.DifficultyLevel
import com.example.domain.models.FavoriteItem
import com.example.domain.models.ManagedContent
import com.example.domain.models.MeditationSession
import com.example.domain.models.PlanDay
import com.example.domain.models.PracticeReminder
import com.example.domain.models.PracticeTime
import com.example.domain.models.ProgressLog
import com.example.domain.models.UiState
import com.example.domain.models.UserProfile
import com.example.domain.models.WellnessArticle
import com.example.domain.models.YogaAsana
import com.example.domain.models.YogaPlan
import com.example.domain.models.YogaSession
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class DailyActivityPoint(
    val dayLabel: String,
    val dateKey: String,
    val minutes: Int
)

data class ProgressAnalytics(
    val totalSessions: Int = 0,
    val totalMinutes: Int = 0,
    val currentStreakDays: Int = 0,
    val monthlySessions: Int = 0,
    val completedChallenges: Int = 0,
    val weeklyPoints: List<DailyActivityPoint> = emptyList()
)

class YogaLifeViewModel(
    private val repository: YogaCloudRepository,
    private val preferencesManager: PreferencesManager,
    val currentUserId: String
) : ViewModel() {

    val isAdmin: Boolean = repository.isCurrentUserAdmin()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    val localPrefs: StateFlow<LocalAppPreferences> = preferencesManager.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), LocalAppPreferences())

    val userProfileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).toSafeUiState("profile")

    val progressLogsState: StateFlow<UiState<List<ProgressLog>>> =
        repository.observeProgressLogs(currentUserId).toSafeUiState("progress")

    val favoritesState: StateFlow<UiState<List<FavoriteItem>>> =
        repository.observeFavorites(currentUserId).toSafeUiState("favorites")

    val challengeProgressState: StateFlow<UiState<List<ChallengeProgress>>> =
        repository.observeChallengeProgress(currentUserId).toSafeUiState("challengeProgress")

    val remindersState: StateFlow<UiState<List<PracticeReminder>>> =
        repository.observeReminders(currentUserId).toSafeUiState("reminders")

    val publishedContentState: StateFlow<UiState<List<ManagedContent>>> =
        repository.observePublishedManagedContent().toSafeUiState("managedContent")

    val adminContentState: StateFlow<UiState<List<ManagedContent>>> =
        if (isAdmin) {
            repository.observeAllManagedContentForAdmin().toSafeUiState("adminContent")
        } else {
            flowOf<UiState<List<ManagedContent>>>(UiState.Success(emptyList()))
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(emptyList()))
        }

    val allYogaSessions: StateFlow<List<YogaSession>> = publishedContentState
        .map { state ->
            val remote = (state as? UiState.Success)?.data
                ?.filter { it.contentType == "YOGA_SESSION" }
                ?.map { item ->
                    YogaSession(
                        id = "remote_${item.id}",
                        title = item.title,
                        subtitle = item.subtitle ?: item.category,
                        category = item.category,
                        difficulty = DifficultyLevel.fromRaw(item.difficulty),
                        durationMinutes = item.durationMinutes.toInt().coerceAtLeast(1),
                        focusTag = item.category,
                        description = item.description,
                        steps = item.steps.ifEmpty { listOf(item.description) },
                        benefits = item.benefits.ifEmpty { listOf("Supports mindful balance and daily wellness") },
                        precautions = item.precautions.ifEmpty { listOf("Move comfortably within your range") },
                        breathingInstructions = "Breathe smoothly and naturally through the nose.",
                        imageRes = R.drawable.img_hero_morning_yoga_1797593607494,
                        imageUrl = item.imageUrl,
                        videoUrl = item.videoUrl
                    )
                } ?: emptyList()
            YogaCatalogSeed.yogaSessions + remote
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), YogaCatalogSeed.yogaSessions)

    val allCategories: StateFlow<List<String>> = publishedContentState
        .map { state ->
            val extra = (state as? UiState.Success)?.data
                ?.map { it.category }
                ?.filter { it.isNotBlank() }
                ?: emptyList()
            (YogaCatalogSeed.yogaCategories + extra).distinct()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), YogaCatalogSeed.yogaCategories)

    val allAsanas: StateFlow<List<YogaAsana>> = publishedContentState
        .map { state ->
            val remote = (state as? UiState.Success)?.data
                ?.filter { it.contentType == "ASANA" }
                ?.map { item ->
                    YogaAsana(
                        id = "remote_${item.id}",
                        sanskritName = item.title,
                        englishName = item.subtitle ?: item.title,
                        hindiName = item.category,
                        difficulty = DifficultyLevel.fromRaw(item.difficulty),
                        recommendedDurationSeconds = (item.durationMinutes.toInt() * 60).coerceIn(30, 300),
                        focusArea = item.category,
                        steps = item.steps.ifEmpty { listOf(item.description) },
                        benefits = item.benefits.ifEmpty { listOf("Supports posture and mindful awareness") },
                        precautions = item.precautions.ifEmpty { listOf("Listen to your body and avoid strain") },
                        alignmentCue = item.description,
                        imageRes = R.drawable.img_pranayama_breath_1797593606192,
                        imageUrl = item.imageUrl,
                        videoUrl = item.videoUrl
                    )
                } ?: emptyList()
            YogaCatalogSeed.yogaAsanas + remote
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), YogaCatalogSeed.yogaAsanas)

    val allMeditations: StateFlow<List<MeditationSession>> = publishedContentState
        .map { state ->
            val remote = (state as? UiState.Success)?.data
                ?.filter { it.contentType == "MEDITATION" }
                ?.map { item ->
                    MeditationSession(
                        id = "remote_${item.id}",
                        title = item.title,
                        category = item.category,
                        durationMinutes = item.durationMinutes.toInt().coerceAtLeast(1),
                        guideSummary = item.description,
                        ambientToneHz = 432f,
                        ambientLabel = "432 Hz Calm Tone",
                        scriptCues = item.steps.ifEmpty { listOf(item.description) },
                        imageRes = R.drawable.img_meditation_calm_1797593606759,
                        sleepFocused = item.category.contains("sleep", ignoreCase = true)
                    )
                } ?: emptyList()
            YogaCatalogSeed.meditationSessions + remote
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), YogaCatalogSeed.meditationSessions)

    val allPlans: StateFlow<List<YogaPlan>> = publishedContentState
        .map { state ->
            val remote = (state as? UiState.Success)?.data
                ?.filter { it.contentType == "CHALLENGE" }
                ?.map { item ->
                    val count = item.durationMinutes.toInt().coerceIn(3, 30)
                    YogaPlan(
                        id = "remote_${item.id}",
                        title = item.title,
                        subtitle = item.subtitle ?: "Structured Yoga Challenge",
                        totalDays = count,
                        difficulty = DifficultyLevel.fromRaw(item.difficulty),
                        category = "Challenge",
                        description = item.description,
                        imageRes = R.drawable.img_hero_morning_yoga_1797593607494,
                        days = (1..count).map { d ->
                            PlanDay(
                                dayNumber = d,
                                title = item.steps.getOrNull(d - 1) ?: "Day $d Practice",
                                sessionId = "session_morning_sunrise",
                                durationMinutes = 15,
                                restDay = d % 7 == 0
                            )
                        }
                    )
                } ?: emptyList()
            YogaCatalogSeed.yogaPlans + remote
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), YogaCatalogSeed.yogaPlans)

    val allArticles: StateFlow<List<WellnessArticle>> = publishedContentState
        .map { state ->
            val remote = (state as? UiState.Success)?.data
                ?.filter { it.contentType == "ARTICLE" }
                ?.map { item ->
                    WellnessArticle(
                        id = "remote_${item.id}",
                        title = item.title,
                        category = item.category,
                        readTimeMinutes = item.durationMinutes.toInt().coerceIn(2, 15),
                        summary = item.description,
                        keyPoints = item.benefits.ifEmpty { listOf(item.description) },
                        recipeIngredients = item.steps,
                        imageRes = R.drawable.img_nutrition_bowl_1797593606966
                    )
                } ?: emptyList()
            YogaCatalogSeed.wellnessArticles + remote
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), YogaCatalogSeed.wellnessArticles)

    val analytics: StateFlow<ProgressAnalytics> = combine(
        progressLogsState,
        challengeProgressState
    ) { logsState, challengesState ->
        val logs = (logsState as? UiState.Success)?.data ?: emptyList()
        val challenges = (challengesState as? UiState.Success)?.data ?: emptyList()
        computeAnalytics(logs, challenges)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ProgressAnalytics())

    val personalizedRecommendations: StateFlow<List<YogaSession>> = combine(
        userProfileState,
        allYogaSessions
    ) { profileState, sessions ->
        val profile = (profileState as? UiState.Success)?.data
        if (profile == null) {
            sessions.take(4)
        } else {
            val targetLevel = DifficultyLevel.fromRaw(profile.experienceLevel)
            val targetTime = PracticeTime.fromRaw(profile.preferredTime)
            val maxMin = profile.dailyMinutesGoal.toInt()
            sessions.sortedByDescending { s ->
                var score = 0
                if (s.difficulty == targetLevel) score += 4
                if (s.durationMinutes <= maxMin + 5) score += 3
                if (targetTime == PracticeTime.MORNING && s.category.contains("Morning", true)) score += 3
                if ((targetTime == PracticeTime.EVENING || targetTime == PracticeTime.BEDTIME) &&
                    (s.category.contains("Evening", true) || s.category.contains("Restorative", true))
                ) score += 3
                if (profile.wellnessGoals.any { goal ->
                        s.focusTag.contains(goal, true) || s.category.contains(goal, true) || s.description.contains(goal, true)
                    }
                ) score += 2
                score
            }.take(5)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), YogaCatalogSeed.yogaSessions.take(4))

    init {
        initializeUserProfile()
    }

    private fun initializeUserProfile() {
        val user = Firebase.auth.currentUser ?: return
        viewModelScope.launch {
            val result = repository.ensureUserProfile(
                userId = currentUserId,
                displayName = user.displayName ?: "Yoga Practitioner",
                email = user.email,
                photoUrl = user.photoUrl?.toString()
            )
            result.onFailure {
                _toastMessage.value = "Could not sync profile right now."
            }
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showMessage(msg: String) {
        _toastMessage.value = msg
    }

    fun updateProfilePreferences(
        displayName: String? = null,
        experienceLevel: String? = null,
        dailyMinutesGoal: Int? = null,
        preferredTime: String? = null,
        wellnessGoals: List<String>? = null,
        preferredLanguage: String? = null,
        onboardingCompleted: Boolean? = null
    ) {
        viewModelScope.launch {
            preferredLanguage?.let { preferencesManager.setLanguageCode(it) }
            val result = repository.updateUserProfile(
                userId = currentUserId,
                displayName = displayName,
                experienceLevel = experienceLevel,
                dailyMinutesGoal = dailyMinutesGoal,
                preferredTime = preferredTime,
                wellnessGoals = wellnessGoals,
                preferredLanguage = preferredLanguage,
                onboardingCompleted = onboardingCompleted
            )
            result.onSuccess {
                _toastMessage.value = "Preferences saved"
            }.onFailure {
                _toastMessage.value = "Failed to save preferences: ${it.localizedMessage ?: "Error"}"
            }
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { preferencesManager.setDarkMode(enabled) }
    }

    fun setLanguage(code: String) {
        viewModelScope.launch {
            preferencesManager.setLanguageCode(code)
            repository.updateUserProfile(userId = currentUserId, preferredLanguage = code)
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesManager.setSoundEnabled(enabled) }
    }

    fun updateHydration(cups: Int) {
        viewModelScope.launch { preferencesManager.updateHydrationCups(cups) }
    }

    fun logPractice(itemId: String, title: String, type: String, durationMinutes: Int) {
        viewModelScope.launch {
            val res = repository.logPracticeSession(
                userId = currentUserId,
                itemId = itemId,
                itemTitle = title,
                itemType = type,
                durationMinutes = durationMinutes.coerceAtLeast(1)
            )
            res.onSuccess {
                _toastMessage.value = "Logged $durationMinutes min — $title"
            }.onFailure {
                _toastMessage.value = "Could not save practice log."
            }
        }
    }

    fun toggleFavorite(itemId: String, itemType: String, title: String) {
        val currentFavs = (favoritesState.value as? UiState.Success)?.data ?: emptyList()
        val isFav = currentFavs.any { it.itemId == itemId && it.itemType == itemType }
        viewModelScope.launch {
            val res = repository.toggleFavorite(
                userId = currentUserId,
                itemId = itemId,
                itemType = itemType,
                title = title,
                currentlyFavorite = isFav
            )
            res.onSuccess {
                _toastMessage.value = if (isFav) "Removed from favorites" else "Saved to favorites"
            }.onFailure {
                _toastMessage.value = "Could not update favorites."
            }
        }
    }

    fun completePlanDay(plan: YogaPlan, day: PlanDay) {
        val existing = (challengeProgressState.value as? UiState.Success)?.data
            ?.firstOrNull { it.challengeId == plan.id }
        viewModelScope.launch {
            val res = repository.markChallengeDayComplete(
                userId = currentUserId,
                challengeId = plan.id,
                dayNumber = day.dayNumber,
                totalDays = plan.totalDays,
                existing = existing
            )
            if (res.isSuccess) {
                repository.logPracticeSession(
                    userId = currentUserId,
                    itemId = "${plan.id}_day_${day.dayNumber}",
                    itemTitle = "${plan.title} • Day ${day.dayNumber}",
                    itemType = "CHALLENGE",
                    durationMinutes = day.durationMinutes.coerceAtLeast(1)
                )
                _toastMessage.value = "Day ${day.dayNumber} completed!"
            } else {
                _toastMessage.value = "Could not update challenge progress."
            }
        }
    }

    fun createReminder(title: String, type: String, hour: Int, minute: Int, onCreated: (String) -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.createReminder(currentUserId, title, type, hour, minute)
            res.onSuccess { id ->
                _toastMessage.value = "Reminder scheduled"
                onCreated(id)
            }.onFailure {
                _toastMessage.value = "Could not save reminder."
            }
        }
    }

    fun toggleReminder(reminderId: String, enabled: Boolean) {
        viewModelScope.launch {
            repository.toggleReminder(currentUserId, reminderId, enabled)
        }
    }

    fun deleteReminder(reminderId: String) {
        viewModelScope.launch {
            repository.deleteReminder(currentUserId, reminderId)
        }
    }

    fun createManagedContent(
        contentType: String,
        title: String,
        subtitle: String,
        category: String,
        difficulty: String,
        durationMinutes: Int,
        description: String,
        stepsRaw: String,
        benefitsRaw: String,
        precautionsRaw: String,
        imageUrl: String?,
        videoUrl: String?,
        published: Boolean
    ) {
        if (title.trim().length < 2) {
            _toastMessage.value = "Title must be at least 2 characters."
            return
        }
        viewModelScope.launch {
            val steps = stepsRaw.lines().map { it.trim() }.filter { it.isNotEmpty() }
            val benefits = benefitsRaw.lines().map { it.trim() }.filter { it.isNotEmpty() }
            val precautions = precautionsRaw.lines().map { it.trim() }.filter { it.isNotEmpty() }
            val res = repository.createManagedContent(
                contentType = contentType,
                title = title,
                subtitle = subtitle,
                category = category,
                difficulty = difficulty,
                durationMinutes = durationMinutes,
                description = description,
                steps = steps,
                benefits = benefits,
                precautions = precautions,
                imageUrl = imageUrl,
                videoUrl = videoUrl,
                published = published
            )
            res.onSuccess {
                _toastMessage.value = if (published) "Published to YogaLife catalog" else "Saved as draft"
            }.onFailure {
                _toastMessage.value = "Admin save failed: ${it.localizedMessage ?: "Permission denied"}"
            }
        }
    }

    fun toggleManagedContentPublished(contentId: String, published: Boolean) {
        viewModelScope.launch {
            val res = repository.toggleManagedContentPublished(contentId, published)
            res.onSuccess {
                _toastMessage.value = if (published) "Content published" else "Content unpublished"
            }.onFailure {
                _toastMessage.value = "Update failed."
            }
        }
    }

    fun deleteManagedContent(contentId: String) {
        viewModelScope.launch {
            val res = repository.deleteManagedContent(contentId)
            res.onSuccess {
                _toastMessage.value = "Content deleted"
            }.onFailure {
                _toastMessage.value = "Delete failed."
            }
        }
    }

    fun deleteAccountData(onComplete: () -> Unit) {
        viewModelScope.launch {
            val res = repository.deleteUserAccountData(currentUserId)
            if (res.isSuccess) {
                onComplete()
            } else {
                _toastMessage.value = "Could not delete account data."
            }
        }
    }

    private fun <T> Flow<T>.toSafeUiState(tag: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w("YogaLifeVM", "Error observing $tag", root)
                emit(UiState.Error(root.message ?: "Unable to sync $tag"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    private fun computeAnalytics(
        logs: List<ProgressLog>,
        challenges: List<ChallengeProgress>
    ): ProgressAnalytics {
        val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayLabelFmt = SimpleDateFormat("EEE", Locale.US)
        val cal = Calendar.getInstance()

        val minutesByDate = logs.groupBy { it.dateKey }
            .mapValues { (_, list) -> list.sumOf { it.durationMinutes.toInt() } }

        val weekly = (6 downTo 0).map { daysAgo ->
            val c = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -daysAgo) }
            val key = dateFmt.format(c.time)
            DailyActivityPoint(
                dayLabel = dayLabelFmt.format(c.time),
                dateKey = key,
                minutes = minutesByDate[key] ?: 0
            )
        }

        // Current streak calculation
        var streak = 0
        val checkCal = Calendar.getInstance()
        val todayKey = dateFmt.format(checkCal.time)
        if ((minutesByDate[todayKey] ?: 0) == 0) {
            checkCal.add(Calendar.DAY_OF_YEAR, -1)
        }
        while (true) {
            val key = dateFmt.format(checkCal.time)
            if ((minutesByDate[key] ?: 0) > 0) {
                streak++
                checkCal.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                break
            }
        }

        // Monthly sessions (last 30 days)
        val monthAgoCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -30) }
        val cutoffKey = dateFmt.format(monthAgoCal.time)
        val monthlyCount = logs.count { it.dateKey >= cutoffKey }

        return ProgressAnalytics(
            totalSessions = logs.size,
            totalMinutes = logs.sumOf { it.durationMinutes.toInt() },
            currentStreakDays = streak,
            monthlySessions = monthlyCount,
            completedChallenges = challenges.count { it.completed },
            weeklyPoints = weekly
        )
    }
}

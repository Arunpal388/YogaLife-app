package com.example.domain.models

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class DifficultyLevel(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced");

    companion object {
        fun fromRaw(raw: String?): DifficultyLevel =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: BEGINNER
    }
}

enum class PracticeTime(val label: String) {
    MORNING("Morning"),
    AFTERNOON("Afternoon"),
    EVENING("Evening"),
    BEDTIME("Bedtime");

    companion object {
        fun fromRaw(raw: String?): PracticeTime =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: MORNING
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val photoUrl: String? = null,
    val experienceLevel: String = "BEGINNER",
    val dailyMinutesGoal: Long = 20L,
    val preferredTime: String = "MORNING",
    val wellnessGoals: List<String> = emptyList(),
    val preferredLanguage: String = "en",
    val onboardingCompleted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ProgressLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemId: String = "",
    val itemTitle: String = "",
    val itemType: String = "YOGA",
    val durationMinutes: Long = 10L,
    val dateKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FavoriteItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemId: String = "",
    val itemType: String = "YOGA",
    val title: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChallengeProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val challengeId: String = "",
    val completedDays: List<Long> = emptyList(),
    val currentDay: Long = 1L,
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PracticeReminder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val reminderType: String = "YOGA",
    val hour: Long = 7L,
    val minute: Long = 0L,
    val enabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ManagedContent(
    @DocumentId val id: String = "",
    val contentType: String = "YOGA_SESSION",
    val title: String = "",
    val subtitle: String? = null,
    val category: String = "Beginner Yoga",
    val difficulty: String = "BEGINNER",
    val durationMinutes: Long = 15L,
    val description: String = "",
    val steps: List<String> = emptyList(),
    val benefits: List<String> = emptyList(),
    val precautions: List<String> = emptyList(),
    val imageUrl: String? = null,
    val videoUrl: String? = null,
    val published: Boolean = true,
    val authorId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class YogaSession(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val difficulty: DifficultyLevel,
    val durationMinutes: Int,
    val focusTag: String,
    val description: String,
    val steps: List<String>,
    val benefits: List<String>,
    val precautions: List<String>,
    val breathingInstructions: String,
    @DrawableRes val imageRes: Int,
    val imageUrl: String? = null,
    val videoUrl: String? = null,
    val popular: Boolean = false
)

data class YogaAsana(
    val id: String,
    val sanskritName: String,
    val englishName: String,
    val hindiName: String,
    val difficulty: DifficultyLevel,
    val recommendedDurationSeconds: Int,
    val focusArea: String,
    val steps: List<String>,
    val benefits: List<String>,
    val precautions: List<String>,
    val alignmentCue: String,
    @DrawableRes val imageRes: Int,
    val imageUrl: String? = null,
    val videoUrl: String? = null
)

data class MeditationSession(
    val id: String,
    val title: String,
    val category: String,
    val durationMinutes: Int,
    val guideSummary: String,
    val ambientToneHz: Float,
    val ambientLabel: String,
    val scriptCues: List<String>,
    @DrawableRes val imageRes: Int,
    val sleepFocused: Boolean = false
)

data class PranayamaExercise(
    val id: String,
    val name: String,
    val sanskritSubtitle: String,
    val difficulty: DifficultyLevel,
    val safeDurationMinutes: Int,
    val inhaleSeconds: Int,
    val softPauseSeconds: Int,
    val exhaleSeconds: Int,
    val restSeconds: Int,
    val description: String,
    val steps: List<String>,
    val benefits: List<String>,
    val precautions: List<String>,
    @DrawableRes val imageRes: Int
)

data class PlanDay(
    val dayNumber: Int,
    val title: String,
    val sessionId: String?,
    val durationMinutes: Int,
    val restDay: Boolean = false
)

data class YogaPlan(
    val id: String,
    val title: String,
    val subtitle: String,
    val totalDays: Int,
    val difficulty: DifficultyLevel,
    val category: String,
    val description: String,
    @DrawableRes val imageRes: Int,
    val days: List<PlanDay>
)

data class WellnessArticle(
    val id: String,
    val title: String,
    val category: String,
    val readTimeMinutes: Int,
    val summary: String,
    val keyPoints: List<String>,
    val recipeIngredients: List<String> = emptyList(),
    val recipeSteps: List<String> = emptyList(),
    @DrawableRes val imageRes: Int
)

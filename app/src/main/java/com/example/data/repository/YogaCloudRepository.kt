package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.local.CachedFavoriteEntity
import com.example.data.local.CachedProgressEntity
import com.example.data.local.YogaLifeDatabase
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.example.domain.models.ChallengeProgress
import com.example.domain.models.FavoriteItem
import com.example.domain.models.ManagedContent
import com.example.domain.models.PracticeReminder
import com.example.domain.models.ProgressLog
import com.example.domain.models.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class YogaCloudRepository(
    private val db: FirebaseFirestore,
    private val localDb: YogaLifeDatabase,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        localDb = YogaLifeDatabase.getInstance(context.applicationContext)
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun isCurrentUserAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.email.equals("palarun194811@gmail.com", ignoreCase = true) && user.isEmailVerified
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val firestoreError = unwrapFirestoreError(error)
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(
        userId: String,
        displayName: String,
        email: String?,
        photoUrl: String?
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user profile initialization." }
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val safeName = displayName.trim().ifBlank { "Yoga Practitioner" }.take(80)
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("displayName", safeName)
                    if (!email.isNullOrBlank()) put("email", email.trim().take(120))
                    if (!photoUrl.isNullOrBlank()) put("photoUrl", photoUrl.trim().take(500))
                    put("experienceLevel", "BEGINNER")
                    put("dailyMinutesGoal", 20L)
                    put("preferredTime", "MORNING")
                    put("wellnessGoals", listOf("Flexibility", "Calm Mind"))
                    put("preferredLanguage", "en")
                    put("onboardingCompleted", false)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(
        userId: String,
        displayName: String? = null,
        experienceLevel: String? = null,
        dailyMinutesGoal: Int? = null,
        preferredTime: String? = null,
        wellnessGoals: List<String>? = null,
        preferredLanguage: String? = null,
        onboardingCompleted: Boolean? = null
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user profile update." }
            val updates = buildMap<String, Any> {
                displayName?.trim()?.takeIf { it.isNotEmpty() }?.let { put("displayName", it.take(80)) }
                experienceLevel?.takeIf { it in setOf("BEGINNER", "INTERMEDIATE", "ADVANCED") }
                    ?.let { put("experienceLevel", it) }
                dailyMinutesGoal?.let { put("dailyMinutesGoal", it.coerceIn(5, 120).toLong()) }
                preferredTime?.takeIf { it in setOf("MORNING", "AFTERNOON", "EVENING", "BEDTIME") }
                    ?.let { put("preferredTime", it) }
                wellnessGoals?.let { put("wellnessGoals", it.take(8)) }
                preferredLanguage?.takeIf { it.length in 2..5 }?.let { put("preferredLanguage", it) }
                onboardingCompleted?.let { put("onboardingCompleted", it) }
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeProgressLogs(userId: String): Flow<List<ProgressLog>> = flow {
        val path = "users/$userId/progress"
        emitAll(
            db.collection("users").document(userId).collection("progress")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ProgressLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .onEach { logs ->
                    try {
                        localDb.progressDao().upsertAll(
                            logs.map { log ->
                                CachedProgressEntity(
                                    id = log.id,
                                    userId = userId,
                                    itemId = log.itemId,
                                    itemTitle = log.itemTitle,
                                    itemType = log.itemType,
                                    durationMinutes = log.durationMinutes.toInt(),
                                    dateKey = log.dateKey,
                                    createdAtMillis = log.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                                )
                            }
                        )
                    } catch (_: Exception) {
                        // Local cache write failure is non-fatal
                    }
                }
                .catch { error ->
                    val firestoreError = unwrapFirestoreError(error)
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun logPracticeSession(
        userId: String,
        itemId: String,
        itemTitle: String,
        itemType: String,
        durationMinutes: Int
    ): Result<Unit> {
        val docRef = db.collection("users").document(userId).collection("progress").document()
        val path = docRef.path
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user progress write." }
            val validType = if (itemType in setOf("YOGA", "ASANA", "MEDITATION", "PRANAYAMA", "TIMER", "CHALLENGE")) {
                itemType
            } else "YOGA"
            val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val payload = mapOf(
                "userId" to uid,
                "itemId" to itemId.take(120).ifBlank { "practice" },
                "itemTitle" to itemTitle.trim().take(120).ifBlank { "Yoga Practice" },
                "itemType" to validType,
                "durationMinutes" to durationMinutes.coerceIn(1, 240).toLong(),
                "dateKey" to dateKey,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeFavorites(userId: String): Flow<List<FavoriteItem>> = flow {
        val path = "users/$userId/favorites"
        emitAll(
            db.collection("users").document(userId).collection("favorites")
                .snapshots()
                .map { snap ->
                    snap.toObjects(FavoriteItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .onEach { favs ->
                    try {
                        localDb.favoriteDao().clearForUser(userId)
                        localDb.favoriteDao().upsertAll(
                            favs.map {
                                CachedFavoriteEntity(
                                    id = it.id,
                                    userId = userId,
                                    itemId = it.itemId,
                                    itemType = it.itemType,
                                    title = it.title
                                )
                            }
                        )
                    } catch (_: Exception) {
                        // Local cache write failure is non-fatal
                    }
                }
                .catch { error ->
                    val firestoreError = unwrapFirestoreError(error)
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun toggleFavorite(
        userId: String,
        itemId: String,
        itemType: String,
        title: String,
        currentlyFavorite: Boolean
    ): Result<Unit> {
        val safeDocId = "${itemType.lowercase()}_${itemId}".replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        val docRef = db.collection("users").document(userId).collection("favorites").document(safeDocId)
        val path = docRef.path
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user favorite write." }
            if (currentlyFavorite) {
                docRef.delete().await()
            } else {
                val validType = if (itemType in setOf("YOGA", "ASANA", "MEDITATION", "PRANAYAMA", "ARTICLE")) {
                    itemType
                } else "YOGA"
                val payload = mapOf(
                    "userId" to uid,
                    "itemId" to itemId.take(120),
                    "itemType" to validType,
                    "title" to title.trim().take(120).ifBlank { "Favorite" },
                    "createdAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (currentlyFavorite) OperationType.DELETE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeChallengeProgress(userId: String): Flow<List<ChallengeProgress>> = flow {
        val path = "users/$userId/challengeProgress"
        emitAll(
            db.collection("users").document(userId).collection("challengeProgress")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChallengeProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = unwrapFirestoreError(error)
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun markChallengeDayComplete(
        userId: String,
        challengeId: String,
        dayNumber: Int,
        totalDays: Int,
        existing: ChallengeProgress?
    ): Result<Unit> {
        val safeId = challengeId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        val docRef = db.collection("users").document(userId).collection("challengeProgress").document(safeId)
        val path = docRef.path
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user challenge write." }
            val updatedDays = ((existing?.completedDays ?: emptyList()) + dayNumber.toLong())
                .distinct()
                .sorted()
                .take(35)
            val isCompleted = updatedDays.size >= totalDays
            val nextDay = (dayNumber + 1).coerceAtMost(totalDays).coerceIn(1, 35).toLong()
            if (existing == null) {
                val payload = mapOf(
                    "userId" to uid,
                    "challengeId" to safeId,
                    "completedDays" to updatedDays,
                    "currentDay" to nextDay,
                    "completed" to isCompleted,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "completedDays" to updatedDays,
                        "currentDay" to nextDay,
                        "completed" to isCompleted,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (existing == null) OperationType.CREATE else OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeReminders(userId: String): Flow<List<PracticeReminder>> = flow {
        val path = "users/$userId/reminders"
        emitAll(
            db.collection("users").document(userId).collection("reminders")
                .snapshots()
                .map { snap ->
                    snap.toObjects(PracticeReminder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = unwrapFirestoreError(error)
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createReminder(
        userId: String,
        title: String,
        reminderType: String,
        hour: Int,
        minute: Int
    ): Result<String> {
        val docRef = db.collection("users").document(userId).collection("reminders").document()
        val path = docRef.path
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user reminder write." }
            val validType = if (reminderType in setOf("YOGA", "MEDITATION", "CHALLENGE", "HYDRATION")) {
                reminderType
            } else "YOGA"
            val payload = mapOf(
                "userId" to uid,
                "title" to title.trim().take(80).ifBlank { "Daily Yoga Practice" },
                "reminderType" to validType,
                "hour" to hour.coerceIn(0, 23).toLong(),
                "minute" to minute.coerceIn(0, 59).toLong(),
                "enabled" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleReminder(userId: String, reminderId: String, enabled: Boolean): Result<Unit> {
        val docRef = db.collection("users").document(userId).collection("reminders").document(reminderId)
        val path = docRef.path
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user reminder update." }
            docRef.update(
                mapOf(
                    "enabled" to enabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteReminder(userId: String, reminderId: String): Result<Unit> {
        val docRef = db.collection("users").document(userId).collection("reminders").document(reminderId)
        val path = docRef.path
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user reminder delete." }
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observePublishedManagedContent(): Flow<List<ManagedContent>> = flow {
        val path = "managedContent"
        emitAll(
            db.collection("managedContent")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ManagedContent::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = unwrapFirestoreError(error)
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser != null) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAllManagedContentForAdmin(): Flow<List<ManagedContent>> = flow {
        val path = "managedContent"
        emitAll(
            db.collection("managedContent")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ManagedContent::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = unwrapFirestoreError(error)
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser != null) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createManagedContent(
        contentType: String,
        title: String,
        subtitle: String,
        category: String,
        difficulty: String,
        durationMinutes: Int,
        description: String,
        steps: List<String>,
        benefits: List<String>,
        precautions: List<String>,
        imageUrl: String?,
        videoUrl: String?,
        published: Boolean
    ): Result<Unit> {
        val docRef = db.collection("managedContent").document()
        val path = docRef.path
        return try {
            val uid = requireUserId()
            val payload = buildMap<String, Any> {
                put("contentType", contentType)
                put("title", title.trim().take(120))
                if (subtitle.isNotBlank()) put("subtitle", subtitle.trim().take(160))
                put("category", category.trim().take(60).ifBlank { "Beginner Yoga" })
                put("difficulty", difficulty)
                put("durationMinutes", durationMinutes.coerceIn(1, 180).toLong())
                put("description", description.trim().take(1000).ifBlank { "Guided wellness practice." })
                put("steps", steps.filter { it.isNotBlank() }.take(20))
                put("benefits", benefits.filter { it.isNotBlank() }.take(15))
                put("precautions", precautions.filter { it.isNotBlank() }.take(15))
                if (!imageUrl.isNullOrBlank()) put("imageUrl", imageUrl.trim().take(500))
                if (!videoUrl.isNullOrBlank()) put("videoUrl", videoUrl.trim().take(500))
                put("published", published)
                put("authorId", uid)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleManagedContentPublished(contentId: String, published: Boolean): Result<Unit> {
        val docRef = db.collection("managedContent").document(contentId)
        val path = docRef.path
        return try {
            requireUserId()
            docRef.update(
                mapOf(
                    "published" to published,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteManagedContent(contentId: String): Result<Unit> {
        val docRef = db.collection("managedContent").document(contentId)
        val path = docRef.path
        return try {
            requireUserId()
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteUserAccountData(userId: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user account deletion." }
            val userDoc = db.collection("users").document(uid)
            listOf("progress", "favorites", "challengeProgress", "reminders").forEach { sub ->
                val docs = userDoc.collection(sub).get().await()
                docs.documents.forEach { it.reference.delete().await() }
            }
            userDoc.delete().await()
            localDb.progressDao().clearForUser(uid)
            localDb.favoriteDao().clearForUser(uid)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun unwrapFirestoreError(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
}

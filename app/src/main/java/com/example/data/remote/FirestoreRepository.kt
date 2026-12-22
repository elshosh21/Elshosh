package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.model.FavoriteDoc
import com.example.model.PrayerLogDoc
import com.example.model.SafeBackupDoc
import com.example.model.SavedSituationDoc
import com.example.model.StoreItem
import com.example.model.TaskProgressDoc
import com.example.model.UnlockedItemDoc
import com.example.model.UserProfileDoc
import com.example.ui.theme.YaqeenThemeId
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FirestoreRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth get() = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("المستخدم غير مسجل الدخول")
        }
        return uid
    }

    private fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun safeDocId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100).ifBlank { "item" }

    suspend fun ensureUserProfile(): Result<UserProfileDoc> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val docRef = db.collection("users").document(uid)
        return try {
            val snap = docRef.get().await()
            if (snap.exists()) {
                val existing = snap.toObject(UserProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (existing != null) {
                    val today = todayKey()
                    if (existing.lastLoginDate != today) {
                        val updatedStreak = existing.loginStreak + 1L
                        docRef.update(
                            mapOf(
                                "loginStreak" to updatedStreak,
                                "lastLoginDate" to today,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                    return Result.success(existing)
                }
            }
            val displayName = (auth.currentUser?.displayName ?: "مستخدم يقين").take(80).ifBlank { "مستخدم يقين" }
            val photoUrl = auth.currentUser?.photoUrl?.toString()?.take(600)
            val payload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "displayName" to displayName,
                "photoUrl" to photoUrl,
                "activeTheme" to "emerald",
                "points" to 100L,
                "totalRoundsPlayed" to 0L,
                "loginStreak" to 1L,
                "lastLoginDate" to todayKey(),
                "lastListenReciterId" to "mishary",
                "lastListenSurahId" to 1L,
                "lastListenPositionMs" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            val created = docRef.get().await()
                .toObject(UserProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: UserProfileDoc(userId = uid, displayName = displayName, points = 100L)
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeProfile(uid: String): Flow<UserProfileDoc?> = flow {
        if (uid.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap -> snap.toObject(UserProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fe = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fe == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fe ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeUnlockedItems(uid: String): Flow<List<UnlockedItemDoc>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$uid/unlockedItems"
        emitAll(
            db.collection("users").document(uid).collection("unlockedItems")
                .snapshots()
                .map { it.toObjects(UnlockedItemDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fe = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fe == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fe ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeTaskProgress(uid: String): Flow<List<TaskProgressDoc>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$uid/taskProgress"
        emitAll(
            db.collection("users").document(uid).collection("taskProgress")
                .snapshots()
                .map { it.toObjects(TaskProgressDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fe = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fe == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fe ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeFavorites(uid: String): Flow<List<FavoriteDoc>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$uid/favorites"
        emitAll(
            db.collection("users").document(uid).collection("favorites")
                .snapshots()
                .map { it.toObjects(FavoriteDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fe = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fe == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fe ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeSavedSituations(uid: String): Flow<List<SavedSituationDoc>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$uid/savedSituations"
        emitAll(
            db.collection("users").document(uid).collection("savedSituations")
                .snapshots()
                .map { it.toObjects(SavedSituationDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fe = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fe == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fe ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeBackups(uid: String): Flow<List<SafeBackupDoc>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$uid/backups"
        emitAll(
            db.collection("users").document(uid).collection("backups")
                .snapshots()
                .map { it.toObjects(SafeBackupDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val fe = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fe == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fe ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun updateProfileDetails(
        displayName: String,
        bio: String?,
        location: String?,
        badgeTitle: String?,
        photoUrl: String?,
        bannerUrl: String?,
        activeIconId: String?
    ): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            path = ref.path
            val safeUpdates = mutableMapOf<String, Any>(
                "displayName" to displayName.trim().take(80).ifBlank { "مستخدم يقين" },
                "updatedAt" to FieldValue.serverTimestamp()
            )
            bio?.let { safeUpdates["bio"] = it.trim().take(300) }
            location?.let { safeUpdates["location"] = it.trim().take(120) }
            badgeTitle?.let { safeUpdates["badgeTitle"] = it.trim().take(60) }
            photoUrl?.takeIf { it.isBlank() || it.startsWith("https://") }?.let { safeUpdates["photoUrl"] = it.take(600) }
            bannerUrl?.takeIf { it.isBlank() || it.startsWith("https://") }?.let { safeUpdates["bannerUrl"] = it.take(600) }
            activeIconId?.let { safeUpdates["activeIconId"] = it.take(60) }
            ref.update(safeUpdates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateActiveTheme(themeId: YaqeenThemeId): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            path = ref.path
            ref.update(mapOf("activeTheme" to themeId.key, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun syncLastListeningPosition(reciterId: String, surahNumber: Int, positionMs: Long): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            path = ref.path
            ref.update(
                mapOf(
                    "lastListenReciterId" to reciterId.take(80),
                    "lastListenSurahId" to surahNumber.coerceIn(0, 114).toLong(),
                    "lastListenPositionMs" to positionMs.coerceIn(0L, 86_400_000L),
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

    suspend fun adjustPoints(delta: Long, roundsIncrement: Long = 0L): Result<Long> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            path = ref.path
            val newBalance = db.runTransaction { tx ->
                val snap = tx.get(ref)
                val currentPoints = snap.getLong("points") ?: 0L
                val currentRounds = snap.getLong("totalRoundsPlayed") ?: 0L
                val clampedDelta = delta.coerceIn(-3000L, 600L)
                val updated = (currentPoints + clampedDelta).coerceAtLeast(0L)
                if (delta < 0L && currentPoints < -delta) {
                    throw IllegalStateException("رصيد النقاط غير كافٍ")
                }
                tx.update(
                    ref,
                    mapOf(
                        "points" to updated,
                        "totalRoundsPlayed" to (currentRounds + roundsIncrement.coerceIn(0L, 5L)),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                updated
            }.await()
            Result.success(newBalance)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun purchaseStoreItem(item: StoreItem): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val unlockRef = userRef.collection("unlockedItems").document(safeDocId(item.id))
            path = unlockRef.path
            db.runTransaction { tx ->
                val existingUnlock = tx.get(unlockRef)
                if (existingUnlock.exists()) {
                    return@runTransaction
                }
                val userSnap = tx.get(userRef)
                val balance = userSnap.getLong("points") ?: 0L
                if (balance < item.price.toLong()) {
                    throw IllegalStateException("رصيدك الحالي لا يكفي لفتح هذا العنصر")
                }
                tx.update(
                    userRef,
                    mapOf(
                        "points" to (balance - item.price.toLong()),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    unlockRef,
                    mapOf(
                        "userId" to uid,
                        "storeItemId" to item.id.take(80),
                        "category" to item.category.id,
                        "cost" to item.price.toLong(),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertTaskProgress(
        taskKey: String,
        dateKey: String,
        progress: Int,
        target: Int,
        reward: Int,
        claimed: Boolean
    ): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val docId = safeDocId("${dateKey}_$taskKey")
            val ref = db.collection("users").document(uid).collection("taskProgress").document(docId)
            path = ref.path
            val snap = ref.get().await()
            if (snap.exists()) {
                val alreadyClaimed = snap.getBoolean("claimed") ?: false
                ref.update(
                    mapOf(
                        "progress" to progress.coerceAtLeast(0).toLong(),
                        "claimed" to (alreadyClaimed || claimed),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "taskKey" to taskKey.take(80),
                        "dateKey" to dateKey.take(20),
                        "progress" to progress.coerceAtLeast(0).toLong(),
                        "target" to target.coerceAtLeast(1).toLong(),
                        "reward" to reward.coerceIn(0, 1000).toLong(),
                        "claimed" to claimed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun syncFavorite(itemType: String, itemId: String, title: String, subtitle: String, audioUrl: String, add: Boolean): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val docId = safeDocId("${itemType}_$itemId")
            val ref = db.collection("users").document(uid).collection("favorites").document(docId)
            path = ref.path
            if (add) {
                val payload = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "itemType" to itemType,
                    "itemId" to itemId.take(120),
                    "title" to title.take(160),
                    "subtitle" to subtitle.take(200).ifBlank { null },
                    "audioUrl" to audioUrl.take(500).ifBlank { null },
                    "createdAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()
            } else {
                ref.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun syncSavedSituation(index: Int, title: String, save: Boolean): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("savedSituations").document("sit_$index")
            path = ref.path
            if (save) {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "situationIndex" to index.toLong(),
                        "title" to title.take(160),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun logPrayer(dateKey: String, prayerKey: String, oathRecorded: Boolean, durationSec: Int): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val docId = safeDocId("${dateKey}_$prayerKey")
            val ref = db.collection("users").document(uid).collection("prayerLogs").document(docId)
            path = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "dateKey" to dateKey.take(20),
                    "prayerName" to prayerKey,
                    "oathRecorded" to oathRecorded,
                    "oathDurationSec" to durationSec.coerceIn(0, 600).toLong(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun exportSafeBackup(
        profile: UserProfileDoc,
        favoriteIds: List<String>,
        savedSituationIds: List<String>
    ): Result<String> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val backupId = "bk_${System.currentTimeMillis()}"
            val ref = db.collection("users").document(uid).collection("backups").document(backupId)
            path = ref.path
            // Strictly excludes points, unlockedItems, and rewards!
            val payload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "displayName" to profile.displayName.take(80).ifBlank { "مستخدم يقين" },
                "bio" to profile.bio?.take(300),
                "location" to profile.location?.take(120),
                "badgeTitle" to profile.badgeTitle?.take(60),
                "lastListenReciterId" to profile.lastListenReciterId.take(80),
                "lastListenSurahId" to profile.lastListenSurahId.coerceIn(0L, 114L),
                "lastListenPositionMs" to profile.lastListenPositionMs.coerceIn(0L, 86_400_000L),
                "favoriteIds" to favoriteIds.take(200),
                "savedSituationIds" to savedSituationIds.take(50),
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.set(payload).await()
            Result.success(backupId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun restoreSafeBackup(backup: SafeBackupDoc): Result<Unit> {
        // NEVER restores points, unlocked items, or claimed tasks — profile & listening state ONLY!
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            path = ref.path
            val safeUpdates = mutableMapOf<String, Any>(
                "displayName" to backup.displayName.take(80).ifBlank { "مستخدم يقين" },
                "lastListenReciterId" to backup.lastListenReciterId.take(80),
                "lastListenSurahId" to backup.lastListenSurahId.coerceIn(0L, 114L),
                "lastListenPositionMs" to backup.lastListenPositionMs.coerceIn(0L, 86_400_000L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            backup.bio?.let { safeUpdates["bio"] = it.take(300) }
            backup.location?.let { safeUpdates["location"] = it.take(120) }
            backup.badgeTitle?.let { safeUpdates["badgeTitle"] = it.take(60) }
            ref.update(safeUpdates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}

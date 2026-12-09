package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.models.ConciergeChatMessage
import com.example.models.PartnerActivityRecord
import com.example.models.PartnerEarningPlatform
import com.example.models.UserAccount
import com.example.models.WithdrawalRecord
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.math.roundToLong

class RewardsRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireVerifiedUserId(expectedUid: String): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        check(uid == expectedUid) { "Authenticated user mismatch; refusing cross-user access." }
        return uid
    }

    suspend fun ensureUserAccount(user: FirebaseUser): Result<Unit> {
        val uid = user.uid
        val path = "users/$uid"
        return try {
            requireVerifiedUserId(uid)
            val userRef = db.collection("users").document(uid)
            val snapshot = userRef.get().await()
            if (!snapshot.exists()) {
                val safeName = user.displayName?.trim()?.take(60)?.ifBlank { null } ?: "Rewards Member"
                val safeEmail = user.email?.trim()?.take(120) ?: ""
                val safeAvatar = user.photoUrl?.toString()?.take(500)
                val payload = mapOf(
                    "userId" to uid,
                    "username" to safeName,
                    "email" to safeEmail,
                    "avatarUri" to safeAvatar,
                    "pointsBalance" to 500L,
                    "vipTier" to "Free Explorer",
                    "totalWithdrawnUsd" to 0.0,
                    "partnerClicksCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                userRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUserAccount(userId: String): Flow<UserAccount?> {
        val path = "users/$userId"
        return db.collection("users").document(userId)
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) null
                else snapshot.toObject(UserAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                    handleFirestoreError(exceptionToLog, OperationType.GET, path)
                }
                throw error
            }
    }

    fun observeWithdrawals(userId: String): Flow<List<WithdrawalRecord>> {
        val path = "users/$userId/withdrawals"
        return db.collection("users").document(userId).collection("withdrawals")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(WithdrawalRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                    handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                }
                throw error
            }
    }

    fun observePartnerActivities(userId: String): Flow<List<PartnerActivityRecord>> {
        val path = "users/$userId/partner_activities"
        return db.collection("users").document(userId).collection("partner_activities")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(20)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(PartnerActivityRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                    handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                }
                throw error
            }
    }

    fun observeChatMessages(userId: String): Flow<List<ConciergeChatMessage>> {
        val path = "users/$userId/chat_messages"
        return db.collection("users").document(userId).collection("chat_messages")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .limit(60)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(ConciergeChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                    handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                }
                throw error
            }
    }

    suspend fun updateProfile(userId: String, username: String, avatarUri: String?): Result<Unit> {
        val path = "users/$userId"
        return try {
            requireVerifiedUserId(userId)
            val cleanName = username.trim()
            require(cleanName.length in 1..60) { "Display name must be 1 to 60 characters." }
            val cleanAvatar = avatarUri?.trim()?.takeIf { it.isNotEmpty() }?.take(500)
            val updates = mutableMapOf<String, Any>(
                "username" to cleanName,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanAvatar != null) {
                updates["avatarUri"] = cleanAvatar
            }
            db.collection("users").document(userId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun logPartnerVisit(
        userId: String,
        platform: PartnerEarningPlatform,
        accountEmail: String,
        checkInBonusPoints: Long = 25L
    ): Result<Unit> {
        val path = "users/$userId/partner_activities"
        return try {
            requireVerifiedUserId(userId)
            val cleanEmail = accountEmail.trim().ifBlank { "user@rewards.local" }.take(120)
            val clampedBonus = checkInBonusPoints.coerceIn(0L, 500L)
            val userRef = db.collection("users").document(userId)
            val activityRef = userRef.collection("partner_activities").document()

            db.runTransaction { transaction ->
                val userSnap = transaction.get(userRef)
                val currentPoints = (userSnap.getLong("pointsBalance") ?: 0L)
                val currentClicks = (userSnap.getLong("partnerClicksCount") ?: 0L)

                transaction.update(
                    userRef,
                    mapOf(
                        "pointsBalance" to (currentPoints + clampedBonus),
                        "partnerClicksCount" to (currentClicks + 1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                transaction.set(
                    activityRef,
                    mapOf(
                        "userId" to userId,
                        "platformName" to platform.name.take(80),
                        "platformUrl" to platform.url.take(200),
                        "category" to platform.category,
                        "accountEmail" to cleanEmail,
                        "pointsAwarded" to clampedBonus,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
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

    suspend fun submitWithdrawal(
        userId: String,
        amountUsd: Double,
        method: String,
        category: String,
        destination: String
    ): Result<WithdrawalRecord> {
        val path = "users/$userId/withdrawals"
        return try {
            requireVerifiedUserId(userId)
            val cleanDest = destination.trim()
            require(cleanDest.length in 3..160) { "Please enter a valid destination address or email." }
            val isCashOrCrypto = method == "PayPal" || method == "Bitcoin (BTC)"
            if (isCashOrCrypto) {
                require(amountUsd >= 10.0) { "Minimum threshold for $method is \$10.00 USD." }
            } else {
                require(amountUsd >= 1.0) { "Minimum gift card redemption is \$1.00 USD." }
            }
            val pointsNeeded = (amountUsd * 1000.0).roundToLong()
            require(pointsNeeded >= 1000L) { "Minimum 1,000 PTS required." }

            val refCode = "RH-${System.currentTimeMillis().toString().takeLast(6)}"
            val userRef = db.collection("users").document(userId)
            val withdrawalRef = userRef.collection("withdrawals").document()

            db.runTransaction { transaction ->
                val userSnap = transaction.get(userRef)
                val currentPoints = userSnap.getLong("pointsBalance") ?: 0L
                val currentWithdrawn = (userSnap.get("totalWithdrawnUsd") as? Number)?.toDouble() ?: 0.0

                if (currentPoints < pointsNeeded) {
                    throw IllegalStateException("Insufficient points balance. Need $pointsNeeded PTS, available $currentPoints PTS.")
                }

                val newPoints = currentPoints - pointsNeeded
                val newWithdrawn = currentWithdrawn + amountUsd
                val newTier = when {
                    newWithdrawn >= 100.0 -> "Platinum VIP"
                    newWithdrawn >= 25.0 -> "Gold Tier"
                    else -> userSnap.getString("vipTier") ?: "Free Explorer"
                }

                transaction.update(
                    userRef,
                    mapOf(
                        "pointsBalance" to newPoints,
                        "totalWithdrawnUsd" to newWithdrawn,
                        "vipTier" to newTier,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                transaction.set(
                    withdrawalRef,
                    mapOf(
                        "userId" to userId,
                        "amountUsd" to amountUsd,
                        "pointsDeducted" to pointsNeeded,
                        "method" to method,
                        "category" to category,
                        "destination" to cleanDest,
                        "status" to "Pending Review",
                        "referenceCode" to refCode,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()

            Result.success(
                WithdrawalRecord(
                    id = withdrawalRef.id,
                    userId = userId,
                    amountUsd = amountUsd,
                    pointsDeducted = pointsNeeded,
                    method = method,
                    category = category,
                    destination = cleanDest,
                    status = "Pending Review",
                    referenceCode = refCode
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveChatMessage(userId: String, senderRole: String, text: String): Result<Unit> {
        val path = "users/$userId/chat_messages"
        return try {
            requireVerifiedUserId(userId)
            val cleanText = text.trim().take(4000)
            require(cleanText.isNotEmpty()) { "Message cannot be empty." }
            val docRef = db.collection("users").document(userId).collection("chat_messages").document()
            docRef.set(
                mapOf(
                    "userId" to userId,
                    "senderRole" to senderRole,
                    "text" to cleanText,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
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

    suspend fun clearChatHistory(userId: String): Result<Unit> {
        val path = "users/$userId/chat_messages"
        return try {
            requireVerifiedUserId(userId)
            val docs = db.collection("users").document(userId).collection("chat_messages").get().await()
            if (!docs.isEmpty) {
                val batch = db.batch()
                docs.documents.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}

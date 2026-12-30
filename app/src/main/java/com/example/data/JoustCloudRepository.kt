package com.example.data

import android.content.Context
import com.example.R
import com.example.game.CloudUserProfile
import com.example.game.KnightHeraldry
import com.example.game.KnightTrait
import com.example.game.LeaderboardEntry
import com.example.game.MatchRecord
import com.example.game.OnlineDuel
import com.example.game.ShieldPattern
import com.example.game.TacticCard
import com.example.game.TitleCatalog
import com.google.firebase.Firebase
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
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class JoustCloudRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to use cloud features.")

    private fun extractFirestoreError(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    fun observeProfile(): Flow<CloudUserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(CloudUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = extractFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeRecentMatches(): Flow<List<MatchRecord>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/matches"
        emitAll(
            db.collection("users").document(uid).collection("matches")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(20)
                .snapshots()
                .map { snap ->
                    snap.toObjects(MatchRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = extractFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeLeaderboard(): Flow<List<LeaderboardEntry>> = flow {
        val uid = requireUserId()
        val path = "leaderboard"
        emitAll(
            db.collection("leaderboard")
                .whereEqualTo("publicEntry", true)
                .limit(30)
                .snapshots()
                .map { snap ->
                    snap.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.renown }
                }
                .catch { error ->
                    val fsError = extractFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeOpenDuels(): Flow<List<OnlineDuel>> = flow {
        val uid = requireUserId()
        val path = "duels"
        emitAll(
            db.collection("duels")
                .whereEqualTo("status", "WAITING")
                .limit(20)
                .snapshots()
                .map { snap ->
                    snap.toObjects(OnlineDuel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = extractFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMyDuels(): Flow<List<OnlineDuel>> = flow {
        val uid = requireUserId()
        val path = "duels"
        emitAll(
            db.collection("duels")
                .whereArrayContains("memberUids", uid)
                .limit(15)
                .snapshots()
                .map { snap ->
                    snap.toObjects(OnlineDuel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = extractFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeDuel(duelId: String): Flow<OnlineDuel?> = flow {
        val uid = requireUserId()
        val path = "duels/$duelId"
        emitAll(
            db.collection("duels").document(duelId)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(OnlineDuel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = extractFirestoreError(error)
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureProfileExists(prefs: UserPrefs): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = prefs.playerName.trim().take(24).ifBlank { prefs.playerHeraldry.defaultName }
                val payload = mapOf(
                    "userId" to uid,
                    "knightName" to safeName,
                    "heraldryId" to prefs.playerHeraldry.id,
                    "shieldPattern" to prefs.playerPattern.id,
                    "motto" to prefs.playerMotto.trim().take(48),
                    "traitId" to prefs.playerTrait.id,
                    "wins" to 0L,
                    "losses" to 0L,
                    "draws" to 0L,
                    "joustsPlayed" to 0L,
                    "unhorsings" to 0L,
                    "brokenLances" to 0L,
                    "currentStreak" to 0L,
                    "bestStreak" to 0L,
                    "lungeCount" to 0L,
                    "shieldCount" to 0L,
                    "counterCount" to 0L,
                    "tournamentsWon" to 0L,
                    "renown" to 0L,
                    "activeTitle" to "Novice Rider",
                    "coatOfArms" to prefs.playerCoatOfArms.encode().take(96),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
                syncLeaderboard(
                    CloudUserProfile(
                        userId = uid,
                        knightName = safeName,
                        heraldryId = prefs.playerHeraldry.id,
                        shieldPattern = prefs.playerPattern.id,
                        coatOfArms = prefs.playerCoatOfArms.encode().take(96),
                        activeTitle = "Novice Rider",
                    )
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveKnightCustomization(
        name: String,
        heraldry: KnightHeraldry,
        pattern: ShieldPattern,
        motto: String,
        trait: KnightTrait,
        coatOfArmsEncoded: String = "",
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val safeName = name.trim().take(24).ifBlank { heraldry.defaultName }
            val safeMotto = motto.trim().take(48)
            val safeArms = coatOfArmsEncoded.take(96)
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "knightName" to safeName,
                        "heraldryId" to heraldry.id,
                        "shieldPattern" to pattern.id,
                        "motto" to safeMotto,
                        "traitId" to trait.id,
                        "coatOfArms" to safeArms,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
                val updated = snap.toObject(CloudUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?.copy(knightName = safeName, heraldryId = heraldry.id, shieldPattern = pattern.id, coatOfArms = safeArms)
                if (updated != null) syncLeaderboard(updated)
            } else {
                ensureProfileExists(
                    UserPrefs(
                        playerName = safeName,
                        playerHeraldry = heraldry,
                        playerPattern = pattern,
                        playerMotto = safeMotto,
                        playerTrait = trait,
                    )
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordMatchResult(
        opponentName: String,
        opponentHeraldry: KnightHeraldry,
        mode: String,
        outcome: String, // WIN, LOSS, DRAW
        playerScore: Int,
        opponentScore: Int,
        brokenLances: Int,
        wasUnhorsing: Boolean,
        wonTournament: Boolean,
        lunges: Int,
        shields: Int,
        counters: Int,
        reason: String,
        crowdFavoriteBonus: Boolean = false,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val userPath = "users/$uid"
        return try {
            val matchRef = db.collection("users").document(uid).collection("matches").document()
            val safeOpp = opponentName.trim().take(28).ifBlank { opponentHeraldry.defaultName }
            val safeReason = reason.trim().take(40).ifBlank { "Points" }
            matchRef.set(
                mapOf(
                    "opponentName" to safeOpp,
                    "opponentHeraldry" to opponentHeraldry.id,
                    "mode" to mode,
                    "outcome" to outcome,
                    "playerScore" to playerScore.coerceIn(0, 100).toLong(),
                    "opponentScore" to opponentScore.coerceIn(0, 100).toLong(),
                    "brokenLances" to brokenLances.coerceIn(0, 20).toLong(),
                    "reason" to safeReason,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            val current = snap.toObject(CloudUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: CloudUserProfile(userId = uid)

            val newWins = current.wins + if (outcome == "WIN") 1L else 0L
            val newLosses = current.losses + if (outcome == "LOSS") 1L else 0L
            val newDraws = current.draws + if (outcome == "DRAW") 1L else 0L
            val newPlayed = current.joustsPlayed + 1L
            val newUnhorsings = current.unhorsings + if (wasUnhorsing) 1L else 0L
            val newBroken = current.brokenLances + brokenLances.coerceAtLeast(0).toLong()
            val newStreak = if (outcome == "WIN") current.currentStreak + 1L else 0L
            val newBest = maxOf(current.bestStreak, newStreak)
            val newTourneys = current.tournamentsWon + if (wonTournament) 1L else 0L

            val baseRenown = when (outcome) {
                "WIN" -> 60L
                "DRAW" -> 25L
                else -> 12L
            } + (brokenLances * 10L) + (if (wasUnhorsing) 40L else 0L) + (if (wonTournament) 120L else 0L)
            val earnedRenown = if (crowdFavoriteBonus) (baseRenown * 5L) / 4L else baseRenown
            val newRenown = current.renown + earnedRenown

            val projected = current.copy(
                wins = newWins,
                losses = newLosses,
                draws = newDraws,
                joustsPlayed = newPlayed,
                unhorsings = newUnhorsings,
                brokenLances = newBroken,
                currentStreak = newStreak,
                bestStreak = newBest,
                lungeCount = current.lungeCount + lunges,
                shieldCount = current.shieldCount + shields,
                counterCount = current.counterCount + counters,
                tournamentsWon = newTourneys,
                renown = newRenown,
            )
            val bestTitle = TitleCatalog.highestUnlockedTitle(projected)

            if (snap.exists()) {
                userRef.update(
                    mapOf(
                        "wins" to newWins,
                        "losses" to newLosses,
                        "draws" to newDraws,
                        "joustsPlayed" to newPlayed,
                        "unhorsings" to newUnhorsings,
                        "brokenLances" to newBroken,
                        "currentStreak" to newStreak,
                        "bestStreak" to newBest,
                        "lungeCount" to projected.lungeCount,
                        "shieldCount" to projected.shieldCount,
                        "counterCount" to projected.counterCount,
                        "tournamentsWon" to newTourneys,
                        "renown" to newRenown,
                        "activeTitle" to bestTitle,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                userRef.set(
                    mapOf(
                        "userId" to uid,
                        "knightName" to projected.knightName.take(24).ifBlank { "Sir Aldric" },
                        "heraldryId" to projected.heraldryId,
                        "shieldPattern" to projected.shieldPattern,
                        "motto" to projected.motto.take(48),
                        "traitId" to projected.traitId,
                        "wins" to newWins,
                        "losses" to newLosses,
                        "draws" to newDraws,
                        "joustsPlayed" to newPlayed,
                        "unhorsings" to newUnhorsings,
                        "brokenLances" to newBroken,
                        "currentStreak" to newStreak,
                        "bestStreak" to newBest,
                        "lungeCount" to projected.lungeCount,
                        "shieldCount" to projected.shieldCount,
                        "counterCount" to projected.counterCount,
                        "tournamentsWon" to newTourneys,
                        "renown" to newRenown,
                        "activeTitle" to bestTitle,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }

            syncLeaderboard(projected.copy(activeTitle = bestTitle))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userPath)
            Result.failure(e)
        }
    }

    private suspend fun syncLeaderboard(profile: CloudUserProfile) {
        val uid = auth.currentUser?.uid ?: return
        val lbRef = db.collection("leaderboard").document(uid)
        val snap = lbRef.get().await()
        if (snap.exists()) {
            lbRef.update(
                mapOf(
                    "knightName" to profile.knightName.take(24).ifBlank { "Sir Aldric" },
                    "heraldryId" to profile.heraldryId,
                    "shieldPattern" to profile.shieldPattern,
                    "coatOfArms" to profile.coatOfArms.take(96),
                    "activeTitle" to profile.activeTitle.take(36).ifBlank { "Novice Rider" },
                    "wins" to profile.wins,
                    "joustsPlayed" to profile.joustsPlayed,
                    "unhorsings" to profile.unhorsings,
                    "brokenLances" to profile.brokenLances,
                    "tournamentsWon" to profile.tournamentsWon,
                    "renown" to profile.renown,
                    "publicEntry" to true,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        } else {
            lbRef.set(
                mapOf(
                    "userId" to uid,
                    "knightName" to profile.knightName.take(24).ifBlank { "Sir Aldric" },
                    "heraldryId" to profile.heraldryId,
                    "shieldPattern" to profile.shieldPattern,
                    "coatOfArms" to profile.coatOfArms.take(96),
                    "activeTitle" to profile.activeTitle.take(36).ifBlank { "Novice Rider" },
                    "wins" to profile.wins,
                    "joustsPlayed" to profile.joustsPlayed,
                    "unhorsings" to profile.unhorsings,
                    "brokenLances" to profile.brokenLances,
                    "tournamentsWon" to profile.tournamentsWon,
                    "renown" to profile.renown,
                    "publicEntry" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }
    }

    // --- Head-to-Head Online Duels ---

    suspend fun createOnlineDuel(
        name: String,
        heraldry: KnightHeraldry,
        pattern: ShieldPattern,
        maxRuns: Int = 3,
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
            val code = buildString { repeat(6) { append(chars[Random.nextInt(chars.length)]) } }
            val docRef = db.collection("duels").document()
            val payload = mapOf(
                "joinCode" to code,
                "hostUid" to uid,
                "hostName" to name.trim().take(24).ifBlank { heraldry.defaultName },
                "hostHeraldry" to heraldry.id,
                "hostPattern" to pattern.id,
                "memberUids" to listOf(uid),
                "status" to "WAITING",
                "runNumber" to 1L,
                "maxRuns" to maxRuns.coerceIn(3, 5).toLong(),
                "scoreA" to 0L,
                "scoreB" to 0L,
                "posA" to 0L,
                "posB" to 0L,
                "bruisesA" to 0L,
                "bruisesB" to 0L,
                "brokenA" to 0L,
                "brokenB" to 0L,
                "failuresA" to 0L,
                "failuresB" to 0L,
                "lastNote" to "Awaiting challenger… Share code $code",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "duels")
            Result.failure(e)
        }
    }

    suspend fun joinOnlineDuel(
        duelId: String,
        name: String,
        heraldry: KnightHeraldry,
        pattern: ShieldPattern,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "duels/$duelId"
        return try {
            val docRef = db.collection("duels").document(duelId)
            val snap = docRef.get().await()
            val existing = snap.toObject(OnlineDuel::class.java)
                ?: return Result.failure(IllegalStateException("Duel not found"))
            if (existing.status != "WAITING") return Result.failure(IllegalStateException("Duel already started"))
            if (existing.hostUid == uid) return Result.success(Unit)
            docRef.update(
                mapOf(
                    "guestUid" to uid,
                    "guestName" to name.trim().take(24).ifBlank { heraldry.defaultName },
                    "guestHeraldry" to heraldry.id,
                    "guestPattern" to pattern.id,
                    "memberUids" to listOf(existing.hostUid, uid),
                    "status" to "SELECT_TACTICS",
                    "lastNote" to "${name.trim().ifBlank { heraldry.defaultName }} enters the lists! Choose your tactics.",
                    "updatedAt" to FieldValue.serverTimestamp(),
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

    suspend fun joinByCode(
        code: String,
        name: String,
        heraldry: KnightHeraldry,
        pattern: ShieldPattern,
    ): Result<String> {
        val clean = code.trim().uppercase()
        if (clean.length < 4) return Result.failure(IllegalStateException("Enter a valid 6-character code"))
        return try {
            val q = db.collection("duels")
                .whereEqualTo("status", "WAITING")
                .limit(50)
                .get()
                .await()
            val doc = q.documents.firstOrNull {
                (it.getString("joinCode") ?: "").equals(clean, ignoreCase = true)
            } ?: return Result.failure(IllegalStateException("No open duel with code $clean"))
            joinOnlineDuel(doc.id, name, heraldry, pattern).map { doc.id }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "duels")
            Result.failure(e)
        }
    }

    suspend fun submitDuelTactic(duel: OnlineDuel, tactic: TacticCard): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "duels/${duel.id}"
        return try {
            val field = if (duel.hostUid == uid) "hostTactic" else "guestTactic"
            db.collection("duels").document(duel.id).update(
                mapOf(
                    field to tactic.name,
                    "updatedAt" to FieldValue.serverTimestamp(),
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

    suspend fun sendDuelEmote(duel: OnlineDuel, emote: com.example.game.DuelEmote): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "duels/${duel.id}"
        return try {
            val field = if (duel.hostUid == uid) "hostEmote" else "guestEmote"
            db.collection("duels").document(duel.id).update(
                mapOf(
                    field to emote.id,
                    "updatedAt" to FieldValue.serverTimestamp(),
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

    suspend fun resolveDuelRun(duelId: String, updates: Map<String, Any>): Result<Unit> {
        val path = "duels/$duelId"
        return try {
            val full = updates.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("duels").document(duelId).update(full).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelWaitingDuel(duelId: String): Result<Unit> {
        val path = "duels/$duelId"
        return try {
            db.collection("duels").document(duelId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}

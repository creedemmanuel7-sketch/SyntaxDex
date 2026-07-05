package studio.credson.syntaxdex.data.remote.firestore

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import studio.credson.syntaxdex.data.local.entity.UserProgressEntity
import studio.credson.syntaxdex.domain.model.Duel
import studio.credson.syntaxdex.domain.model.DuelQuestion
import studio.credson.syntaxdex.domain.model.LeaderboardEntry
import javax.inject.Inject

class DuelRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : DuelRepository {

    private val duelsCollection = firestore.collection("duels")
    private val usersCollection = firestore.collection("users")

    override suspend fun createDuel(
        opponentId: String,
        opponentPseudo: String,
        questions: List<DuelQuestion>
    ): String {
        val uid = auth.currentUser?.uid ?: ""
        val pseudo = auth.currentUser?.email?.substringBefore("@") ?: "Player"
        val now = System.currentTimeMillis()
        val duelData = hashMapOf(
            "challengerId" to uid,
            "challengerPseudo" to pseudo,
            "opponentId" to opponentId,
            "opponentPseudo" to opponentPseudo,
            "status" to "pending",
            "createdAt" to now,
            "expiresAt" to (now + 24 * 60 * 60 * 1000L),
            "questions" to questions.map { q ->
                hashMapOf(
                    "creatureId" to q.creatureId,
                    "creatureName" to q.creatureName,
                    "correctAnswer" to q.correctAnswer,
                    "options" to q.options
                )
            },
            "challengerAnswers" to emptyList<Boolean>(),
            "opponentAnswers" to emptyList<Boolean>(),
            "challengerScore" to 0,
            "opponentScore" to 0,
            "winnerId" to null
        )
        val ref = duelsCollection.add(duelData).await()
        return ref.id
    }

    override suspend fun getDuel(duelId: String): Duel? {
        val snap = duelsCollection.document(duelId).get().await()
        return snap.toDuel()
    }

    override fun listenToDuel(duelId: String): Flow<Duel?> = callbackFlow {
        val listener = duelsCollection.document(duelId)
            .addSnapshotListener { snap, _ ->
                trySend(snap?.toDuel())
            }
        awaitClose { listener.remove() }
    }

    override suspend fun submitAnswers(
        duelId: String,
        answers: List<Boolean>,
        isChallenger: Boolean
    ) {
        val score = answers.count { it }
        val field = if (isChallenger) "challengerAnswers" else "opponentAnswers"
        val scoreField = if (isChallenger) "challengerScore" else "opponentScore"

        duelsCollection.document(duelId).update(
            field, answers,
            scoreField, score
        ).await()

        val snap = duelsCollection.document(duelId).get().await()
        val cScore = snap.getLong("challengerScore")?.toInt() ?: 0
        val oScore = snap.getLong("opponentScore")?.toInt() ?: 0
        val cAnswers = snap.get("challengerAnswers") as? List<*>
        val oAnswers = snap.get("opponentAnswers") as? List<*>

        if ((cAnswers?.size ?: 0) == 10 && (oAnswers?.size ?: 0) == 10) {
            val winnerId = when {
                cScore > oScore -> snap.getString("challengerId")
                oScore > cScore -> snap.getString("opponentId")
                else -> null
            }
            duelsCollection.document(duelId).update(
                "status", "complete",
                "winnerId", winnerId
            ).await()
        } else {
            val newStatus = if (isChallenger) "challenger_done" else "active"
            duelsCollection.document(duelId)
                .update("status", newStatus).await()
        }
    }

    override suspend fun getMyActiveDuels(uid: String): List<Duel> {
        val asChallenger = duelsCollection
            .whereEqualTo("challengerId", uid)
            .whereNotEqualTo("status", "complete")
            .get().await()
        val asOpponent = duelsCollection
            .whereEqualTo("opponentId", uid)
            .whereNotEqualTo("status", "complete")
            .get().await()
        return (asChallenger.documents + asOpponent.documents)
            .mapNotNull { it.toDuel() }
    }

    override suspend fun getLeaderboard(): List<LeaderboardEntry> {
        return usersCollection
            .orderBy("weeklyXP", Query.Direction.DESCENDING)
            .limit(50)
            .get().await()
            .documents.mapNotNull { doc ->
                LeaderboardEntry(
                    uid = doc.id,
                    pseudo = doc.getString("pseudo") ?: "?",
                    weeklyXP = doc.getLong("weeklyXP")?.toInt() ?: 0,
                    level = doc.getLong("level")?.toInt() ?: 1
                )
            }
    }

    override suspend fun syncUserToFirestore(
        progress: UserProgressEntity,
        pseudo: String
    ) {
        val uid = auth.currentUser?.uid ?: return
        usersCollection.document(uid).set(
            hashMapOf(
                "pseudo" to pseudo,
                "weeklyXP" to progress.totalXP,
                "totalXP" to progress.totalXP,
                "level" to progress.globalLevel
            ),
            SetOptions.merge()
        ).await()
    }

    private fun DocumentSnapshot.toDuel(): Duel? {
        val cId = getString("challengerId") ?: return null
        val questions = (get("questions") as? List<Map<String, Any>>)
            ?.map { q ->
                DuelQuestion(
                    creatureId = q["creatureId"] as? String ?: "",
                    creatureName = q["creatureName"] as? String ?: "",
                    correctAnswer = q["correctAnswer"] as? String ?: "",
                    options = (q["options"] as? List<String>) ?: emptyList()
                )
            } ?: emptyList()
        return Duel(
            id = this.id,
            challengerId = cId,
            challengerPseudo = getString("challengerPseudo") ?: "",
            opponentId = getString("opponentId") ?: "",
            opponentPseudo = getString("opponentPseudo") ?: "",
            status = getString("status") ?: "pending",
            createdAt = getLong("createdAt") ?: 0L,
            expiresAt = getLong("expiresAt") ?: 0L,
            questions = questions,
            challengerAnswers = (get("challengerAnswers") as? List<Boolean>) ?: emptyList(),
            opponentAnswers = (get("opponentAnswers") as? List<Boolean>) ?: emptyList(),
            challengerScore = getLong("challengerScore")?.toInt() ?: 0,
            opponentScore = getLong("opponentScore")?.toInt() ?: 0,
            winnerId = getString("winnerId")
        )
    }
}

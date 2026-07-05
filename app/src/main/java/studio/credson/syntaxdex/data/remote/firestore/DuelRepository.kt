package studio.credson.syntaxdex.data.remote.firestore

import kotlinx.coroutines.flow.Flow
import studio.credson.syntaxdex.data.local.entity.UserProgressEntity
import studio.credson.syntaxdex.domain.model.Duel
import studio.credson.syntaxdex.domain.model.DuelQuestion
import studio.credson.syntaxdex.domain.model.LeaderboardEntry

interface DuelRepository {
    suspend fun createDuel(
        opponentId: String,
        opponentPseudo: String,
        questions: List<DuelQuestion>
    ): String

    suspend fun getDuel(duelId: String): Duel?
    fun listenToDuel(duelId: String): Flow<Duel?>
    suspend fun submitAnswers(duelId: String, answers: List<Boolean>, isChallenger: Boolean)
    suspend fun getMyActiveDuels(uid: String): List<Duel>
    suspend fun getLeaderboard(): List<LeaderboardEntry>
    suspend fun syncUserToFirestore(progress: UserProgressEntity, pseudo: String)
}

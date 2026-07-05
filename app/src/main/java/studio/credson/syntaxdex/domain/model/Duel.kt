package studio.credson.syntaxdex.domain.model

data class DuelQuestion(
    val creatureId: String,
    val creatureName: String,
    val correctAnswer: String,
    val options: List<String>
)

data class Duel(
    val id: String,
    val challengerId: String,
    val challengerPseudo: String,
    val opponentId: String,
    val opponentPseudo: String,
    val status: String,
    val createdAt: Long,
    val expiresAt: Long,
    val questions: List<DuelQuestion>,
    val challengerAnswers: List<Boolean>,
    val opponentAnswers: List<Boolean>,
    val challengerScore: Int,
    val opponentScore: Int,
    val winnerId: String?
)

data class LeaderboardEntry(
    val uid: String,
    val pseudo: String,
    val weeklyXP: Int,
    val level: Int
)

package studio.credson.syntaxdex.domain.model

enum class Rarity { COMMON, RARE, EPIC, LEGENDARY }

data class Creature(
    val id: String,
    val name: String,
    val fullName: String,
    val worldId: String,
    val rarity: Rarity,
    val shortDef: String,
    val realExample: String,
    val imageAsset: String,
    val masteryLevel: Int,
    val nextReviewDate: Long,
    val isCaptured: Boolean,
    val correctStreak: Int
)

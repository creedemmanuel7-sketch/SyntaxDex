package studio.credson.syntaxdex.domain.usecase

import studio.credson.syntaxdex.data.local.entity.UserProgressEntity
import studio.credson.syntaxdex.domain.model.Badge
import studio.credson.syntaxdex.domain.model.BadgeDefinitions
import studio.credson.syntaxdex.domain.model.Creature
import studio.credson.syntaxdex.domain.model.Rarity

object BadgeEngine {

    fun computeUnlockedBadges(
        progress: UserProgressEntity,
        creatures: List<Creature>
    ): List<Badge> {
        val captured = creatures.filter { it.isCaptured }

        return BadgeDefinitions.all.map { badge ->
            val unlocked = when (badge.id) {
                "first_capture" -> captured.isNotEmpty()
                "streak_3" -> progress.currentStreak >= 3
                "streak_7" -> progress.currentStreak >= 7
                "common_master" -> creatures
                    .filter { it.rarity == Rarity.COMMON }
                    .all { it.isCaptured }
                "first_rare" -> captured.any { it.rarity == Rarity.RARE }
                "first_epic" -> captured.any { it.rarity == Rarity.EPIC }
                "first_legendary" -> captured.any { it.rarity == Rarity.LEGENDARY }
                "netzone_complete" -> creatures
                    .filter { it.worldId == "netzone" }
                    .all { it.isCaptured }
                "aisector_complete" -> creatures
                    .filter { it.worldId == "aisector" }
                    .all { it.isCaptured }
                "devcore_complete" -> creatures
                    .filter { it.worldId == "devcore" }
                    .all { it.isCaptured }
                "cloudvault_complete" -> creatures
                    .filter { it.worldId == "cloudvault" }
                    .all { it.isCaptured }
                "level_5" -> progress.globalLevel >= 5
                "xp_500" -> progress.totalXP >= 500
                else -> false
            }
            badge.copy(isUnlocked = unlocked)
        }
    }
}

package studio.credson.syntaxdex.data.repository

import android.util.Log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import studio.credson.syntaxdex.data.local.dao.CreatureDao
import studio.credson.syntaxdex.data.local.dao.SessionDao
import studio.credson.syntaxdex.data.local.dao.UserProgressDao
import studio.credson.syntaxdex.data.local.entity.CreatureEntity
import studio.credson.syntaxdex.data.local.entity.SessionEntity
import studio.credson.syntaxdex.domain.model.Creature
import studio.credson.syntaxdex.domain.model.Rarity
import studio.credson.syntaxdex.domain.srs.SRSAlgorithm
import javax.inject.Inject

class CreatureRepositoryImpl @Inject constructor(
    private val creatureDao: CreatureDao,
    private val sessionDao: SessionDao,
    private val userProgressDao: UserProgressDao
) : CreatureRepository {

    // Mapper Entity → Domain model
    private fun CreatureEntity.toDomain() = Creature(
        id = id,
        name = name,
        fullName = fullName,
        worldId = worldId,
        rarity = Rarity.values()[rarityOrdinal],
        shortDef = shortDef,
        realExample = realExample,
        imageAsset = imageAsset,
        masteryLevel = masteryLevel,
        nextReviewDate = nextReviewDate,
        isCaptured = isCaptured,
        correctStreak = correctStreak
    )

    override fun getAllCreatures(): Flow<List<Creature>> =
        creatureDao.getAllCreatures().map { list -> 
            list.map { it.toDomain() } 
        }

    override fun getByWorld(worldId: String): Flow<List<Creature>> =
        creatureDao.getByWorld(worldId).map { list -> 
            list.map { it.toDomain() } 
        }

    override suspend fun getTodaySession(): List<Creature> {
        val now = System.currentTimeMillis()
        val due = creatureDao.getDueForReview(now, 7)
        val new = creatureDao.getNewCreatures(10)
        Log.d("SESSION", "Nouvelles créatures: ${new.size}")
        Log.d("SESSION", "IDs: ${new.map { it.id }}")
        Log.d("SESSION", "Noms: ${new.map { it.name }}")
        return (due + new)
            .distinctBy { it.id }
            .shuffled()
            .take(10)
            .map { it.toDomain() }
    }

    override suspend fun recordAnswer(
        creature: Creature,
        wasCorrect: Boolean,
        stepType: String
    ) {
        val (newMastery, nextReview) = SRSAlgorithm
            .computeNextReview(creature.masteryLevel, wasCorrect)
        
        val isNewCapture = !creature.isCaptured && wasCorrect
        val xp = SRSAlgorithm.computeXP(wasCorrect, isNewCapture)

        creatureDao.update(
            CreatureEntity(
                id = creature.id,
                name = creature.name,
                fullName = creature.fullName,
                worldId = creature.worldId,
                rarityOrdinal = creature.rarity.ordinal,
                shortDef = creature.shortDef,
                realExample = creature.realExample,
                imageAsset = creature.imageAsset,
                masteryLevel = newMastery,
                nextReviewDate = nextReview,
                isCaptured = creature.isCaptured || wasCorrect,
                correctStreak = if (wasCorrect) creature.correctStreak + 1 else 0
            )
        )

        sessionDao.insert(
            SessionEntity(
                creatureId = creature.id,
                wasCorrect = wasCorrect,
                sessionDate = System.currentTimeMillis(),
                stepType = stepType
            )
        )

        if (xp > 0) userProgressDao.addXP(xp)
    }

    override fun getCapturedCountByWorld(worldId: String) =
        creatureDao.getCapturedCountByWorld(worldId)

    override fun getTotalCountByWorld(worldId: String) =
        creatureDao.getTotalCountByWorld(worldId)

    override suspend fun getById(id: String): Creature? =
        creatureDao.getById(id)?.toDomain()
}

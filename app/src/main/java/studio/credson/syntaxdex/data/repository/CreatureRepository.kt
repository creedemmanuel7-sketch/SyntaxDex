package studio.credson.syntaxdex.data.repository

import kotlinx.coroutines.flow.Flow
import studio.credson.syntaxdex.domain.model.Creature

interface CreatureRepository {
    fun getAllCreatures(): Flow<List<Creature>>
    fun getByWorld(worldId: String): Flow<List<Creature>>
    suspend fun getTodaySession(): List<Creature>
    suspend fun recordAnswer(
        creature: Creature,
        wasCorrect: Boolean,
        stepType: String
    )
    fun getCapturedCountByWorld(worldId: String): Flow<Int>
    fun getTotalCountByWorld(worldId: String): Flow<Int>
    suspend fun getById(id: String): Creature?
}

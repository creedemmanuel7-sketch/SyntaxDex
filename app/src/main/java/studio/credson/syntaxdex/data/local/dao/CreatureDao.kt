package studio.credson.syntaxdex.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import studio.credson.syntaxdex.data.local.entity.CreatureEntity

@Dao
interface CreatureDao {
    @Query("SELECT * FROM creatures")
    fun getAllCreatures(): Flow<List<CreatureEntity>>

    @Query("SELECT * FROM creatures WHERE worldId = :worldId")
    fun getByWorld(worldId: String): Flow<List<CreatureEntity>>

    @Query("""
        SELECT * FROM creatures 
        WHERE isCaptured = 1 
        AND nextReviewDate <= :now 
        ORDER BY nextReviewDate ASC 
        LIMIT :limit
    """)
    suspend fun getDueForReview(
        now: Long, 
        limit: Int = 7
    ): List<CreatureEntity>

    @Query("""
        SELECT * FROM creatures 
        WHERE isCaptured = 0 
        AND nextReviewDate = 0
        ORDER BY rarityOrdinal ASC 
        LIMIT :limit
    """)
    suspend fun getNewCreatures(limit: Int = 5): List<CreatureEntity>

    @Update
    suspend fun update(creature: CreatureEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(creatures: List<CreatureEntity>)

    @Query("SELECT COUNT(*) FROM creatures WHERE worldId = :worldId AND isCaptured = 1")
    fun getCapturedCountByWorld(worldId: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM creatures WHERE worldId = :worldId")
    fun getTotalCountByWorld(worldId: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM creatures")
    suspend fun getCountSync(): Int

    @Query("SELECT * FROM creatures WHERE id = :id")
    suspend fun getById(id: String): CreatureEntity?
}

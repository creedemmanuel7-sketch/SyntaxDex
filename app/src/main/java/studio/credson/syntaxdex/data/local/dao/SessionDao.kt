package studio.credson.syntaxdex.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import studio.credson.syntaxdex.data.local.entity.SessionEntity

@Dao
interface SessionDao {
    @Insert
    suspend fun insert(session: SessionEntity)

    @Query("SELECT * FROM sessions WHERE creatureId = :creatureId ORDER BY sessionDate DESC LIMIT 5")
    suspend fun getRecentSessions(creatureId: String): List<SessionEntity>
}

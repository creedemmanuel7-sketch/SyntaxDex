package studio.credson.syntaxdex.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import studio.credson.syntaxdex.data.local.entity.UserProgressEntity

@Dao
interface UserProgressDao {
    @Query("SELECT * FROM user_progress WHERE userId = 'local'")
    fun getProgress(): Flow<UserProgressEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(progress: UserProgressEntity)

    @Query("UPDATE user_progress SET totalXP = totalXP + :xp WHERE userId = 'local'")
    suspend fun addXP(xp: Int)
}

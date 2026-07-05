package studio.credson.syntaxdex.data.repository

import kotlinx.coroutines.flow.Flow
import studio.credson.syntaxdex.data.local.entity.UserProgressEntity

interface UserRepository {
    fun getProgress(): Flow<UserProgressEntity>
    suspend fun updateStreak()
}

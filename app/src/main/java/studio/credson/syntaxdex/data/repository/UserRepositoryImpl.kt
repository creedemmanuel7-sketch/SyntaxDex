package studio.credson.syntaxdex.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import studio.credson.syntaxdex.data.local.dao.UserProgressDao
import studio.credson.syntaxdex.data.local.entity.UserProgressEntity
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val userProgressDao: UserProgressDao
) : UserRepository {

    override fun getProgress(): Flow<UserProgressEntity> =
        userProgressDao.getProgress().map { progress ->
            if (progress == null) {
                val newProgress = UserProgressEntity()
                userProgressDao.save(newProgress)
                newProgress
            } else {
                progress
            }
        }

    override suspend fun updateStreak() {
        val progress = userProgressDao.getProgress().first { it != null }!!
        val today = System.currentTimeMillis() / (1000 * 60 * 60 * 24)
        val lastDay = progress.lastSessionDate / (1000 * 60 * 60 * 24)

        val newStreak = when {
            today == lastDay -> progress.currentStreak
            today == lastDay + 1 -> progress.currentStreak + 1
            else -> 1
        }

        userProgressDao.save(
            progress.copy(
                currentStreak = newStreak,
                bestStreak = maxOf(newStreak, progress.bestStreak),
                lastSessionDate = System.currentTimeMillis()
            )
        )
    }
}

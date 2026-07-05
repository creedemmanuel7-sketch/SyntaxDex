package studio.credson.syntaxdex.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_progress")
data class UserProgressEntity(
    @PrimaryKey val userId: String = "local",
    val totalXP: Int = 0,
    val currentStreak: Int = 0,
    val lastSessionDate: Long = 0L,
    val globalLevel: Int = 1,
    val bestStreak: Int = 0
)

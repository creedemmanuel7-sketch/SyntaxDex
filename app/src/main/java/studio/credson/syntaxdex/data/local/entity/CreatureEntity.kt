package studio.credson.syntaxdex.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "creatures")
data class CreatureEntity(
    @PrimaryKey val id: String,
    val name: String,
    val fullName: String,
    val worldId: String,       // "netzone"|"aisector"|"devcore"|"cloudvault"
    val rarityOrdinal: Int,    // 0=COMMON 1=RARE 2=EPIC 3=LEGENDARY
    val shortDef: String,
    val realExample: String,
    val imageAsset: String,
    val masteryLevel: Int = 0,
    val nextReviewDate: Long = 0L,
    val isCaptured: Boolean = false,
    val correctStreak: Int = 0
)

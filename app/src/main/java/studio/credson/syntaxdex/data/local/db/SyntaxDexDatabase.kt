package studio.credson.syntaxdex.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import studio.credson.syntaxdex.data.local.dao.CreatureDao
import studio.credson.syntaxdex.data.local.dao.SessionDao
import studio.credson.syntaxdex.data.local.dao.UserProgressDao
import studio.credson.syntaxdex.data.local.entity.CreatureEntity
import studio.credson.syntaxdex.data.local.entity.SessionEntity
import studio.credson.syntaxdex.data.local.entity.UserProgressEntity

@Database(
    entities = [CreatureEntity::class, SessionEntity::class, UserProgressEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SyntaxDexDatabase : RoomDatabase() {
    abstract fun creatureDao(): CreatureDao
    abstract fun sessionDao(): SessionDao
    abstract fun userProgressDao(): UserProgressDao
}

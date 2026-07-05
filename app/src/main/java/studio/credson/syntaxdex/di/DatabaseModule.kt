package studio.credson.syntaxdex.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import studio.credson.syntaxdex.data.local.db.SyntaxDexDatabase
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SyntaxDexDatabase =
        Room.databaseBuilder(
            context,
            SyntaxDexDatabase::class.java,
            "syntaxdex.db"
        ).build()

    @Provides fun provideCreatureDao(db: SyntaxDexDatabase) = db.creatureDao()
    @Provides fun provideSessionDao(db: SyntaxDexDatabase) = db.sessionDao()
    @Provides fun provideUserProgressDao(db: SyntaxDexDatabase) = db.userProgressDao()

    @Provides
    @Singleton
    fun provideDatabaseSeeder(
        creatureDao: studio.credson.syntaxdex.data.local.dao.CreatureDao
    ): studio.credson.syntaxdex.data.local.db.DatabaseSeeder = studio.credson.syntaxdex.data.local.db.DatabaseSeeder(creatureDao)
}

package studio.credson.syntaxdex.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import studio.credson.syntaxdex.data.repository.CreatureRepository
import studio.credson.syntaxdex.data.repository.CreatureRepositoryImpl
import studio.credson.syntaxdex.data.repository.UserRepository
import studio.credson.syntaxdex.data.repository.UserRepositoryImpl
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCreatureRepository(
        impl: CreatureRepositoryImpl
    ): CreatureRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        impl: UserRepositoryImpl
    ): UserRepository
}

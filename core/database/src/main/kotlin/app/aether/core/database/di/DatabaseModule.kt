package app.aether.core.database.di

import android.content.Context
import androidx.room.Room
import app.aether.core.database.AetherDatabase
import app.aether.core.database.AppEntryDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AetherDatabase =
        Room.databaseBuilder(
            context,
            AetherDatabase::class.java,
            "aether.db",
        ).build()

    @Provides
    fun provideAppEntryDao(database: AetherDatabase): AppEntryDao = database.appEntryDao()
}

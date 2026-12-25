package app.aether.core.database.di

import android.content.Context
import androidx.room.Room
import app.aether.core.database.AetherDatabase
import app.aether.core.database.AppEntryDao
import app.aether.core.database.FolderDao
import app.aether.core.database.GestureBindingDao
import app.aether.core.database.LaunchHistoryDao
import app.aether.core.database.MaintenanceDao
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
        )
            .addMigrations(AetherDatabase.MIGRATION_1_2)
            .build()

    @Provides
    fun provideAppEntryDao(database: AetherDatabase): AppEntryDao = database.appEntryDao()

    @Provides
    fun provideFolderDao(database: AetherDatabase): FolderDao = database.folderDao()

    @Provides
    fun provideLaunchHistoryDao(database: AetherDatabase): LaunchHistoryDao =
        database.launchHistoryDao()

    @Provides
    fun provideGestureBindingDao(database: AetherDatabase): GestureBindingDao =
        database.gestureBindingDao()

    @Provides
    fun provideMaintenanceDao(database: AetherDatabase): MaintenanceDao =
        database.maintenanceDao()
}

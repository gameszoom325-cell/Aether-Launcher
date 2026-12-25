package app.aether.core.data

import app.aether.core.datastore.AetherPreferencesDataSource
import app.aether.core.model.LauncherPreferences
import app.aether.core.model.ThemePolarity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Central repository mediating DataStore preferences.
 * App discovery, icon caching, and backup repositories land in Phase 1.
 */
@Singleton
class PreferencesRepository @Inject constructor(
    private val dataSource: AetherPreferencesDataSource,
) {
    val preferences: Flow<LauncherPreferences> = dataSource.preferences

    suspend fun setThemePolarity(polarity: ThemePolarity) = dataSource.setThemePolarity(polarity)

    suspend fun setOnboardingCompleted(completed: Boolean) =
        dataSource.setOnboardingCompleted(completed)
}

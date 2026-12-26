package app.aether.core.system

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Wraps Android RoleManager APIs (minSdk = 29 guarantees native ROLE_HOME support).
 */
@Singleton
class HomeRoleManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val roleManager: RoleManager?
        get() = context.getSystemService(RoleManager::class.java)

    fun isDefaultHome(): Boolean = roleManager?.isRoleHeld(RoleManager.ROLE_HOME) == true

    fun createRequestHomeRoleIntent(): Intent? =
        roleManager?.takeIf { it.isRoleAvailable(RoleManager.ROLE_HOME) }
            ?.createRequestRoleIntent(RoleManager.ROLE_HOME)
}

/**
 * Pluggable weather provider contract so weather can be added later as an optional module
 * without introducing background network requests in the core launcher.
 */
interface WeatherProvider {
    suspend fun currentWeather(): app.aether.core.model.WeatherSnapshot?
}

/**
 * Default offline no-op weather provider used in MVP.
 */
class OfflineWeatherProvider @Inject constructor() : WeatherProvider {
    override suspend fun currentWeather(): app.aether.core.model.WeatherSnapshot? = null
}

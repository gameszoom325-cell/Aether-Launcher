package app.aether.core.system.di

import app.aether.core.system.OfflineWeatherProvider
import app.aether.core.system.WeatherProvider
import app.aether.core.system.apps.AppDiscoverySource
import app.aether.core.system.apps.LauncherAppsDiscoverySource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SystemModule {

    @Binds
    @Singleton
    abstract fun bindAppDiscoverySource(impl: LauncherAppsDiscoverySource): AppDiscoverySource

    @Binds
    @Singleton
    abstract fun bindWeatherProvider(impl: OfflineWeatherProvider): WeatherProvider
}

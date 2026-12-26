package app.aether.core.system.apps

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.graphics.Rect
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import android.provider.Settings
import app.aether.core.domain.apps.AppIndexDiff
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Incremental package lifecycle events emitted by [LauncherApps.Callback].
 */
sealed interface PackageChangeEvent {
    data class Added(val packageName: String, val userSerial: Long) : PackageChangeEvent
    data class Removed(val packageName: String, val userSerial: Long) : PackageChangeEvent
    data class Changed(val packageName: String, val userSerial: Long) : PackageChangeEvent
    data class Available(val packageNames: List<String>, val userSerial: Long) : PackageChangeEvent
    data class Unavailable(val packageNames: List<String>, val userSerial: Long) : PackageChangeEvent
}

interface AppDiscoverySource {
    val packageChanges: Flow<PackageChangeEvent>
    fun startListening()
    fun stopListening()
    fun loadAllLaunchableApps(): List<AppIndexDiff.DiscoveredApp>
    fun loadAppsForPackage(packageName: String, userSerial: Long): List<AppIndexDiff.DiscoveredApp>
    fun resolveActivityInfo(packageName: String, activityName: String, userSerial: Long): LauncherActivityInfo?
    fun launchApp(packageName: String, activityName: String, userSerial: Long, sourceBounds: Rect? = null): Boolean
    fun openAppInfo(packageName: String, userSerial: Long)
    fun requestUninstall(packageName: String, userSerial: Long)
}

/**
 * Production Android launcher discovery bridge using [LauncherApps] + [UserManager].
 * Supports personal and work profiles (managed profiles) and emits incremental deltas
 * so the catalog never performs unnecessary full rescans after startup.
 */
@Singleton
class LauncherAppsDiscoverySource @Inject constructor(
    @ApplicationContext private val context: Context,
) : AppDiscoverySource {

    private val launcherApps: LauncherApps? = context.getSystemService(LauncherApps::class.java)
    private val userManager: UserManager? = context.getSystemService(UserManager::class.java)
    private val mainHandler = Handler(Looper.getMainLooper())
    private var isRegistered = false

    private val _packageChanges = MutableSharedFlow<PackageChangeEvent>(
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    override val packageChanges: Flow<PackageChangeEvent> = _packageChanges.asSharedFlow()

    private val callback = object : LauncherApps.Callback() {
        override fun onPackageRemoved(packageName: String, user: UserHandle) {
            _packageChanges.tryEmit(PackageChangeEvent.Removed(packageName, serialFor(user)))
        }

        override fun onPackageAdded(packageName: String, user: UserHandle) {
            _packageChanges.tryEmit(PackageChangeEvent.Added(packageName, serialFor(user)))
        }

        override fun onPackageChanged(packageName: String, user: UserHandle) {
            _packageChanges.tryEmit(PackageChangeEvent.Changed(packageName, serialFor(user)))
        }

        override fun onPackagesAvailable(
            packageNames: Array<out String>,
            user: UserHandle,
            replacing: Boolean,
        ) {
            _packageChanges.tryEmit(PackageChangeEvent.Available(packageNames.toList(), serialFor(user)))
        }

        override fun onPackagesUnavailable(
            packageNames: Array<out String>,
            user: UserHandle,
            replacing: Boolean,
        ) {
            _packageChanges.tryEmit(PackageChangeEvent.Unavailable(packageNames.toList(), serialFor(user)))
        }
    }

    @Synchronized
    override fun startListening() {
        if (isRegistered) return
        launcherApps?.registerCallback(callback, mainHandler)
        isRegistered = true
    }

    @Synchronized
    override fun stopListening() {
        if (!isRegistered) return
        runCatching { launcherApps?.unregisterCallback(callback) }
        isRegistered = false
    }

    override fun loadAllLaunchableApps(): List<AppIndexDiff.DiscoveredApp> {
        val la = launcherApps ?: return emptyList()
        val pm = context.packageManager
        val timestampCache = HashMap<String, Long>(128)
        val profiles = allProfiles()
        val out = ArrayList<AppIndexDiff.DiscoveredApp>(128)
        for (profile in profiles) {
            val activities = runCatching { la.getActivityList(null, profile) }.getOrDefault(emptyList())
            val serial = serialFor(profile)
            val isWork = isWorkProfile(profile)
            for (info in activities) {
                out.add(info.toDiscoveredApp(serial, isWork, pm, timestampCache))
            }
        }
        return out
    }

    override fun loadAppsForPackage(
        packageName: String,
        userSerial: Long,
    ): List<AppIndexDiff.DiscoveredApp> {
        val la = launcherApps ?: return emptyList()
        val user = userForSerial(userSerial) ?: return emptyList()
        val pm = context.packageManager
        val timestampCache = HashMap<String, Long>(2)
        val activities = runCatching { la.getActivityList(packageName, user) }.getOrDefault(emptyList())
        val isWork = isWorkProfile(user)
        return activities.map { it.toDiscoveredApp(userSerial, isWork, pm, timestampCache) }
    }

    override fun resolveActivityInfo(
        packageName: String,
        activityName: String,
        userSerial: Long,
    ): LauncherActivityInfo? {
        val la = launcherApps ?: return null
        val user = userForSerial(userSerial) ?: return null
        val component = ComponentName(packageName, activityName)
        return runCatching {
            la.getActivityList(packageName, user).firstOrNull { it.componentName == component }
        }.getOrNull()
    }

    override fun launchApp(
        packageName: String,
        activityName: String,
        userSerial: Long,
        sourceBounds: Rect?,
    ): Boolean {
        val la = launcherApps ?: return false
        val user = userForSerial(userSerial) ?: Process.myUserHandle()
        val component = ComponentName(packageName, activityName)
        return runCatching {
            la.startMainActivity(component, user, sourceBounds, null)
            true
        }.getOrDefault(false)
    }

    override fun openAppInfo(packageName: String, userSerial: Long) {
        val la = launcherApps
        val user = userForSerial(userSerial) ?: Process.myUserHandle()
        if (la != null) {
            val launchInfo = runCatching { la.getActivityList(packageName, user).firstOrNull() }.getOrNull()
            if (launchInfo != null) {
                runCatching { la.startAppDetailsActivity(launchInfo.componentName, user, null, null) }
                return
            }
        }
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    override fun requestUninstall(packageName: String, userSerial: Long) {
        val user = userForSerial(userSerial) ?: Process.myUserHandle()
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.fromParts("package", packageName, null)
            putExtra(Intent.EXTRA_USER, user)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    private fun allProfiles(): List<UserHandle> =
        userManager?.userProfiles?.takeIf { it.isNotEmpty() } ?: listOf(Process.myUserHandle())

    private fun serialFor(user: UserHandle): Long =
        userManager?.getSerialNumberForUser(user) ?: 0L

    private fun userForSerial(serial: Long): UserHandle? =
        userManager?.getUserForSerialNumber(serial) ?: if (serial == 0L) Process.myUserHandle() else null

    private fun isWorkProfile(user: UserHandle): Boolean = user != Process.myUserHandle()

    private fun LauncherActivityInfo.toDiscoveredApp(
        userSerial: Long,
        isWork: Boolean,
        pm: PackageManager,
        timestampCache: MutableMap<String, Long>,
    ): AppIndexDiff.DiscoveredApp {
        val comp = componentName
        val updatedMs = timestampCache.getOrPut(comp.packageName) {
            lastUpdateTimeMillis(pm, comp.packageName)
        }
        return AppIndexDiff.DiscoveredApp(
            key = buildAppKey(comp.packageName, comp.className, userSerial),
            packageName = comp.packageName,
            activityName = comp.className,
            userSerial = userSerial,
            label = label?.toString().orEmpty().ifBlank { comp.packageName },
            isWorkProfile = isWork,
            lastUpdatedMs = updatedMs,
        )
    }

    private fun lastUpdateTimeMillis(pm: PackageManager, packageName: String): Long =
        runCatching {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(packageName, 0)
            }
            info.lastUpdateTime
        }.getOrDefault(0L)

    companion object {
        fun buildAppKey(packageName: String, activityName: String, userSerial: Long): String =
            "$packageName/$activityName#$userSerial"
    }
}

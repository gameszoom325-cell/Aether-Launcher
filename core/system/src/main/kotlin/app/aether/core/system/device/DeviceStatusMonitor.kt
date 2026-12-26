package app.aether.core.system.device

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import java.time.LocalTime
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

data class BatteryStatus(
    val percent: Int,
    val isCharging: Boolean,
)

data class ClockTick(
    val time: LocalTime,
    val date: LocalDate,
)

/**
 * Lifecycle-safe OS monitors for Battery and Clock.
 * Receivers register ONLY while collected (onStart -> onStop) — zero background polling.
 */
@Singleton
class DeviceStatusMonitor @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun observeBattery(): Flow<BatteryStatus> = callbackFlow {
        fun parse(intent: Intent?): BatteryStatus {
            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
            val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            val pct = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 0
            val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
            return BatteryStatus(percent = pct, isCharging = charging)
        }

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                trySend(parse(intent))
            }
        }
        val initial = context.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        trySend(parse(initial))

        awaitClose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }.distinctUntilChanged()

    fun observeClock(): Flow<ClockTick> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                trySend(ClockTick(LocalTime.now(), LocalDate.now()))
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            addAction(Intent.ACTION_DATE_CHANGED)
        }
        context.registerReceiver(receiver, filter)
        trySend(ClockTick(LocalTime.now(), LocalDate.now()))

        awaitClose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    /**
     * Expands the Android notification shade on user swipe-down gesture.
     */
    @SuppressLint("WrongConstant", "PrivateApi")
    fun expandNotificationShade() {
        runCatching {
            val service = context.getSystemService("statusbar") ?: return
            val cls = Class.forName("android.app.StatusBarManager")
            val method = cls.getMethod("expandNotificationsPanel")
            method.invoke(service)
        }
    }

    /**
     * Expands Android Quick Settings where permitted, falling back to notifications.
     */
    @SuppressLint("WrongConstant", "PrivateApi")
    fun expandQuickSettings() {
        val opened = runCatching {
            val service = context.getSystemService("statusbar") ?: return@runCatching false
            val cls = Class.forName("android.app.StatusBarManager")
            val method = cls.getMethod("expandSettingsPanel")
            method.invoke(service)
            true
        }.getOrDefault(false)
        if (!opened) expandNotificationShade()
    }
}

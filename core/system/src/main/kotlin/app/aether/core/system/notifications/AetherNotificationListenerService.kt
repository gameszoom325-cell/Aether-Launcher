package app.aether.core.system.notifications

import android.app.Notification
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class NotificationDotState(
    val countsByPackage: Map<String, Int> = emptyMap(),
)

/**
 * In-memory reactive store updated strictly via OS [NotificationListenerService] callbacks.
 * Zero polling, zero database persistence, completely optional and user-controlled.
 */
object NotificationBadgeStore {
    private val _state = MutableStateFlow(NotificationDotState())
    val state: StateFlow<NotificationDotState> = _state.asStateFlow()

    internal fun update(counts: Map<String, Int>) {
        _state.value = NotificationDotState(countsByPackage = counts)
    }

    internal fun clear() {
        _state.value = NotificationDotState()
    }

    fun isAccessGranted(context: Context): Boolean =
        NotificationManagerCompat.getEnabledListenerPackages(context)
            .contains(context.packageName)

    fun createAccessSettingsIntent(): Intent =
        Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
}

/**
 * Fully optional NotificationListenerService exposing unread package counts for
 * minimal mineral-slate dots on Home and Drawer. Never reads/stores message text to disk.
 */
class AetherNotificationListenerService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        publishCurrentCounts()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        NotificationBadgeStore.clear()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        publishCurrentCounts()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        publishCurrentCounts()
    }

    private fun publishCurrentCounts() {
        val active = runCatching { activeNotifications }.getOrNull() ?: return
        val counts = HashMap<String, Int>()
        for (sbn in active) {
            if (sbn.isOngoing) continue
            val notif = sbn.notification ?: continue
            if ((notif.flags and Notification.FLAG_GROUP_SUMMARY) != 0) continue
            if (sbn.packageName == packageName) continue
            counts[sbn.packageName] = (counts[sbn.packageName] ?: 0) + 1
        }
        NotificationBadgeStore.update(counts)
    }
}

package com.quicklauncher.app.service

import android.app.Notification
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.quicklauncher.app.data.NotificationPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.concurrent.ConcurrentHashMap

object NotificationStore {
    private val _unreadPackages = MutableStateFlow<Map<String, Int>>(emptyMap())
    private val _previews = MutableStateFlow<List<NotificationPreview>>(emptyList())
    private val contentIntents = ConcurrentHashMap<String, PendingIntent>()

    val unreadPackages: StateFlow<Map<String, Int>> = _unreadPackages
    val previews: StateFlow<List<NotificationPreview>> = _previews

    fun isAccessGranted(context: Context): Boolean {
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ) ?: return false
        val expected = ComponentName(context, LauncherNotificationListener::class.java).flattenToString()
        return enabled.split(':').any { it.equals(expected, ignoreCase = true) }
    }

    fun updateFromActive(notifications: Array<StatusBarNotification>?, context: Context) {
        if (notifications == null) {
            _unreadPackages.value = emptyMap()
            _previews.value = emptyList()
            contentIntents.clear()
            return
        }

        val pm = context.packageManager
        val counts = HashMap<String, Int>()
        val latestByKey = ArrayList<NotificationPreview>()
        contentIntents.clear()

        for (sbn in notifications) {
            if (sbn.packageName == context.packageName) continue
            val notif = sbn.notification ?: continue
            if ((notif.flags and Notification.FLAG_GROUP_SUMMARY) != 0) continue
            if (sbn.isOngoing) continue

            counts[sbn.packageName] = (counts[sbn.packageName] ?: 0) + 1

            val extras = notif.extras
            val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
            val text = (extras?.getCharSequence(Notification.EXTRA_BIG_TEXT)
                ?: extras?.getCharSequence(Notification.EXTRA_TEXT))?.toString()?.trim().orEmpty()
            if (title.isEmpty() && text.isEmpty()) continue

            val appName = runCatching {
                val ai = pm.getApplicationInfo(sbn.packageName, 0)
                pm.getApplicationLabel(ai).toString()
            }.getOrDefault(sbn.packageName)

            val preview = NotificationPreview(
                key = sbn.key,
                packageName = sbn.packageName,
                appName = appName,
                title = title,
                text = text,
                timestampMs = sbn.postTime
            )
            latestByKey.add(preview)
            notif.contentIntent?.let { contentIntents[sbn.key] = it }
        }

        _unreadPackages.value = counts
        _previews.value = latestByKey.sortedByDescending { it.timestampMs }
    }

    @Volatile
    internal var listenerRef: LauncherNotificationListener? = null

    fun openPreview(preview: NotificationPreview): Boolean {
        val pi = contentIntents[preview.key] ?: return false
        return runCatching {
            pi.send()
            true
        }.getOrDefault(false)
    }

    fun dismissNotification(key: String) {
        contentIntents.remove(key)
        val removedPkg = _previews.value.firstOrNull { it.key == key }?.packageName
        _previews.value = _previews.value.filterNot { it.key == key }
        if (removedPkg != null) {
            val nextCounts = _unreadPackages.value.toMutableMap()
            val prev = nextCounts[removedPkg] ?: 0
            if (prev <= 1) nextCounts.remove(removedPkg) else nextCounts[removedPkg] = prev - 1
            _unreadPackages.value = nextCounts
        }
        runCatching { listenerRef?.cancelNotification(key) }
    }
}

class LauncherNotificationListener : NotificationListenerService() {
    override fun onListenerConnected() {
        super.onListenerConnected()
        NotificationStore.listenerRef = this
        syncActive()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        syncActive()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        syncActive()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        NotificationStore.listenerRef = null
        NotificationStore.updateFromActive(null, applicationContext)
    }

    private fun syncActive() {
        val list = runCatching { activeNotifications }.getOrNull()
        NotificationStore.updateFromActive(list, applicationContext)
    }
}

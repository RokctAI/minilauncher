package com.example.minimal_launcher

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

/**
 * Counts unread notifications per app so the launcher can show a dot on each
 * app icon. Android only sends notifications to a listener the user has
 * allowed in Settings, so this service does nothing until that switch is on.
 *
 * It keeps the counts in memory and only reports them through
 * [NotificationBadgeBridge]. Ongoing notifications (music, calls, downloads)
 * are not unread messages, so they are skipped.
 */
class NotificationBadgeListener : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        // Count what is already in the shade, so the dots are right the
        // moment access is granted, not only for notifications that arrive
        // afterwards.
        counts.clear()
        activeNotifications?.forEach { count(it, +1) }
        NotificationBadgeBridge.publish(counts)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        sbn?.let { count(it, +1) }
        NotificationBadgeBridge.publish(counts)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        sbn?.let { count(it, -1) }
        NotificationBadgeBridge.publish(counts)
    }

    private fun count(sbn: StatusBarNotification, delta: Int) {
        if (sbn.isOngoing) return
        val pkg = sbn.packageName ?: return
        val next = (counts[pkg] ?: 0) + delta
        if (next <= 0) counts.remove(pkg) else counts[pkg] = next
    }

    companion object {
        /** Unread notification count per package name, read on the main thread. */
        val counts: MutableMap<String, Int> = mutableMapOf()
    }
}

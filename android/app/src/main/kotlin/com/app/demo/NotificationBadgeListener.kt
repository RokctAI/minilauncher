package com.app.demo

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
        unread.clear()
        counts.clear()
        activeNotifications?.forEach { posted(it) }
        NotificationBadgeBridge.publish(counts)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        sbn?.let { posted(it) }
        NotificationBadgeBridge.publish(counts)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        sbn?.let { removed(it) }
        NotificationBadgeBridge.publish(counts)
    }

    /**
     * Android calls this again each time an app changes a notification that
     * already shows (a chat with one more message). It is remembered by its
     * key, so it counts once and its dot goes away with it.
     */
    private fun posted(sbn: StatusBarNotification) {
        if (sbn.isOngoing) return removed(sbn)
        val pkg = sbn.packageName ?: return
        val keys = unread.getOrPut(pkg) { mutableSetOf() }
        keys.add(sbn.key)
        counts[pkg] = keys.size
    }

    private fun removed(sbn: StatusBarNotification) {
        val pkg = sbn.packageName ?: return
        val keys = unread[pkg] ?: return
        keys.remove(sbn.key)
        if (keys.isEmpty()) {
            unread.remove(pkg)
            counts.remove(pkg)
        } else {
            counts[pkg] = keys.size
        }
    }

    companion object {
        /** Unread notification count per package name, read on the main thread. */
        val counts: MutableMap<String, Int> = mutableMapOf()

        /** The keys of the notifications behind [counts], per package name. */
        private val unread: MutableMap<String, MutableSet<String>> = mutableMapOf()
    }
}

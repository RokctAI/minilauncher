package com.example.minimal_launcher

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import io.flutter.plugin.common.BinaryMessenger
import io.flutter.plugin.common.EventChannel
import io.flutter.plugin.common.MethodChannel

/**
 * Bridges the notification listener to Dart.
 *
 * Methods on [CHANNEL]:
 * - `hasAccess`: true when the user has allowed this launcher to read
 *   notifications.
 * - `openAccessSettings`: opens the system page where that switch is.
 *
 * Events on [EVENTS]: the unread count per package, sent whenever it changes.
 * The launcher never reads notification text, only counts.
 */
object NotificationBadgeBridge {

    const val CHANNEL = "rokct.launch_sdk/notification_badges"
    const val EVENTS = "rokct.launch_sdk/notification_badge_counts"

    private val mainHandler = Handler(Looper.getMainLooper())
    private var sink: EventChannel.EventSink? = null

    fun register(messenger: BinaryMessenger, activity: Activity) {
        val context = activity.applicationContext

        MethodChannel(messenger, CHANNEL).setMethodCallHandler { call, result ->
            when (call.method) {
                "hasAccess" -> result.success(hasAccess(context))
                "openAccessSettings" -> {
                    activity.startActivity(
                        Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                    result.success(null)
                }
                else -> result.notImplemented()
            }
        }

        EventChannel(messenger, EVENTS).setStreamHandler(
            object : EventChannel.StreamHandler {
                override fun onListen(arguments: Any?, events: EventChannel.EventSink?) {
                    sink = events
                    events?.success(NotificationBadgeListener.counts.toMap())
                }

                override fun onCancel(arguments: Any?) {
                    sink = null
                }
            },
        )
    }

    /** Called by [NotificationBadgeListener] on its own thread; hops to main. */
    fun publish(counts: Map<String, Int>) {
        mainHandler.post { sink?.success(counts.toMap()) }
    }

    private fun hasAccess(context: Context): Boolean {
        val listener = ComponentName(context, NotificationBadgeListener::class.java)
        return NotificationManagerCompat.getEnabledListenerPackages(context)
            .contains(listener.packageName)
    }
}

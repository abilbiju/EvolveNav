
package com.abilbiju.evolvenav

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class MapsNotificationListener : NotificationListenerService() {

    companion object {
        const val CHANNEL_ID = "evolvenav_navigation"
        const val NOTIFICATION_ID = 4201

        const val MAPS_PACKAGE =
            "com.google.android.apps.maps"
    }

    private lateinit var notificationManager: NotificationManager

    override fun onCreate() {
        super.onCreate()

        notificationManager =
            getSystemService(NotificationManager::class.java)

        createNotificationChannel()
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        createNotificationChannel()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {

        // Ignore notifications from apps other than Google Maps
        if (sbn.packageName != MAPS_PACKAGE) {
            return
        }

        // Extract the navigation instruction
        val navigation = NavigationFormatter.extract(sbn)
            ?: return

        // Forward it to the watch
        showNavigationNotification(navigation.instruction)
    }

    private fun createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                CHANNEL_ID,
                "Navigation Updates",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description =
                    "Google Maps turn-by-turn navigation updates"

                setShowBadge(false)
            }

            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun showNavigationNotification(instruction: String) {

        val formatted = NavigationFormatter.format(instruction)

        // Opens EvolveNav when the notification is tapped
        val openApp = Intent(
            this,
            MainActivity::class.java
        )

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            openApp,
            PendingIntent.FLAG_UPDATE_CURRENT or
                PendingIntent.FLAG_IMMUTABLE
        )

        val notification = Notification.Builder(
            this,
            CHANNEL_ID
        )
            .setSmallIcon(
                android.R.drawable.ic_menu_directions
            )
            .setContentTitle(formatted.heading)
            .setContentText(formatted.message)
            .setStyle(
                Notification.BigTextStyle()
                    .bigText(formatted.message)
            )
            .setCategory(Notification.CATEGORY_NAVIGATION)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setAutoCancel(false)
            .setContentIntent(pendingIntent)
            .build()

        // Reuse the same notification ID to update the instruction
        notificationManager.notify(
            NOTIFICATION_ID,
            notification
        )
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        super.onNotificationRemoved(sbn)

        // Clear our notification when the Maps notification is removed
        if (sbn.packageName == MAPS_PACKAGE) {
            notificationManager.cancel(NOTIFICATION_ID)
        }
    }
}

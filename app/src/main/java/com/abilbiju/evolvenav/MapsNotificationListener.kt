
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

        // Only process Google Maps notifications
        if (sbn.packageName != MAPS_PACKAGE) {
            return
        }

        // Extract navigation instruction
        val navigation = NavigationFormatter.extract(sbn)
            ?: return

        // Display formatted navigation instruction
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

        // Format the raw Google Maps instruction
        val formatted = NavigationFormatter.format(instruction)

        // Intent to open EvolveNav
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

        // Build notification
        val notification = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            Notification.Builder(this, CHANNEL_ID)

        } else {

            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
            .setSmallIcon(android.R.drawable.ic_menu_directions)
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

        // Reuse the same ID so instructions update instead of
        // creating a separate notification every time
        notificationManager.notify(
            NOTIFICATION_ID,
            notification
        )
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        super.onNotificationRemoved(sbn)

        // Remove our notification when Google Maps navigation ends
        if (sbn.packageName == MAPS_PACKAGE) {
            notificationManager.cancel(NOTIFICATION_ID)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
    }
}

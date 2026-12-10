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
        const val MAPS_PACKAGE = "com.google.android.apps.maps"
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        createNotificationChannel()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != MAPS_PACKAGE) return
        val navigation = NavigationFormatter.extract(sbn) ?: return
        showNavigationNotification(navigation.text)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Navigation Updates",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Google Maps turn-by-turn navigation"
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun showNavigationNotification(instruction: String) {
        val openApp = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, openApp,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }

        val notification = builder
            .setSmallIcon(android.R.drawable.ic_menu_directions)
            .setContentTitle("EVOLVENAV")
            .setContentText(instruction)
            .setStyle(Notification.BigTextStyle().bigText(instruction))
            .setCategory(Notification.CATEGORY_NAVIGATION)
            .setOnlyAlertOnce(true)
            .setAutoCancel(false)
            .setContentIntent(pendingIntent)
            .build()

        getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, notification)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        super.onNotificationRemoved(sbn)
        if (sbn.packageName == MAPS_PACKAGE) {
            getSystemService(NotificationManager::class.java).cancel(NOTIFICATION_ID)
        }
    }
}

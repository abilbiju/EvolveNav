package com.abilbiju.evolvenav

import android.Manifest
import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val channelId = MapsNotificationListener.CHANNEL_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createChannel()
        requestNotificationPermission()

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(36, 36, 36, 36)
        }
        val heading = TextView(this).apply {
            text = "EVOLENAV"
            textSize = 30f
            gravity = Gravity.CENTER
        }
        val description = TextView(this).apply {
            text = "\nGoogle Maps navigation bridge\n\n" +
                "1. Grant notification access below.\n" +
                "2. Allow EvolveNav notifications.\n" +
                "3. Enable EvolveNav in NoiseFit notification settings.\n" +
                "4. Start Google Maps navigation."
            textSize = 16f
            gravity = Gravity.CENTER
        }
        val accessButton = Button(this).apply {
            text = "Enable Notification Access"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }
        }
        val testButton = Button(this).apply {
            text = "Send Test Navigation"
            setOnClickListener { sendTestNotification() }
        }
        layout.addView(heading)
        layout.addView(description)
        layout.addView(accessButton)
        layout.addView(testButton)
        setContentView(layout)
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId, "Navigation Updates", NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "Google Maps turn-by-turn navigation" }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
        }
    }

    private fun sendTestNotification() {
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, channelId)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        val notification = builder
            .setSmallIcon(android.R.drawable.ic_menu_directions)
            .setContentTitle("EVOLENAV")
            .setContentText("LEFT TURN - 200 m")
            .setAutoCancel(false)
            .build()
        getSystemService(NotificationManager::class.java).notify(
            MapsNotificationListener.NOTIFICATION_ID, notification
        )
        Toast.makeText(this, "Test notification sent", Toast.LENGTH_SHORT).show()
    }
}

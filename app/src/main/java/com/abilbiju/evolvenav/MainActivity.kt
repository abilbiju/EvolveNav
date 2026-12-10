
package com.abilbiju.evolvenav

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private val channelId =
        MapsNotificationListener.CHANNEL_ID

    private val notificationId =
        MapsNotificationListener.NOTIFICATION_ID

    private val handler = Handler(Looper.getMainLooper())

    private var testAllRunning = false
    private var testIndex = 0

    private val testDirections = listOf(
        "Turn left in 200 m",
        "Turn right in 200 m",
        "Slight left in 300 m",
        "Slight right in 300 m",
        "Sharp left",
        "Sharp right",
        "Keep left",
        "Keep right",
        "Merge left",
        "Merge right",
        "Take the exit",
        "Enter the roundabout",
        "Exit the roundabout",
        "Head north",
        "Head south",
        "Head east",
        "Head west",
        "Continue straight",
        "You have arrived at your destination",
        "Destination on the left",
        "Destination on the right",
        "Make a U-turn when possible"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        createNotificationChannel()
        requestNotificationPermission()

        buildDashboard()
    }

    private fun buildDashboard() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(20), dp(16), dp(20))
        }

        val scrollView = ScrollView(this)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val heading = TextView(this).apply {
            text = "EvolveNav"
            textSize = 28f
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "Navigation Testing Dashboard"
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(20))
        }

        content.addView(heading)
        content.addView(subtitle)

        // Notification access button
        content.addView(createButton("Enable Notification Access") {
            startActivity(
                Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            )
        })

        // Test All button
        content.addView(createButton("▶ TEST ALL DIRECTIONS") {
            startTestAll()
        })

        // Stop test button
        content.addView(createButton("■ STOP TEST") {
            stopTestAll()
        })

        content.addView(createSectionTitle("Individual Direction Tests"))

        testDirections.forEachIndexed { index, direction ->

            val formatted = NavigationFormatter.format(direction)

            val buttonText =
                "${formatted.heading}\n$direction"

            content.addView(
                createButton(buttonText) {
                    stopTestAll()
                    sendTestNotification(direction)
                }
            )
        }

        content.addView(
            createButton("Clear Navigation Notification") {
                stopTestAll()

                val manager = getSystemService(
                    NotificationManager::class.java
                )

                manager.cancel(notificationId)
            }
        )

        scrollView.addView(content)
        root.addView(scrollView)

        setContentView(root)
    }

    private fun createSectionTitle(title: String): TextView {

        return TextView(this).apply {
            text = title
            textSize = 20f
            setPadding(0, dp(20), 0, dp(12))
        }
    }

    private fun createButton(
        text: String,
        action: () -> Unit
    ): Button {

        return Button(this).apply {
            this.text = text
            isAllCaps = false

            setPadding(
                dp(12),
                dp(10),
                dp(12),
                dp(10)
            )

            setOnClickListener {
                action()
            }

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(8)
            }
        }
    }

    private fun sendTestNotification(instruction: String) {

        val formatted = NavigationFormatter.format(instruction)

        val manager = getSystemService(
            NotificationManager::class.java
        )

        val notification = Notification.Builder(
            this,
            channelId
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
            .setOnlyAlertOnce(true)
            .setAutoCancel(false)
            .build()

        manager.notify(
            notificationId,
            notification
        )

        Toast.makeText(
            this,
            formatted.heading,
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun startTestAll() {

        if (testAllRunning) {
            Toast.makeText(
                this,
                "Test is already running",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        testAllRunning = true
        testIndex = 0

        Toast.makeText(
            this,
            "Starting navigation test",
            Toast.LENGTH_SHORT
        ).show()

        runNextTest()
    }

    private fun runNextTest() {

        if (!testAllRunning) return

        if (testIndex >= testDirections.size) {

            testAllRunning = false

            Toast.makeText(
                this,
                "All direction tests completed!",
                Toast.LENGTH_LONG
            ).show()

            return
        }

        val instruction = testDirections[testIndex]

        sendTestNotification(instruction)

        testIndex++

        handler.postDelayed(
            { runNextTest() },
            2500
        )
    }

    private fun stopTestAll() {

        testAllRunning = false
        handler.removeCallbacksAndMessages(null)

        Toast.makeText(
            this,
            "Navigation test stopped",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                channelId,
                "Navigation Updates",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "EvolveNav navigation test notifications"
                setShowBadge(false)
            }

            val manager = getSystemService(
                NotificationManager::class.java
            )

            manager.createNotificationChannel(channel)
        }
    }

    private fun requestNotificationPermission() {

        if (Build.VERSION.SDK_INT >= 33) {

            if (checkSelfPermission(
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    100
                )
            }
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    override fun onDestroy() {
        stopTestAll()
        super.onDestroy()
    }
}

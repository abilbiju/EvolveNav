
val formatted = NavigationFormatter.format(instruction)

val notification =
    Notification.Builder(this, CHANNEL_ID)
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

manager.notify(NOTIFICATION_ID, notification)

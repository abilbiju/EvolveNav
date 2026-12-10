package com.abilbiju.evolvenav

import android.app.Notification
import android.service.notification.StatusBarNotification

object NavigationFormatter {
    data class NavigationData(val text: String)

    fun extract(sbn: StatusBarNotification): NavigationData? {
        val extras = sbn.notification.extras
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty().trim()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty().trim()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty().trim()
        val lines = extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)
            ?.joinToString(" ") { it.toString() }.orEmpty().trim()

        val candidates = listOf(bigText, text, lines, listOf(title, text).filter { it.isNotBlank() }.distinct().joinToString(" "))
        val content = candidates.firstOrNull { it.isNotBlank() } ?: return null
        val navigationPattern = Regex(
            "(?i)\\b(head|turn|continue|keep|merge|u-turn|exit|roundabout|arrive|destination|straight|left|right)\\b|\\b\\d+(?:\\.\\d+)?\\s*(m|km|mi|ft)\\b"
        )
        if (!navigationPattern.containsMatchIn(content)) return null
        return NavigationData(content.replace(Regex("\\s+"), " ").trim())
    }
}

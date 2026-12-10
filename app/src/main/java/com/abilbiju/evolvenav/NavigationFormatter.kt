
package com.abilbiju.evolvenav

import android.app.Notification
import android.service.notification.StatusBarNotification

object NavigationFormatter {

    data class NavigationData(
        val title: String,
        val instruction: String
    )

    data class DisplayInstruction(
        val heading: String,
        val message: String
    )

    fun extract(sbn: StatusBarNotification): NavigationData? {
        val extras = sbn.notification.extras

        val title = extras.getCharSequence(
            Notification.EXTRA_TITLE
        )?.toString().orEmpty()

        val text = extras.getCharSequence(
            Notification.EXTRA_TEXT
        )?.toString().orEmpty()

        val bigText = extras.getCharSequence(
            Notification.EXTRA_BIG_TEXT
        )?.toString().orEmpty()

        val lines = extras.getCharSequenceArray(
            Notification.EXTRA_TEXT_LINES
        )?.joinToString(" ") { it.toString() }.orEmpty()

        val instruction = sequenceOf(
            bigText, text, lines, title
        ).map { it.trim() }
            .firstOrNull { it.isNotBlank() }
            ?: return null

        val pattern = Regex(
            """(?i)\b(head|turn|continue|keep|merge|u-turn|exit|roundabout|arrive|destination|straight|left|right)\b|\b\d+(?:\.\d+)?\s*(m|km|mi|ft)\b"""
        )

        val isNavigation =
            sbn.notification.category ==
                Notification.CATEGORY_NAVIGATION ||
            pattern.containsMatchIn(instruction)

        if (!isNavigation) return null

        return NavigationData(
            title = "Google Maps Navigation",
            instruction = instruction.replace(
                Regex("\\s+"), " "
            ).trim()
        )
    }

    fun format(raw: String): DisplayInstruction {

        val text = raw.trim()

        val compass = Regex(
            """(?i)\bhead\s+(north|south|east|west)\b"""
        ).find(text)

        if (compass != null) {
            val direction = compass.groupValues[1]
                .uppercase()

            return DisplayInstruction(
                heading = "HEADING: $direction",
                message = "HEAD $direction"
            )
        }

        val turn = Regex(
            """(?i)\b(left|right|straight|u-turn)\b"""
        ).find(text)

        if (turn != null) {
            val direction = turn.groupValues[1]
                .uppercase()

            val arrow = when (direction) {
                "LEFT" -> "←"
                "RIGHT" -> "→"
                "STRAIGHT" -> "↑"
                "U-TURN" -> "↶"
                else -> ""
            }

            return DisplayInstruction(
                heading = "$arrow $direction",
                message = text.uppercase()
            )
        }

        return DisplayInstruction(
            heading = "NAVIGATION",
            message = text.uppercase()
        )
    }
}

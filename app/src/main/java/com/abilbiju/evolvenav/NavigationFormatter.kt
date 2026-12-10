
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
            bigText,
            text,
            lines,
            title
        )
            .map { it.trim() }
            .firstOrNull { it.isNotBlank() }
            ?: return null

        val navigationPattern = Regex(
            """\b(head|turn|slight|sharp|keep|merge|continue|straight|left|right|u-turn|exit|roundabout|arrive|destination|north|south|east|west)\b|\b\d+(?:\.\d+)?\s*(m|km|mi|ft)\b""",
            RegexOption.IGNORE_CASE
        )

        val isNavigation =
            sbn.notification.category == Notification.CATEGORY_NAVIGATION ||
            navigationPattern.containsMatchIn(instruction)

        if (!isNavigation) return null

        return NavigationData(
            title = "Google Maps Navigation",
            instruction = instruction
                .replace(Regex("\\s+"), " ")
                .trim()
        )
    }

    fun format(raw: String): DisplayInstruction {

        val text = raw.trim()
        val lower = text.lowercase()

        // Compass directions
        val compass = Regex(
            """\bhead\s+(north|south|east|west)\b""",
            RegexOption.IGNORE_CASE
        ).find(text)

        if (compass != null) {

            val direction = compass.groupValues[1].uppercase()

            val arrow = when (direction) {
                "NORTH" -> "↑"
                "SOUTH" -> "↓"
                "EAST" -> "→"
                "WEST" -> "←"
                else -> ""
            }

            return DisplayInstruction(
                heading = "$arrow HEADING $direction",
                message = text.uppercase()
            )
        }

        // Destination on left or right
        if (lower.contains("destination on the left") ||
            lower.contains("destination on left")) {

            return DisplayInstruction(
                heading = "← DESTINATION",
                message = text.uppercase()
            )
        }

        if (lower.contains("destination on the right") ||
            lower.contains("destination on right")) {

            return DisplayInstruction(
                heading = "→ DESTINATION",
                message = text.uppercase()
            )
        }

        // Arrival
        if (lower.contains("arrive") ||
            lower.contains("you have reached") ||
            lower.contains("destination reached")) {

            return DisplayInstruction(
                heading = "🏁 ARRIVED",
                message = text.uppercase()
            )
        }

        // U-turn
        if (lower.contains("u-turn")) {

            return DisplayInstruction(
                heading = "↶ U-TURN",
                message = text.uppercase()
            )
        }

        // Roundabout
        if (lower.contains("roundabout")) {

            val heading = when {
                lower.contains("enter") -> "⟳ ENTER ROUNDABOUT"
                lower.contains("exit") -> "↗ EXIT ROUNDABOUT"
                else -> "⟳ ROUNDABOUT"
            }

            return DisplayInstruction(
                heading = heading,
                message = text.uppercase()
            )
        }

        // Sharp turns
        if (lower.contains("sharp left")) {
            return DisplayInstruction(
                heading = "↰ SHARP LEFT",
                message = text.uppercase()
            )
        }

        if (lower.contains("sharp right")) {
            return DisplayInstruction(
                heading = "↱ SHARP RIGHT",
                message = text.uppercase()
            )
        }

        // Slight turns
        if (lower.contains("slight left")) {
            return DisplayInstruction(
                heading = "↖ SLIGHT LEFT",
                message = text.uppercase()
            )
        }

        if (lower.contains("slight right")) {
            return DisplayInstruction(
                heading = "↗ SLIGHT RIGHT",
                message = text.uppercase()
            )
        }

        // Keep left/right
        if (lower.contains("keep left")) {
            return DisplayInstruction(
                heading = "⬅ KEEP LEFT",
                message = text.uppercase()
            )
        }

        if (lower.contains("keep right")) {
            return DisplayInstruction(
                heading = "➡ KEEP RIGHT",
                message = text.uppercase()
            )
        }

        // Merge left/right
        if (lower.contains("merge left")) {
            return DisplayInstruction(
                heading = "↖ MERGE LEFT",
                message = text.uppercase()
            )
        }

        if (lower.contains("merge right")) {
            return DisplayInstruction(
                heading = "↗ MERGE RIGHT",
                message = text.uppercase()
            )
        }

        // Exit
        if (lower.contains("take exit") ||
            lower.contains("take the exit")) {

            return DisplayInstruction(
                heading = "↗ TAKE EXIT",
                message = text.uppercase()
            )
        }

        // Straight / continue
        if (lower.contains("straight") ||
            lower.startsWith("continue")) {

            return DisplayInstruction(
                heading = "↑ STRAIGHT",
                message = text.uppercase()
            )
        }

        // Regular left/right turns
        if (Regex("""\bleft\b""").containsMatchIn(lower)) {
            return DisplayInstruction(
                heading = "← TURN LEFT",
                message = text.uppercase()
            )
        }

        if (Regex("""\bright\b""").containsMatchIn(lower)) {
            return DisplayInstruction(
                heading = "→ TURN RIGHT",
                message = text.uppercase()
            )
        }

        return DisplayInstruction(
            heading = "NAVIGATION",
            message = text.uppercase()
        )
    }
}

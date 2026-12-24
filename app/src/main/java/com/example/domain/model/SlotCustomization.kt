package com.example.domain.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Strictly limits custom clone slot labels to max 5 alphanumeric characters/numbers.
 * Only changes the slot/shortcut label and badge—never modifies third-party APK internals.
 */
object SlotNameValidator {
    const val MAX_LENGTH = 5

    fun sanitize(raw: String): String {
        return raw.filter { it.isLetterOrDigit() }.take(MAX_LENGTH)
    }

    fun isValid(name: String): Boolean {
        return name.isNotEmpty() && name.length <= MAX_LENGTH && name.all { it.isLetterOrDigit() }
    }
}

enum class SlotBadgeIcon(val label: String, val icon: ImageVector) {
    BUSINESS("Work", Icons.Rounded.BusinessCenter),
    STORE("Shop", Icons.Rounded.Storefront),
    CHAT("Chat", Icons.Rounded.Chat),
    STAR("VIP", Icons.Rounded.Star),
    SHIELD("Safe", Icons.Rounded.Shield),
    BOLT("Fast", Icons.Rounded.Bolt),
    HOME("Home", Icons.Rounded.Home),
    CROWN("Pro", Icons.Rounded.WorkspacePremium);

    companion object {
        fun fromName(name: String?): SlotBadgeIcon =
            entries.firstOrNull { it.name == name } ?: BUSINESS
    }
}

enum class SlotBadgeColor(val label: String, val color: Color, val argb: Int) {
    BLUE("Blue", Color(0xFF2563EB), 0xFF2563EB.toInt()),
    NAVY("Navy", Color(0xFF0A192F), 0xFF0A192F.toInt()),
    EMERALD("Green", Color(0xFF059669), 0xFF059669.toInt()),
    AMBER("Amber", Color(0xFFD97706), 0xFFD97706.toInt()),
    VIOLET("Violet", Color(0xFF7C3AED), 0xFF7C3AED.toInt()),
    CORAL("Coral", Color(0xFFDC2626), 0xFFDC2626.toInt());

    companion object {
        fun fromName(name: String?): SlotBadgeColor =
            entries.firstOrNull { it.name == name } ?: BLUE
    }
}

package com.example.data.shortcuts

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.example.MainActivity
import com.example.data.local.BusinessAccountEntity
import com.example.domain.model.SlotBadgeColor

/**
 * Pins a real Android home-screen shortcut with the user's custom 5-char label
 * and a colored corner badge overlaid on the app icon—without modifying any APK.
 */
object ShortcutHelper {

    const val EXTRA_SLOT_ID = "extra_slot_id"

    fun pinSlotShortcut(
        context: Context,
        account: BusinessAccountEntity,
        appIconDrawable: Drawable?
    ): Result<String> {
        if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context)) {
            return Result.failure(
                IllegalStateException("Home-screen shortcut pinning is not supported by this launcher.")
            )
        }

        val badgeColor = SlotBadgeColor.fromName(account.badgeColor)
        val composedBitmap = buildBadgedBitmap(appIconDrawable, account.label, badgeColor.argb)

        val directIntent = if (account.isolationMethod == "PERSONAL_PROFILE") {
            try {
                context.packageManager.getLaunchIntentForPackage(account.packageName)?.apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                }
            } catch (_: Exception) {
                null
            }
        } else {
            null
        }

        val launchIntent = directIntent ?: Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            putExtra(EXTRA_SLOT_ID, account.id)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val shortcut = ShortcutInfoCompat.Builder(context, "slot_${account.id}")
            .setShortLabel(account.label.take(5).ifBlank { "SLOT" })
            .setLongLabel("${account.label} • ${account.appName}")
            .setIcon(IconCompat.createWithBitmap(composedBitmap))
            .setIntent(launchIntent)
            .build()

        return try {
            ShortcutManagerCompat.requestPinShortcut(context, shortcut, null)
            Result.success("Shortcut \"${account.label}\" requested on your home screen.")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun buildBadgedBitmap(
        drawable: Drawable?,
        label: String,
        badgeArgb: Int
    ): Bitmap {
        val size = 192
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Draw base app icon with rounded backdrop if missing
        if (drawable != null) {
            drawable.setBounds(10, 10, size - 10, size - 10)
            drawable.draw(canvas)
        } else {
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0A192F") }
            canvas.drawRoundRect(RectF(8f, 8f, size - 8f, size - 8f), 42f, 42f, bgPaint)
            val initialPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 68f
                typeface = Typeface.DEFAULT_BOLD
                textAlign = Paint.Align.CENTER
            }
            val textY = size / 2f - (initialPaint.descent() + initialPaint.ascent()) / 2f
            canvas.drawText(label.take(2).uppercase(), size / 2f, textY, initialPaint)
        }

        // Draw crisp colored corner badge with white ring
        val badgeRadius = 40f
        val cx = size - badgeRadius - 6f
        val cy = size - badgeRadius - 6f

        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawCircle(cx, cy, badgeRadius + 6f, ringPaint)

        val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = badgeArgb }
        canvas.drawCircle(cx, cy, badgeRadius, circlePaint)

        val tagText = label.take(3).uppercase().ifBlank { "2" }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = if (tagText.length >= 3) 26f else 34f
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.CENTER
        }
        val y = cy - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText(tagText, cx, y, textPaint)

        return bitmap
    }
}

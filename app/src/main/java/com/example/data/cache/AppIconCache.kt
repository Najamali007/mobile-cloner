package com.example.data.cache

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Thread-safe in-memory cache converting Android Drawables into compact ImageBitmaps
 * off the main thread so LazyColumn scrolling stays lag-free at 60/120fps.
 */
object AppIconCache {
    private const val MAX_ENTRIES = 180
    private const val ICON_PX = 96

    private val cache = LruCache<String, ImageBitmap>(MAX_ENTRIES)

    fun get(packageName: String): ImageBitmap? = cache.get(packageName)

    fun putIfAbsent(packageName: String, drawable: Drawable?): ImageBitmap? {
        if (packageName.isBlank()) return null
        cache.get(packageName)?.let { return it }
        if (drawable == null) return null
        val converted = drawableToCompactBitmap(drawable) ?: return null
        cache.put(packageName, converted)
        return converted
    }

    suspend fun getOrLoad(packageName: String, drawable: Drawable?): ImageBitmap? {
        cache.get(packageName)?.let { return it }
        if (drawable == null) return null
        return withContext(Dispatchers.Default) {
            putIfAbsent(packageName, drawable)
        }
    }

    fun clear() {
        cache.evictAll()
    }

    private fun drawableToCompactBitmap(drawable: Drawable): ImageBitmap? {
        return try {
            val bitmap = if (drawable is BitmapDrawable && drawable.bitmap != null) {
                val src = drawable.bitmap
                if (src.width > ICON_PX || src.height > ICON_PX) {
                    Bitmap.createScaledBitmap(src, ICON_PX, ICON_PX, true)
                } else {
                    src
                }
            } else {
                val w = drawable.intrinsicWidth.takeIf { it in 1..ICON_PX } ?: ICON_PX
                val h = drawable.intrinsicHeight.takeIf { it in 1..ICON_PX } ?: ICON_PX
                val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(out)
                drawable.setBounds(0, 0, canvas.width, canvas.height)
                drawable.draw(canvas)
                out
            }
            bitmap.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }
}

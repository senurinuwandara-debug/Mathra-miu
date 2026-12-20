package com.mathra.keyboard

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File

/**
 * Memory-safe bounded LRU cache for custom theme background photos.
 * Downsamples large photos with RGB_565 to cut RAM usage up to 4x on 2-4GB RAM devices,
 * preventing OOM crashes and janky frame drops inside InputMethodService.
 */
object KeyboardBitmapCache {

    private const val MAX_CACHE_BYTES = 8 * 1024 * 1024 // 8 MB ceiling

    private val cache = object : LruCache<String, ImageBitmap>(MAX_CACHE_BYTES) {
        override fun sizeOf(key: String, value: ImageBitmap): Int {
            return (value.width * value.height * 2).coerceAtLeast(1) // RGB_565 bytes
        }
    }

    fun loadBackground(path: String?, maxWidthPx: Int = 960, maxHeightPx: Int = 540): ImageBitmap? {
        if (path.isNullOrBlank()) return null
        val key = "${path}_${maxWidthPx}x$maxHeightPx"
        cache.get(key)?.let { return it }

        return runCatching {
            val file = File(path)
            if (!file.exists() || !file.isFile || file.canonicalPath.contains("..")) {
                return@runCatching null
            }
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null

            var sampleSize = 1
            while (bounds.outWidth / sampleSize > maxWidthPx || bounds.outHeight / sampleSize > maxHeightPx) {
                sampleSize *= 2
            }
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.RGB_565
                inDither = true
            }
            val decoded = BitmapFactory.decodeFile(file.absolutePath, opts) ?: return@runCatching null
            val imageBitmap = decoded.asImageBitmap()
            cache.put(key, imageBitmap)
            imageBitmap
        }.getOrNull()
    }

    fun clear() {
        cache.evictAll()
    }
}

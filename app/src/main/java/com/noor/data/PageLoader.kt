package com.noor.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import java.io.IOException
import java.util.Locale

object PageLoader {
    private val cacheSizeKb: Int = (Runtime.getRuntime().maxMemory() / 1024L / 8L)
        .toInt()
        .coerceIn(8 * 1024, 48 * 1024)

    private val bitmapCache = object : LruCache<Int, Bitmap>(cacheSizeKb) {
        override fun sizeOf(key: Int, value: Bitmap): Int {
            return (value.byteCount / 1024).coerceAtLeast(1)
        }
    }

    /**
     * Trims empty white outer margins on pages 1 and 2 ONLY
     * so their ornate frames sit perfectly centered on screen.
     * Recycles the source bitmap when a new cropped bitmap is returned.
     */
    private fun trimOpeningPageMargins(src: Bitmap): Bitmap {
        val w = src.width
        val h = src.height
        var minX = w
        var maxX = 0
        var minY = h
        var maxY = 0
        val row = IntArray(w)
        val step = 2
        for (y in 0 until h step step) {
            src.getPixels(row, 0, w, 0, y, w, 1)
            for (x in 0 until w step step) {
                val px = row[x]
                val a = (px ushr 24) and 0xFF
                val r = (px ushr 16) and 0xFF
                val g = (px ushr 8) and 0xFF
                val b = px and 0xFF
                val isInk = a > 25 && (r < 245 || g < 245 || b < 245)
                if (isInk) {
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }
        if (minX >= maxX || minY >= maxY) return src
        val pad = (w * 0.02f).toInt()
        val left = (minX - pad).coerceAtLeast(0)
        val top = (minY - pad).coerceAtLeast(0)
        val right = (maxX + pad).coerceAtMost(w - 1)
        val bottom = (maxY + pad).coerceAtMost(h - 1)
        val cropW = right - left + 1
        val cropH = bottom - top + 1
        if (cropW == w && cropH == h) return src
        val cropped = Bitmap.createBitmap(src, left, top, cropW, cropH)
        if (cropped !== src) {
            src.recycle()
        }
        return cropped
    }

    fun loadPageBitmap(context: Context, page: Int, trimOpeningMargins: Boolean = false): Bitmap? {
        if (page !in 1..QuranData.TOTAL_PAGES) return null
        bitmapCache.get(page)?.let { return it }

        val padded = String.format(Locale.US, "%03d", page)
        val assetPath = "pages/page$padded.webp"
        val decoded: Bitmap? = try {
            context.assets.open(assetPath).use { BitmapFactory.decodeStream(it) }
        } catch (_: IOException) {
            null
        }

        val finalBitmap = decoded?.let {
            if (trimOpeningMargins && (page == 1 || page == 2)) {
                trimOpeningPageMargins(it)
            } else {
                it
            }
        }

        if (finalBitmap != null) {
            bitmapCache.put(page, finalBitmap)
        }
        return finalBitmap
    }
}

package com.noor.data

import android.content.Context
import java.io.IOException

enum class BoundaryType {
    NONE,
    RUB,
    HIZB,
    JUZ
}

data class PageDivision(
    val page: Int,
    val startRub: Int,
    val endRub: Int,
    val completedRub: Int
) {
    val juzNumber: Int
        get() = (((startRub - 1) / 8) + 1).coerceIn(1, 30)

    val hizbNumber: Int
        get() = (((startRub - 1) / 4) + 1).coerceIn(1, 60)

    val rubInJuz: Int
        get() = (((startRub - 1) % 8) + 1).coerceIn(1, 8)

    val boundaryType: BoundaryType
        get() = when {
            completedRub <= 0 -> BoundaryType.NONE
            completedRub % 8 == 0 -> BoundaryType.JUZ
            completedRub % 4 == 0 -> BoundaryType.HIZB
            else -> BoundaryType.RUB
        }
}

object QuranDivisions {
    private const val DIVISIONS_ASSET_NAME = "divisions.txt"

    @Volatile
    private var cached: Array<PageDivision?>? = null

    fun ensureLoaded(context: Context) {
        if (cached != null) return
        synchronized(this) {
            if (cached != null) return
            val map = arrayOfNulls<PageDivision>(QuranData.TOTAL_PAGES + 1)
            try {
                context.assets.open(DIVISIONS_ASSET_NAME).bufferedReader(Charsets.UTF_8).useLines { lines ->
                    lines.forEach { line ->
                        val parts = line.split('|')
                        if (parts.size < 4) return@forEach
                        val page = parts[0].toIntOrNull()?.takeIf { it in 1..QuranData.TOTAL_PAGES } ?: return@forEach
                        val startRub = parts[1].toIntOrNull()?.coerceIn(1, 240) ?: 1
                        val endRub = parts[2].toIntOrNull()?.coerceIn(1, 240) ?: startRub
                        val completedRub = parts[3].toIntOrNull()?.coerceIn(0, 240) ?: 0
                        map[page] = PageDivision(
                            page = page,
                            startRub = startRub,
                            endRub = endRub,
                            completedRub = completedRub
                        )
                    }
                }
            } catch (_: IOException) {
                // Keep fallback calculation if asset is missing
            }
            cached = map
        }
    }

    fun forPage(context: Context, page: Int): PageDivision {
        val safePage = page.coerceIn(1, QuranData.TOTAL_PAGES)
        ensureLoaded(context)
        cached?.getOrNull(safePage)?.let { return it }

        // Safety fallback based on juzList boundaries if divisions.txt is unavailable
        val juz = QuranData.juzForPage(safePage)
        val nextJuzStart = QuranData.juzList.getOrNull(juz.number)?.startPage ?: (QuranData.TOTAL_PAGES + 1)
        val juzLength = (nextJuzStart - juz.startPage).coerceAtLeast(1)
        val rubOffset = (((safePage - juz.startPage) * 8) / juzLength).coerceIn(0, 7)
        val estimatedRub = ((juz.number - 1) * 8 + rubOffset + 1).coerceIn(1, 240)
        return PageDivision(
            page = safePage,
            startRub = estimatedRub,
            endRub = estimatedRub,
            completedRub = 0
        )
    }
}

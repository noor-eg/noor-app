package com.noor.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.IOException

data class SearchHit(
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val text: String,
    val page: Int
)

private data class IndexedAyah(
    val hit: SearchHit,
    val normalizedText: String
)

object QuranSearch {
    private const val TEXT_ASSET_NAME = "quran_simple.txt"

    private val tashkeelRegex = Regex("[\u0610-\u061A\u064B-\u065F\u0670\u06D6-\u06ED]")
    private val indexMutex = Mutex()

    @Volatile
    private var cachedEntries: List<IndexedAyah>? = null

    fun normalizeDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '٠'..'٩' -> sb.append('0' + (ch - '٠'))
                in '۰'..'۹' -> sb.append('0' + (ch - '۰'))
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun normalizeArabic(input: String): String {
        return input
            .replace(tashkeelRegex, "")
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ٱ', 'ا')
            .replace('ة', 'ه')
            .replace('ى', 'ي')
            .replace('ؤ', 'و')
            .replace('ئ', 'ي')
            .replace("ـ", "")
            .trim()
    }

    private suspend fun loadEntries(context: Context): List<IndexedAyah> = withContext(Dispatchers.IO) {
        cachedEntries?.let { return@withContext it }

        indexMutex.withLock {
            cachedEntries?.let { return@withLock it }

            val lines = try {
                context.assets.open(TEXT_ASSET_NAME).bufferedReader(Charsets.UTF_8).use { it.readLines() }
            } catch (_: IOException) {
                emptyList()
            }

            val parsed = ArrayList<IndexedAyah>(lines.size.coerceAtMost(6300))
            for (line in lines) {
                val parts = line.split('|', limit = 4)
                if (parts.size < 4) continue
                val surah = parts[0].toIntOrNull()?.takeIf { it in 1..114 } ?: continue
                val ayah = parts[1].toIntOrNull()?.takeIf { it > 0 } ?: continue
                val page = parts[2].toIntOrNull()?.takeIf { it in 1..QuranData.TOTAL_PAGES }
                    ?: QuranData.surahs.getOrNull(surah - 1)?.startPage
                    ?: 1
                val text = parts[3]
                if (text.isBlank()) continue
                val name = QuranData.surahs.getOrNull(surah - 1)?.name ?: "سورة $surah"
                parsed.add(
                    IndexedAyah(
                        hit = SearchHit(surah, name, ayah, text, page),
                        normalizedText = normalizeArabic(text)
                    )
                )
            }
            if (parsed.isNotEmpty()) {
                cachedEntries = parsed
            }
            parsed
        }
    }

    suspend fun searchWords(context: Context, query: String, maxResults: Int = 50): List<SearchHit> {
        val normQuery = normalizeArabic(query)
        if (normQuery.length < 2) return emptyList()
        val entries = loadEntries(context)
        if (entries.isEmpty()) return emptyList()
        return withContext(Dispatchers.Default) {
            val out = ArrayList<SearchHit>(maxResults.coerceAtMost(64))
            for (entry in entries) {
                if (entry.normalizedText.contains(normQuery)) {
                    out.add(entry.hit)
                    if (out.size >= maxResults) break
                }
            }
            out
        }
    }
}

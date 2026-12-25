package com.noor.data

import android.content.Context

class QuranPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("noor_prefs", Context.MODE_PRIVATE)

    var lastPage: Int
        get() = prefs.getInt(KEY_LAST_PAGE, 1).coerceIn(1, QuranData.TOTAL_PAGES)
        set(value) = prefs.edit().putInt(KEY_LAST_PAGE, value.coerceIn(1, QuranData.TOTAL_PAGES)).apply()

    var hasSeenWelcome: Boolean
        get() = prefs.getBoolean(KEY_HAS_SEEN_WELCOME, false)
        set(value) = prefs.edit().putBoolean(KEY_HAS_SEEN_WELCOME, value).apply()

    var hasSeenReaderGuide: Boolean
        get() = prefs.getBoolean(KEY_HAS_SEEN_READER_GUIDE, false)
        set(value) = prefs.edit().putBoolean(KEY_HAS_SEEN_READER_GUIDE, value).apply()

    fun getBookmarks(): Set<Int> {
        val raw = prefs.getStringSet(KEY_BOOKMARKS, emptySet()).orEmpty()
        return raw.mapNotNull { it.toIntOrNull() }.filter { it in 1..QuranData.TOTAL_PAGES }.toSortedSet()
    }

    fun toggleBookmark(page: Int): Set<Int> {
        val updated = getBookmarks().toMutableSet()
        if (!updated.add(page)) {
            updated.remove(page)
        }
        prefs.edit().putStringSet(KEY_BOOKMARKS, updated.map { it.toString() }.toSet()).apply()
        return updated.toSortedSet()
    }

    private companion object {
        const val KEY_LAST_PAGE = "last_page"
        const val KEY_BOOKMARKS = "bookmarks"
        const val KEY_HAS_SEEN_WELCOME = "has_seen_welcome"
        const val KEY_HAS_SEEN_READER_GUIDE = "has_seen_reader_guide"
    }
}

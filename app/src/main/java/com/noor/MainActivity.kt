package com.noor

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.noor.data.QuranPrefs
import com.noor.ui.HomeScreen
import com.noor.ui.ReaderScreen
import com.noor.ui.ResumeDialog
import com.noor.ui.SplashScreen
import com.noor.ui.WelcomeDialog
import com.noor.ui.theme.NoorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        val prefs = QuranPrefs(applicationContext)

        setContent {
            var showSplash by rememberSaveable { mutableStateOf(true) }
            var lastPage by remember { mutableIntStateOf(prefs.lastPage) }
            var bookmarks by remember { mutableStateOf(prefs.getBookmarks()) }
            var activePage by rememberSaveable { mutableStateOf<Int?>(null) }
            var showWelcome by remember { mutableStateOf(!prefs.hasSeenWelcome) }
            var showResume by rememberSaveable { mutableStateOf(prefs.hasSeenWelcome) }
            var showReaderGuide by remember { mutableStateOf(!prefs.hasSeenReaderGuide) }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                NoorTheme {
                    Crossfade(targetState = showSplash, label = "splash_transition") { isSplash ->
                        if (isSplash) {
                            SplashScreen(
                                durationMillis = 2000L,
                                onFinished = { showSplash = false }
                            )
                        } else {
                            val page = activePage
                            if (page == null) {
                                HomeScreen(
                                    lastPage = lastPage,
                                    bookmarks = bookmarks,
                                    onOpenPage = { target -> activePage = target },
                                    onRemoveBookmark = { target -> bookmarks = prefs.toggleBookmark(target) }
                                )
                            } else {
                                BackHandler { activePage = null }
                                ReaderScreen(
                                    initialPage = page,
                                    bookmarks = bookmarks,
                                    showGuide = showReaderGuide,
                                    onDismissGuide = {
                                        prefs.hasSeenReaderGuide = true
                                        showReaderGuide = false
                                    },
                                    onPageChanged = { newPage ->
                                        lastPage = newPage
                                        prefs.lastPage = newPage
                                    },
                                    onToggleBookmark = { target -> bookmarks = prefs.toggleBookmark(target) },
                                    onBack = { activePage = null }
                                )
                            }

                            if (showWelcome) {
                                WelcomeDialog(
                                    onStart = {
                                        prefs.hasSeenWelcome = true
                                        showWelcome = false
                                    }
                                )
                            } else if (showResume) {
                                ResumeDialog(
                                    lastPage = lastPage,
                                    onGo = {
                                        showResume = false
                                        activePage = lastPage
                                    },
                                    onDismiss = {
                                        showResume = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

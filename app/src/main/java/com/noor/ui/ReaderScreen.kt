package com.noor.ui

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noor.R
import com.noor.data.PageLoader
import com.noor.data.QuranData
import com.noor.ui.theme.NoorColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ReaderScreen(
    initialPage: Int,
    bookmarks: Set<Int>,
    onPageChanged: (Int) -> Unit,
    onToggleBookmark: (Int) -> Unit,
    onBack: () -> Unit
) {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    val safeInitialIndex = (initialPage - 1).coerceIn(0, QuranData.TOTAL_PAGES - 1)
    val pagerState = rememberPagerState(
        initialPage = safeInitialIndex,
        pageCount = { QuranData.TOTAL_PAGES }
    )
    val scope = rememberCoroutineScope()
    var showOverlay by remember { mutableStateOf(false) }

    LaunchedEffect(initialPage) {
        if (pagerState.currentPage != safeInitialIndex) {
            pagerState.scrollToPage(safeInitialIndex)
        }
    }

    val currentPage = pagerState.currentPage + 1
    val settledPage = pagerState.settledPage + 1
    val currentSurah = QuranData.surahForPage(currentPage)
    val currentJuz = QuranData.juzForPage(currentPage)
    val isBookmarked = currentPage in bookmarks

    var isDraggingSlider by remember { mutableStateOf(false) }
    var sliderPage by remember { mutableFloatStateOf(currentPage.toFloat()) }

    LaunchedEffect(currentPage, isDraggingSlider) {
        if (!isDraggingSlider) {
            sliderPage = currentPage.toFloat()
        }
    }

    // Persist last read page only when swiping settles
    LaunchedEffect(settledPage) { onPageChanged(settledPage) }

    val barBg = Color(0xDD000000)
    val displaySliderPage = sliderPage.toInt().coerceIn(1, QuranData.TOTAL_PAGES)

    // Always dark invert filter for comfortable night reading
    val nightFilter = remember {
        ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    -1f, 0f, 0f, 0f, 255f,
                    0f, -1f, 0f, 0f, 255f,
                    0f, 0f, -1f, 0f, 255f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { showOverlay = !showOverlay }
        ) { index ->
            QuranPageContent(
                pageNumber = index + 1,
                colorFilter = nightFilter
            )
        }

        // Top overlay bar
        AnimatedVisibility(
            visible = showOverlay,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(barBg)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { /* Consume taps on bar */ }
                    .statusBarsPadding()
                    .height(56.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "رجوع",
                        tint = Color.White
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "سورة ${currentSurah.name}",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${currentJuz.name} • صفحة $currentPage",
                        color = Color(0xFFCCCCCC),
                        fontSize = 12.sp
                    )
                }
                IconButton(onClick = { onToggleBookmark(currentPage) }) {
                    Icon(
                        painter = painterResource(
                            id = if (isBookmarked) R.drawable.ic_star_filled else R.drawable.ic_star_outline
                        ),
                        contentDescription = if (isBookmarked) "إزالة العلامة المرجعية" else "إضافة علامة مرجعية",
                        tint = if (isBookmarked) NoorColors.Gold else Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // Bottom overlay bar
        AnimatedVisibility(
            visible = showOverlay,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(barBg)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { /* Consume taps on bar */ }
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "صفحة $displaySliderPage", color = Color.White, fontSize = 13.sp)
                    Text(text = "${QuranData.TOTAL_PAGES}", color = Color(0xFFCCCCCC), fontSize = 13.sp)
                }
                Slider(
                    value = sliderPage,
                    onValueChange = { value ->
                        isDraggingSlider = true
                        sliderPage = value
                    },
                    onValueChangeFinished = {
                        val target = (sliderPage.toInt() - 1).coerceIn(0, QuranData.TOTAL_PAGES - 1)
                        isDraggingSlider = false
                        scope.launch { pagerState.scrollToPage(target) }
                    },
                    valueRange = 1f..QuranData.TOTAL_PAGES.toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = NoorColors.Gold,
                        activeTrackColor = NoorColors.Gold
                    )
                )
            }
        }
    }
}

@Composable
private fun QuranPageContent(
    pageNumber: Int,
    colorFilter: ColorFilter
) {
    val context = LocalContext.current
    var bitmap by remember(pageNumber) { mutableStateOf<Bitmap?>(null) }
    var loading by remember(pageNumber) { mutableStateOf(true) }
    var retryKey by remember(pageNumber) { mutableIntStateOf(0) }
    val isOpeningPage = pageNumber == 1 || pageNumber == 2

    LaunchedEffect(pageNumber, retryKey) {
        loading = true
        bitmap = withContext(Dispatchers.IO) {
            PageLoader.loadPageBitmap(context, pageNumber, trimOpeningMargins = isOpeningPage)
        }
        loading = false
    }

    val loaded = bitmap
    if (loaded != null) {
        if (isOpeningPage) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    bitmap = loaded.asImageBitmap(),
                    contentDescription = "صفحة $pageNumber",
                    contentScale = ContentScale.Fit,
                    alignment = Alignment.Center,
                    colorFilter = colorFilter,
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            Image(
                bitmap = loaded.asImageBitmap(),
                contentDescription = "صفحة $pageNumber",
                contentScale = ContentScale.Fit,
                alignment = Alignment.Center,
                colorFilter = colorFilter,
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            )
        }
    } else if (loading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = NoorColors.Gold)
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "تعذّر تحميل صفحة $pageNumber",
                color = Color(0xFFE0E0E0),
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = { retryKey++ }) {
                Text(text = "إعادة المحاولة")
            }
        }
    }
}

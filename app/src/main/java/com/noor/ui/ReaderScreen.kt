package com.noor.ui

import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noor.R
import com.noor.data.BoundaryType
import com.noor.data.PageLoader
import com.noor.data.QuranData
import com.noor.data.QuranDivisions
import com.noor.ui.theme.NoorColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ReaderScreen(
    initialPage: Int,
    bookmarks: Set<Int>,
    showGuide: Boolean,
    onDismissGuide: () -> Unit,
    onPageChanged: (Int) -> Unit,
    onToggleBookmark: (Int) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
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
    var isCurrentPageZoomed by remember { mutableStateOf(false) }
    var previousSettledPage by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(initialPage) {
        if (pagerState.currentPage != safeInitialIndex) {
            pagerState.scrollToPage(safeInitialIndex)
        }
    }

    val currentPage = pagerState.currentPage + 1
    val settledPage = pagerState.settledPage + 1
    val currentSurah = QuranData.surahForPage(currentPage)
    val currentJuz = QuranData.juzForPage(currentPage)
    val currentDivision = remember(context, currentPage) {
        QuranDivisions.forPage(context, currentPage)
    }
    val isBookmarked = currentPage in bookmarks

    var isDraggingSlider by remember { mutableStateOf(false) }
    var sliderPage by remember { mutableFloatStateOf(currentPage.toFloat()) }

    LaunchedEffect(currentPage, isDraggingSlider) {
        if (!isDraggingSlider) {
            sliderPage = currentPage.toFloat()
        }
    }

    // Persist last read page and trigger gentle vibration when reaching a Rub/Hizb/Juz end
    LaunchedEffect(settledPage) {
        onPageChanged(settledPage)
        val prev = previousSettledPage
        if (prev != null && settledPage == prev + 1) {
            val boundary = QuranDivisions.forPage(context, settledPage).boundaryType
            if (boundary != BoundaryType.NONE) {
                performBoundaryVibration(context, boundary)
            }
        }
        previousSettledPage = settledPage
    }

    val barBg = Color(0xDD000000)
    val displaySliderPage = sliderPage.toInt().coerceIn(1, QuranData.TOTAL_PAGES)
    val progressPercent = ((displaySliderPage.toFloat() / QuranData.TOTAL_PAGES.toFloat()) * 100f)
        .toInt()
        .coerceIn(0, 100)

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
            userScrollEnabled = !isCurrentPageZoomed,
            modifier = Modifier.fillMaxSize()
        ) { index ->
            val isCurrent = index == pagerState.currentPage
            QuranPageContent(
                pageNumber = index + 1,
                isCurrentPage = isCurrent,
                colorFilter = nightFilter,
                onTap = { showOverlay = !showOverlay },
                onZoomChanged = { zoomed ->
                    if (isCurrent) {
                        isCurrentPageZoomed = zoomed
                    }
                }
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
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${currentJuz.name} • الحزب ${currentDivision.hizbNumber} • الربع ${currentDivision.rubInJuz}",
                        color = Color(0xFFCCCCCC),
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "صفحة $displaySliderPage",
                        color = Color.White,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "$progressPercent%",
                        color = NoorColors.Gold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${QuranData.TOTAL_PAGES}",
                        color = Color(0xFFCCCCCC),
                        fontSize = 13.sp
                    )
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

        if (showGuide) {
            ReaderGuideDialog(onDismiss = onDismissGuide)
        }
    }
}

@Composable
private fun QuranPageContent(
    pageNumber: Int,
    isCurrentPage: Boolean,
    colorFilter: ColorFilter,
    onTap: () -> Unit,
    onZoomChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current
    var bitmap by remember(pageNumber) { mutableStateOf<Bitmap?>(null) }
    var loading by remember(pageNumber) { mutableStateOf(true) }
    var retryKey by remember(pageNumber) { mutableIntStateOf(0) }
    val isOpeningPage = pageNumber == 1 || pageNumber == 2

    var scale by remember(pageNumber) { mutableFloatStateOf(1f) }
    var offset by remember(pageNumber) { mutableStateOf(Offset.Zero) }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }

    fun clampOffset(target: Offset, targetScale: Float): Offset {
        if (targetScale <= 1f || containerSize == IntSize.Zero) return Offset.Zero
        val maxX = (containerSize.width * (targetScale - 1f)) / 2f
        val maxY = (containerSize.height * (targetScale - 1f)) / 2f
        return Offset(
            x = target.x.coerceIn(-maxX, maxX),
            y = target.y.coerceIn(-maxY, maxY)
        )
    }

    LaunchedEffect(isCurrentPage) {
        if (!isCurrentPage && (scale != 1f || offset != Offset.Zero)) {
            scale = 1f
            offset = Offset.Zero
            onZoomChanged(false)
        }
    }

    LaunchedEffect(pageNumber, retryKey) {
        loading = true
        bitmap = withContext(Dispatchers.IO) {
            PageLoader.loadPageBitmap(context, pageNumber, trimOpeningMargins = isOpeningPage)
        }
        loading = false
    }

    val loaded = bitmap
    if (loaded != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
                .onSizeChanged { containerSize = it }
                .pointerInput(pageNumber) {
                    detectTapGestures(
                        onTap = { onTap() },
                        onDoubleTap = { tapOffset ->
                            if (scale > 1.05f) {
                                scale = 1f
                                offset = Offset.Zero
                                onZoomChanged(false)
                            } else {
                                val targetScale = 2.5f
                                val center = Offset(
                                    x = containerSize.width / 2f,
                                    y = containerSize.height / 2f
                                )
                                val newOffset = (center - tapOffset) * (targetScale - 1f)
                                scale = targetScale
                                offset = clampOffset(newOffset, targetScale)
                                onZoomChanged(true)
                            }
                        }
                    )
                }
                .pointerInput(pageNumber) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        do {
                            val event = awaitPointerEvent()
                            val pressedCount = event.changes.count { it.pressed }
                            if (pressedCount >= 2) {
                                val zoomChange = event.calculateZoom()
                                val panChange = event.calculatePan()
                                val newScale = (scale * zoomChange).coerceIn(1f, 4f)
                                val newOffset = if (newScale > 1.01f) {
                                    clampOffset(offset + panChange, newScale)
                                } else {
                                    Offset.Zero
                                }
                                scale = newScale
                                offset = newOffset
                                onZoomChanged(newScale > 1.01f)
                                event.changes.forEach { change ->
                                    if (change.positionChanged()) {
                                        change.consume()
                                    }
                                }
                            } else if (scale > 1.01f && pressedCount == 1) {
                                val panChange = event.calculatePan()
                                offset = clampOffset(offset + panChange, scale)
                                event.changes.forEach { change ->
                                    if (change.positionChanged()) {
                                        change.consume()
                                    }
                                }
                            }
                        } while (event.changes.any { it.pressed })

                        if (scale <= 1.02f) {
                            scale = 1f
                            offset = Offset.Zero
                            onZoomChanged(false)
                        }
                    }
                }
        ) {
            val imageModifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = offset.x
                    translationY = offset.y
                }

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
                        modifier = imageModifier
                    )
                }
            } else {
                Image(
                    bitmap = loaded.asImageBitmap(),
                    contentDescription = "صفحة $pageNumber",
                    contentScale = ContentScale.Fit,
                    alignment = Alignment.Center,
                    colorFilter = colorFilter,
                    modifier = imageModifier
                        .statusBarsPadding()
                        .navigationBarsPadding()
                )
            }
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

private fun performBoundaryVibration(context: Context, boundary: BoundaryType) {
    val pulses = when (boundary) {
        BoundaryType.RUB -> 1
        BoundaryType.HIZB -> 2
        BoundaryType.JUZ -> 3
        BoundaryType.NONE -> return
    }

    val timings = LongArray(pulses * 2) { index ->
        when {
            index == 0 -> 0L
            index % 2 == 1 -> 35L
            else -> 90L
        }
    }
    val amplitudes = IntArray(pulses * 2) { index ->
        if (index % 2 == 1) 120 else 0
    }

    try {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return

        if (!vibrator.hasVibrator()) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val effect = if (vibrator.hasAmplitudeControl()) {
                VibrationEffect.createWaveform(timings, amplitudes, -1)
            } else {
                VibrationEffect.createWaveform(timings, -1)
            }
            vibrator.vibrate(effect)
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(timings, -1)
        }
    } catch (_: SecurityException) {
        // Ignore if device restricts vibration
    } catch (_: Exception) {
        // Ignore any hardware-specific vibrator issues
    }
}

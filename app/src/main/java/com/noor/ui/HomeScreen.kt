package com.noor.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noor.data.JuzInfo
import com.noor.data.QuranData
import com.noor.data.QuranSearch
import com.noor.data.SearchHit
import com.noor.data.SurahInfo
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val HOME_TABS = listOf("السور", "الأجزاء", "العلامات")

@Composable
fun HomeScreen(
    lastPage: Int,
    bookmarks: Set<Int>,
    onOpenPage: (Int) -> Unit,
    onRemoveBookmark: (Int) -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val searchFocusRequester = remember { FocusRequester() }
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { HOME_TABS.size })

    var searchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var wordHits by remember { mutableStateOf<List<SearchHit>>(emptyList()) }
    var isSearchingWords by remember { mutableStateOf(false) }

    val colors = MaterialTheme.colorScheme
    val trimmedQuery = searchQuery.trim()
    val asciiQuery = remember(trimmedQuery) { QuranSearch.normalizeDigits(trimmedQuery) }
    val normQuery = remember(trimmedQuery) { QuranSearch.normalizeArabic(trimmedQuery) }
    val surahNormQuery = remember(normQuery) {
        normQuery.removePrefix("سوره ").removePrefix("سورة ").trim()
    }

    fun closeSearch() {
        searchQuery = ""
        searchOpen = false
        wordHits = emptyList()
        isSearchingWords = false
        focusManager.clearFocus()
    }

    BackHandler(enabled = searchOpen) {
        closeSearch()
    }

    LaunchedEffect(searchOpen) {
        if (searchOpen) {
            searchFocusRequester.requestFocus()
        }
    }

    LaunchedEffect(searchOpen, normQuery) {
        if (searchOpen && normQuery.length >= 2) {
            delay(250)
            isSearchingWords = true
            wordHits = QuranSearch.searchWords(context, normQuery)
            isSearchingWords = false
        } else {
            wordHits = emptyList()
            isSearchingWords = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
    ) {
        Surface(
            color = colors.surface,
            tonalElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (searchOpen) {
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = LocalTextStyle.current.copy(
                                color = colors.onSurface,
                                fontSize = 16.sp
                            ),
                            cursorBrush = SolidColor(colors.primary),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(searchFocusRequester),
                            decorationBox = { inner ->
                                Box {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = "ابحث بكلمة أو سورة أو صفحة...",
                                            color = colors.onSurfaceVariant,
                                            fontSize = 16.sp
                                        )
                                    }
                                    inner()
                                }
                            }
                        )
                        IconButton(onClick = { closeSearch() }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "إغلاق البحث",
                                tint = colors.onSurface
                            )
                        }
                    } else {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "نور",
                                color = colors.onSurface,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.align(Alignment.CenterStart)
                            )
                            Text(
                                text = "مصحف المدينة المنورة",
                                color = colors.primary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.align(Alignment.Center)
                            )
                            IconButton(
                                onClick = { searchOpen = true },
                                modifier = Modifier.align(Alignment.CenterEnd)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "بحث",
                                    tint = colors.onSurface
                                )
                            }
                        }
                    }
                }


                if (!searchOpen || trimmedQuery.isEmpty()) {
                    TabRow(
                        selectedTabIndex = pagerState.currentPage,
                        containerColor = colors.surface,
                        contentColor = colors.primary,
                        indicator = { tabPositions ->
                            SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[pagerState.currentPage]),
                                height = 2.dp,
                                color = colors.primary
                            )
                        },
                        divider = { HorizontalDivider(color = colors.outlineVariant) }
                    ) {
                        HOME_TABS.forEachIndexed { index, title ->
                            val selected = pagerState.currentPage == index
                            Tab(
                                selected = selected,
                                onClick = {
                                    scope.launch { pagerState.animateScrollToPage(index) }
                                },
                                text = {
                                    Text(
                                        text = title,
                                        fontSize = 14.sp,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (selected) colors.primary else colors.onSurfaceVariant
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }

        if (searchOpen && trimmedQuery.isNotEmpty()) {
            val matchedSurahs = remember(surahNormQuery, asciiQuery) {
                QuranData.surahs.filter {
                    (surahNormQuery.isNotEmpty() && QuranSearch.normalizeArabic(it.name).contains(surahNormQuery)) ||
                        it.number.toString() == asciiQuery ||
                        it.startPage.toString() == asciiQuery
                }
            }
            val directPage = remember(asciiQuery) {
                asciiQuery.toIntOrNull()?.takeIf { it in 1..QuranData.TOTAL_PAGES }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                if (directPage != null) {
                    item {
                        SectionHeader("الانتقال السريع")
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 60.dp)
                                .clickable { onOpenPage(directPage) }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "الانتقال إلى صفحة $directPage (${QuranData.surahForPage(directPage).name})",
                                color = colors.primary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                if (matchedSurahs.isNotEmpty()) {
                    item { SectionHeader("السور (${matchedSurahs.size})") }
                    items(matchedSurahs, key = { "s_${it.number}" }) { surah ->
                        SurahRow(surah, onOpenPage)
                    }
                }

                if (isSearchingWords) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = colors.primary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                } else if (wordHits.isNotEmpty()) {
                    item { SectionHeader("نتائج البحث في الآيات (${wordHits.size})") }
                    items(wordHits, key = { "a_${it.surahNumber}_${it.ayahNumber}" }) { hit ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenPage(hit.page) }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = hit.text,
                                color = colors.onBackground,
                                fontSize = 16.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = 26.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "سورة ${hit.surahName} • آية ${hit.ayahNumber} • صفحة ${hit.page}",
                                color = colors.primary,
                                fontSize = 12.sp
                            )
                        }
                        HorizontalDivider(color = colors.outlineVariant, thickness = 0.5.dp)
                    }
                } else if (matchedSurahs.isEmpty() && directPage == null) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "لا توجد نتائج مطابقة",
                                color = colors.onSurfaceVariant,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }
        } else {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { pageIndex ->
                when (pageIndex) {
                    0 -> SurahList(QuranData.surahs, onOpenPage)
                    1 -> JuzList(QuranData.juzList, onOpenPage)
                    2 -> BookmarkList(lastPage, bookmarks.toList(), onOpenPage, onRemoveBookmark)
                }
            }
        }
    }
}

@Composable
private fun SurahList(surahs: List<SurahInfo>, onOpenPage: (Int) -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        items(surahs, key = { it.number }) { surah ->
            SurahRow(surah, onOpenPage)
        }
    }
}

@Composable
private fun SurahRow(surah: SurahInfo, onOpenPage: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .clickable { onOpenPage(surah.startPage) }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = surah.number.toString(),
            color = colors.onBackground,
            fontSize = 22.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(56.dp)
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
        ) {
            Text(
                text = "سورة ${surah.name}",
                color = colors.onBackground,
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            val typeText = if (surah.isMeccan) "مكية" else "مدنية"
            Text(
                text = "$typeText • ${surah.ayahCount} آية",
                color = colors.onSurfaceVariant,
                fontSize = 13.sp
            )
        }
        Text(
            text = surah.startPage.toString(),
            color = colors.onSurfaceVariant,
            fontSize = 15.sp,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
    HorizontalDivider(color = colors.outlineVariant, thickness = 0.5.dp)
}

@Composable
private fun JuzList(juzList: List<JuzInfo>, onOpenPage: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        items(juzList, key = { it.number }) { juz ->
            val firstSurah = QuranData.surahForPage(juz.startPage)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 68.dp)
                    .clickable { onOpenPage(juz.startPage) }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = juz.number.toString(),
                    color = colors.onBackground,
                    fontSize = 22.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(56.dp)
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                ) {
                    Text(
                        text = juz.name,
                        color = colors.onBackground,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "يبدأ من سورة ${firstSurah.name}",
                        color = colors.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                }
                Text(
                    text = juz.startPage.toString(),
                    color = colors.onSurfaceVariant,
                    fontSize = 15.sp
                )
            }
            HorizontalDivider(color = colors.outlineVariant, thickness = 0.5.dp)
        }
    }
}

@Composable
private fun BookmarkList(
    lastPage: Int,
    bookmarks: List<Int>,
    onOpenPage: (Int) -> Unit,
    onRemoveBookmark: (Int) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        item {
            SectionHeader("آخر صفحة")
            val lastSurah = QuranData.surahForPage(lastPage)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 68.dp)
                    .clickable { onOpenPage(lastPage) }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "سورة ${lastSurah.name}",
                        color = colors.onBackground,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = QuranData.juzForPage(lastPage).name,
                        color = colors.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                }
                Text(
                    text = "صفحة $lastPage",
                    color = colors.primary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        item { SectionHeader("العلامات المرجعية") }
        if (bookmarks.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "لا توجد علامات محفوظة بعد",
                        color = colors.onSurfaceVariant,
                        fontSize = 15.sp
                    )
                }
            }
        } else {
            items(bookmarks, key = { it }) { page ->
                val surah = QuranData.surahForPage(page)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp)
                        .clickable { onOpenPage(page) }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "سورة ${surah.name}",
                            color = colors.onBackground,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "${QuranData.juzForPage(page).name} • صفحة $page",
                            color = colors.onSurfaceVariant,
                            fontSize = 13.sp
                        )
                    }
                    IconButton(onClick = { onRemoveBookmark(page) }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "حذف العلامة",
                            tint = colors.onSurfaceVariant
                        )
                    }
                }
                HorizontalDivider(color = colors.outlineVariant, thickness = 0.5.dp)
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surfaceVariant)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = title,
            color = colors.onBackground,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

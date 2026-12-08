package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PropheticChapter
import com.example.model.PropheticDuaItem
import com.example.model.PropheticDuasRepository
import com.example.model.SettingsManager
import com.example.ui.theme.QuranFontFamily

@Composable
fun PropheticDuasHomeScreen(
    chapters: List<PropheticChapter>,
    favorites: Set<String>,
    onChapterClick: (Int) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    val context = LocalContext.current
    val settingsManager = remember { SettingsManager.getInstance(context) }
    val textSizeMultiplier by settingsManager.textSizeMultiplier.collectAsState()
    val colors = MaterialTheme.colorScheme

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("الكل") }

    val filterOptions = listOf(
        "الكل",
        "أنبياء",
        "جوامع",
        "استعاذات",
        "صلاة وكرب",
        "الأحوال",
        "فهارس وملحق",
        "المفضلة"
    )

    val allDuas = remember(chapters) {
        chapters.flatMap { ch -> ch.items.map { item -> item to ch } }
    }

    val totalDuasCount = allDuas.size

    val searchMatches = remember(searchQuery, allDuas) {
        if (searchQuery.isBlank()) emptyList()
        else {
            val q = searchQuery.normalizeArabic().trim()
            if (q.isEmpty()) emptyList()
            else allDuas.filter { (dua, ch) ->
                dua.title.normalizeArabic().contains(q, ignoreCase = true) ||
                    dua.prophetOrTopic.normalizeArabic().contains(q, ignoreCase = true) ||
                    dua.duaText.normalizeArabic().contains(q, ignoreCase = true) ||
                    dua.story.normalizeArabic().contains(q, ignoreCase = true) ||
                    ch.title.normalizeArabic().contains(q, ignoreCase = true)
            }
        }
    }

    val favoriteDuas = remember(favorites, allDuas) {
        allDuas.filter { (dua, _) -> favorites.contains(dua.id) }
    }

    val visibleChapters = remember(chapters, selectedFilter) {
        if (selectedFilter == "الكل" || selectedFilter == "المفضلة") chapters
        else chapters.filter { it.filterTag == selectedFilter }
    }

    if (chapters.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = colors.secondary)
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Atmospheric Header Banner
        item {
            PropheticHeroHeader(
                chaptersCount = chapters.size,
                duasCount = totalDuasCount,
                favoritesCount = favorites.size
            )
        }

        // 2. Smart Arabic Search Bar
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
                shape = RoundedCornerShape(18.dp),
                color = colors.surface.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, colors.secondary.copy(alpha = 0.35f)),
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "بحث",
                        tint = colors.secondary,
                        modifier = Modifier.size(22.dp)
                    )
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.onSurface),
                        cursorBrush = SolidColor(colors.secondary),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("prophetic_search_input"),
                        decorationBox = { innerTextField ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "ابحث باسم النبي أو الدعاء أو القصة...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.onSurfaceVariant
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("prophetic_search_clear")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "مسح البحث",
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. Filter Chips Row
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(filterOptions) { filter ->
                    val isSelected = selectedFilter == filter
                    Surface(
                        modifier = Modifier
                            .heightIn(min = 42.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable { selectedFilter = filter }
                            .testTag("prophetic_filter_$filter"),
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) colors.secondary else colors.surface.copy(alpha = 0.92f),
                        contentColor = if (isSelected) colors.onSecondary else colors.onSurface,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) colors.secondary else colors.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (filter == "المفضلة") {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Text(
                                text = filter,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 4. Content Switching: Search Results OR Favorites Filter OR Browsable 6 Chapters
        if (searchQuery.isNotBlank()) {
            if (searchMatches.isEmpty()) {
                item {
                    PropheticEmptyStateCard(
                        icon = Icons.Default.SearchOff,
                        title = "لم يتم العثور على نتائج مطابقة",
                        subtitle = "جرب البحث باسم نبي مثل: يونس، موسى، إبراهيم، أيوب، أو بكلمة من الدعاء."
                    )
                }
            } else {
                item {
                    Text(
                        text = "نتائج البحث (${searchMatches.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.secondary,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
                itemsIndexed(searchMatches, key = { _, pair -> pair.first.id }) { idx, (dua, _) ->
                    PropheticDuaCard(
                        dua = dua,
                        itemIndex = idx + 1,
                        totalItems = searchMatches.size,
                        textSizeMultiplier = textSizeMultiplier,
                        isFavorite = favorites.contains(dua.id),
                        onToggleFavorite = { onToggleFavorite(dua.id) }
                    )
                }
            }
        } else if (selectedFilter == "المفضلة") {
            if (favoriteDuas.isEmpty()) {
                item {
                    PropheticEmptyStateCard(
                        icon = Icons.Default.FavoriteBorder,
                        title = "لا توجد أدعية محفوظة في المفضلة بعد",
                        subtitle = "اضغط على أيقونة القلب داخل أي دعاء للأنبياء لحفظه والرجوع إليه سريعاً هنا."
                    )
                }
            } else {
                itemsIndexed(favoriteDuas, key = { _, pair -> pair.first.id }) { idx, (dua, _) ->
                    PropheticDuaCard(
                        dua = dua,
                        itemIndex = idx + 1,
                        totalItems = favoriteDuas.size,
                        textSizeMultiplier = textSizeMultiplier,
                        isFavorite = true,
                        onToggleFavorite = { onToggleFavorite(dua.id) }
                    )
                }
            }
        } else {
            items(visibleChapters, key = { it.id }) { chapter ->
                PropheticChapterCard(
                    chapter = chapter,
                    onClick = { onChapterClick(chapter.id) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PropheticChapterDetailScreen(
    chapter: PropheticChapter,
    favorites: Set<String>,
    onBackClick: () -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    val context = LocalContext.current
    val settingsManager = remember { SettingsManager.getInstance(context) }
    val textSizeMultiplier by settingsManager.textSizeMultiplier.collectAsState()
    val colors = MaterialTheme.colorScheme

    var query by remember { mutableStateOf("") }

    val filteredItems = remember(query, chapter.items) {
        if (query.isBlank()) chapter.items
        else {
            val q = query.normalizeArabic().trim()
            if (q.isEmpty()) chapter.items
            else chapter.items.filter { dua ->
                dua.title.normalizeArabic().contains(q, ignoreCase = true) ||
                    dua.prophetOrTopic.normalizeArabic().contains(q, ignoreCase = true) ||
                    dua.duaText.normalizeArabic().contains(q, ignoreCase = true) ||
                    dua.story.normalizeArabic().contains(q, ignoreCase = true)
            }
        }
    }

    BackHandler(onBack = onBackClick)

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = chapter.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("prophetic_chapter_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع",
                            tint = colors.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = colors.surface.copy(alpha = 0.92f),
                    titleContentColor = colors.onSurface,
                    navigationIconContentColor = colors.onSurface
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Chapter Intro Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = colors.surface.copy(alpha = 0.95f),
                    border = BorderStroke(1.dp, colors.secondary.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = colors.secondaryContainer
                            ) {
                                Text(
                                    text = "الباب ${chapter.id}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "${chapter.items.size} موضعاً موثقاً",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.secondary
                            )
                        }
                        if (chapter.intro.isNotBlank()) {
                            Text(
                                text = chapter.intro,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant,
                                lineHeight = 23.sp
                            )
                        }
                    }
                }
            }

            // Compact Search Inside Chapter
            if (chapter.items.size > 4) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = colors.surface.copy(alpha = 0.93f),
                        border = BorderStroke(1.dp, colors.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = colors.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                            BasicTextField(
                                value = query,
                                onValueChange = { query = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.onSurface),
                                cursorBrush = SolidColor(colors.secondary),
                                modifier = Modifier.weight(1f),
                                decorationBox = { inner ->
                                    Box(contentAlignment = Alignment.CenterStart) {
                                        if (query.isEmpty()) {
                                            Text(
                                                text = "تصفية داخل هذا الباب...",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = colors.onSurfaceVariant
                                            )
                                        }
                                        inner()
                                    }
                                }
                            )
                            if (query.isNotEmpty()) {
                                IconButton(
                                    onClick = { query = "" },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "مسح",
                                        tint = colors.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Dua Cards
            if (filteredItems.isEmpty()) {
                item {
                    PropheticEmptyStateCard(
                        icon = Icons.Default.SearchOff,
                        title = "لا توجد نتائج مطابقة داخل الباب",
                        subtitle = "امسح عبارة البحث لعرض جميع أدعية هذا الباب."
                    )
                }
            } else {
                itemsIndexed(filteredItems, key = { _, dua -> dua.id }) { index, dua ->
                    PropheticDuaCard(
                        dua = dua,
                        itemIndex = index + 1,
                        totalItems = filteredItems.size,
                        textSizeMultiplier = textSizeMultiplier,
                        isFavorite = favorites.contains(dua.id),
                        onToggleFavorite = { onToggleFavorite(dua.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PropheticHeroHeader(
    chaptersCount: Int,
    duasCount: Int,
    favoritesCount: Int
) {
    val overlayWhite = Color(0xFFFDFBF7)
    val overlayMuted = Color(0xFFDCE5EE)
    val overlayGold = Color(0xFFF3CA6C)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        border = BorderStroke(1.dp, overlayGold.copy(alpha = 0.40f)),
        shadowElevation = 5.dp
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = PropheticDuasRepository.resolveDrawableRes("madinah_arch")),
                contentDescription = "أدعية الأنبياء",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF07111A).copy(alpha = 0.72f),
                                Color(0xFF0A1926).copy(alpha = 0.84f),
                                Color(0xFF050D15).copy(alpha = 0.92f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = overlayGold.copy(alpha = 0.20f),
                    border = BorderStroke(1.dp, overlayGold.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = "المرجع الموسّع الموثّق من الكتاب والسنة",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = overlayGold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = "أَدْعِيَةُ الأَنْبِيَاءِ وَجَوَامِعُ الدُّعَاءِ",
                    fontFamily = QuranFontFamily,
                    fontSize = 26.sp,
                    lineHeight = 38.sp,
                    fontWeight = FontWeight.Bold,
                    color = overlayWhite,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "كل دعاء مع قصته الحقيقية الموثقة، والآية أو الحديث الدال عليه، ومعناه وفائدته",
                    style = MaterialTheme.typography.bodySmall,
                    color = overlayMuted,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HeroStatChip(label = "$chaptersCount أبواب", gold = overlayGold)
                    HeroStatChip(label = "$duasCount دعاءً وفائدة", gold = overlayGold)
                    HeroStatChip(label = "$favoritesCount في المفضلة", gold = overlayGold)
                }
            }
        }
    }
}

@Composable
private fun HeroStatChip(label: String, gold: Color) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF0D2030).copy(alpha = 0.80f),
        border = BorderStroke(1.dp, gold.copy(alpha = 0.35f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFFDFBF7),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun PropheticChapterCard(
    chapter: PropheticChapter,
    onClick: () -> Unit
) {
    val imageRes = PropheticDuasRepository.resolveDrawableRes(chapter.imageKey)
    val overlayWhite = Color(0xFFFDFBF7)
    val overlaySub = Color(0xFFD6E0EA)
    val overlayGold = Color(0xFFF3CA6C)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(172.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("prophetic_chapter_card_${chapter.id}"),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, overlayGold.copy(alpha = 0.35f)),
        shadowElevation = 4.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = chapter.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF061019).copy(alpha = 0.90f),
                                Color(0xFF091826).copy(alpha = 0.72f),
                                Color(0xFF061019).copy(alpha = 0.58f)
                            )
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = overlayGold.copy(alpha = 0.24f),
                            border = BorderStroke(1.dp, overlayGold.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = "الباب ${chapter.id}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = overlayGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF0E2133).copy(alpha = 0.75f)
                        ) {
                            Text(
                                text = "${chapter.items.size} عنصر",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = overlayWhite,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text(
                        text = chapter.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = overlayWhite,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = chapter.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = overlaySub,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 18.sp
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = overlayGold.copy(alpha = 0.24f),
                    border = BorderStroke(1.dp, overlayGold.copy(alpha = 0.65f)),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "فتح الباب",
                            tint = overlayWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PropheticEmptyStateCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = colors.surface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, colors.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.secondary.copy(alpha = 0.55f),
                modifier = Modifier.size(54.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )
        }
    }
}

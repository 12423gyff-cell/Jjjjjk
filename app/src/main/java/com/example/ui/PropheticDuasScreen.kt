package com.example.ui

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.PropheticChapter
import com.example.model.PropheticDuaItem
import com.example.model.PropheticSubGroup
import com.example.ui.theme.LocalAppPalette
import com.example.ui.theme.LocalIsDarkTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PropheticDuasScreen(
    state: MainAppState,
    modifier: Modifier = Modifier
) {
    var selectedChapter by remember { mutableStateOf<PropheticChapter?>(null) }
    var selectedSubGroup by remember { mutableStateOf<PropheticSubGroup?>(null) }

    val context = LocalContext.current
    val palette = LocalAppPalette.current
    val isDark = LocalIsDarkTheme.current
    val topBarBg = if (isDark) palette.surfaceDark.copy(alpha = 0.94f) else palette.surfaceLight.copy(alpha = 0.94f)

    if (selectedSubGroup != null) {
        val sg = selectedSubGroup!!
        BackHandler { selectedSubGroup = null }
        WallpaperBackdrop(wallpaper = state.selectedWallpaper) {
            Scaffold(
                containerColor = Color.Transparent,
                topBar = {
                    TopAppBar(
                        title = { Text(sg.title, style = MaterialTheme.typography.titleLarge, maxLines = 1) },
                        navigationIcon = {
                            IconButton(onClick = { selectedSubGroup = null }) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "رجوع",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = topBarBg)
                    )
                }
            ) { pad ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(pad),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (sg.intro.isNotBlank()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (isDark) palette.cardDark else palette.cardLight,
                                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = sg.intro,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }
                    items(sg.items, key = { it.id }) { dua ->
                        PropheticDuaCard(
                            dua = dua,
                            fontSizeSp = state.fontSizeSp,
                            onShare = {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "${dua.title}\n\n${dua.duaText}\n\n${dua.sourceReference}")
                                }
                                context.startActivity(Intent.createChooser(intent, "مشاركة الدعاء"))
                            },
                            onSaveCard = {
                                val ok = ZikrCardImageExporter.saveCardToGallery(
                                    context = context,
                                    title = dua.prophetOrTopic.ifBlank { dua.title },
                                    zikrText = dua.duaText,
                                    subtitle = dua.sourceReference,
                                    isDark = isDark
                                )
                                Toast.makeText(
                                    context,
                                    if (ok) R.string.card_saved_success else R.string.card_saved_error,
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                    }
                }
            }
        }
        return
    }

    if (selectedChapter != null) {
        val ch = selectedChapter!!
        BackHandler { selectedChapter = null }
        WallpaperBackdrop(wallpaper = state.selectedWallpaper) {
            Scaffold(
                containerColor = Color.Transparent,
                topBar = {
                    TopAppBar(
                        title = { Text(ch.title, style = MaterialTheme.typography.titleLarge, maxLines = 1) },
                        navigationIcon = {
                            IconButton(onClick = { selectedChapter = null }) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "رجوع",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = topBarBg)
                    )
                }
            ) { pad ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(pad),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (ch.subGroups.isNotEmpty()) {
                        items(ch.subGroups, key = { it.id }) { sg ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(136.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable { selectedSubGroup = sg }
                                    .testTag("prophetic_subgroup_${sg.id}")
                            ) {
                                Image(
                                    painter = painterResource(id = DrawableResolver.propheticImage(sg.imageKey)),
                                    contentDescription = sg.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color(0x330A1428), Color(0xDD0A1428))
                                            )
                                        )
                                )
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = sg.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${sg.items.size} دعاء • ${sg.subtitle}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.primaryDark,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    } else {
                        items(ch.items, key = { it.id }) { dua ->
                            PropheticDuaCard(
                                dua = dua,
                                fontSizeSp = state.fontSizeSp,
                                onShare = {
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "${dua.title}\n\n${dua.duaText}\n\n${dua.sourceReference}")
                                    }
                                    context.startActivity(Intent.createChooser(intent, "مشاركة الدعاء"))
                                },
                                onSaveCard = {
                                    val ok = ZikrCardImageExporter.saveCardToGallery(
                                        context = context,
                                        title = dua.title,
                                        zikrText = dua.duaText,
                                        subtitle = dua.sourceReference,
                                        isDark = isDark
                                    )
                                    Toast.makeText(
                                        context,
                                        if (ok) R.string.card_saved_success else R.string.card_saved_error,
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            )
                        }
                    }
                }
            }
        }
        return
    }

    WallpaperBackdrop(wallpaper = state.selectedWallpaper, modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    Text(
                        text = state.propheticRoot.title.ifBlank { "موسوعة الأدعية النبوية والقرآنية" },
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "أدعية الأنبياء وجوامع الدعاء النبوي مع القصة والمعنى والتخريج",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(state.propheticRoot.chapters, key = { it.id }) { ch ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { selectedChapter = ch }
                        .testTag("prophetic_chapter_${ch.id}")
                ) {
                    Image(
                        painter = painterResource(id = DrawableResolver.propheticImage(ch.imageKey)),
                        contentDescription = ch.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0x33081224), Color(0xE6081224))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            color = palette.surfaceDark.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = if (ch.subGroups.isNotEmpty()) "${ch.subGroups.size} أقسام • ${ch.items.size} دعاء"
                                else "${ch.items.size} دعاء",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.primaryDark,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                        Column {
                            Text(
                                text = ch.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            if (ch.subtitle.isNotBlank()) {
                                Text(
                                    text = ch.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFD6DFEE),
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PropheticDuaCard(
    dua: PropheticDuaItem,
    fontSizeSp: Float,
    onShare: () -> Unit,
    onSaveCard: () -> Unit
) {
    val palette = LocalAppPalette.current
    val isDark = LocalIsDarkTheme.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) palette.cardDark else palette.cardLight
        ),
        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = dua.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    if (dua.prophetOrTopic.isNotBlank()) {
                        Text(
                            text = dua.prophetOrTopic,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row {
                    IconButton(onClick = onSaveCard) {
                        Icon(Icons.Default.Download, contentDescription = "حفظ كبطاقة", tint = palette.accent)
                    }
                    IconButton(onClick = onShare) {
                        Icon(Icons.Default.Share, contentDescription = "مشاركة")
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (isDark) palette.surfaceDark.copy(alpha = 0.7f) else palette.surfaceLight.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = dua.duaText,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = fontSizeSp.sp,
                        lineHeight = (fontSizeSp * 1.8f).sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(16.dp)
                )
            }

            if (dua.story.isNotBlank()) {
                Text(
                    text = "القصة والمناسبة: ${dua.story}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (dua.meaningAndBenefit.isNotBlank()) {
                Text(
                    text = "المعنى والفائدة: ${dua.meaningAndBenefit}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (dua.sourceReference.isNotBlank()) {
                Text(
                    text = "المصدر: ${dua.sourceReference}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

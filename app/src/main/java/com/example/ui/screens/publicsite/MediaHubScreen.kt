package com.example.ui.screens.publicsite

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.i18n.AppStrings
import com.example.model.AppLanguage
import com.example.model.GalleryCategory
import com.example.model.GalleryItem
import com.example.model.MediaSubTab
import com.example.model.PressItem
import com.example.model.SpeechItem
import com.example.ui.components.SectionHeader
import com.example.ui.components.imageResForKey
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SaffronLight
import com.example.ui.theme.SaffronPrimary
import kotlinx.coroutines.delay

@Composable
fun MediaHubScreen(
    strings: AppStrings,
    language: AppLanguage,
    activeSubTab: MediaSubTab,
    onSelectSubTab: (MediaSubTab) -> Unit,
    speeches: List<SpeechItem>,
    pressItems: List<PressItem>,
    galleryItems: List<GalleryItem>
) {
    var playingSpeech by remember { mutableStateOf<SpeechItem?>(null) }
    var selectedGalleryCategory by remember { mutableStateOf(GalleryCategory.ALL) }
    var lightboxItem by remember { mutableStateOf<GalleryItem?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PrimaryTabRow(
            selectedTabIndex = activeSubTab.ordinal,
            containerColor = CrispWhite,
            contentColor = SaffronPrimary
        ) {
            listOf(
                MediaSubTab.SPEECHES to strings.speechesTab,
                MediaSubTab.PRESS to strings.pressTab,
                MediaSubTab.GALLERY to strings.galleryTab
            ).forEach { (tab, label) ->
                Tab(
                    selected = activeSubTab == tab,
                    onClick = { onSelectSubTab(tab) },
                    text = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (activeSubTab == tab) FontWeight.Bold else FontWeight.Medium,
                            color = if (activeSubTab == tab) SaffronPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                )
            }
        }

        when (activeSubTab) {
            MediaSubTab.SPEECHES -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        SectionHeader(title = strings.navSpeeches)
                    }

                    items(speeches, key = { it.id }) { speech ->
                        SpeechCard(
                            speech = speech,
                            strings = strings,
                            language = language,
                            onPlay = { playingSpeech = speech }
                        )
                    }

                    // Key Manifesto Highlights
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        SectionHeader(title = strings.manifestoTitle)
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = CrispWhite,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                strings.manifestoPoints.forEach { point ->
                                    Row(verticalAlignment = Alignment.Top) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = EmeraldAccent,
                                            modifier = Modifier
                                                .padding(top = 2.dp)
                                                .size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = point,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = RoyalNavy
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            MediaSubTab.PRESS -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        SectionHeader(title = strings.navPress)
                    }
                    items(pressItems, key = { it.id }) { item ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = CrispWhite,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Image(
                                    painter = painterResource(id = imageResForKey(item.imageKey)),
                                    contentDescription = if (language == AppLanguage.HI) item.headlineHi else item.headlineEn,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(145.dp)
                                )
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Newspaper,
                                            contentDescription = null,
                                            tint = SaffronPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "${if (language == AppLanguage.HI) item.sourceHi else item.sourceEn} • ${item.date}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SaffronPrimary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = if (language == AppLanguage.HI) item.headlineHi else item.headlineEn,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = RoyalNavy
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (language == AppLanguage.HI) item.excerptHi else item.excerptEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            MediaSubTab.GALLERY -> {
                val filteredGallery = remember(galleryItems, selectedGalleryCategory) {
                    if (selectedGalleryCategory == GalleryCategory.ALL) galleryItems
                    else galleryItems.filter { it.category == selectedGalleryCategory }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionHeader(title = strings.navGallery)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GalleryCategory.entries.forEach { category ->
                                val selected = selectedGalleryCategory == category
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedGalleryCategory = category },
                                    label = { Text(strings.galleryCategoryLabel(category)) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = RoyalNavy,
                                        selectedLabelColor = CrispWhite
                                    )
                                )
                            }
                        }
                    }

                    items(filteredGallery.chunked(2)) { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { photo ->
                                GalleryTile(
                                    item = photo,
                                    strings = strings,
                                    language = language,
                                    onClick = { lightboxItem = photo },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }

    // Speech Player Preview Modal
    playingSpeech?.let { speech ->
        SpeechPreviewDialog(
            speech = speech,
            strings = strings,
            language = language,
            onDismiss = { playingSpeech = null }
        )
    }

    // Gallery Lightbox Modal
    lightboxItem?.let { item ->
        Dialog(onDismissRequest = { lightboxItem = null }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = RoyalNavy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Box {
                        Image(
                            painter = painterResource(id = imageResForKey(item.imageKey)),
                            contentDescription = if (language == AppLanguage.HI) item.titleHi else item.titleEn,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                        )
                        IconButton(
                            onClick = { lightboxItem = null },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .background(RoyalNavy.copy(alpha = 0.7f), CircleShape)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = strings.close, tint = CrispWhite)
                        }
                    }
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (language == AppLanguage.HI) item.titleHi else item.titleEn,
                            style = MaterialTheme.typography.titleMedium,
                            color = CrispWhite
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (language == AppLanguage.HI) item.captionHi else item.captionEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = CrispWhite.copy(alpha = 0.85f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${strings.galleryCategoryLabel(item.category)} • ${item.date}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SaffronLight
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpeechCard(
    speech: SpeechItem,
    strings: AppStrings,
    language: AppLanguage,
    onPlay: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CrispWhite,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPlay)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                Image(
                    painter = painterResource(id = imageResForKey(speech.imageKey)),
                    contentDescription = if (language == AppLanguage.HI) speech.titleHi else speech.titleEn,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(RoyalNavy.copy(alpha = 0.35f))
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (speech.isAudio) EmeraldAccent else SaffronPrimary,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = if (speech.isAudio) strings.audioBadge else strings.videoBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = CrispWhite,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .align(Alignment.Center)
                        .clip(CircleShape)
                        .background(CrispWhite.copy(alpha = 0.92f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (speech.isAudio) Icons.Rounded.GraphicEq else Icons.Rounded.PlayArrow,
                        contentDescription = strings.playPreview,
                        tint = SaffronPrimary,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = RoyalNavy.copy(alpha = 0.85f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                ) {
                    Text(
                        text = speech.duration,
                        style = MaterialTheme.typography.labelSmall,
                        color = CrispWhite,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = if (language == AppLanguage.HI) speech.titleHi else speech.titleEn,
                    style = MaterialTheme.typography.titleMedium,
                    color = RoyalNavy
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (language == AppLanguage.HI) speech.summaryHi else speech.summaryEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${if (language == AppLanguage.HI) speech.venueHi else speech.venueEn} • ${speech.date}",
                    style = MaterialTheme.typography.labelSmall,
                    color = SaffronPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun GalleryTile(
    item: GalleryItem,
    strings: AppStrings,
    language: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = CrispWhite,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column {
            Image(
                painter = painterResource(id = imageResForKey(item.imageKey)),
                contentDescription = if (language == AppLanguage.HI) item.titleHi else item.titleEn,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
            )
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = if (language == AppLanguage.HI) item.titleHi else item.titleEn,
                    style = MaterialTheme.typography.labelLarge,
                    color = RoyalNavy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = strings.galleryCategoryLabel(item.category),
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldAccent
                )
            }
        }
    }
}

@Composable
private fun SpeechPreviewDialog(
    speech: SpeechItem,
    strings: AppStrings,
    language: AppLanguage,
    onDismiss: () -> Unit
) {
    var isPlaying by remember { mutableStateOf(true) }
    var progress by remember { mutableFloatStateOf(0.18f) }

    LaunchedEffect(isPlaying) {
        while (isPlaying && progress < 1f) {
            delay(250)
            progress = (progress + 0.015f).coerceAtMost(1f)
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CrispWhite,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp)
                ) {
                    Image(
                        painter = painterResource(id = imageResForKey(speech.imageKey)),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(RoyalNavy.copy(alpha = 0.55f))
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .background(RoyalNavy.copy(alpha = 0.7f), CircleShape)
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = strings.close, tint = CrispWhite)
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Black.copy(alpha = 0.45f),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = strings.playingPreviewNotice,
                            style = MaterialTheme.typography.labelSmall,
                            color = CrispWhite,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (language == AppLanguage.HI) speech.titleHi else speech.titleEn,
                        style = MaterialTheme.typography.titleMedium,
                        color = RoyalNavy
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IconButton(
                            onClick = { isPlaying = !isPlaying },
                            modifier = Modifier.background(SaffronPrimary, CircleShape)
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = strings.playPreview,
                                tint = CrispWhite
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = SaffronPrimary,
                            trackColor = SaffronLight
                        )
                        Text(
                            text = speech.duration,
                            style = MaterialTheme.typography.labelSmall,
                            color = RoyalNavy
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    val highlights = if (language == AppLanguage.HI) speech.highlightsHi else speech.highlightsEn
                    highlights.forEach { h ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = EmeraldLight,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Text(
                                text = "• $h",
                                style = MaterialTheme.typography.bodySmall,
                                color = RoyalNavy,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

package com.example.ui.screens.publicsite

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HowToVote
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.i18n.AppStrings
import com.example.model.AppLanguage
import com.example.model.CampaignEvent
import com.example.model.MediaSubTab
import com.example.model.PublicTab
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatMetricCard
import com.example.ui.components.TricolorAccentStrip
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.RoyalNavySoft
import com.example.ui.theme.SaffronLight
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.WarmGold

@Composable
fun HomeScreen(
    strings: AppStrings,
    language: AppLanguage,
    upcomingEvents: List<CampaignEvent>,
    onJoinClick: () -> Unit,
    onLoginClick: () -> Unit,
    onNavigateTab: (PublicTab) -> Unit,
    onNavigateMedia: (MediaSubTab) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Editorial Hero Banner + Overlapping MLA Portrait
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(330.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_rural),
                        contentDescription = strings.constituencyName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        RoyalNavy.copy(alpha = 0.78f),
                                        RoyalNavy.copy(alpha = 0.56f),
                                        RoyalNavy.copy(alpha = 0.94f)
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 18.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Top pill badge
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = SaffronPrimary
                        ) {
                            Text(
                                text = strings.heroBadge,
                                style = MaterialTheme.typography.labelMedium,
                                color = CrispWhite,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }

                        // Headline + MLA portrait row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.heroTitle,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = CrispWhite,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = strings.mlaName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SaffronLight,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = strings.mlaDesignation,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrispWhite.copy(alpha = 0.85f)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(width = 100.dp, height = 128.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(2.5.dp, WarmGold, RoundedCornerShape(16.dp))
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_mla_portrait),
                                    contentDescription = strings.mlaName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                        // Dual Prominent CTAs
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onJoinClick,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("hero_join_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Badge,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.heroCtaJoin,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1
                                )
                            }

                            OutlinedButton(
                                onClick = onLoginClick,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("hero_login_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.5.dp, CrispWhite.copy(alpha = 0.85f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = CrispWhite)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Login,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.heroCtaLogin,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Vision statement card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                color = CrispWhite,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = strings.campaignTagline,
                        style = MaterialTheme.typography.titleMedium,
                        color = SaffronPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = strings.heroSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Quick Stats (387 Booths, 20,000+ Members, 148+ Dev Works)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatMetricCard(
                    value = strings.statBoothsValue,
                    label = strings.statBoothsLabel,
                    icon = Icons.Rounded.HowToVote,
                    accentColor = RoyalNavy,
                    containerColor = RoyalNavySoft,
                    modifier = Modifier.weight(1f)
                )
                StatMetricCard(
                    value = strings.statMembersValue,
                    label = strings.statMembersLabel,
                    icon = Icons.Rounded.Groups,
                    accentColor = SaffronPrimary,
                    containerColor = SaffronLight,
                    modifier = Modifier.weight(1f)
                )
                StatMetricCard(
                    value = strings.statWorksValue,
                    label = strings.statWorksLabel,
                    icon = Icons.Rounded.Construction,
                    accentColor = EmeraldAccent,
                    containerColor = EmeraldLight,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Quick Access Hub to all campaign sections
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeader(title = strings.quickAccessTitle)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickTileCard(
                        title = strings.navAbout,
                        icon = Icons.Rounded.Info,
                        tint = RoyalNavy,
                        bg = RoyalNavySoft,
                        onClick = { onNavigateTab(PublicTab.ABOUT) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickTileCard(
                        title = strings.speechesTab,
                        icon = Icons.Rounded.Mic,
                        tint = SaffronPrimary,
                        bg = SaffronLight,
                        onClick = { onNavigateMedia(MediaSubTab.SPEECHES) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickTileCard(
                        title = strings.pressTab,
                        icon = Icons.Rounded.Newspaper,
                        tint = EmeraldAccent,
                        bg = EmeraldLight,
                        onClick = { onNavigateMedia(MediaSubTab.PRESS) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickTileCard(
                        title = strings.galleryTab,
                        icon = Icons.Rounded.PhotoLibrary,
                        tint = EmeraldAccent,
                        bg = EmeraldLight,
                        onClick = { onNavigateMedia(MediaSubTab.GALLERY) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickTileCard(
                        title = strings.navEvents,
                        icon = Icons.Rounded.CalendarMonth,
                        tint = RoyalNavy,
                        bg = RoyalNavySoft,
                        onClick = { onNavigateTab(PublicTab.EVENTS) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickTileCard(
                        title = strings.navContact,
                        icon = Icons.Rounded.SupportAgent,
                        tint = SaffronPrimary,
                        bg = SaffronLight,
                        onClick = { onNavigateTab(PublicTab.CONTACT) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Featured Next Event Highlight
        upcomingEvents.firstOrNull()?.let { nextEvent ->
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeader(
                        title = strings.featuredUpdateTitle,
                        actionLabel = strings.viewAll,
                        onAction = { onNavigateTab(PublicTab.EVENTS) }
                    )
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = CrispWhite,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateTab(PublicTab.EVENTS) }
                    ) {
                        Column {
                            Image(
                                painter = painterResource(id = R.drawable.img_event_chaupal),
                                contentDescription = if (language == AppLanguage.HI) nextEvent.titleHi else nextEvent.titleEn,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(145.dp)
                            )
                            Column(modifier = Modifier.padding(14.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = SaffronLight
                                ) {
                                    Text(
                                        text = "${nextEvent.date} • ${nextEvent.time}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SaffronPrimary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (language == AppLanguage.HI) nextEvent.titleHi else nextEvent.titleEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = RoyalNavy
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (language == AppLanguage.HI) nextEvent.locationHi else nextEvent.locationEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = strings.navEvents,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SaffronPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = SaffronPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Strict No-Donation Civic Transparency Notice
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                color = EmeraldLight,
                border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.3f))
            ) {
                Column {
                    TricolorAccentStrip()
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = EmeraldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = strings.pledgeFooterNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = RoyalNavy
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickTileCard(
    title: String,
    icon: ImageVector,
    tint: Color,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(92.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = CrispWhite,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = RoyalNavy,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

package com.example.ui.screens.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HowToVote
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SupervisorAccount
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.i18n.AppStrings
import com.example.model.AdminTab
import com.example.model.CampaignEvent
import com.example.model.Member
import com.example.model.Occupation
import com.example.services.ApiService
import com.example.ui.components.BoothPickerDialog
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatMetricCard
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.RoyalNavySoft
import com.example.ui.theme.SaffronLight
import com.example.ui.theme.SaffronPrimary
import com.example.util.CardAndExportUtils
import com.example.viewmodel.CampaignUiState

@Composable
fun AdminDashboardScreen(
    state: CampaignUiState,
    onSelectTab: (AdminTab) -> Unit,
    onQueryChange: (String) -> Unit,
    onBoothFilterChange: (Int?) -> Unit,
    onOccupationFilterChange: (Occupation?) -> Unit,
    onResetFilters: () -> Unit,
    onBulkImportCsv: (String) -> Unit,
    onToggleGrievance: (String) -> Unit,
    onSaveEvent: (CampaignEvent) -> Unit,
    onDeleteEvent: (String) -> Unit,
    onLogout: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val strings = state.strings
    var showBoothFilterPicker by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Role Banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(RoyalNavy)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.adminDashboardTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = CrispWhite
                )
                Text(
                    text = state.currentUser?.displayName.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = SaffronLight
                )
            }
            TextButton(onClick = onLogout) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = strings.logoutBtn,
                    tint = CrispWhite,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(strings.logoutBtn, color = CrispWhite, style = MaterialTheme.typography.labelMedium)
            }
        }

        // 4 Admin Tabs
        PrimaryTabRow(
            selectedTabIndex = state.adminTab.ordinal,
            containerColor = CrispWhite,
            contentColor = SaffronPrimary
        ) {
            listOf(
                AdminTab.OVERVIEW to strings.adminTabOverview,
                AdminTab.MEMBERS to strings.adminTabMembers,
                AdminTab.BOOTHS to strings.adminTabBooths,
                AdminTab.CONTENT to strings.adminTabContent
            ).forEach { (tab, label) ->
                Tab(
                    selected = state.adminTab == tab,
                    onClick = { onSelectTab(tab) },
                    text = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (state.adminTab == tab) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            color = if (state.adminTab == tab) SaffronPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                )
            }
        }

        when (state.adminTab) {
            AdminTab.OVERVIEW -> AdminOverviewContent(state, strings)
            AdminTab.MEMBERS -> AdminMembersContent(
                state = state,
                strings = strings,
                onQueryChange = onQueryChange,
                onOpenBoothPicker = { showBoothFilterPicker = true },
                onOccupationFilterChange = onOccupationFilterChange,
                onResetFilters = onResetFilters,
                onExportCsv = {
                    val csv = CardAndExportUtils.generateMembersCsv(state.filteredAdminMembers, strings)
                    CardAndExportUtils.shareCsvFile(
                        context = context,
                        fileName = "JanSeva_Members_Export.csv",
                        content = csv,
                        chooserTitle = strings.exportCsvBtn
                    )
                    onShowMessage(strings.exportSuccessMsg)
                }
            )
            AdminTab.BOOTHS -> AdminBulkCsvTab(
                state = state,
                onBulkImportCsv = onBulkImportCsv,
                onShowMessage = onShowMessage
            )
            AdminTab.CONTENT -> AdminContentAndGrievanceTab(
                state = state,
                onToggleGrievance = onToggleGrievance,
                onSaveEvent = onSaveEvent,
                onDeleteEvent = onDeleteEvent
            )
        }
    }

    if (showBoothFilterPicker) {
        BoothPickerDialog(
            strings = strings,
            selectedBooth = state.adminBoothFilter,
            allowAllOption = true,
            onSelect = onBoothFilterChange,
            onDismiss = { showBoothFilterPicker = false }
        )
    }
}

@Composable
private fun AdminOverviewContent(state: CampaignUiState, strings: AppStrings) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatMetricCard(
                    value = state.members.size.toString(),
                    label = strings.kpiTotalMembers,
                    icon = Icons.Rounded.Groups,
                    accentColor = SaffronPrimary,
                    containerColor = SaffronLight,
                    modifier = Modifier.weight(1f)
                )
                StatMetricCard(
                    value = "${state.activeBoothCount}/${ApiService.TOTAL_BOOTH_COUNT}",
                    label = strings.kpiBoothsCovered,
                    icon = Icons.Rounded.HowToVote,
                    accentColor = RoyalNavy,
                    containerColor = RoyalNavySoft,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatMetricCard(
                    value = state.boothPresidents.size.toString(),
                    label = strings.kpiBoothPresidents,
                    icon = Icons.Rounded.SupervisorAccount,
                    accentColor = EmeraldAccent,
                    containerColor = EmeraldLight,
                    modifier = Modifier.weight(1f)
                )
                StatMetricCard(
                    value = "+${state.todayMemberCount}",
                    label = strings.kpiNewToday,
                    icon = Icons.Rounded.PersonAdd,
                    accentColor = SaffronPrimary,
                    containerColor = SaffronLight,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Booth-wise Registration Bar Chart
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CrispWhite,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.BarChart, contentDescription = null, tint = SaffronPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.chartBoothTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = RoyalNavy
                        )
                    }
                    Text(
                        text = strings.chartBoothSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    val bars = state.topBoothDistribution
                    val maxVal = (bars.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                    ) {
                        val barCount = bars.size.coerceAtLeast(1)
                        val slotW = size.width / barCount
                        val barW = slotW * 0.56f
                        val chartH = size.height - 16f

                        bars.forEachIndexed { idx, (_, count) ->
                            val frac = count.toFloat() / maxVal.toFloat()
                            val barH = (chartH * frac).coerceAtLeast(14f)
                            val left = idx * slotW + (slotW - barW) / 2f
                            val top = chartH - barH
                            drawRoundRect(
                                color = if (idx == 0) SaffronPrimary else if (idx % 2 == 1) RoyalNavy else EmeraldAccent,
                                topLeft = Offset(left, top),
                                size = Size(barW, barH),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        bars.forEach { (booth, count) ->
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "$count",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoyalNavy,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "#$booth",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent registrations snapshot
        item {
            SectionHeader(title = "${strings.kpiTotalMembers} (${state.members.take(5).size})")
        }
        items(state.members.take(5), key = { it.id }) { member ->
            MemberDirectoryRow(member = member, strings = strings)
        }
    }
}

@Composable
private fun AdminMembersContent(
    state: CampaignUiState,
    strings: AppStrings,
    onQueryChange: (String) -> Unit,
    onOpenBoothPicker: () -> Unit,
    onOccupationFilterChange: (Occupation?) -> Unit,
    onResetFilters: () -> Unit,
    onExportCsv: () -> Unit
) {
    val filtered = state.filteredAdminMembers
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            // Prominent Excel / CSV Export button
            Button(
                onClick = onExportCsv,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_export_csv_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent)
            ) {
                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.exportCsvBtn, style = MaterialTheme.typography.labelLarge)
            }
        }

        item {
            OutlinedTextField(
                value = state.adminMemberQuery,
                onValueChange = onQueryChange,
                placeholder = { Text(strings.searchMemberHint) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_member_search_input")
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    color = CrispWhite,
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onOpenBoothPicker)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = state.adminBoothFilter?.let { "${strings.cardBoothLabel} #$it" }
                                ?: strings.allBoothsFilter,
                            style = MaterialTheme.typography.labelLarge,
                            color = RoyalNavy
                        )
                        Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
                    }
                }
                TextButton(onClick = onResetFilters) {
                    Text(strings.resetFiltersBtn, color = SaffronPrimary)
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.adminOccupationFilter == null,
                    onClick = { onOccupationFilterChange(null) },
                    label = { Text(strings.filterAll) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoyalNavy,
                        selectedLabelColor = CrispWhite
                    )
                )
                Occupation.entries.forEach { occ ->
                    FilterChip(
                        selected = state.adminOccupationFilter == occ,
                        onClick = { onOccupationFilterChange(occ) },
                        label = { Text(strings.occupationLabel(occ)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SaffronPrimary,
                            selectedLabelColor = CrispWhite
                        )
                    )
                }
            }
        }

        item {
            Text(
                text = "${strings.filterResultsLabel}: ${filtered.size} ${strings.membersCountSuffix}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (filtered.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CrispWhite,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = strings.noResultsText,
                        modifier = Modifier.padding(24.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { member ->
                MemberDirectoryRow(member = member, strings = strings)
            }
        }
    }
}

@Composable
fun MemberDirectoryRow(
    member: Member,
    strings: AppStrings
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CrispWhite,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(if (member.roleLabel == "active_worker") SaffronLight else RoyalNavySoft),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = member.name.trim().firstOrNull()?.toString() ?: "स",
                    color = if (member.roleLabel == "active_worker") SaffronPrimary else RoyalNavy,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = member.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = RoyalNavy,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${member.id} • +91 ${member.mobile}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${member.village} • ${strings.occupationLabel(member.occupation)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldAccent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (member.roleLabel == "active_worker") SaffronPrimary else RoyalNavy
            ) {
                Text(
                    text = "#${member.boothNumber}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CrispWhite,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

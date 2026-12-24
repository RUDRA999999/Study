package com.example.ui.screens.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.model.Occupation
import com.example.services.ApiService
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatMetricCard
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.RoyalNavySoft
import com.example.ui.theme.SaffronLight
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.WarmGold
import com.example.ui.theme.WarmGoldLight
import com.example.viewmodel.CampaignUiState

@Composable
fun BoothPresidentDashboardScreen(
    state: CampaignUiState,
    onAddActiveWorker: (booth: Int, name: String, guardian: String, mobile: String, village: String, occ: Occupation) -> Boolean,
    onLogout: () -> Unit
) {
    val strings = state.strings
    val assignedBooth = state.currentUser?.assignedBooth ?: 101
    // STRICT SCOPE: Filter exclusively to this Booth President's assigned booth
    val boothMembers = remember(state.members, assignedBooth) {
        state.members.filter { it.boothNumber == assignedBooth }
    }
    val activeWorkersCount = boothMembers.count { it.roleLabel == "active_worker" }
    val targetCount = state.boothPresidents.firstOrNull { it.boothNumber == assignedBooth }?.targetCount ?: 100
    val progress = (boothMembers.size.toFloat() / targetCount.toFloat()).coerceIn(0f, 1f)

    var showAddWorkerDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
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
                    text = "${strings.boothDashboardTitle} • #$assignedBooth",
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
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = strings.logoutBtn, tint = CrispWhite, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(strings.logoutBtn, color = CrispWhite, style = MaterialTheme.typography.labelMedium)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Privacy lock banner
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldLight,
                    border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${strings.boothScopeBadge} #$assignedBooth — ${strings.boothScopeNote}",
                            style = MaterialTheme.typography.bodySmall,
                            color = RoyalNavy
                        )
                    }
                }
            }

            // Booth Performance Badge Card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CrispWhite,
                    border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = WarmGoldLight
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WorkspacePremium,
                                        contentDescription = null,
                                        tint = SaffronPrimary,
                                        modifier = Modifier
                                            .padding(8.dp)
                                            .size(26.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = strings.boothTargetTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = RoyalNavy
                                    )
                                    Text(
                                        text = "${boothMembers.size} / $targetCount ${strings.membersCountSuffix}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SaffronPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                text = "${(progress * 100).toInt()}%",
                                style = MaterialTheme.typography.headlineSmall,
                                color = EmeraldAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp)),
                            color = SaffronPrimary,
                            trackColor = SaffronLight
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = strings.boothTargetSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Scoped KPIs
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatMetricCard(
                        value = boothMembers.size.toString(),
                        label = "${strings.cardBoothLabel} #$assignedBooth",
                        icon = Icons.Rounded.Groups,
                        accentColor = RoyalNavy,
                        containerColor = RoyalNavySoft,
                        modifier = Modifier.weight(1f)
                    )
                    StatMetricCard(
                        value = activeWorkersCount.toString(),
                        label = strings.boothActiveWorkersLabel,
                        icon = Icons.Rounded.Shield,
                        accentColor = SaffronPrimary,
                        containerColor = SaffronLight,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Quick-Add Active Worker CTA
            item {
                Button(
                    onClick = { showAddWorkerDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("booth_add_worker_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                ) {
                    Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.addActiveWorkerBtn, style = MaterialTheme.typography.labelLarge)
                }
            }

            item {
                SectionHeader(title = "${strings.boothMembersTitle} (${boothMembers.size})")
            }

            items(boothMembers, key = { it.id }) { member ->
                MemberDirectoryRow(member = member, strings = strings)
            }
        }
    }

    if (showAddWorkerDialog) {
        AddActiveWorkerDialog(
            boothNumber = assignedBooth,
            strings = strings,
            onSave = { name, guardian, mobile, village, occ ->
                if (onAddActiveWorker(assignedBooth, name, guardian, mobile, village, occ)) {
                    showAddWorkerDialog = false
                }
            },
            onDismiss = { showAddWorkerDialog = false }
        )
    }
}

@Composable
private fun AddActiveWorkerDialog(
    boothNumber: Int,
    strings: com.example.i18n.AppStrings,
    onSave: (name: String, guardian: String, mobile: String, village: String, occ: Occupation) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var guardian by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var village by remember { mutableStateOf(ApiService.villageNameForBooth(boothNumber)) }
    var occ by remember { mutableStateOf(Occupation.FARMER) }
    var occMenu by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CrispWhite,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "${strings.addActiveWorkerTitle} (#$boothNumber)",
                    style = MaterialTheme.typography.titleMedium,
                    color = RoyalNavy
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.fullNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = guardian,
                    onValueChange = { guardian = it },
                    label = { Text(strings.guardianLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = mobile,
                    onValueChange = { mobile = it.filter { c -> c.isDigit() }.take(10) },
                    label = { Text(strings.mobileLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = village,
                    onValueChange = { village = it },
                    label = { Text(strings.villageLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Box(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        color = CrispWhite,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { occMenu = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.occupationLabel(occ), color = RoyalNavy)
                            Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
                        }
                    }
                    DropdownMenu(expanded = occMenu, onDismissRequest = { occMenu = false }) {
                        Occupation.entries.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(strings.occupationLabel(item)) },
                                onClick = {
                                    occ = item
                                    occMenu = false
                                }
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text(strings.cancelBtn) }
                    Button(
                        onClick = { onSave(name, guardian, mobile, village, occ) },
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                    ) {
                        Text(strings.saveBtn)
                    }
                }
            }
        }
    }
}

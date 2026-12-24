package com.example.ui.screens.dashboard

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.model.AppLanguage
import com.example.model.CampaignEvent
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SaffronLight
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningLight
import com.example.util.CardAndExportUtils
import com.example.viewmodel.CampaignUiState

@Composable
fun AdminBulkCsvTab(
    state: CampaignUiState,
    onBulkImportCsv: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val strings = state.strings
    var pastedCsv by remember { mutableStateOf("") }

    val csvPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val text = CardAndExportUtils.readTextFromUri(context, uri)
            if (!text.isNullOrBlank()) {
                onBulkImportCsv(text)
            } else {
                onShowMessage("CSV पढ़ी नहीं जा सकी / Could not read CSV")
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CrispWhite,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = strings.bulkUploadTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = RoyalNavy
                    )
                    Text(
                        text = strings.bulkUploadDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                CardAndExportUtils.shareCsvFile(
                                    context = context,
                                    fileName = "Sample_Booth_Presidents.csv",
                                    content = CardAndExportUtils.generateSampleBoothCsv(),
                                    chooserTitle = strings.downloadSampleCsvBtn
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.downloadSampleCsvBtn, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }

                        Button(
                            onClick = {
                                csvPickerLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain"))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("admin_upload_csv_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                        ) {
                            Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.uploadCsvBtn, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                    }

                    OutlinedTextField(
                        value = pastedCsv,
                        onValueChange = { pastedCsv = it },
                        label = { Text(strings.pasteCsvHint) },
                        minLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            if (pastedCsv.isNotBlank()) {
                                onBulkImportCsv(pastedCsv)
                                pastedCsv = ""
                            }
                        },
                        enabled = pastedCsv.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalNavy)
                    ) {
                        Text(strings.processPasteCsvBtn, style = MaterialTheme.typography.labelLarge)
                    }

                    state.lastImportResult?.let { res ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = EmeraldLight,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "+${res.importedCount} • Updated: ${res.updatedCount} • Skipped: ${res.skippedCount}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                res.errors.take(2).forEach { e ->
                                    Text(e, style = MaterialTheme.typography.labelSmall, color = StatusError)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(title = "${strings.boothPresidentsListTitle} (${state.boothPresidents.size})")
        }

        items(state.boothPresidents, key = { it.boothNumber }) { bp ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CrispWhite,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = bp.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = RoyalNavy
                        )
                        Text(
                            text = "${bp.village} • +91 ${bp.mobile}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "ID: ${bp.userId}",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldAccent
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SaffronLight
                    ) {
                        Text(
                            text = "#${bp.boothNumber}",
                            style = MaterialTheme.typography.labelLarge,
                            color = SaffronPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminContentAndGrievanceTab(
    state: CampaignUiState,
    onToggleGrievance: (String) -> Unit,
    onSaveEvent: (CampaignEvent) -> Unit,
    onDeleteEvent: (String) -> Unit
) {
    val strings = state.strings
    var showAddEventDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(title = "${strings.grievancesTabLabel} (${state.grievances.size})")
        }

        items(state.grievances, key = { it.id }) { g ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CrispWhite,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${g.name} • #${g.boothNumber}",
                            style = MaterialTheme.typography.titleSmall,
                            color = RoyalNavy,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (g.resolved) EmeraldLight else StatusWarningLight
                        ) {
                            Text(
                                text = if (g.resolved) strings.resolvedBadge else strings.pendingBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (g.resolved) EmeraldAccent else StatusWarning,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = g.subject,
                        style = MaterialTheme.typography.labelLarge,
                        color = SaffronPrimary
                    )
                    Text(
                        text = g.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "+91 ${g.mobile} • ${g.submittedAt}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(onClick = { onToggleGrievance(g.id) }) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (g.resolved) strings.pendingBadge else strings.markResolvedBtn,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.eventsTabLabel,
                    style = MaterialTheme.typography.titleLarge,
                    color = RoyalNavy
                )
                Button(
                    onClick = { showAddEventDialog = true },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.addEventBtn, style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        items(state.events, key = { it.id }) { ev ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CrispWhite,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (state.language == AppLanguage.HI) ev.titleHi else ev.titleEn,
                            style = MaterialTheme.typography.titleSmall,
                            color = RoyalNavy
                        )
                        Text(
                            text = "${ev.date} • ${ev.time} • ${if (state.language == AppLanguage.HI) ev.locationHi else ev.locationEn}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { onDeleteEvent(ev.id) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = strings.deleteEventBtn, tint = StatusError)
                    }
                }
            }
        }
    }

    if (showAddEventDialog) {
        AddEventDialog(
            strings = strings,
            onSave = { ev ->
                onSaveEvent(ev)
                showAddEventDialog = false
            },
            onDismiss = { showAddEventDialog = false }
        )
    }
}

@Composable
private fun AddEventDialog(
    strings: com.example.i18n.AppStrings,
    onSave: (CampaignEvent) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("15 Jan 2027") }
    var time by remember { mutableStateOf("11:00 AM") }
    var location by remember { mutableStateOf("") }
    var boothRange by remember { mutableStateOf("1–387") }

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
                Text(strings.addEventBtn, style = MaterialTheme.typography.titleLarge, color = RoyalNavy)
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("शीर्षक / Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("Date") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = time,
                        onValueChange = { time = it },
                        label = { Text("Time") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("स्थान / Location") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = boothRange,
                    onValueChange = { boothRange = it },
                    label = { Text(strings.boothRangeLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text(strings.cancelBtn) }
                    Button(
                        onClick = {
                            if (title.isNotBlank() && location.isNotBlank()) {
                                onSave(
                                    CampaignEvent(
                                        id = "ev-${System.currentTimeMillis() % 100000}",
                                        titleHi = title,
                                        titleEn = title,
                                        date = date,
                                        time = time,
                                        locationHi = location,
                                        locationEn = location,
                                        categoryHi = "ग्राम चौपाल",
                                        categoryEn = "Chaupal",
                                        descriptionHi = location,
                                        descriptionEn = location,
                                        boothRange = boothRange
                                    )
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                    ) {
                        Text(strings.saveBtn)
                    }
                }
            }
        }
    }
}

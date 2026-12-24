package com.example.ui.screens.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.model.BoothPresident
import com.example.model.Member
import com.example.ui.components.DigitalMembershipCardView
import com.example.ui.components.SectionHeader
import com.example.ui.screens.publicsite.EventCard
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SaffronLight
import com.example.ui.theme.WhatsAppGreen
import com.example.util.CardAndExportUtils
import com.example.viewmodel.CampaignUiState

@Composable
fun MemberDashboardScreen(
    state: CampaignUiState,
    member: Member?,
    boothPresident: BoothPresident?,
    onLogout: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val strings = state.strings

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
                    text = strings.memberDashboardTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = CrispWhite
                )
                Text(
                    text = "${strings.welcomeBackLabel}, ${member?.name ?: state.currentUser?.displayName.orEmpty()}",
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Personal Digital Membership Card
            member?.let { m ->
                item {
                    DigitalMembershipCardView(
                        member = m,
                        strings = strings,
                        onDownloadPng = {
                            val uri = CardAndExportUtils.saveCardPng(context, m, strings)
                            onShowMessage(if (uri != null) strings.cardSavedMsg else "Error")
                        },
                        onShareWhatsApp = {
                            CardAndExportUtils.shareCardToWhatsApp(context, m, strings)
                        }
                    )
                }
            }

            // Assigned Booth President Contact Info
            boothPresident?.let { bp ->
                item {
                    SectionHeader(title = strings.yourBoothPresidentTitle)
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = CrispWhite,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Person, contentDescription = null, tint = RoyalNavy)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = bp.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = RoyalNavy
                                    )
                                    Text(
                                        text = "${strings.cardBoothLabel} #${bp.boothNumber} • ${bp.village}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { CardAndExportUtils.openDialer(context, bp.mobile) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.callBtn)
                                }
                                Button(
                                    onClick = {
                                        CardAndExportUtils.openWhatsAppChat(
                                            context,
                                            bp.mobile,
                                            "नमस्ते ${bp.name} जी, मैं बूथ #${bp.boothNumber} से जनसेवा सदस्य ${member?.name.orEmpty()}।"
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen)
                                ) {
                                    Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.whatsappBtn)
                                }
                            }
                        }
                    }
                }
            }

            // Upcoming local events
            item {
                SectionHeader(title = strings.upcomingLocalEventsTitle)
            }

            items(state.events, key = { it.id }) { event ->
                EventCard(event = event, strings = strings, language = state.language)
            }
        }
    }
}

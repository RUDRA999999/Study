package com.example.ui.modals

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.rememberAsyncImagePainter
import com.example.i18n.AppStrings
import com.example.model.Occupation
import com.example.services.ApiService
import com.example.ui.components.BoothPickerDialog
import com.example.ui.components.DigitalMembershipCardView
import com.example.ui.components.TricolorAccentStrip
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SaffronLight
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.StatusError
import com.example.util.CardAndExportUtils
import com.example.viewmodel.CampaignUiState
import java.io.File

@Composable
fun JoinMembershipModal(
    state: CampaignUiState,
    onDismiss: () -> Unit,
    onMobileChange: (String) -> Unit,
    onSendOtp: () -> Unit,
    onOtpChange: (String) -> Unit,
    onVerifyOtp: () -> Unit,
    onPhotoSelected: (android.net.Uri?) -> Unit,
    onSubmitMember: (name: String, guardian: String, booth: Int, village: String, occ: Occupation) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val strings = state.strings

    var fullName by remember { mutableStateOf("") }
    var guardianName by remember { mutableStateOf("") }
    var boothNumber by remember { mutableIntStateOf(101) }
    var village by remember { mutableStateOf("") }
    var occupation by remember { mutableStateOf(Occupation.FARMER) }
    var showBoothPicker by remember { mutableStateOf(false) }
    var showOccMenu by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> onPhotoSelected(uri) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 20.dp)
                .heightIn(max = 720.dp),
            shape = RoundedCornerShape(24.dp),
            color = CrispWhite,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(RoyalNavy)
                        .padding(start = 18.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.joinModalTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = CrispWhite
                        )
                        Text(
                            text = when (state.joinStep) {
                                1 -> strings.joinStep1Title
                                2 -> strings.joinStep2Title
                                else -> strings.joinStep3Title
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = SaffronLight
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = strings.close, tint = CrispWhite)
                    }
                }
                TricolorAccentStrip()

                // Step progress dots
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    (1..3).forEach { step ->
                        val active = state.joinStep >= step
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (active) SaffronPrimary else MaterialTheme.colorScheme.outline)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    state.joinError?.let { errorMsg ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMsg,
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusError,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    when (state.joinStep) {
                        // STEP 1: Mobile OTP Verification
                        1 -> {
                            Step1OtpContent(
                                state = state,
                                strings = strings,
                                onMobileChange = onMobileChange,
                                onSendOtp = onSendOtp,
                                onOtpChange = onOtpChange,
                                onVerifyOtp = onVerifyOtp
                            )
                        }

                        // STEP 2: Full Hindi Membership Form
                        2 -> {
                            // Photo Picker (Zero permission Android Photo Picker)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val photoFile = state.joinPhotoPath?.let { File(it) }
                                Box(
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, SaffronPrimary, CircleShape)
                                        .background(RoyalNavy),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (photoFile != null && photoFile.exists()) {
                                        Image(
                                            painter = rememberAsyncImagePainter(photoFile),
                                            contentDescription = strings.photoUploadLabel,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(58.dp)
                                                .clip(CircleShape)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.AddAPhoto,
                                            contentDescription = strings.photoUploadLabel,
                                            tint = CrispWhite
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.photoUploadLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = RoyalNavy
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.height(40.dp)
                                    ) {
                                        Text(
                                            text = if (state.joinPhotoPath == null) strings.photoUploadBtn else strings.photoChangeBtn,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = { Text(strings.fullNameLabel) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("join_name_input")
                            )

                            OutlinedTextField(
                                value = guardianName,
                                onValueChange = { guardianName = it },
                                label = { Text(strings.guardianLabel) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Searchable Booth 1–387 Dropdown
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                color = CrispWhite,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("join_booth_selector")
                                    .clickable { showBoothPicker = true }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = strings.boothNumberLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "#$boothNumber — ${ApiService.villageNameForBooth(boothNumber)}",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = RoyalNavy
                                        )
                                    }
                                    Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
                                }
                            }

                            OutlinedTextField(
                                value = village,
                                onValueChange = { village = it },
                                label = { Text(strings.villageLabel) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("join_village_input")
                            )

                            // Occupation Dropdown
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    color = CrispWhite,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showOccMenu = true }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(
                                                text = strings.occupationLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = strings.occupationLabel(occupation),
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = RoyalNavy
                                            )
                                        }
                                        Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
                                    }
                                }
                                DropdownMenu(
                                    expanded = showOccMenu,
                                    onDismissRequest = { showOccMenu = false }
                                ) {
                                    Occupation.entries.forEach { occ ->
                                        DropdownMenuItem(
                                            text = { Text(strings.occupationLabel(occ)) },
                                            onClick = {
                                                occupation = occ
                                                showOccMenu = false
                                            }
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    onSubmitMember(fullName, guardianName, boothNumber, village, occupation)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("join_submit_member_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(strings.submitMemberBtn, style = MaterialTheme.typography.labelLarge)
                            }
                        }

                        // STEP 3: Instant Digital Membership Card
                        3 -> {
                            state.newlyCreatedMember?.let { member ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = EmeraldLight,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.Verified, contentDescription = null, tint = EmeraldAccent)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "${strings.cardVerifiedBadge}: ${member.id}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = RoyalNavy
                                        )
                                    }
                                }

                                DigitalMembershipCardView(
                                    member = member,
                                    strings = strings,
                                    onDownloadPng = {
                                        val uri = CardAndExportUtils.saveCardPng(context, member, strings)
                                        onShowMessage(if (uri != null) strings.cardSavedMsg else "Error")
                                    },
                                    onShareWhatsApp = {
                                        CardAndExportUtils.shareCardToWhatsApp(context, member, strings)
                                    }
                                )

                                Button(
                                    onClick = onDismiss,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalNavy)
                                ) {
                                    Text(strings.cardDoneBtn)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }

    if (showBoothPicker) {
        BoothPickerDialog(
            strings = strings,
            selectedBooth = boothNumber,
            onSelect = { it?.let { num -> boothNumber = num } },
            onDismiss = { showBoothPicker = false }
        )
    }
}

@Composable
private fun Step1OtpContent(
    state: CampaignUiState,
    strings: AppStrings,
    onMobileChange: (String) -> Unit,
    onSendOtp: () -> Unit,
    onOtpChange: (String) -> Unit,
    onVerifyOtp: () -> Unit
) {
    Text(
        text = strings.joinStep1Desc,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    OutlinedTextField(
        value = state.joinMobile,
        onValueChange = onMobileChange,
        label = { Text(strings.mobileLabel) },
        placeholder = { Text(strings.mobileHint) },
        leadingIcon = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 12.dp)
            ) {
                Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = RoyalNavy, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("+91", style = MaterialTheme.typography.labelLarge, color = RoyalNavy, fontWeight = FontWeight.Bold)
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        singleLine = true,
        enabled = !state.joinOtpSent,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("join_mobile_input")
    )

    if (!state.joinOtpSent) {
        Button(
            onClick = onSendOtp,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("send_otp_button"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
        ) {
            Text(strings.sendOtpBtn, style = MaterialTheme.typography.labelLarge)
        }
    } else {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = EmeraldLight,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = "${strings.otpSentNotice} +91 ${state.joinMobile}",
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldAccent,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = strings.demoOtpTip,
                    style = MaterialTheme.typography.bodySmall,
                    color = RoyalNavy
                )
            }
        }

        OutlinedTextField(
            value = state.joinOtpInput,
            onValueChange = onOtpChange,
            label = { Text(strings.otpLabel) },
            placeholder = { Text(strings.otpHint) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("join_otp_input")
        )

        Button(
            onClick = onVerifyOtp,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("verify_otp_button"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent)
        ) {
            Text(strings.verifyOtpBtn, style = MaterialTheme.typography.labelLarge)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            if (state.joinResendSeconds > 0) {
                Text(
                    text = "${strings.resendIn} ${state.joinResendSeconds}s",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                TextButton(onClick = onSendOtp) {
                    Text(strings.resendOtp, color = SaffronPrimary)
                }
            }
        }
    }
}

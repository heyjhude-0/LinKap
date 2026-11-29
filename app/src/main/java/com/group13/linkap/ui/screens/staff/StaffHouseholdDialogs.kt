package com.group13.linkap.ui.screens.staff

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.group13.linkap.data.local.UserSessionManager
import com.group13.linkap.data.local.entity.Household
import com.group13.linkap.data.repository.HouseholdRepository
import com.group13.linkap.ui.theme.GreenPrimary
import com.group13.linkap.ui.theme.Inter
import com.group13.linkap.ui.theme.StatusError
import com.group13.linkap.util.LocationHelper
import com.group13.linkap.util.LocationResult
import com.group13.linkap.util.QrCodeGenerator
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun StaffRegisterHouseholdDialog(
    onDismiss: () -> Unit,
    onSuccess: (Household) -> Unit,
    householdRepo: HouseholdRepository,
    sessionManager: UserSessionManager,
    colors: StaffColors
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var code by remember { mutableStateOf("") }
    var purok by remember { mutableStateOf("") }
    var street by remember { mutableStateOf("") }
    val assignedBarangayId = sessionManager.getBarangayId()
    val displayBarangay = assignedBarangayId.ifBlank { "Alangilan" }.replaceFirstChar { it.uppercase() }

    var latitude by remember { mutableStateOf<Double?>(null) }
    var longitude by remember { mutableStateOf<Double?>(null) }
    var isCapturingGps by remember { mutableStateOf(false) }
    var gpsStatus by remember { mutableStateOf<String?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        containerColor = colors.surface,
        shape = RoundedCornerShape(20.dp),
        title = { Text("Register New Household", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it; errorMsg = null },
                    label = { Text("Household Code *") },
                    placeholder = { Text("e.g. HH-015") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = purok,
                    onValueChange = { purok = it; errorMsg = null },
                    label = { Text("Purok *") },
                    placeholder = { Text("e.g. Purok 1") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = street,
                    onValueChange = { street = it },
                    label = { Text("Street / Sitio (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = displayBarangay,
                    onValueChange = {},
                    readOnly = true,
                    enabled = false,
                    label = { Text("Assigned Barangay") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                // GPS Location Capture Button
                OutlinedButton(
                    onClick = {
                        isCapturingGps = true
                        gpsStatus = "Capturing GPS location..."
                        LocationHelper.fetchCurrentLocation(context) { locRes ->
                            isCapturingGps = false
                            when (locRes) {
                                is LocationResult.Success -> {
                                    latitude = locRes.latitude
                                    longitude = locRes.longitude
                                    gpsStatus = "GPS Captured: ${String.format("%.4f", locRes.latitude)}, ${String.format("%.4f", locRes.longitude)}"
                                }
                                is LocationResult.Error -> {
                                    gpsStatus = "Location unavailable. Saved without coordinates."
                                }
                            }
                        }
                    },
                    enabled = !isCapturingGps,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isCapturingGps) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                    } else {
                        Icon(imageVector = Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(if (isCapturingGps) "Capturing..." else if (latitude != null) "Recapture Location" else "Capture GPS Location")
                }

                gpsStatus?.let {
                    Text(it, fontFamily = Inter, fontSize = 12.sp, color = if (latitude != null) colors.primary else colors.textSecondary)
                }

                errorMsg?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = StatusError)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                onClick = {
                    val trimmedCode = code.trim()
                    val trimmedPurok = purok.trim()
                    val trimmedStreet = street.trim()

                    if (trimmedCode.isBlank()) {
                        errorMsg = "Please enter a household code."
                        return@Button
                    }
                    if (trimmedPurok.isBlank()) {
                        errorMsg = "Please enter the purok."
                        return@Button
                    }

                    isSubmitting = true
                    scope.launch {
                        val isDuplicate = householdRepo.isHouseholdCodeTaken(trimmedCode)
                        if (isDuplicate) {
                            errorMsg = "Household code '$trimmedCode' already exists in this barangay."
                            isSubmitting = false
                            return@launch
                        }

                        val now = System.currentTimeMillis()
                        val newHousehold = Household(
                            householdId = UUID.randomUUID().toString(),
                            householdCode = trimmedCode,
                            purok = trimmedPurok,
                            street = trimmedStreet.ifBlank { null },
                            barangay = displayBarangay,
                            latitude = latitude,
                            longitude = longitude,
                            barangayId = assignedBarangayId,
                            syncStatus = "PENDING",
                            isArchived = false,
                            createdAt = now,
                            updatedAt = now
                        )

                        householdRepo.insertHousehold(newHousehold)
                        isSubmitting = false
                        onSuccess(newHousehold)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = colors.onPrimary, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(if (isSubmitting) "Saving..." else "Register Household")
            }
        },
        dismissButton = {
            TextButton(enabled = !isSubmitting, onClick = onDismiss) {
                Text("Cancel", color = colors.primary)
            }
        }
    )
}

@Composable
fun StaffEditHouseholdDialog(
    household: Household,
    onDismiss: () -> Unit,
    onSuccess: (Household) -> Unit,
    householdRepo: HouseholdRepository,
    colors: StaffColors
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var code by remember { mutableStateOf(household.householdCode) }
    var purok by remember { mutableStateOf(household.purok) }
    var street by remember { mutableStateOf(household.street.orEmpty()) }
    var latitude by remember { mutableStateOf(household.latitude) }
    var longitude by remember { mutableStateOf(household.longitude) }
    var isCapturingGps by remember { mutableStateOf(false) }
    var gpsStatus by remember { mutableStateOf<String?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isUpdating by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!isUpdating) onDismiss() },
        containerColor = colors.surface,
        shape = RoundedCornerShape(20.dp),
        title = { Text("Edit Household Information", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it; errorMsg = null },
                    label = { Text("Household Code *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = purok,
                    onValueChange = { purok = it; errorMsg = null },
                    label = { Text("Purok *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = street,
                    onValueChange = { street = it },
                    label = { Text("Street / Sitio (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                // GPS Recapture
                OutlinedButton(
                    onClick = {
                        isCapturingGps = true
                        gpsStatus = "Capturing GPS location..."
                        LocationHelper.fetchCurrentLocation(context) { locRes ->
                            isCapturingGps = false
                            when (locRes) {
                                is LocationResult.Success -> {
                                    latitude = locRes.latitude
                                    longitude = locRes.longitude
                                    gpsStatus = "GPS Updated: ${String.format("%.4f", locRes.latitude)}, ${String.format("%.4f", locRes.longitude)}"
                                }
                                is LocationResult.Error -> {
                                    gpsStatus = "Location unavailable."
                                }
                            }
                        }
                    },
                    enabled = !isCapturingGps,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isCapturingGps) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                    } else {
                        Icon(imageVector = Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(if (isCapturingGps) "Capturing..." else "Update GPS Location")
                }

                gpsStatus?.let {
                    Text(it, fontFamily = Inter, fontSize = 12.sp, color = colors.primary)
                }

                errorMsg?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = StatusError)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isUpdating,
                onClick = {
                    val trimmedCode = code.trim()
                    val trimmedPurok = purok.trim()
                    val trimmedStreet = street.trim()

                    if (trimmedCode.isBlank()) {
                        errorMsg = "Please enter a household code."
                        return@Button
                    }
                    if (trimmedPurok.isBlank()) {
                        errorMsg = "Please enter the purok."
                        return@Button
                    }

                    isUpdating = true
                    scope.launch {
                        val isDuplicate = householdRepo.isHouseholdCodeTaken(trimmedCode, excludeHouseholdId = household.householdId)
                        if (isDuplicate) {
                            errorMsg = "Household code '$trimmedCode' is taken by another household."
                            isUpdating = false
                            return@launch
                        }

                        val updated = household.copy(
                            householdCode = trimmedCode,
                            purok = trimmedPurok,
                            street = trimmedStreet.ifBlank { null },
                            latitude = latitude,
                            longitude = longitude,
                            syncStatus = "PENDING",
                            updatedAt = System.currentTimeMillis()
                        )

                        householdRepo.updateHousehold(updated)
                        isUpdating = false
                        onSuccess(updated)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
            ) {
                if (isUpdating) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = colors.onPrimary, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(if (isUpdating) "Saving..." else "Save Changes")
            }
        },
        dismissButton = {
            TextButton(enabled = !isUpdating, onClick = onDismiss) {
                Text("Cancel", color = colors.primary)
            }
        }
    )
}

@Composable
fun StaffHouseholdQrDialog(
    household: Household,
    onDismiss: () -> Unit,
    colors: StaffColors
) {
    val context = LocalContext.current
    val qrBitmap = remember(household.householdId) {
        QrCodeGenerator.generateQrBitmap(household.householdId, size = 600)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text("Household QR Code", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.padding(8.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.5.dp, colors.primary)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "LinKap Health System",
                            fontFamily = Inter,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = GreenPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = "Household QR Code",
                            modifier = Modifier.size(200.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = household.householdCode,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.Black
                        )
                        Text(
                            text = "Purok ${household.purok} · Barangay ${household.barangay}",
                            fontFamily = Inter,
                            fontSize = 12.sp,
                            color = Color.DarkGray
                        )
                    }
                }

                Text(
                    text = "BHWs can scan this QR code to quickly locate household records and save field visits.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    QrCodeGenerator.shareQrCode(
                        context = context,
                        householdCode = household.householdCode,
                        purok = household.purok,
                        barangay = household.barangay,
                        bitmap = qrBitmap
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
            ) {
                Icon(imageVector = Icons.Default.Share, contentDescription = "Share", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share QR Code")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = colors.primary)
            }
        }
    )
}

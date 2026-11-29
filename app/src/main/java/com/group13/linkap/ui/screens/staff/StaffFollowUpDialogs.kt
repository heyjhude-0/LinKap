package com.group13.linkap.ui.screens.staff

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.group13.linkap.data.local.entity.FollowUp
import com.group13.linkap.data.local.entity.Household
import com.group13.linkap.data.repository.FollowUpRepository
import com.group13.linkap.sync.FirestoreSyncEngine
import com.group13.linkap.ui.theme.StatusError
import com.group13.linkap.ui.theme.StatusWarning
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

private fun formatDueDate(millis: Long?): String {
    if (millis == null) return ""
    return SimpleDateFormat("MMMM d, yyyy", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date(millis))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffRegisterFollowUpDialog(
    initialHouseholdId: String? = null,
    households: List<Household>,
    onDismiss: () -> Unit,
    onSuccess: () -> Unit,
    followUpRepo: FollowUpRepository,
    colors: StaffColors
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedHouseholdId by remember { mutableStateOf(initialHouseholdId ?: households.firstOrNull()?.householdId.orEmpty()) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var dueDateMillis by remember { mutableStateOf<Long?>(System.currentTimeMillis() + 86400000L) }

    var dropdownExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = dueDateMillis ?: System.currentTimeMillis(),
            yearRange = currentYear..(currentYear + 5),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis >= (System.currentTimeMillis() - 86400000L)
            }
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dueDateMillis = pickerState.selectedDateMillis
                    showDatePicker = false
                }) {
                    Text("OK", color = colors.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = colors.primary)
                }
            }
        ) {
            DatePicker(
                state = pickerState,
                colors = DatePickerDefaults.colors(
                    selectedDayContainerColor = colors.primary,
                    selectedDayContentColor = colors.onPrimary,
                    todayContentColor = colors.primary,
                    todayDateBorderColor = colors.primary
                )
            )
        }
    }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        containerColor = colors.surface,
        shape = RoundedCornerShape(20.dp),
        title = { Text("Schedule Follow-up Task", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Household Selector Dropdown
                Box(modifier = Modifier.fillMaxWidth()) {
                    val selectedCode = households.find { it.householdId == selectedHouseholdId }?.householdCode ?: "Select Household"
                    OutlinedTextField(
                        value = selectedCode,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Assigned Household *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { dropdownExpanded = true }
                    )

                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        households.forEach { h ->
                            DropdownMenuItem(
                                text = { Text("${h.householdCode} · Purok ${h.purok}") },
                                onClick = {
                                    selectedHouseholdId = h.householdId
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; errorMsg = null },
                    label = { Text("Follow-up Title *") },
                    placeholder = { Text("e.g. Immunization Checkup, Blood Pressure Monitoring") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description / Notes (Optional)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                // Due Date Selector
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = formatDueDate(dueDateMillis),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Due Date *") },
                        trailingIcon = {
                            Icon(imageVector = Icons.Default.DateRange, contentDescription = null, tint = colors.primary)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { showDatePicker = true }
                    )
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
                    if (selectedHouseholdId.isBlank()) {
                        errorMsg = "Please select a household."
                        return@Button
                    }
                    if (title.isBlank()) {
                        errorMsg = "Please enter a follow-up title."
                        return@Button
                    }
                    if (dueDateMillis == null) {
                        errorMsg = "Please select a due date."
                        return@Button
                    }

                    isSubmitting = true
                    scope.launch {
                        val now = System.currentTimeMillis()
                        val newFollowUp = FollowUp(
                            followUpId = UUID.randomUUID().toString(),
                            householdId = selectedHouseholdId,
                            title = title.trim(),
                            description = description.trim().ifBlank { null },
                            dueDate = dueDateMillis!!,
                            status = "PENDING",
                            syncStatus = "PENDING",
                            createdAt = now,
                            updatedAt = now
                        )

                        followUpRepo.insertFollowUp(newFollowUp)
                        isSubmitting = false
                        Toast.makeText(context, "Follow-up task scheduled.", Toast.LENGTH_SHORT).show()
                        onSuccess()
                        FirestoreSyncEngine(context).performSync()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = colors.onPrimary, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(if (isSubmitting) "Saving..." else "Schedule Task")
            }
        },
        dismissButton = {
            TextButton(enabled = !isSubmitting, onClick = onDismiss) {
                Text("Cancel", color = colors.primary)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffEditFollowUpDialog(
    followUp: FollowUp,
    onDismiss: () -> Unit,
    onSuccess: () -> Unit,
    followUpRepo: FollowUpRepository,
    colors: StaffColors
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember { mutableStateOf(followUp.title) }
    var description by remember { mutableStateOf(followUp.description.orEmpty()) }
    var dueDateMillis by remember { mutableStateOf<Long?>(followUp.dueDate) }

    var showDatePicker by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = dueDateMillis ?: System.currentTimeMillis(),
            yearRange = currentYear..(currentYear + 5)
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dueDateMillis = pickerState.selectedDateMillis
                    showDatePicker = false
                }) {
                    Text("OK", color = colors.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = colors.primary)
                }
            }
        ) {
            DatePicker(
                state = pickerState,
                colors = DatePickerDefaults.colors(
                    selectedDayContainerColor = colors.primary,
                    selectedDayContentColor = colors.onPrimary,
                    todayContentColor = colors.primary,
                    todayDateBorderColor = colors.primary
                )
            )
        }
    }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        containerColor = colors.surface,
        shape = RoundedCornerShape(20.dp),
        title = { Text("Edit Follow-up Details", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; errorMsg = null },
                    label = { Text("Follow-up Title *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description / Notes (Optional)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = formatDueDate(dueDateMillis),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Due Date *") },
                        trailingIcon = {
                            Icon(imageVector = Icons.Default.DateRange, contentDescription = null, tint = colors.primary)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { showDatePicker = true }
                    )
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
                    if (title.isBlank()) {
                        errorMsg = "Please enter a follow-up title."
                        return@Button
                    }
                    if (dueDateMillis == null) {
                        errorMsg = "Please select a due date."
                        return@Button
                    }

                    isSubmitting = true
                    scope.launch {
                        val updated = followUp.copy(
                            title = title.trim(),
                            description = description.trim().ifBlank { null },
                            dueDate = dueDateMillis!!,
                            syncStatus = "PENDING",
                            updatedAt = System.currentTimeMillis()
                        )

                        followUpRepo.updateFollowUp(updated)
                        isSubmitting = false
                        Toast.makeText(context, "Follow-up task updated.", Toast.LENGTH_SHORT).show()
                        onSuccess()
                        FirestoreSyncEngine(context).performSync()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = colors.onPrimary, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(if (isSubmitting) "Saving..." else "Save Changes")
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
fun StaffCancelFollowUpDialog(
    followUp: FollowUp,
    onDismiss: () -> Unit,
    onSuccess: () -> Unit,
    followUpRepo: FollowUpRepository,
    colors: StaffColors
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        shape = RoundedCornerShape(20.dp),
        title = { Text("Cancel Follow-up Task", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary) },
        text = {
            Text(
                text = "Are you sure you want to cancel the follow-up task \"${followUp.title}\"?\n\nIt will be marked as Cancelled while safely preserving historical records.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    scope.launch {
                        val cancelled = followUp.copy(
                            status = "CANCELLED",
                            syncStatus = "PENDING",
                            updatedAt = System.currentTimeMillis()
                        )
                        followUpRepo.updateFollowUp(cancelled)
                        Toast.makeText(context, "Follow-up task cancelled.", Toast.LENGTH_SHORT).show()
                        onSuccess()
                        FirestoreSyncEngine(context).performSync()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = StatusWarning, contentColor = Color.White)
            ) {
                Text("Cancel Task")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Keep Active", color = colors.primary)
            }
        }
    )
}

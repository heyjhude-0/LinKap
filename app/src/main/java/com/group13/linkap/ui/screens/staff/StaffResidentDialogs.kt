package com.group13.linkap.ui.screens.staff

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.group13.linkap.data.local.entity.Household
import com.group13.linkap.data.local.entity.Resident
import com.group13.linkap.data.repository.ResidentRepository
import com.group13.linkap.sync.FirestoreSyncEngine
import com.group13.linkap.ui.theme.Inter
import com.group13.linkap.ui.theme.StatusError
import com.group13.linkap.ui.theme.StatusWarning
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

private fun formatBirthDate(millis: Long?): String {
    if (millis == null) return ""
    return SimpleDateFormat("MMMM d, yyyy", Locale.getDefault()).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date(millis))
}

private fun calculateAge(millis: Long?): String {
    if (millis == null) return "Not recorded"
    val dob = Calendar.getInstance().apply { timeInMillis = millis }
    val today = Calendar.getInstance()
    var age = today.get(Calendar.YEAR) - dob.get(Calendar.YEAR)
    if (today.get(Calendar.DAY_OF_YEAR) < dob.get(Calendar.DAY_OF_YEAR)) {
        age--
    }
    return if (age >= 0) "$age yrs old" else "Not recorded"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffRegisterResidentDialog(
    initialHouseholdId: String? = null,
    households: List<Household>,
    onDismiss: () -> Unit,
    onSuccess: () -> Unit,
    residentRepo: ResidentRepository,
    colors: StaffColors
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedHouseholdId by remember { mutableStateOf(initialHouseholdId ?: households.firstOrNull()?.householdId.orEmpty()) }
    var firstName by remember { mutableStateOf("") }
    var middleName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var birthDateMillis by remember { mutableStateOf<Long?>(null) }
    var sex by remember { mutableStateOf("Male") }
    var relationship by remember { mutableStateOf("Head") }
    var contactNumber by remember { mutableStateOf("") }

    var dropdownExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = birthDateMillis,
            yearRange = 1900..currentYear,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis <= System.currentTimeMillis()
                override fun isSelectableYear(year: Int): Boolean = year <= currentYear
            }
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    birthDateMillis = pickerState.selectedDateMillis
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
        title = { Text("Register Resident", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary) },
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
                    value = firstName,
                    onValueChange = { firstName = it; errorMsg = null },
                    label = { Text("First Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = middleName,
                    onValueChange = { middleName = it },
                    label = { Text("Middle Name (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = lastName,
                    onValueChange = { lastName = it; errorMsg = null },
                    label = { Text("Last Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                // Birth Date
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = formatBirthDate(birthDateMillis),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Birth Date (Optional)") },
                        placeholder = { Text("Select birth date") },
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

                // Sex Chips
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Sex *", fontFamily = Inter, fontSize = 12.sp, color = colors.textSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Male", "Female").forEach { option ->
                            val isSelected = sex == option
                            Surface(
                                onClick = { sex = option },
                                shape = RoundedCornerShape(999.dp),
                                color = if (isSelected) colors.primary else Color.Transparent,
                                border = BorderStroke(1.dp, if (isSelected) colors.primary else colors.border)
                            ) {
                                Text(
                                    text = option,
                                    fontFamily = Inter,
                                    fontSize = 13.sp,
                                    color = if (isSelected) colors.onPrimary else colors.textPrimary,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Relationship
                OutlinedTextField(
                    value = relationship,
                    onValueChange = { relationship = it; errorMsg = null },
                    label = { Text("Relationship to Head *") },
                    placeholder = { Text("e.g. Head, Spouse, Child") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Head", "Spouse", "Child", "Parent", "Sibling", "Other").forEach { option ->
                        val isSelected = relationship.equals(option, ignoreCase = true)
                        Surface(
                            onClick = { relationship = option },
                            shape = RoundedCornerShape(999.dp),
                            color = if (isSelected) colors.primary else Color.Transparent,
                            border = BorderStroke(1.dp, if (isSelected) colors.primary else colors.border)
                        ) {
                            Text(
                                text = option,
                                fontFamily = Inter,
                                fontSize = 12.sp,
                                color = if (isSelected) colors.onPrimary else colors.textPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = contactNumber,
                    onValueChange = { contactNumber = it },
                    label = { Text("Contact Number (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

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
                    if (firstName.isBlank()) {
                        errorMsg = "Please enter first name."
                        return@Button
                    }
                    if (lastName.isBlank()) {
                        errorMsg = "Please enter last name."
                        return@Button
                    }
                    if (relationship.isBlank()) {
                        errorMsg = "Please specify relationship to head."
                        return@Button
                    }

                    isSubmitting = true
                    scope.launch {
                        val now = System.currentTimeMillis()
                        val newResident = Resident(
                            residentId = UUID.randomUUID().toString(),
                            householdId = selectedHouseholdId,
                            firstName = firstName.trim(),
                            middleName = middleName.trim().ifBlank { null },
                            lastName = lastName.trim(),
                            birthDate = birthDateMillis,
                            sex = sex,
                            relationshipToHead = relationship.trim(),
                            contactNumber = contactNumber.trim().ifBlank { null },
                            isActive = true,
                            syncStatus = "PENDING",
                            createdAt = now,
                            updatedAt = now
                        )

                        residentRepo.insertResident(newResident)
                        isSubmitting = false
                        Toast.makeText(context, "Resident registered successfully.", Toast.LENGTH_SHORT).show()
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
                Text(if (isSubmitting) "Saving..." else "Register Resident")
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
fun StaffEditResidentDialog(
    resident: Resident,
    onDismiss: () -> Unit,
    onSuccess: () -> Unit,
    residentRepo: ResidentRepository,
    colors: StaffColors
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var firstName by remember { mutableStateOf(resident.firstName) }
    var middleName by remember { mutableStateOf(resident.middleName.orEmpty()) }
    var lastName by remember { mutableStateOf(resident.lastName) }
    var birthDateMillis by remember { mutableStateOf(resident.birthDate) }
    var sex by remember { mutableStateOf(resident.sex) }
    var relationship by remember { mutableStateOf(resident.relationshipToHead) }
    var contactNumber by remember { mutableStateOf(resident.contactNumber.orEmpty()) }

    var showDatePicker by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = birthDateMillis,
            yearRange = 1900..currentYear,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis <= System.currentTimeMillis()
                override fun isSelectableYear(year: Int): Boolean = year <= currentYear
            }
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    birthDateMillis = pickerState.selectedDateMillis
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
        title = { Text("Edit Resident Information", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = firstName,
                    onValueChange = { firstName = it; errorMsg = null },
                    label = { Text("First Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = middleName,
                    onValueChange = { middleName = it },
                    label = { Text("Middle Name (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = lastName,
                    onValueChange = { lastName = it; errorMsg = null },
                    label = { Text("Last Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = formatBirthDate(birthDateMillis),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Birth Date (Optional)") },
                        placeholder = { Text("Select birth date") },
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

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Sex *", fontFamily = Inter, fontSize = 12.sp, color = colors.textSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Male", "Female").forEach { option ->
                            val isSelected = sex == option
                            Surface(
                                onClick = { sex = option },
                                shape = RoundedCornerShape(999.dp),
                                color = if (isSelected) colors.primary else Color.Transparent,
                                border = BorderStroke(1.dp, if (isSelected) colors.primary else colors.border)
                            ) {
                                Text(
                                    text = option,
                                    fontFamily = Inter,
                                    fontSize = 13.sp,
                                    color = if (isSelected) colors.onPrimary else colors.textPrimary,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = relationship,
                    onValueChange = { relationship = it; errorMsg = null },
                    label = { Text("Relationship to Head *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = contactNumber,
                    onValueChange = { contactNumber = it },
                    label = { Text("Contact Number (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                errorMsg?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = StatusError)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                onClick = {
                    if (firstName.isBlank()) {
                        errorMsg = "Please enter first name."
                        return@Button
                    }
                    if (lastName.isBlank()) {
                        errorMsg = "Please enter last name."
                        return@Button
                    }
                    if (relationship.isBlank()) {
                        errorMsg = "Please specify relationship."
                        return@Button
                    }

                    isSubmitting = true
                    scope.launch {
                        val updated = resident.copy(
                            firstName = firstName.trim(),
                            middleName = middleName.trim().ifBlank { null },
                            lastName = lastName.trim(),
                            birthDate = birthDateMillis,
                            sex = sex,
                            relationshipToHead = relationship.trim(),
                            contactNumber = contactNumber.trim().ifBlank { null },
                            syncStatus = "PENDING",
                            updatedAt = System.currentTimeMillis()
                        )

                        residentRepo.updateResident(updated)
                        isSubmitting = false
                        Toast.makeText(context, "Resident details updated.", Toast.LENGTH_SHORT).show()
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
fun StaffResidentInspectionDialog(
    resident: Resident,
    householdCode: String,
    onDismiss: () -> Unit,
    onEditClick: () -> Unit,
    onArchiveClick: () -> Unit,
    onRestoreClick: () -> Unit,
    colors: StaffColors
) {
    val fullName = listOf(resident.firstName, resident.middleName.orEmpty(), resident.lastName)
        .filter { it.isNotBlank() }
        .joinToString(" ")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(if (resident.isActive) "Resident Details" else "Archived Resident Details", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = colors.primary.copy(alpha = 0.08f)),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = fullName,
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.textPrimary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = resident.relationshipToHead,
                                fontFamily = Inter,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = colors.primary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(colors.primary.copy(alpha = 0.15f))
                                    .padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                            Text(
                                text = if (resident.isActive) "ACTIVE" else "ARCHIVED",
                                fontFamily = Inter,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (resident.isActive) colors.success else StatusWarning,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background((if (resident.isActive) colors.success else StatusWarning).copy(alpha = 0.15f))
                                    .padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Home, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Household: ", fontFamily = Inter, fontSize = 13.sp, color = colors.textSecondary)
                    Text(householdCode, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
                }

                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sex: ", fontFamily = Inter, fontSize = 13.sp, color = colors.textSecondary)
                    Text(resident.sex, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
                }

                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.DateRange, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Birth Date: ", fontFamily = Inter, fontSize = 13.sp, color = colors.textSecondary)
                    Text(
                        text = "${formatBirthDate(resident.birthDate).ifBlank { "Not recorded" }} (${calculateAge(resident.birthDate)})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textPrimary
                    )
                }

                resident.contactNumber?.let { contact ->
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Phone, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Contact: ", fontFamily = Inter, fontSize = 13.sp, color = colors.textSecondary)
                        Text(contact, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (resident.isActive) {
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onEditClick()
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, colors.primary)
                        ) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Edit", color = colors.primary)
                        }

                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onArchiveClick()
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, StatusWarning)
                        ) {
                            Icon(imageVector = Icons.Default.Archive, contentDescription = null, tint = StatusWarning, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Archive", color = StatusWarning)
                        }
                    } else {
                        Button(
                            onClick = {
                                onDismiss()
                                onRestoreClick()
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
                        ) {
                            Icon(imageVector = Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Restore")
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = colors.primary)
            }
        }
    )
}

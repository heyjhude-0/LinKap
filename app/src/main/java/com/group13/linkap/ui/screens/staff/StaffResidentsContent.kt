package com.group13.linkap.ui.screens.staff

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.group13.linkap.data.local.entity.Household
import com.group13.linkap.data.local.entity.Resident
import com.group13.linkap.ui.theme.Inter
import com.group13.linkap.ui.theme.StatusWarning

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffResidentsContent(
    activeResidents: List<Resident>,
    archivedResidents: List<Resident>,
    households: List<Household>,
    isWide: Boolean,
    onRegisterClick: () -> Unit,
    onResidentClick: (Resident) -> Unit,
    colors: StaffColors
) {
    var searchQuery by remember { mutableStateOf("") }
    var tabType by remember { mutableStateOf("ACTIVE") } // ACTIVE vs ARCHIVED
    var filterHouseholdId by remember { mutableStateOf<String?>(null) }
    var sortOrder by remember { mutableStateOf("LAST_NAME_ASC") }
    var householdDropdownExpanded by remember { mutableStateOf(false) }

    val currentList = if (tabType == "ARCHIVED") archivedResidents else activeResidents

    val filteredResidents = currentList.filter { r ->
        val matchedHousehold = households.find { it.householdId == r.householdId }
        val householdCode = matchedHousehold?.householdCode.orEmpty()

        val fullName = "${r.firstName} ${r.middleName.orEmpty()} ${r.lastName}"
        val matchesQuery = fullName.contains(searchQuery, ignoreCase = true) ||
                householdCode.contains(searchQuery, ignoreCase = true) ||
                r.relationshipToHead.contains(searchQuery, ignoreCase = true)

        val matchesHousehold = filterHouseholdId == null || r.householdId == filterHouseholdId

        matchesQuery && matchesHousehold
    }.sortedWith { r1, r2 ->
        when (sortOrder) {
            "LAST_NAME_DESC" -> r2.lastName.compareTo(r1.lastName, ignoreCase = true)
            "FIRST_NAME_ASC" -> r1.firstName.compareTo(r2.firstName, ignoreCase = true)
            else -> r1.lastName.compareTo(r2.lastName, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title & Register Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Barangay Residents (${activeResidents.size})",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.primary
                )
                Text(
                    text = "Inspect and manage registered resident records.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }

            Button(
                onClick = onRegisterClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Register Resident",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Register", style = MaterialTheme.typography.labelMedium)
            }
        }

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search name, household code, or relationship") },
            leadingIcon = {
                Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = colors.textSecondary)
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = colors.textPrimary,
                unfocusedTextColor = colors.textPrimary,
                focusedContainerColor = colors.surface,
                unfocusedContainerColor = colors.surface,
                focusedBorderColor = colors.primary,
                unfocusedBorderColor = colors.border,
                cursorColor = colors.primary,
                focusedPlaceholderColor = colors.textSecondary,
                unfocusedPlaceholderColor = colors.textSecondary
            )
        )

        // Active / Archived Filter Chips & Household Filter
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = tabType == "ACTIVE",
                    onClick = { tabType = "ACTIVE" },
                    label = { Text("Active (${activeResidents.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.primary.copy(alpha = 0.15f),
                        selectedLabelColor = colors.primary
                    )
                )
                FilterChip(
                    selected = tabType == "ARCHIVED",
                    onClick = { tabType = "ARCHIVED" },
                    label = { Text("Archived (${archivedResidents.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StatusWarning.copy(alpha = 0.15f),
                        selectedLabelColor = StatusWarning
                    )
                )
            }

            // Sort Toggle
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.AutoMirrored.Filled.Sort, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                TextButton(
                    onClick = {
                        sortOrder = when (sortOrder) {
                            "LAST_NAME_ASC" -> "LAST_NAME_DESC"
                            "LAST_NAME_DESC" -> "FIRST_NAME_ASC"
                            else -> "LAST_NAME_ASC"
                        }
                    }
                ) {
                    Text(
                        text = when (sortOrder) {
                            "LAST_NAME_DESC" -> "Last Name Z-A"
                            "FIRST_NAME_ASC" -> "First Name A-Z"
                            else -> "Last Name A-Z"
                        },
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = colors.primary
                    )
                }
            }
        }

        // Household Filter Dropdown
        Box(modifier = Modifier.fillMaxWidth()) {
            val selectedHouseholdName = households.find { it.householdId == filterHouseholdId }?.let { "${it.householdCode} · Purok ${it.purok}" } ?: "All Households"
            OutlinedTextField(
                value = selectedHouseholdName,
                onValueChange = {},
                readOnly = true,
                label = { Text("Filter by Household") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = householdDropdownExpanded) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { householdDropdownExpanded = true }
            )

            DropdownMenu(
                expanded = householdDropdownExpanded,
                onDismissRequest = { householdDropdownExpanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("All Households") },
                    onClick = {
                        filterHouseholdId = null
                        householdDropdownExpanded = false
                    }
                )
                households.forEach { h ->
                    DropdownMenuItem(
                        text = { Text("${h.householdCode} · Purok ${h.purok}") },
                        onClick = {
                            filterHouseholdId = h.householdId
                            householdDropdownExpanded = false
                        }
                    )
                }
            }
        }

        if (filteredResidents.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (currentList.isEmpty()) "No ${tabType.lowercase()} residents registered." else "No matching residents found.",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Try adjusting your search query or household filter.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            if (isWide) {
                val chunks = filteredResidents.chunked(2)
                chunks.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { resident ->
                            val matchedH = households.find { it.householdId == resident.householdId }
                            StaffResidentCardItem(
                                resident = resident,
                                householdCode = matchedH?.householdCode ?: "HH",
                                colors = colors,
                                modifier = Modifier.weight(1f),
                                onClick = { onResidentClick(resident) }
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    filteredResidents.forEach { resident ->
                        val matchedH = households.find { it.householdId == resident.householdId }
                        StaffResidentCardItem(
                            resident = resident,
                            householdCode = matchedH?.householdCode ?: "HH",
                            colors = colors,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onResidentClick(resident) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StaffResidentCardItem(
    resident: Resident,
    householdCode: String,
    colors: StaffColors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val name = listOf(resident.firstName, resident.middleName.orEmpty(), resident.lastName)
        .filter { it.isNotBlank() }
        .joinToString(" ")

    val initials = listOfNotNull(
        resident.firstName.firstOrNull(),
        resident.lastName.firstOrNull()
    ).joinToString("").uppercase()

    Card(
        modifier = modifier.clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (!resident.isActive) StatusWarning.copy(alpha = 0.5f) else colors.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(colors.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials.ifBlank { "R" },
                    fontFamily = Inter,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = colors.primary
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(6.dp))

                    if (!resident.isActive) {
                        Text(
                            text = "ARCHIVED",
                            fontFamily = Inter,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = StatusWarning,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(StatusWarning.copy(alpha = 0.12f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = resident.relationshipToHead,
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = colors.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(colors.primary.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Home, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = householdCode,
                            fontFamily = Inter,
                            fontSize = 12.sp,
                            color = colors.textSecondary
                        )
                    }
                }
            }
        }
    }
}

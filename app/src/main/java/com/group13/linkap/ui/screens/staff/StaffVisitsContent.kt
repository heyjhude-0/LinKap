package com.group13.linkap.ui.screens.staff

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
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
import com.group13.linkap.data.local.entity.Visit
import com.group13.linkap.ui.theme.Inter
import com.group13.linkap.ui.theme.StatusError
import com.group13.linkap.ui.theme.StatusWarning
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffVisitsContent(
    visits: List<Visit>,
    households: List<Household>,
    isWide: Boolean,
    onVisitClick: (Visit) -> Unit,
    colors: StaffColors
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedSyncFilter by remember { mutableStateOf("ALL") }
    var selectedCategoryFilter by remember { mutableStateOf<String?>(null) }
    var sortOrder by remember { mutableStateOf("NEWEST") }
    var categoryDropdownExpanded by remember { mutableStateOf(false) }

    val categories = remember(visits) {
        visits.map { it.visitCategory }.distinct().sorted()
    }

    val filteredVisits = visits.filter { v ->
        val matchedHousehold = households.find { it.householdId == v.householdId }
        val householdCode = matchedHousehold?.householdCode.orEmpty()
        val notes = v.notes.orEmpty()

        val matchesQuery = householdCode.contains(searchQuery, ignoreCase = true) ||
                v.visitCategory.contains(searchQuery, ignoreCase = true) ||
                notes.contains(searchQuery, ignoreCase = true)

        val matchesSync = when (selectedSyncFilter) {
            "SYNCED" -> v.syncStatus.equals("SYNCED", ignoreCase = true)
            "PENDING" -> v.syncStatus.equals("PENDING", ignoreCase = true)
            "FAILED" -> v.syncStatus.equals("FAILED", ignoreCase = true)
            else -> true
        }

        val matchesCategory = selectedCategoryFilter == null || v.visitCategory == selectedCategoryFilter

        matchesQuery && matchesSync && matchesCategory
    }.sortedWith { v1, v2 ->
        if (sortOrder == "OLDEST") {
            v1.visitDate.compareTo(v2.visitDate)
        } else {
            v2.visitDate.compareTo(v1.visitDate)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Headline
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Barangay Field Visits (${visits.size})",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.primary
            )
            Text(
                text = "Monitor and inspect field visits recorded by BHWs in your assigned barangay.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
        }

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search household code, category, or notes") },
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

        // Sync Status Filter Chips & Sort Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = selectedSyncFilter == "ALL",
                    onClick = { selectedSyncFilter = "ALL" },
                    label = { Text("All", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.primary.copy(alpha = 0.15f),
                        selectedLabelColor = colors.primary
                    )
                )
                FilterChip(
                    selected = selectedSyncFilter == "SYNCED",
                    onClick = { selectedSyncFilter = "SYNCED" },
                    label = { Text("Synced", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.success.copy(alpha = 0.15f),
                        selectedLabelColor = colors.success
                    )
                )
                FilterChip(
                    selected = selectedSyncFilter == "PENDING",
                    onClick = { selectedSyncFilter = "PENDING" },
                    label = { Text("Pending", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StatusWarning.copy(alpha = 0.15f),
                        selectedLabelColor = StatusWarning
                    )
                )
                FilterChip(
                    selected = selectedSyncFilter == "FAILED",
                    onClick = { selectedSyncFilter = "FAILED" },
                    label = { Text("Failed", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StatusError.copy(alpha = 0.15f),
                        selectedLabelColor = StatusError
                    )
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Sort Toggle
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.AutoMirrored.Filled.Sort, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                TextButton(
                    onClick = {
                        sortOrder = if (sortOrder == "NEWEST") "OLDEST" else "NEWEST"
                    }
                ) {
                    Text(
                        text = if (sortOrder == "NEWEST") "Newest" else "Oldest",
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = colors.primary
                    )
                }
            }
        }

        // Category Filter Dropdown
        if (categories.isNotEmpty()) {
            Box(modifier = Modifier.fillMaxWidth()) {
                val selectedCategoryName = selectedCategoryFilter ?: "All Visit Categories"
                OutlinedTextField(
                    value = selectedCategoryName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Filter by Category") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryDropdownExpanded) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { categoryDropdownExpanded = true }
                )

                DropdownMenu(
                    expanded = categoryDropdownExpanded,
                    onDismissRequest = { categoryDropdownExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("All Visit Categories") },
                        onClick = {
                            selectedCategoryFilter = null
                            categoryDropdownExpanded = false
                        }
                    )
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat) },
                            onClick = {
                                selectedCategoryFilter = cat
                                categoryDropdownExpanded = false
                            }
                        )
                    }
                }
            }
        }

        if (filteredVisits.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (visits.isEmpty()) "No field visits recorded in this barangay." else "No matching field visits found.",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Try adjusting your search query, status, or category filter.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            if (isWide) {
                val chunks = filteredVisits.chunked(2)
                chunks.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { visit ->
                            val matchedH = households.find { it.householdId == visit.householdId }
                            StaffVisitCardItem(
                                visit = visit,
                                householdCode = matchedH?.householdCode ?: "HH",
                                colors = colors,
                                modifier = Modifier.weight(1f),
                                onClick = { onVisitClick(visit) }
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    filteredVisits.forEach { visit ->
                        val matchedH = households.find { it.householdId == visit.householdId }
                        StaffVisitCardItem(
                            visit = visit,
                            householdCode = matchedH?.householdCode ?: "HH",
                            colors = colors,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onVisitClick(visit) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StaffVisitCardItem(
    visit: Visit,
    householdCode: String,
    colors: StaffColors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date(visit.visitDate))
    val isSynced = visit.syncStatus.equals("SYNCED", ignoreCase = true)
    val isFailed = visit.syncStatus.equals("FAILED", ignoreCase = true)

    val syncBadgeColor = when {
        isSynced -> colors.success
        isFailed -> StatusError
        else -> StatusWarning
    }

    Card(
        modifier = modifier.clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, colors.border),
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
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Assignment,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = visit.visitCategory,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = visit.syncStatus.uppercase(),
                        fontFamily = Inter,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = syncBadgeColor,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(syncBadgeColor.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.DateRange, contentDescription = null, tint = colors.primary, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = dateStr,
                        fontFamily = Inter,
                        fontSize = 12.sp,
                        color = colors.textPrimary
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Icon(imageVector = Icons.Default.Home, contentDescription = null, tint = colors.primary, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = householdCode,
                        fontFamily = Inter,
                        fontSize = 12.sp,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (visit.latitude != null && visit.longitude != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = colors.primary, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "GPS Tagged (${String.format("%.4f", visit.latitude)}, ${String.format("%.4f", visit.longitude)})",
                            fontFamily = Inter,
                            fontSize = 11.sp,
                            color = colors.textSecondary
                        )
                    }
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Inspect visit details",
                tint = colors.textSecondary
            )
        }
    }
}

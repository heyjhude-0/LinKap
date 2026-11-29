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
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.group13.linkap.data.local.entity.FollowUp
import com.group13.linkap.data.local.entity.Household
import com.group13.linkap.ui.theme.Inter
import com.group13.linkap.ui.theme.StatusError
import com.group13.linkap.ui.theme.StatusWarning
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StaffFollowUpsContent(
    followUps: List<FollowUp>,
    households: List<Household>,
    isWide: Boolean,
    onAddClick: () -> Unit,
    onCompleteClick: (FollowUp) -> Unit,
    onEditClick: (FollowUp) -> Unit,
    onCancelClick: (FollowUp) -> Unit,
    colors: StaffColors
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatusFilter by remember { mutableStateOf("ALL") } // ALL, PENDING, OVERDUE, COMPLETED, CANCELLED
    var sortOrder by remember { mutableStateOf("DUE_ASC") } // DUE_ASC, DUE_DESC, CREATED_DESC

    val currentTime = System.currentTimeMillis()

    val pendingCount = followUps.count { it.status.equals("PENDING", ignoreCase = true) && it.dueDate >= currentTime }
    val overdueCount = followUps.count { it.status.equals("PENDING", ignoreCase = true) && it.dueDate < currentTime }
    val completedCount = followUps.count { it.status.equals("COMPLETED", ignoreCase = true) }
    val cancelledCount = followUps.count { it.status.equals("CANCELLED", ignoreCase = true) }

    val filteredFollowUps = followUps.filter { f ->
        val matchedHousehold = households.find { it.householdId == f.householdId }
        val householdCode = matchedHousehold?.householdCode.orEmpty()
        val title = f.title
        val description = f.description.orEmpty()

        val matchesQuery = householdCode.contains(searchQuery, ignoreCase = true) ||
                title.contains(searchQuery, ignoreCase = true) ||
                description.contains(searchQuery, ignoreCase = true)

        val isOverdue = f.status.equals("PENDING", ignoreCase = true) && f.dueDate < currentTime

        val matchesStatus = when (selectedStatusFilter) {
            "PENDING" -> f.status.equals("PENDING", ignoreCase = true) && !isOverdue
            "OVERDUE" -> isOverdue
            "COMPLETED" -> f.status.equals("COMPLETED", ignoreCase = true)
            "CANCELLED" -> f.status.equals("CANCELLED", ignoreCase = true)
            else -> true
        }

        matchesQuery && matchesStatus
    }.sortedWith { f1, f2 ->
        when (sortOrder) {
            "DUE_DESC" -> f2.dueDate.compareTo(f1.dueDate)
            "CREATED_DESC" -> f2.createdAt.compareTo(f1.createdAt)
            else -> f1.dueDate.compareTo(f2.dueDate)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title & Add Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Follow-up Tasks (${followUps.size})",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.primary
                )
                Text(
                    text = "Schedule, update, and track household health follow-ups.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }

            Button(
                onClick = onAddClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Follow-up",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Task", style = MaterialTheme.typography.labelMedium)
            }
        }

        // Stats Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StaffFollowUpStatCard("Pending", pendingCount, StatusWarning, colors, Modifier.weight(1f))
            StaffFollowUpStatCard("Overdue", overdueCount, StatusError, colors, Modifier.weight(1f))
            StaffFollowUpStatCard("Completed", completedCount, colors.success, colors, Modifier.weight(1f))
            StaffFollowUpStatCard("Cancelled", cancelledCount, colors.textSecondary, colors, Modifier.weight(1f))
        }

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search household code, title, or description") },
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

        // Status Filter Chips Row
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
                    selected = selectedStatusFilter == "ALL",
                    onClick = { selectedStatusFilter = "ALL" },
                    label = { Text("All", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.primary.copy(alpha = 0.15f),
                        selectedLabelColor = colors.primary
                    )
                )
                FilterChip(
                    selected = selectedStatusFilter == "PENDING",
                    onClick = { selectedStatusFilter = "PENDING" },
                    label = { Text("Pending ($pendingCount)", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StatusWarning.copy(alpha = 0.15f),
                        selectedLabelColor = StatusWarning
                    )
                )
                FilterChip(
                    selected = selectedStatusFilter == "OVERDUE",
                    onClick = { selectedStatusFilter = "OVERDUE" },
                    label = { Text("Overdue ($overdueCount)", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StatusError.copy(alpha = 0.15f),
                        selectedLabelColor = StatusError
                    )
                )
                FilterChip(
                    selected = selectedStatusFilter == "COMPLETED",
                    onClick = { selectedStatusFilter = "COMPLETED" },
                    label = { Text("Completed ($completedCount)", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.success.copy(alpha = 0.15f),
                        selectedLabelColor = colors.success
                    )
                )
                FilterChip(
                    selected = selectedStatusFilter == "CANCELLED",
                    onClick = { selectedStatusFilter = "CANCELLED" },
                    label = { Text("Cancelled ($cancelledCount)", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.textSecondary.copy(alpha = 0.15f),
                        selectedLabelColor = colors.textSecondary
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
                        sortOrder = when (sortOrder) {
                            "DUE_ASC" -> "DUE_DESC"
                            "DUE_DESC" -> "CREATED_DESC"
                            else -> "DUE_ASC"
                        }
                    }
                ) {
                    Text(
                        text = when (sortOrder) {
                            "DUE_DESC" -> "Furthest Due"
                            "CREATED_DESC" -> "Newest Created"
                            else -> "Nearest Due"
                        },
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = colors.primary
                    )
                }
            }
        }

        if (filteredFollowUps.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (followUps.isEmpty()) "No follow-up tasks scheduled." else "No matching follow-ups found.",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Try adjusting your search query or status filter.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            if (isWide) {
                val chunks = filteredFollowUps.chunked(2)
                chunks.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { followUp ->
                            val matchedH = households.find { it.householdId == followUp.householdId }
                            StaffFollowUpCardItem(
                                followUp = followUp,
                                householdCode = matchedH?.householdCode ?: "HH",
                                currentTime = currentTime,
                                colors = colors,
                                modifier = Modifier.weight(1f),
                                onCompleteClick = { onCompleteClick(followUp) },
                                onEditClick = { onEditClick(followUp) },
                                onCancelClick = { onCancelClick(followUp) }
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    filteredFollowUps.forEach { followUp ->
                        val matchedH = households.find { it.householdId == followUp.householdId }
                        StaffFollowUpCardItem(
                            followUp = followUp,
                            householdCode = matchedH?.householdCode ?: "HH",
                            currentTime = currentTime,
                            colors = colors,
                            modifier = Modifier.fillMaxWidth(),
                            onCompleteClick = { onCompleteClick(followUp) },
                            onEditClick = { onEditClick(followUp) },
                            onCancelClick = { onCancelClick(followUp) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StaffFollowUpStatCard(
    label: String,
    count: Int,
    accentColor: Color,
    colors: StaffColors,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, colors.border)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = label,
                    fontFamily = Inter,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary
            )
        }
    }
}

@Composable
private fun StaffFollowUpCardItem(
    followUp: FollowUp,
    householdCode: String,
    currentTime: Long,
    colors: StaffColors,
    onCompleteClick: () -> Unit,
    onEditClick: () -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date(followUp.dueDate))
    val isPending = followUp.status.equals("PENDING", ignoreCase = true)
    val isOverdue = isPending && followUp.dueDate < currentTime
    val isCompleted = followUp.status.equals("COMPLETED", ignoreCase = true)
    val isCancelled = followUp.status.equals("CANCELLED", ignoreCase = true)

    val displayStatus = when {
        isCompleted -> "COMPLETED"
        isCancelled -> "CANCELLED"
        isOverdue -> "OVERDUE"
        else -> "PENDING"
    }

    val badgeColor = when {
        isCompleted -> colors.success
        isOverdue -> StatusError
        isCancelled -> colors.textSecondary
        else -> StatusWarning
    }

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (isOverdue) StatusError.copy(alpha = 0.5f) else colors.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header: Household Badge & Status Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = householdCode,
                    fontFamily = Inter,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = colors.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(colors.primary.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = displayStatus,
                        fontFamily = Inter,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = badgeColor,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(badgeColor.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )

                    if (isPending) {
                        IconButton(onClick = onEditClick, modifier = Modifier.size(28.dp)) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit Task", tint = colors.primary, modifier = Modifier.size(16.dp))
                        }
                        IconButton(onClick = onCancelClick, modifier = Modifier.size(28.dp)) {
                            Icon(imageVector = Icons.Default.Cancel, contentDescription = "Cancel Task", tint = StatusError, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            // Title & Description
            Text(
                text = followUp.title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            followUp.description?.takeIf { it.isNotBlank() }?.let { desc ->
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Due Date
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.DateRange, contentDescription = null, tint = if (isOverdue) StatusError else colors.primary, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Due: $dateStr",
                    fontFamily = Inter,
                    fontSize = 12.sp,
                    color = if (isOverdue) StatusError else colors.textPrimary,
                    fontWeight = if (isOverdue) FontWeight.Bold else FontWeight.Normal
                )
            }

            // Action Button for Pending/Overdue tasks
            if (isPending) {
                Spacer(modifier = Modifier.height(2.dp))
                Button(
                    onClick = onCompleteClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Mark as Completed", fontSize = 13.sp)
                }
            }
        }
    }
}

package com.group13.linkap.ui.screens.followups

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.group13.linkap.data.local.entity.FollowUp
import com.group13.linkap.data.local.entity.Household
import com.group13.linkap.ui.theme.BackgroundDark
import com.group13.linkap.ui.theme.GreenPrimary
import com.group13.linkap.ui.theme.GreenPrimaryDark
import com.group13.linkap.ui.theme.Inter
import com.group13.linkap.ui.theme.StatusError
import com.group13.linkap.ui.theme.StatusWarning
import com.group13.linkap.ui.theme.SurfaceDark
import com.group13.linkap.ui.theme.SurfaceLight
import com.group13.linkap.ui.theme.TextPrimary
import com.group13.linkap.ui.theme.TextPrimaryDark
import com.group13.linkap.ui.theme.TextSecondary
import com.group13.linkap.ui.theme.TextSecondaryDark
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * FollowUpScreen with improved statistic cards, elevated add button,
 * status filter chips, and redesigned cards.
 */
@Composable
fun FollowUpScreen(
    followUps: List<FollowUp>,
    households: List<Household>,
    onAddClick: () -> Unit,
    onComplete: (FollowUp) -> Unit,
    onDelete: (FollowUp) -> Unit
) {
    var followUpToDelete by remember { mutableStateOf<FollowUp?>(null) }
    var selectedFilter by remember { mutableStateOf("ALL") }

    val currentTime = System.currentTimeMillis()

    val pending = followUps.count {
        it.status == "PENDING" && it.dueDate >= currentTime
    }

    val overdue = followUps.count {
        it.status == "PENDING" && it.dueDate < currentTime
    }

    val completed = followUps.count {
        it.status == "COMPLETED"
    }

    val filteredFollowUps = followUps.filter { followUp ->
        val isOverdue = followUp.status == "PENDING" && followUp.dueDate < currentTime
        val isPending = followUp.status == "PENDING" && !isOverdue
        val isCompleted = followUp.status == "COMPLETED"

        when (selectedFilter) {
            "PENDING" -> isPending
            "OVERDUE" -> isOverdue
            "COMPLETED" -> isCompleted
            else -> true
        }
    }

    val dark = isSystemInDarkTheme()
    val surface = if (dark) SurfaceDark else SurfaceLight
    val primary = if (dark) GreenPrimaryDark else GreenPrimary
    val onPrimary = if (dark) BackgroundDark else Color.White
    val textPrimary = if (dark) TextPrimaryDark else TextPrimary
    val textSecondary = if (dark) TextSecondaryDark else TextSecondary
    val border = if (dark) Color(0xFF2A3A30) else Color(0xFFD5E5DB)
    val pendingColor = if (dark) StatusWarning else Color(0xFF8A5A00)
    val completedColor = if (dark) GreenPrimaryDark else Color(0xFF256B00)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Follow-up Management",
                style = MaterialTheme.typography.headlineMedium,
                color = primary
            )

            Text(
                text = "Monitor and manage scheduled household follow-ups.",
                style = MaterialTheme.typography.bodyMedium,
                color = textSecondary
            )
        }

        // Add Follow-up Button with elevation
        Button(
            onClick = onAddClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = primary,
                contentColor = onPrimary
            )
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(22.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "Add Follow-up",
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold)
            )
        }

        // Statistics Cards Row with consistent height and tinted backgrounds
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FollowUpStatCard(
                label = "Pending",
                count = pending,
                accent = pendingColor,
                surface = surface,
                border = border,
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                icon = Icons.Default.Schedule,
                modifier = Modifier.weight(1f)
            )
            FollowUpStatCard(
                label = "Overdue",
                count = overdue,
                accent = StatusError,
                surface = surface,
                border = border,
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                icon = Icons.Default.Warning,
                modifier = Modifier.weight(1f)
            )
            FollowUpStatCard(
                label = "Completed",
                count = completed,
                accent = completedColor,
                surface = surface,
                border = border,
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                icon = Icons.Default.CheckCircle,
                modifier = Modifier.weight(1f)
            )
        }

        // Status Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedFilter == "ALL",
                onClick = { selectedFilter = "ALL" },
                label = { Text("All (${followUps.size})") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = primary.copy(alpha = 0.15f),
                    selectedLabelColor = primary
                )
            )
            FilterChip(
                selected = selectedFilter == "PENDING",
                onClick = { selectedFilter = "PENDING" },
                label = { Text("Pending ($pending)") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = pendingColor.copy(alpha = 0.15f),
                    selectedLabelColor = pendingColor
                )
            )
            FilterChip(
                selected = selectedFilter == "OVERDUE",
                onClick = { selectedFilter = "OVERDUE" },
                label = { Text("Overdue ($overdue)") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = StatusError.copy(alpha = 0.15f),
                    selectedLabelColor = StatusError
                )
            )
            FilterChip(
                selected = selectedFilter == "COMPLETED",
                onClick = { selectedFilter = "COMPLETED" },
                label = { Text("Completed ($completed)") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = completedColor.copy(alpha = 0.15f),
                    selectedLabelColor = completedColor
                )
            )
        }

        Text(
            text = "Follow-ups (${filteredFollowUps.size})",
            style = MaterialTheme.typography.titleMedium,
            color = textPrimary
        )

        if (filteredFollowUps.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        tint = primary,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (followUps.isEmpty()) "No follow-up tasks yet." else "No follow-ups match this filter.",
                    style = MaterialTheme.typography.titleMedium,
                    color = textPrimary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = if (followUps.isEmpty()) "Tap Add Follow-up to schedule one." else "Try selecting a different status filter.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = textSecondary,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                filteredFollowUps.forEach { followUp ->
                    val householdCode = households.find {
                        it.householdId == followUp.householdId
                    }?.householdCode ?: "Unknown household"

                    FollowUpCard(
                        followUp = followUp,
                        householdCode = householdCode,
                        isOverdue = followUp.status == "PENDING" &&
                                followUp.dueDate < System.currentTimeMillis(),
                        surface = surface,
                        primary = primary,
                        onPrimary = onPrimary,
                        border = border,
                        textPrimary = textPrimary,
                        textSecondary = textSecondary,
                        pendingColor = pendingColor,
                        completedColor = completedColor,
                        onComplete = {
                            onComplete(
                                followUp.copy(
                                    status = "COMPLETED",
                                    updatedAt = System.currentTimeMillis()
                                )
                            )
                        },
                        onDeleteClick = {
                            followUpToDelete = followUp
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }

    followUpToDelete?.let { followUp ->
        AlertDialog(
            onDismissRequest = { followUpToDelete = null },
            containerColor = surface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "Delete Follow-up",
                    style = MaterialTheme.typography.titleLarge,
                    color = textPrimary
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete \"${followUp.title}\"? This action cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete(followUp)
                        followUpToDelete = null
                    }
                ) {
                    Text(
                        text = "Delete",
                        color = StatusError,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { followUpToDelete = null }
                ) {
                    Text(
                        text = "Cancel",
                        color = primary,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        )
    }
}

@Composable
private fun FollowUpStatCard(
    label: String,
    count: Int,
    accent: Color,
    surface: Color,
    border: Color,
    textPrimary: Color,
    textSecondary: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(96.dp),
        colors = CardDefaults.cardColors(containerColor = surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, border),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(accent.copy(alpha = 0.06f))
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = label,
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = textSecondary,
                        maxLines = 1
                    )
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )
            }
        }
    }
}

@Composable
private fun FollowUpCard(
    followUp: FollowUp,
    householdCode: String,
    isOverdue: Boolean,
    surface: Color,
    primary: Color,
    onPrimary: Color,
    border: Color,
    textPrimary: Color,
    textSecondary: Color,
    pendingColor: Color,
    completedColor: Color,
    onComplete: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val dateFormat = SimpleDateFormat(
        "MMM dd, yyyy",
        Locale.getDefault()
    )

    val dueDate = dateFormat.format(Date(followUp.dueDate))

    val status = when {
        followUp.status == "COMPLETED" -> "Completed"
        isOverdue -> "Overdue"
        else -> "Pending"
    }

    val statusColor = when (status) {
        "Completed" -> completedColor
        "Overdue" -> StatusError
        else -> pendingColor
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (isOverdue) 1.5.dp else 1.dp,
            color = if (isOverdue) StatusError.copy(alpha = 0.6f) else border
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Household code as a small badge
                Text(
                    text = householdCode,
                    fontFamily = Inter,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(primary.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                )

                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Follow-up",
                        tint = StatusError,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = followUp.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )

                followUp.description?.let {
                    if (it.isNotBlank()) {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodyMedium,
                            color = textSecondary
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        tint = primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Due: $dueDate",
                        fontFamily = Inter,
                        fontSize = 12.sp,
                        color = textSecondary
                    )
                }

                Text(
                    text = status.uppercase(),
                    fontFamily = Inter,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 0.5.sp,
                    color = statusColor,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(statusColor.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
            }

            if (followUp.status == "PENDING") {
                Spacer(modifier = Modifier.height(2.dp))

                Button(
                    onClick = onComplete,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primary,
                        contentColor = onPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Mark as Completed",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

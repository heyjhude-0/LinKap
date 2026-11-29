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
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import com.group13.linkap.data.model.UserProfile
import com.group13.linkap.ui.theme.Inter
import com.group13.linkap.ui.theme.StatusError
import com.group13.linkap.ui.theme.StatusWarning

@Composable
fun StaffBhwContent(
    bhwProfiles: List<UserProfile>,
    isLoading: Boolean,
    errorMessage: String?,
    isWide: Boolean,
    onBhwClick: (UserProfile) -> Unit,
    onToggleStatusClick: (UserProfile) -> Unit,
    colors: StaffColors
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatusFilter by remember { mutableStateOf("ALL") } // ALL, ACTIVE, INACTIVE
    var sortOrder by remember { mutableStateOf("NAME_ASC") }

    val activeCount = bhwProfiles.count { it.isActive }
    val inactiveCount = bhwProfiles.count { !it.isActive }

    val filteredProfiles = bhwProfiles.filter { b ->
        val matchesQuery = b.fullName.contains(searchQuery, ignoreCase = true) ||
                b.email.contains(searchQuery, ignoreCase = true)

        val matchesStatus = when (selectedStatusFilter) {
            "ACTIVE" -> b.isActive
            "INACTIVE" -> !b.isActive
            else -> true
        }

        matchesQuery && matchesStatus
    }.sortedWith { b1, b2 ->
        if (sortOrder == "NAME_DESC") {
            b2.fullName.compareTo(b1.fullName, ignoreCase = true)
        } else {
            b1.fullName.compareTo(b2.fullName, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Headline
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Barangay Health Workers (${bhwProfiles.size})",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.primary
            )
            Text(
                text = "Inspect and manage BHW account authorizations in your barangay.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
        }

        // Stats Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StaffBhwStatCard("Total BHWs", bhwProfiles.size, colors.primary, colors, Modifier.weight(1f))
            StaffBhwStatCard("Active Accounts", activeCount, colors.success, colors, Modifier.weight(1f))
            StaffBhwStatCard("Deactivated", inactiveCount, StatusError, colors, Modifier.weight(1f))
        }

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search BHW name or email address") },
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

        // Status Filters & Sort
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
                    selected = selectedStatusFilter == "ACTIVE",
                    onClick = { selectedStatusFilter = "ACTIVE" },
                    label = { Text("Active ($activeCount)", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.success.copy(alpha = 0.15f),
                        selectedLabelColor = colors.success
                    )
                )
                FilterChip(
                    selected = selectedStatusFilter == "INACTIVE",
                    onClick = { selectedStatusFilter = "INACTIVE" },
                    label = { Text("Deactivated ($inactiveCount)", fontSize = 12.sp) },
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
                        sortOrder = if (sortOrder == "NAME_ASC") "NAME_DESC" else "NAME_ASC"
                    }
                ) {
                    Text(
                        text = if (sortOrder == "NAME_ASC") "Name A-Z" else "Name Z-A",
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = colors.primary
                    )
                }
            }
        }

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = colors.primary)
            }
        } else if (errorMessage != null) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = StatusError,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        } else if (filteredProfiles.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (bhwProfiles.isEmpty()) "No BHW accounts registered in this barangay." else "No matching BHW accounts found.",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Verify that BHW accounts have been registered with barangay ID.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            if (isWide) {
                val chunks = filteredProfiles.chunked(2)
                chunks.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { bhw ->
                            StaffBhwCardItem(
                                bhw = bhw,
                                colors = colors,
                                modifier = Modifier.weight(1f),
                                onClick = { onBhwClick(bhw) },
                                onToggleClick = { onToggleStatusClick(bhw) }
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    filteredProfiles.forEach { bhw ->
                        StaffBhwCardItem(
                            bhw = bhw,
                            colors = colors,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onBhwClick(bhw) },
                            onToggleClick = { onToggleStatusClick(bhw) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StaffBhwStatCard(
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
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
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
                style = MaterialTheme.typography.headlineLarge,
                color = colors.textPrimary
            )
        }
    }
}

@Composable
private fun StaffBhwCardItem(
    bhw: UserProfile,
    colors: StaffColors,
    onClick: () -> Unit,
    onToggleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val initials = listOfNotNull(
        bhw.fullName.firstOrNull()
    ).joinToString("").uppercase()

    val badgeColor = if (bhw.isActive) colors.success else StatusError

    Card(
        modifier = modifier.clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (!bhw.isActive) StatusError.copy(alpha = 0.5f) else colors.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                        text = initials.ifBlank { "B" },
                        fontFamily = Inter,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = colors.primary
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = bhw.fullName,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        Text(
                            text = if (bhw.isActive) "ACTIVE" else "DEACTIVATED",
                            fontFamily = Inter,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = badgeColor,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(badgeColor.copy(alpha = 0.12f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Email, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = bhw.email,
                            fontFamily = Inter,
                            fontSize = 12.sp,
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, colors.primary)
                ) {
                    Icon(imageVector = Icons.Default.Badge, contentDescription = null, tint = colors.primary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Inspect", color = colors.primary, fontSize = 12.sp)
                }

                if (bhw.isActive) {
                    OutlinedButton(
                        onClick = onToggleClick,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, StatusError)
                    ) {
                        Icon(imageVector = Icons.Default.Block, contentDescription = null, tint = StatusError, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Deactivate", color = StatusError, fontSize = 12.sp)
                    }
                } else {
                    Button(
                        onClick = onToggleClick,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Activate", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

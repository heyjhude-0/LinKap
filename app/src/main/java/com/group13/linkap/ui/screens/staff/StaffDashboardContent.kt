package com.group13.linkap.ui.screens.staff

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.group13.linkap.data.local.entity.FollowUp
import com.group13.linkap.data.local.entity.Household
import com.group13.linkap.data.local.entity.Resident
import com.group13.linkap.data.local.entity.Visit
import com.group13.linkap.ui.components.SyncStatusCard
import com.group13.linkap.ui.theme.Inter
import com.group13.linkap.ui.theme.StatusInfo
import com.group13.linkap.ui.theme.StatusWarning

@Composable
fun StaffDashboardContent(
    households: List<Household>,
    residents: List<Resident>,
    visits: List<Visit>,
    followUps: List<FollowUp>,
    isWide: Boolean,
    colors: StaffColors
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = if (isWide) 28.dp else 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Responsive Hero Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = colors.heroBackground
        ) {
            Column(modifier = Modifier.padding(if (isWide) 24.dp else 20.dp)) {
                Text(
                    text = "BARANGAY HEALTH STAFF PORTAL",
                    fontFamily = Inter,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp,
                    color = colors.heroText.copy(alpha = 0.85f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Monitoring Dashboard",
                    style = if (isWide) MaterialTheme.typography.displaySmall else MaterialTheme.typography.headlineLarge,
                    color = colors.heroText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Barangay Health Center Monitoring & Oversight",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.heroText.copy(alpha = 0.9f)
                )
            }
        }

        // Cloud Sync Card
        SyncStatusCard(
            households = households,
            residents = residents,
            visits = visits,
            followUps = followUps
        )

        // Overview Stats Title
        Text(
            text = "Barangay Overview",
            style = MaterialTheme.typography.titleLarge,
            color = colors.textPrimary
        )

        // Responsive Stats Grid Layout
        if (isWide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StaffStatCard("Households", households.size.toString(), colors.primary, colors, Modifier.weight(1f))
                StaffStatCard("Residents", residents.size.toString(), StatusInfo, colors, Modifier.weight(1f))
                StaffStatCard("Field Visits", visits.size.toString(), colors.primary, colors, Modifier.weight(1f))
                StaffStatCard("Follow-ups", followUps.count { it.status == "PENDING" }.toString(), StatusWarning, colors, Modifier.weight(1f))
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StaffStatCard("Households", households.size.toString(), colors.primary, colors, Modifier.weight(1f))
                StaffStatCard("Residents", residents.size.toString(), StatusInfo, colors, Modifier.weight(1f))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StaffStatCard("Field Visits", visits.size.toString(), colors.primary, colors, Modifier.weight(1f))
                StaffStatCard("Follow-ups", followUps.count { it.status == "PENDING" }.toString(), StatusWarning, colors, Modifier.weight(1f))
            }
        }

        // Responsive Section Cards
        if (isWide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StaffSectionCard(
                    title = "BHW Management",
                    description = "Monitor health workers assigned to this barangay.",
                    icon = Icons.Default.Group,
                    colors = colors,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Active BHWs in Barangay: 2 Workers",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textPrimary
                    )
                }

                StaffSectionCard(
                    title = "Barangay Health Reports",
                    description = "Summary of health visits and household follow-ups.",
                    icon = Icons.Default.Analytics,
                    colors = colors,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Completion Rate: ${if (visits.isNotEmpty()) "100%" else "N/A"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textPrimary
                    )
                }
            }
        } else {
            StaffSectionCard(
                title = "BHW Management",
                description = "Monitor health workers assigned to this barangay.",
                icon = Icons.Default.Group,
                colors = colors
            ) {
                Text(
                    text = "Active BHWs in Barangay: 2 Workers",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary
                )
            }

            StaffSectionCard(
                title = "Barangay Health Reports",
                description = "Summary of health visits and household follow-ups.",
                icon = Icons.Default.Analytics,
                colors = colors
            ) {
                Text(
                    text = "Completion Rate: ${if (visits.isNotEmpty()) "100%" else "N/A"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary
                )
            }
        }
    }
}

@Composable
fun StaffStatCard(
    label: String,
    value: String,
    accentColor: Color,
    colors: StaffColors,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, colors.border)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge,
                color = accentColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                fontFamily = Inter,
                fontSize = 13.sp,
                color = colors.textSecondary
            )
        }
    }
}

@Composable
fun StaffSectionCard(
    title: String,
    description: String,
    icon: ImageVector,
    colors: StaffColors,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, colors.border)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(colors.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Text(
                        text = description,
                        fontFamily = Inter,
                        fontSize = 12.sp,
                        color = colors.textSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            content()
        }
    }
}

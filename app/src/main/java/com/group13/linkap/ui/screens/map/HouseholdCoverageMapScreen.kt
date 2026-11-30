package com.group13.linkap.ui.screens.map

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.group13.linkap.data.local.entity.Household
import com.group13.linkap.ui.theme.BackgroundDark
import com.group13.linkap.ui.theme.Inter
import com.group13.linkap.ui.theme.StatusError
import com.group13.linkap.ui.theme.StatusWarning
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.Marker
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HouseholdCoverageMapScreen(
    state: CoverageMapState,
    onBackClick: () -> Unit,
    onRecordVisitClick: (String) -> Unit,
    onInspectHouseholdClick: (Household) -> Unit,
    colors: CoverageMapColors = rememberCoverageMapColors()
) {
    var viewMode by remember { mutableStateOf("MAP") } // "MAP" vs "LIST"
    var mapType by remember { mutableStateOf("GOOGLE") } // "GOOGLE" vs "OSM" vs "SPATIAL"
    var selectedHouseholdCoverage by remember { mutableStateOf<HouseholdWithCoverage?>(null) }
    var showUnmappedList by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        // Top Toolbar
        Surface(
            color = colors.surface,
            shadowElevation = 1.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Household Coverage Map",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        maxLines = 1
                    )
                    Text(
                        text = "${state.coveragePercentage}% Barangay Visited",
                        fontFamily = Inter,
                        fontSize = 12.sp,
                        color = colors.success,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Map vs List Mode Switch
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    FilterChip(
                        selected = viewMode == "MAP",
                        onClick = { viewMode = "MAP" },
                        label = {
                            Icon(imageVector = Icons.Default.Map, contentDescription = "Map View", modifier = Modifier.size(16.dp))
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.primary,
                            selectedLabelColor = colors.onPrimary
                        )
                    )
                    FilterChip(
                        selected = viewMode == "LIST",
                        onClick = { viewMode = "LIST" },
                        label = {
                            Icon(imageVector = Icons.AutoMirrored.Filled.List, contentDescription = "List View", modifier = Modifier.size(16.dp))
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.primary,
                            selectedLabelColor = colors.onPrimary
                        )
                    )
                }
            }
        }

        if (state.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = colors.primary)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header Coverage Summary Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = colors.surface),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, colors.border)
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
                            Text(
                                text = "Barangay Coverage Overview",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "${state.coveragePercentage}%",
                                style = MaterialTheme.typography.headlineMedium,
                                color = colors.primary
                            )
                        }

                        LinearProgressIndicator(
                            progress = { (state.coveragePercentage / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = colors.success,
                            trackColor = colors.border
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CoverageStatBadge("Total", state.totalCount.toString(), colors.primary, colors, Modifier.weight(1f))
                            CoverageStatBadge("Visited", state.visitedCount.toString(), colors.success, colors, Modifier.weight(1f))
                            CoverageStatBadge("Not Visited", state.notVisitedCount.toString(), StatusWarning, colors, Modifier.weight(1f))
                            CoverageStatBadge("No GPS", state.unmappedCount.toString(), colors.textSecondary, colors, Modifier.weight(1f))
                        }
                    }
                }

                if (viewMode == "MAP") {
                    // Map Type Toggle Row (Google Maps vs OSM vs Spatial Grid)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Geographical Layer",
                            fontFamily = Inter,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = colors.textPrimary
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = mapType == "GOOGLE",
                                onClick = { mapType = "GOOGLE" },
                                label = { Text("Google Map", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colors.primary.copy(alpha = 0.15f),
                                    selectedLabelColor = colors.primary
                                )
                            )
                            FilterChip(
                                selected = mapType == "OSM",
                                onClick = { mapType = "OSM" },
                                label = { Text("OpenStreet", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colors.primary.copy(alpha = 0.15f),
                                    selectedLabelColor = colors.primary
                                )
                            )
                            FilterChip(
                                selected = mapType == "SPATIAL",
                                onClick = { mapType = "SPATIAL" },
                                label = { Text("Spatial Grid", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colors.primary.copy(alpha = 0.15f),
                                    selectedLabelColor = colors.primary
                                )
                            )
                        }
                    }

                    when (mapType) {
                        "GOOGLE" -> GoogleMapCoverageView(
                            householdsWithGps = state.householdsWithGps,
                            selectedCoverage = selectedHouseholdCoverage,
                            onSelectCoverage = { selectedHouseholdCoverage = it },
                            colors = colors
                        )
                        "OSM" -> OsmdroidTileView(
                            householdsWithGps = state.householdsWithGps,
                            selectedCoverage = selectedHouseholdCoverage,
                            onSelectCoverage = { selectedHouseholdCoverage = it },
                            colors = colors
                        )
                        else -> BarangaySpatialCoverageMap(
                            householdsWithGps = state.householdsWithGps,
                            selectedCoverage = selectedHouseholdCoverage,
                            onSelectCoverage = { selectedHouseholdCoverage = it },
                            colors = colors
                        )
                    }
                }

                // Selected Marker Inspection Card (if tapped on map)
                selectedHouseholdCoverage?.let { coverage ->
                    CoverageHouseholdInspectionCard(
                        coverage = coverage,
                        colors = colors,
                        onClose = { selectedHouseholdCoverage = null },
                        onRecordVisit = { onRecordVisitClick(coverage.household.householdId) },
                        onInspectDetails = { onInspectHouseholdClick(coverage.household) }
                    )
                }

                // Unmapped Households (No GPS) Section
                if (state.householdsWithoutGps.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = colors.surface),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, colors.border)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showUnmappedList = !showUnmappedList },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.LocationOff, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Households Without GPS (${state.unmappedCount})",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.textPrimary
                                    )
                                }
                                Text(
                                    text = if (showUnmappedList) "Hide" else "Show List",
                                    fontFamily = Inter,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = colors.primary
                                )
                            }

                            if (showUnmappedList) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    state.householdsWithoutGps.forEach { item ->
                                        UnmappedHouseholdRow(
                                            coverage = item,
                                            colors = colors,
                                            onRecordVisit = { onRecordVisitClick(item.household.householdId) },
                                            onInspectDetails = { onInspectHouseholdClick(item.household) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Full Coverage List View (when List Mode active)
                if (viewMode == "LIST") {
                    Text(
                        text = "Barangay Households Coverage List",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        (state.householdsWithGps + state.householdsWithoutGps).forEach { item ->
                            CoverageHouseholdInspectionCard(
                                coverage = item,
                                colors = colors,
                                onClose = null,
                                onRecordVisit = { onRecordVisitClick(item.household.householdId) },
                                onInspectDetails = { onInspectHouseholdClick(item.household) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GoogleMapCoverageView(
    householdsWithGps: List<HouseholdWithCoverage>,
    selectedCoverage: HouseholdWithCoverage?,
    onSelectCoverage: (HouseholdWithCoverage) -> Unit,
    colors: CoverageMapColors
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(380.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.5.dp, colors.primary)
    ) {
        if (householdsWithGps.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No households with GPS coordinates registered yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(20.dp)
                )
            }
        } else {
            val defaultLatLng = remember(householdsWithGps) {
                val lats = householdsWithGps.mapNotNull { it.household.latitude }
                val lngs = householdsWithGps.mapNotNull { it.household.longitude }
                if (lats.isNotEmpty() && lngs.isNotEmpty()) {
                    LatLng(lats.average(), lngs.average())
                } else {
                    LatLng(13.7801, 121.0712)
                }
            }

            val cameraPositionState = rememberCameraPositionState {
                position = CameraPosition.fromLatLngZoom(defaultLatLng, 16.5f)
            }

            Box(modifier = Modifier.fillMaxSize()) {
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState,
                    properties = MapProperties(
                        isMyLocationEnabled = false,
                        mapType = MapType.NORMAL
                    ),
                    uiSettings = MapUiSettings(
                        zoomControlsEnabled = true,
                        compassEnabled = true
                    )
                ) {
                    householdsWithGps.forEach { item ->
                        val h = item.household
                        val lat = h.latitude ?: return@forEach
                        val lng = h.longitude ?: return@forEach
                        val isSelected = selectedCoverage?.household?.householdId == h.householdId
                        val pinColor = if (item.isVisited) colors.success else StatusWarning

                        MarkerComposable(
                            state = MarkerState(position = LatLng(lat, lng)),
                            title = h.householdCode,
                            snippet = if (item.isVisited) "Visited (${item.visitCount} visits)" else "Not Visited Yet",
                            onClick = {
                                onSelectCoverage(item)
                                true
                            }
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (isSelected) pinColor else pinColor.copy(alpha = 0.92f),
                                    border = BorderStroke(if (isSelected) 2.5.dp else 1.5.dp, Color.White),
                                    shadowElevation = if (isSelected) 8.dp else 3.dp,
                                    modifier = Modifier.size(if (isSelected) 36.dp else 28.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (item.isVisited) Icons.Default.Check else Icons.Default.Home,
                                            contentDescription = h.householdCode,
                                            tint = Color.White,
                                            modifier = Modifier.size(if (isSelected) 18.dp else 14.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(2.dp))

                                Text(
                                    text = h.householdCode,
                                    fontFamily = Inter,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = colors.textPrimary,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(colors.surface.copy(alpha = 0.92f))
                                        .padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OsmdroidTileView(
    householdsWithGps: List<HouseholdWithCoverage>,
    selectedCoverage: HouseholdWithCoverage?,
    onSelectCoverage: (HouseholdWithCoverage) -> Unit,
    colors: CoverageMapColors
) {
    LaunchedEffect(Unit) {
        Configuration.getInstance().userAgentValue = "LinKap-AndroidApp/1.0 (com.group13.linkap; barangay health worker app)"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(380.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.5.dp, colors.primary)
    ) {
        if (householdsWithGps.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No households with GPS coordinates registered yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(20.dp)
                )
            }
        } else {
            val lats = householdsWithGps.mapNotNull { it.household.latitude }
            val lngs = householdsWithGps.mapNotNull { it.household.longitude }

            val avgLat = if (lats.isNotEmpty()) lats.average() else 13.7801
            val avgLng = if (lngs.isNotEmpty()) lngs.average() else 121.0712

            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    org.osmdroid.views.MapView(ctx).apply {
                        setTileSource(TileSourceFactory.MAPNIK)
                        setMultiTouchControls(true)
                        controller.setZoom(16.5)
                        controller.setCenter(GeoPoint(avgLat, avgLng))

                        householdsWithGps.forEach { item ->
                            val h = item.household
                            val lat = h.latitude ?: return@forEach
                            val lng = h.longitude ?: return@forEach

                            val marker = Marker(this).apply {
                                position = GeoPoint(lat, lng)
                                title = "${h.householdCode} (${if (item.isVisited) "Visited" else "Not Visited"})"
                                snippet = "Purok ${h.purok} · Barangay ${h.barangay}"
                                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                setOnMarkerClickListener { _, _ ->
                                    onSelectCoverage(item)
                                    true
                                }
                            }
                            overlays.add(marker)
                        }
                    }
                },
                update = { mapView ->
                    mapView.overlays.clear()
                    householdsWithGps.forEach { item ->
                        val h = item.household
                        val lat = h.latitude ?: return@forEach
                        val lng = h.longitude ?: return@forEach

                        val marker = Marker(mapView).apply {
                            position = GeoPoint(lat, lng)
                            title = "${h.householdCode} (${if (item.isVisited) "Visited" else "Not Visited"})"
                            snippet = "Purok ${h.purok} · Barangay ${h.barangay}"
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                            setOnMarkerClickListener { _, _ ->
                                onSelectCoverage(item)
                                true
                            }
                        }
                        mapView.overlays.add(marker)
                    }
                    mapView.invalidate()
                }
            )
        }
    }
}

@Composable
private fun BarangaySpatialCoverageMap(
    householdsWithGps: List<HouseholdWithCoverage>,
    selectedCoverage: HouseholdWithCoverage?,
    onSelectCoverage: (HouseholdWithCoverage) -> Unit,
    colors: CoverageMapColors
) {
    var zoomLevel by remember { mutableFloatStateOf(1.0f) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(380.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.5.dp, colors.primary)
    ) {
        if (householdsWithGps.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No households with GPS coordinates registered yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(20.dp)
                )
            }
        } else {
            val lats = householdsWithGps.mapNotNull { it.household.latitude }
            val lngs = householdsWithGps.mapNotNull { it.household.longitude }

            val minLat = lats.minOrNull() ?: 13.7800
            val maxLat = lats.maxOrNull() ?: 13.7810
            val minLng = lngs.minOrNull() ?: 121.0700
            val maxLng = lngs.maxOrNull() ?: 121.0710

            val latSpan = (maxLat - minLat).coerceAtLeast(0.0005)
            val lngSpan = (maxLng - minLng).coerceAtLeast(0.0005)

            val roadColor = if (colors.background == BackgroundDark) Color(0xFF2E3D35) else Color(0xFFDFE7E2)

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(if (colors.background == BackgroundDark) Color(0xFF1B2621) else Color(0xFFEAF1EC))
            ) {
                val containerWidth = maxWidth
                val containerHeight = maxHeight

                // Stylized Spatial Grid Canvas
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Draw Barangay Road / Grid Network
                    for (i in 1..6) {
                        val x = size.width * (i / 7f)
                        drawLine(
                            color = roadColor,
                            start = Offset(x, 0f),
                            end = Offset(x, size.height),
                            strokeWidth = 3f * zoomLevel
                        )
                    }

                    for (i in 1..6) {
                        val y = size.height * (i / 7f)
                        drawLine(
                            color = roadColor,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 3f * zoomLevel
                        )
                    }

                    // Diagonal Main Barangay Road
                    drawLine(
                        color = roadColor.copy(alpha = 0.8f),
                        start = Offset(0f, size.height * 0.2f),
                        end = Offset(size.width, size.height * 0.8f),
                        strokeWidth = 5f * zoomLevel
                    )
                }

                // Compass & Map Title Badge
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = colors.surface.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, colors.border)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Navigation, contentDescription = "North", tint = colors.primary, modifier = Modifier.size(14.dp))
                        Text("Barangay Spatial Grid", fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = colors.primary)
                    }
                }

                // Zoom Controls (+ / - / Reset Center)
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = colors.surface.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, colors.border)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        IconButton(
                            onClick = { zoomLevel = (zoomLevel + 0.25f).coerceAtMost(2.5f) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Text("+", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = colors.primary)
                        }
                        IconButton(
                            onClick = { zoomLevel = (zoomLevel - 0.25f).coerceAtLeast(0.75f) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Text("-", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = colors.primary)
                        }
                        IconButton(
                            onClick = { zoomLevel = 1.0f },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(imageVector = Icons.Default.CenterFocusStrong, contentDescription = "Reset Zoom", tint = colors.primary, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                // Map Markers Plotted accurately on Spatial Canvas
                householdsWithGps.forEach { item ->
                    val h = item.household
                    val lat = h.latitude ?: return@forEach
                    val lng = h.longitude ?: return@forEach

                    val rawXFrac = ((lng - minLng) / lngSpan).toFloat()
                    val rawYFrac = ((maxLat - lat) / latSpan).toFloat()

                    val xFrac = 0.5f + (rawXFrac - 0.5f) * zoomLevel
                    val yFrac = 0.5f + (rawYFrac - 0.5f) * zoomLevel

                    val isSelected = selectedCoverage?.household?.householdId == h.householdId
                    val pinColor = if (item.isVisited) colors.success else StatusWarning

                    val xOffset = containerWidth * xFrac.coerceIn(0.06f, 0.90f)
                    val yOffset = containerHeight * yFrac.coerceIn(0.06f, 0.90f)

                    Box(
                        modifier = Modifier
                            .offset(x = xOffset - 22.dp, y = yOffset - 22.dp)
                            .clickable { onSelectCoverage(item) }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (isSelected) pinColor else pinColor.copy(alpha = 0.92f),
                                border = BorderStroke(if (isSelected) 2.5.dp else 1.5.dp, Color.White),
                                shadowElevation = if (isSelected) 8.dp else 3.dp,
                                modifier = Modifier.size(if (isSelected) 36.dp else 28.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (item.isVisited) Icons.Default.Check else Icons.Default.Home,
                                        contentDescription = h.householdCode,
                                        tint = Color.White,
                                        modifier = Modifier.size(if (isSelected) 18.dp else 14.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = h.householdCode,
                                fontFamily = Inter,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = colors.textPrimary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(colors.surface.copy(alpha = 0.92f))
                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CoverageStatBadge(
    label: String,
    count: String,
    accentColor: Color,
    colors: CoverageMapColors,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = accentColor.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, fontFamily = Inter, fontSize = 10.sp, color = colors.textSecondary, maxLines = 1)
            Spacer(modifier = Modifier.height(2.dp))
            Text(count, fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = accentColor)
        }
    }
}

@Composable
private fun CoverageHouseholdInspectionCard(
    coverage: HouseholdWithCoverage,
    colors: CoverageMapColors,
    onClose: (() -> Unit)?,
    onRecordVisit: () -> Unit,
    onInspectDetails: () -> Unit
) {
    val h = coverage.household
    val statusColor = if (coverage.isVisited) colors.success else StatusWarning
    val statusText = if (coverage.isVisited) "VISITED (${coverage.visitCount} visits)" else "NOT VISITED YET"

    val lastVisitStr = coverage.lastVisitDate?.let {
        SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date(it))
    } ?: "Never"

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, statusColor.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Home, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = h.householdCode,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = statusText,
                        fontFamily = Inter,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = statusColor,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(statusColor.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )

                    if (onClose != null) {
                        Spacer(modifier = Modifier.width(6.dp))
                        TextButton(onClick = onClose) {
                            Text("Dismiss", fontSize = 11.sp, color = colors.primary)
                        }
                    }
                }
            }

            Text(
                text = "Purok ${h.purok} · ${h.street ?: "No street specified"} · Barangay ${h.barangay}",
                fontFamily = Inter,
                fontSize = 12.sp,
                color = colors.textSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Last Visit: $lastVisitStr",
                    fontFamily = Inter,
                    fontSize = 11.sp,
                    color = colors.textSecondary
                )

                if (h.latitude != null && h.longitude != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = colors.primary, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("GPS Mapped", fontFamily = Inter, fontSize = 11.sp, color = colors.primary)
                    }
                } else {
                    Text("No GPS", fontFamily = Inter, fontSize = 11.sp, color = StatusError)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onRecordVisit,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
                ) {
                    Icon(imageVector = Icons.Default.MedicalServices, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Record Visit", fontSize = 12.sp)
                }

                OutlinedButton(
                    onClick = onInspectDetails,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, colors.primary)
                ) {
                    Text("Inspect", color = colors.primary, fontSize = 12.sp)
                    Icon(imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = colors.primary, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun UnmappedHouseholdRow(
    coverage: HouseholdWithCoverage,
    colors: CoverageMapColors,
    onRecordVisit: () -> Unit,
    onInspectDetails: () -> Unit
) {
    val h = coverage.household
    val statusColor = if (coverage.isVisited) colors.success else StatusWarning

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = colors.background,
        border = BorderStroke(1.dp, colors.border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = h.householdCode,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (coverage.isVisited) "Visited" else "Not Visited",
                        fontFamily = Inter,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = statusColor
                    )
                }
                Text(
                    text = "Purok ${h.purok} · ${h.street ?: "No street"}",
                    fontFamily = Inter,
                    fontSize = 11.sp,
                    color = colors.textSecondary
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Button(
                    onClick = onRecordVisit,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
                ) {
                    Text("Visit", fontSize = 11.sp)
                }
            }
        }
    }
}

data class CoverageMapColors(
    val background: Color,
    val surface: Color,
    val primary: Color,
    val onPrimary: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val border: Color,
    val success: Color
)

@Composable
private fun rememberCoverageMapColors(): CoverageMapColors {
    val dark = androidx.compose.foundation.isSystemInDarkTheme()
    return remember(dark) {
        if (dark) {
            CoverageMapColors(
                background = com.group13.linkap.ui.theme.BackgroundDark,
                surface = com.group13.linkap.ui.theme.SurfaceDark,
                primary = com.group13.linkap.ui.theme.GreenPrimaryDark,
                onPrimary = com.group13.linkap.ui.theme.BackgroundDark,
                textPrimary = com.group13.linkap.ui.theme.TextPrimaryDark,
                textSecondary = com.group13.linkap.ui.theme.TextSecondaryDark,
                border = Color(0xFF2A3A30),
                success = com.group13.linkap.ui.theme.GreenPrimaryDark
            )
        } else {
            CoverageMapColors(
                background = com.group13.linkap.ui.theme.BackgroundLight,
                surface = com.group13.linkap.ui.theme.SurfaceLight,
                primary = com.group13.linkap.ui.theme.GreenPrimary,
                onPrimary = Color.White,
                textPrimary = com.group13.linkap.ui.theme.TextPrimary,
                textSecondary = com.group13.linkap.ui.theme.TextSecondary,
                border = Color(0xFFD5E5DB),
                success = Color(0xFF256B00)
            )
        }
    }
}

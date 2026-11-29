package com.group13.linkap.ui.screens.staff

import android.content.res.Configuration
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.group13.linkap.data.local.entity.FollowUp
import com.group13.linkap.data.local.entity.Household
import com.group13.linkap.data.local.entity.Resident
import com.group13.linkap.data.local.entity.Visit
import com.group13.linkap.data.model.UserProfile
import com.group13.linkap.data.repository.AuthRepository
import com.group13.linkap.di.AppModule
import com.group13.linkap.sync.FirestoreSyncEngine
import com.group13.linkap.ui.components.LinKapTopBar
import com.group13.linkap.ui.screens.followups.FollowUpViewModel
import com.group13.linkap.ui.screens.followups.FollowUpViewModelFactory
import com.group13.linkap.ui.screens.households.HouseholdViewModel
import com.group13.linkap.ui.screens.households.HouseholdViewModelFactory
import com.group13.linkap.ui.screens.profile.ProfileScreen
import com.group13.linkap.ui.screens.profile.ProfileViewModel
import com.group13.linkap.ui.screens.profile.ProfileViewModelFactory
import com.group13.linkap.ui.screens.visits.VisitDetailsScreen
import com.group13.linkap.ui.screens.visits.VisitDetailsViewModel
import com.group13.linkap.ui.screens.visits.VisitDetailsViewModelFactory
import com.group13.linkap.ui.screens.visits.VisitHistoryViewModel
import com.group13.linkap.ui.screens.visits.VisitHistoryViewModelFactory
import com.group13.linkap.ui.theme.GreenPrimary
import com.group13.linkap.ui.theme.Inter
import com.group13.linkap.ui.theme.StatusWarning
import kotlinx.coroutines.launch

enum class StaffNavItem(val title: String, val icon: ImageVector) {
    DASHBOARD("Overview", Icons.Default.Dashboard),
    HOUSEHOLDS("Households", Icons.Default.Home),
    RESIDENTS("Residents", Icons.Default.People),
    VISITS("Visits", Icons.Default.MedicalServices),
    FOLLOW_UPS("Follow-ups", Icons.AutoMirrored.Filled.Assignment),
    BHWS("BHWs", Icons.Default.Group),
    PROFILE("Profile", Icons.Default.Person)
}

@Composable
fun StaffHomeScreen(
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(StaffNavItem.DASHBOARD) }
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val scope = rememberCoroutineScope()
    val colors = rememberStaffColors()

    val householdRepo = remember(context) { AppModule.provideHouseholdRepository(context) }
    val residentRepo = remember(context) { AppModule.provideResidentRepository(context) }
    val followUpRepo = remember(context) { AppModule.provideFollowUpRepository(context) }
    val bhwRepo = remember { AppModule.provideBhwManagementRepository() }
    val sessionManager = remember(context) { AppModule.provideUserSessionManager(context) }

    val activeBarangayId = sessionManager.getBarangayId()

    val householdViewModel: HouseholdViewModel = viewModel(
        factory = HouseholdViewModelFactory(householdRepo, residentRepo)
    )
    val followUpViewModel: FollowUpViewModel = viewModel(
        factory = FollowUpViewModelFactory(followUpRepo)
    )
    val bhwViewModel: BhwManagementViewModel = viewModel(
        factory = BhwManagementViewModelFactory(bhwRepo)
    )
    val visitHistoryViewModel: VisitHistoryViewModel = viewModel(
        factory = VisitHistoryViewModelFactory(AppModule.provideVisitRepository(context))
    )
    val visitDetailsViewModel: VisitDetailsViewModel = viewModel(
        factory = VisitDetailsViewModelFactory(AppModule.provideVisitRepository(context))
    )
    val profileViewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModelFactory(AuthRepository(context))
    )

    val households by householdViewModel.households.collectAsState(initial = emptyList())
    val archivedHouseholds by remember(householdRepo) { householdRepo.getArchivedHouseholds() }.collectAsState(initial = emptyList())
    val followUps by followUpViewModel.followUps.collectAsState()
    val visits by visitHistoryViewModel.visits.collectAsState(initial = emptyList())
    val allResidents by remember(context) { residentRepo.getAllResidents() }.collectAsState(initial = emptyList())
    val archivedResidents by remember(residentRepo) { residentRepo.getArchivedResidents() }.collectAsState(initial = emptyList())
    val bhwProfiles by bhwViewModel.bhwProfiles.collectAsState()
    val isLoadingBhws by bhwViewModel.isLoading.collectAsState()
    val bhwErrorMessage by bhwViewModel.errorMessage.collectAsState()

    LaunchedEffect(activeBarangayId) {
        if (activeBarangayId.isNotBlank()) {
            bhwViewModel.loadBhwProfiles(activeBarangayId)
        }
    }

    val selectedResidents by householdViewModel.selectedResidents.collectAsState()
    val visitResidents by visitDetailsViewModel.residents.collectAsState()
    val isLoadingVisitResidents by visitDetailsViewModel.isLoading.collectAsState()

    var householdSearchQuery by remember { mutableStateOf("") }
    var selectedTabType by remember { mutableStateOf("ACTIVE") }
    var selectedSyncFilter by remember { mutableStateOf("ALL") }
    var selectedSort by remember { mutableStateOf("CODE_ASC") }
    var selectedStaffHousehold by remember { mutableStateOf<Household?>(null) }
    var selectedStaffVisit by remember { mutableStateOf<Visit?>(null) }

    // Household Dialog States
    var showRegisterDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showArchiveDialog by remember { mutableStateOf(false) }
    var showRestoreDialog by remember { mutableStateOf(false) }
    var showQrDialog by remember { mutableStateOf(false) }
    var qrHouseholdTarget by remember { mutableStateOf<Household?>(null) }

    // Resident Dialog States
    var showRegisterResidentDialog by remember { mutableStateOf(false) }
    var registerResidentHouseholdId by remember { mutableStateOf<String?>(null) }
    var showEditResidentDialog by remember { mutableStateOf(false) }
    var targetResidentForAction by remember { mutableStateOf<Resident?>(null) }
    var showInspectResidentDialog by remember { mutableStateOf(false) }
    var showArchiveResidentDialog by remember { mutableStateOf(false) }
    var showRestoreResidentDialog by remember { mutableStateOf(false) }

    // Follow-up Dialog States
    var showRegisterFollowUpDialog by remember { mutableStateOf(false) }
    var showEditFollowUpDialog by remember { mutableStateOf(false) }
    var showCancelFollowUpDialog by remember { mutableStateOf(false) }
    var targetFollowUpForAction by remember { mutableStateOf<FollowUp?>(null) }

    // BHW Dialog States
    var targetBhwForAction by remember { mutableStateOf<UserProfile?>(null) }
    var showInspectBhwDialog by remember { mutableStateOf(false) }
    var showDeactivateBhwDialog by remember { mutableStateOf(false) }
    var showActivateBhwDialog by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val isWide = maxWidth >= 550.dp || isLandscape
        val isShortHeight = maxHeight < 480.dp

        Scaffold(
            containerColor = colors.background,
            topBar = {
                Surface(
                    color = colors.surface,
                    shadowElevation = 1.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                    ) {
                        LinKapTopBar()
                    }
                }
            },
            bottomBar = {
                if (!isWide) {
                    NavigationBar(
                        containerColor = colors.surface,
                        tonalElevation = 3.dp
                    ) {
                        StaffNavItem.entries.forEach { item ->
                            val selected = selectedTab == item
                            NavigationBarItem(
                                selected = selected,
                                onClick = { selectedTab = item },
                                alwaysShowLabel = false,
                                icon = {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.title,
                                        modifier = Modifier.size(20.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.title,
                                        fontSize = 9.sp,
                                        fontFamily = Inter,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = colors.primary,
                                    selectedTextColor = colors.primary,
                                    unselectedIconColor = colors.textSecondary,
                                    unselectedTextColor = colors.textSecondary,
                                    indicatorColor = colors.primary.copy(alpha = 0.12f)
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWide) {
                    NavigationRail(
                        containerColor = colors.surface,
                        header = {
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(if (isShortHeight) 0.dp else 4.dp)
                        ) {
                            StaffNavItem.entries.forEach { item ->
                                val selected = selectedTab == item
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { selectedTab = item },
                                    icon = {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = item.title,
                                            modifier = Modifier.size(if (isShortHeight) 18.dp else 22.dp)
                                        )
                                    },
                                    label = if (isShortHeight) null else {
                                        {
                                            Text(
                                                text = item.title,
                                                fontSize = 10.sp,
                                                fontFamily = Inter,
                                                maxLines = 1
                                            )
                                        }
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = colors.primary,
                                        selectedTextColor = colors.primary,
                                        unselectedIconColor = colors.textSecondary,
                                        unselectedTextColor = colors.textSecondary,
                                        indicatorColor = colors.primary.copy(alpha = 0.12f)
                                    )
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 1100.dp)
                    ) {
                        when (selectedTab) {
                            StaffNavItem.DASHBOARD -> StaffDashboardContent(
                                households = households,
                                residents = allResidents,
                                visits = visits,
                                followUps = followUps,
                                isWide = isWide,
                                colors = colors
                            )

                            StaffNavItem.HOUSEHOLDS -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState())
                                        .padding(horizontal = if (isWide) 28.dp else 20.dp, vertical = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    if (selectedStaffHousehold != null) {
                                        StaffHouseholdDetailsContent(
                                            household = selectedStaffHousehold!!,
                                            residents = selectedResidents,
                                            onBackClick = { selectedStaffHousehold = null },
                                            onEditClick = { showEditDialog = true },
                                            onArchiveClick = { showArchiveDialog = true },
                                            onRestoreClick = { showRestoreDialog = true },
                                            onViewQrClick = {
                                                qrHouseholdTarget = selectedStaffHousehold
                                                showQrDialog = true
                                            },
                                            onAddResidentClick = {
                                                registerResidentHouseholdId = selectedStaffHousehold!!.householdId
                                                showRegisterResidentDialog = true
                                            },
                                            onInspectResidentClick = { resident ->
                                                targetResidentForAction = resident
                                                showInspectResidentDialog = true
                                            },
                                            colors = colors
                                        )
                                    } else {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Barangay Households",
                                                    style = MaterialTheme.typography.headlineMedium,
                                                    color = colors.primary
                                                )
                                                Text(
                                                    text = "Register, inspect, and manage household records.",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = colors.textSecondary
                                                )
                                            }

                                            Button(
                                                onClick = { showRegisterDialog = true },
                                                shape = RoundedCornerShape(12.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = colors.primary,
                                                    contentColor = colors.onPrimary
                                                )
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Add,
                                                    contentDescription = "Register Household",
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "Register",
                                                    style = MaterialTheme.typography.labelMedium
                                                )
                                            }
                                        }

                                        // Search Bar
                                        OutlinedTextField(
                                            value = householdSearchQuery,
                                            onValueChange = { householdSearchQuery = it },
                                            modifier = Modifier.fillMaxWidth(),
                                            placeholder = { Text("Search household code, street, or purok") },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Default.Search,
                                                    contentDescription = null,
                                                    tint = colors.textSecondary
                                                )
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

                                        // Active vs Archived & Filters
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                FilterChip(
                                                    selected = selectedTabType == "ACTIVE",
                                                    onClick = { selectedTabType = "ACTIVE" },
                                                    label = { Text("Active (${households.size})") },
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        selectedContainerColor = colors.primary.copy(alpha = 0.15f),
                                                        selectedLabelColor = colors.primary
                                                    )
                                                )
                                                FilterChip(
                                                    selected = selectedTabType == "ARCHIVED",
                                                    onClick = { selectedTabType = "ARCHIVED" },
                                                    label = { Text("Archived (${archivedHouseholds.size})") },
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        selectedContainerColor = StatusWarning.copy(alpha = 0.15f),
                                                        selectedLabelColor = StatusWarning
                                                    )
                                                )
                                            }

                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.Sort,
                                                    contentDescription = null,
                                                    tint = colors.textSecondary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                TextButton(
                                                    onClick = {
                                                        selectedSort = when (selectedSort) {
                                                            "CODE_ASC" -> "CODE_DESC"
                                                            "CODE_DESC" -> "PUROK"
                                                            else -> "CODE_ASC"
                                                        }
                                                    }
                                                ) {
                                                    Text(
                                                        text = when (selectedSort) {
                                                            "CODE_DESC" -> "Code Z-A"
                                                            "PUROK" -> "By Purok"
                                                            else -> "Code A-Z"
                                                        },
                                                        fontFamily = Inter,
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 12.sp,
                                                        color = colors.primary
                                                    )
                                                }
                                            }
                                        }

                                        val currentList = if (selectedTabType == "ARCHIVED") archivedHouseholds else households
                                        val filteredHouseholds = currentList.filter { h ->
                                            val matchesQuery = h.householdCode.contains(householdSearchQuery, ignoreCase = true) ||
                                                    (h.street?.contains(householdSearchQuery, ignoreCase = true) == true) ||
                                                    h.purok.contains(householdSearchQuery, ignoreCase = true)
                                            val matchesSync = when (selectedSyncFilter) {
                                                "SYNCED" -> h.syncStatus.equals("SYNCED", ignoreCase = true)
                                                "PENDING" -> !h.syncStatus.equals("SYNCED", ignoreCase = true)
                                                else -> true
                                            }
                                            matchesQuery && matchesSync
                                        }.sortedWith { h1, h2 ->
                                            when (selectedSort) {
                                                "CODE_DESC" -> h2.householdCode.compareTo(h1.householdCode)
                                                "PUROK" -> h1.purok.compareTo(h2.purok)
                                                else -> h1.householdCode.compareTo(h2.householdCode)
                                            }
                                        }

                                        if (filteredHouseholds.isEmpty()) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 40.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = if (currentList.isEmpty()) "No ${selectedTabType.lowercase()} households in this barangay." else "No matching households found.",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = colors.textPrimary,
                                                    textAlign = TextAlign.Center
                                                )
                                                Text(
                                                    text = "Try adjusting your search query or filter criteria.",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = colors.textSecondary,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        } else {
                                            if (isWide) {
                                                val chunks = filteredHouseholds.chunked(2)
                                                chunks.forEach { pair ->
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                                    ) {
                                                        pair.forEach { household ->
                                                            StaffHouseholdCard(
                                                                household = household,
                                                                colors = colors,
                                                                modifier = Modifier.weight(1f),
                                                                onClick = {
                                                                    householdViewModel.loadHousehold(household.householdId)
                                                                    selectedStaffHousehold = household
                                                                }
                                                            )
                                                        }
                                                        if (pair.size == 1) {
                                                            Spacer(modifier = Modifier.weight(1f))
                                                        }
                                                    }
                                                }
                                            } else {
                                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                                    filteredHouseholds.forEach { household ->
                                                        StaffHouseholdCard(
                                                            household = household,
                                                            colors = colors,
                                                            modifier = Modifier.fillMaxWidth(),
                                                            onClick = {
                                                                householdViewModel.loadHousehold(household.householdId)
                                                                selectedStaffHousehold = household
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            StaffNavItem.RESIDENTS -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState())
                                        .padding(horizontal = if (isWide) 28.dp else 20.dp, vertical = 16.dp)
                                ) {
                                    StaffResidentsContent(
                                        activeResidents = allResidents,
                                        archivedResidents = archivedResidents,
                                        households = households,
                                        isWide = isWide,
                                        onRegisterClick = {
                                            registerResidentHouseholdId = null
                                            showRegisterResidentDialog = true
                                        },
                                        onResidentClick = { resident ->
                                            targetResidentForAction = resident
                                            showInspectResidentDialog = true
                                        },
                                        colors = colors
                                    )
                                }
                            }

                            StaffNavItem.VISITS -> {
                                if (selectedStaffVisit != null) {
                                    val matchedH = households.find { it.householdId == selectedStaffVisit!!.householdId }
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        VisitDetailsScreen(
                                            visit = selectedStaffVisit!!,
                                            household = matchedH,
                                            residents = visitResidents,
                                            isLoadingResidents = isLoadingVisitResidents,
                                            onBackClick = { selectedStaffVisit = null }
                                        )
                                    }
                                } else {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .verticalScroll(rememberScrollState())
                                            .padding(horizontal = if (isWide) 28.dp else 20.dp, vertical = 16.dp)
                                    ) {
                                        StaffVisitsContent(
                                            visits = visits,
                                            households = households,
                                            isWide = isWide,
                                            onVisitClick = { visit ->
                                                visitDetailsViewModel.loadResidents(visit.visitId)
                                                selectedStaffVisit = visit
                                            },
                                            colors = colors
                                        )
                                    }
                                }
                            }

                            StaffNavItem.FOLLOW_UPS -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState())
                                        .padding(horizontal = if (isWide) 28.dp else 20.dp, vertical = 16.dp)
                                ) {
                                    StaffFollowUpsContent(
                                        followUps = followUps,
                                        households = households,
                                        isWide = isWide,
                                        onAddClick = {
                                            showRegisterFollowUpDialog = true
                                        },
                                        onCompleteClick = { followUp ->
                                            followUpViewModel.updateFollowUp(
                                                followUp.copy(
                                                    status = "COMPLETED",
                                                    syncStatus = "PENDING",
                                                    updatedAt = System.currentTimeMillis()
                                                )
                                            )
                                            Toast.makeText(context, "Follow-up marked as completed.", Toast.LENGTH_SHORT).show()
                                            scope.launch { FirestoreSyncEngine(context).performSync() }
                                        },
                                        onEditClick = { followUp ->
                                            targetFollowUpForAction = followUp
                                            showEditFollowUpDialog = true
                                        },
                                        onCancelClick = { followUp ->
                                            targetFollowUpForAction = followUp
                                            showCancelFollowUpDialog = true
                                        },
                                        colors = colors
                                    )
                                }
                            }

                            StaffNavItem.BHWS -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState())
                                        .padding(horizontal = if (isWide) 28.dp else 20.dp, vertical = 16.dp)
                                ) {
                                    StaffBhwContent(
                                        bhwProfiles = bhwProfiles,
                                        isLoading = isLoadingBhws,
                                        errorMessage = bhwErrorMessage,
                                        isWide = isWide,
                                        onBhwClick = { bhw ->
                                            targetBhwForAction = bhw
                                            showInspectBhwDialog = true
                                        },
                                        onToggleStatusClick = { bhw ->
                                            targetBhwForAction = bhw
                                            if (bhw.isActive) {
                                                showDeactivateBhwDialog = true
                                            } else {
                                                showActivateBhwDialog = true
                                            }
                                        },
                                        colors = colors
                                    )
                                }
                            }



                            StaffNavItem.PROFILE -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState())
                                        .padding(horizontal = if (isWide) 28.dp else 20.dp, vertical = 16.dp)
                                ) {
                                    ProfileScreen(
                                        viewModel = profileViewModel,
                                        onLogout = onLogout
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Household Dialogs
    if (showRegisterDialog) {
        StaffRegisterHouseholdDialog(
            onDismiss = { showRegisterDialog = false },
            onSuccess = { registeredHousehold ->
                showRegisterDialog = false
                qrHouseholdTarget = registeredHousehold
                showQrDialog = true
                scope.launch {
                    FirestoreSyncEngine(context).performSync()
                }
            },
            householdRepo = householdRepo,
            sessionManager = sessionManager,
            colors = colors
        )
    }

    if (showEditDialog && selectedStaffHousehold != null) {
        StaffEditHouseholdDialog(
            household = selectedStaffHousehold!!,
            onDismiss = { showEditDialog = false },
            onSuccess = { updated ->
                showEditDialog = false
                selectedStaffHousehold = updated
                Toast.makeText(context, "Household updated successfully.", Toast.LENGTH_SHORT).show()
                scope.launch {
                    FirestoreSyncEngine(context).performSync()
                }
            },
            householdRepo = householdRepo,
            colors = colors
        )
    }

    if (showArchiveDialog && selectedStaffHousehold != null) {
        AlertDialog(
            onDismissRequest = { showArchiveDialog = false },
            containerColor = colors.surface,
            shape = RoundedCornerShape(20.dp),
            title = { Text("Archive Household", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary) },
            text = {
                Text(
                    text = "Are you sure you want to archive household \"${selectedStaffHousehold!!.householdCode}\"?\n\nIt will be moved to the Archived list. All historical residents, visits, and follow-ups will be safely retained.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val targetId = selectedStaffHousehold!!.householdId
                        showArchiveDialog = false
                        selectedStaffHousehold = null
                        scope.launch {
                            householdRepo.archiveHousehold(targetId)
                            Toast.makeText(context, "Household archived.", Toast.LENGTH_SHORT).show()
                            FirestoreSyncEngine(context).performSync()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusWarning, contentColor = Color.White)
                ) {
                    Text("Archive")
                }
            },
            dismissButton = {
                TextButton(onClick = { showArchiveDialog = false }) {
                    Text("Cancel", color = colors.primary)
                }
            }
        )
    }

    if (showRestoreDialog && selectedStaffHousehold != null) {
        AlertDialog(
            onDismissRequest = { showRestoreDialog = false },
            containerColor = colors.surface,
            shape = RoundedCornerShape(20.dp),
            title = { Text("Restore Household", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary) },
            text = {
                Text(
                    text = "Restore household \"${selectedStaffHousehold!!.householdCode}\" back to active status?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val targetId = selectedStaffHousehold!!.householdId
                        showRestoreDialog = false
                        selectedStaffHousehold = null
                        scope.launch {
                            householdRepo.restoreHousehold(targetId)
                            Toast.makeText(context, "Household restored.", Toast.LENGTH_SHORT).show()
                            FirestoreSyncEngine(context).performSync()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
                ) {
                    Text("Restore")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreDialog = false }) {
                    Text("Cancel", color = colors.primary)
                }
            }
        )
    }

    if (showQrDialog && qrHouseholdTarget != null) {
        StaffHouseholdQrDialog(
            household = qrHouseholdTarget!!,
            onDismiss = {
                showQrDialog = false
                qrHouseholdTarget = null
            },
            colors = colors
        )
    }

    // Resident Dialogs
    if (showRegisterResidentDialog) {
        StaffRegisterResidentDialog(
            initialHouseholdId = registerResidentHouseholdId,
            households = households,
            onDismiss = { showRegisterResidentDialog = false },
            onSuccess = {
                showRegisterResidentDialog = false
                if (selectedStaffHousehold != null) {
                    householdViewModel.loadHousehold(selectedStaffHousehold!!.householdId)
                }
            },
            residentRepo = residentRepo,
            colors = colors
        )
    }

    if (showEditResidentDialog && targetResidentForAction != null) {
        StaffEditResidentDialog(
            resident = targetResidentForAction!!,
            onDismiss = { showEditResidentDialog = false },
            onSuccess = {
                showEditResidentDialog = false
                targetResidentForAction = null
                if (selectedStaffHousehold != null) {
                    householdViewModel.loadHousehold(selectedStaffHousehold!!.householdId)
                }
            },
            residentRepo = residentRepo,
            colors = colors
        )
    }

    if (showInspectResidentDialog && targetResidentForAction != null) {
        val matchedCode = households.find { it.householdId == targetResidentForAction!!.householdId }?.householdCode ?: "Unknown"
        StaffResidentInspectionDialog(
            resident = targetResidentForAction!!,
            householdCode = matchedCode,
            onDismiss = { showInspectResidentDialog = false },
            onEditClick = {
                showEditResidentDialog = true
            },
            onArchiveClick = {
                showArchiveResidentDialog = true
            },
            onRestoreClick = {
                showRestoreResidentDialog = true
            },
            colors = colors
        )
    }

    if (showArchiveResidentDialog && targetResidentForAction != null) {
        AlertDialog(
            onDismissRequest = { showArchiveResidentDialog = false },
            containerColor = colors.surface,
            shape = RoundedCornerShape(20.dp),
            title = { Text("Archive Resident", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary) },
            text = {
                Text(
                    text = "Are you sure you want to archive resident \"${targetResidentForAction!!.firstName} ${targetResidentForAction!!.lastName}\"?\n\nThey will be moved to the Archived list. All historical visits and follow-up records will be safely retained.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val residentId = targetResidentForAction!!.residentId
                        showArchiveResidentDialog = false
                        targetResidentForAction = null
                        scope.launch {
                            residentRepo.archiveResident(residentId)
                            Toast.makeText(context, "Resident archived.", Toast.LENGTH_SHORT).show()
                            if (selectedStaffHousehold != null) {
                                householdViewModel.loadHousehold(selectedStaffHousehold!!.householdId)
                            }
                            FirestoreSyncEngine(context).performSync()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusWarning, contentColor = Color.White)
                ) {
                    Text("Archive")
                }
            },
            dismissButton = {
                TextButton(onClick = { showArchiveResidentDialog = false }) {
                    Text("Cancel", color = colors.primary)
                }
            }
        )
    }

    if (showRestoreResidentDialog && targetResidentForAction != null) {
        AlertDialog(
            onDismissRequest = { showRestoreResidentDialog = false },
            containerColor = colors.surface,
            shape = RoundedCornerShape(20.dp),
            title = { Text("Restore Resident", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary) },
            text = {
                Text(
                    text = "Restore resident \"${targetResidentForAction!!.firstName} ${targetResidentForAction!!.lastName}\" back to active status?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val residentId = targetResidentForAction!!.residentId
                        showRestoreResidentDialog = false
                        targetResidentForAction = null
                        scope.launch {
                            residentRepo.restoreResident(residentId)
                            Toast.makeText(context, "Resident restored.", Toast.LENGTH_SHORT).show()
                            if (selectedStaffHousehold != null) {
                                householdViewModel.loadHousehold(selectedStaffHousehold!!.householdId)
                            }
                            FirestoreSyncEngine(context).performSync()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
                ) {
                    Text("Restore")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreResidentDialog = false }) {
                    Text("Cancel", color = colors.primary)
                }
            }
        )
    }

    // Follow-up Dialogs
    if (showRegisterFollowUpDialog) {
        StaffRegisterFollowUpDialog(
            households = households,
            onDismiss = { showRegisterFollowUpDialog = false },
            onSuccess = {
                showRegisterFollowUpDialog = false
            },
            followUpRepo = followUpRepo,
            colors = colors
        )
    }

    if (showEditFollowUpDialog && targetFollowUpForAction != null) {
        StaffEditFollowUpDialog(
            followUp = targetFollowUpForAction!!,
            onDismiss = { showEditFollowUpDialog = false },
            onSuccess = {
                showEditFollowUpDialog = false
                targetFollowUpForAction = null
            },
            followUpRepo = followUpRepo,
            colors = colors
        )
    }

    if (showCancelFollowUpDialog && targetFollowUpForAction != null) {
        StaffCancelFollowUpDialog(
            followUp = targetFollowUpForAction!!,
            onDismiss = { showCancelFollowUpDialog = false },
            onSuccess = {
                showCancelFollowUpDialog = false
                targetFollowUpForAction = null
            },
            followUpRepo = followUpRepo,
            colors = colors
        )
    }

    // BHW Management Dialogs (Stage 4)
    if (showInspectBhwDialog && targetBhwForAction != null) {
        StaffBhwInspectionDialog(
            bhw = targetBhwForAction!!,
            onDismiss = { showInspectBhwDialog = false },
            onDeactivateClick = {
                showDeactivateBhwDialog = true
            },
            onActivateClick = {
                showActivateBhwDialog = true
            },
            colors = colors
        )
    }

    if (showDeactivateBhwDialog && targetBhwForAction != null) {
        StaffBhwDeactivateDialog(
            bhw = targetBhwForAction!!,
            onDismiss = { showDeactivateBhwDialog = false },
            onConfirm = {
                val uid = targetBhwForAction!!.uid
                showDeactivateBhwDialog = false
                bhwViewModel.updateBhwStatus(uid, isActive = false, barangayId = activeBarangayId) { success, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
                targetBhwForAction = null
            },
            colors = colors
        )
    }

    if (showActivateBhwDialog && targetBhwForAction != null) {
        StaffBhwActivateDialog(
            bhw = targetBhwForAction!!,
            onDismiss = { showActivateBhwDialog = false },
            onConfirm = {
                val uid = targetBhwForAction!!.uid
                showActivateBhwDialog = false
                bhwViewModel.updateBhwStatus(uid, isActive = true, barangayId = activeBarangayId) { success, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
                targetBhwForAction = null
            },
            colors = colors
        )
    }
}

@Composable
private fun StaffHouseholdCard(
    household: Household,
    colors: StaffColors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isSynced = household.syncStatus.equals("SYNCED", ignoreCase = true)
    val syncBadgeColor = if (isSynced) colors.success else StatusWarning

    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        border = BorderStroke(1.dp, if (household.isArchived) StatusWarning.copy(alpha = 0.5f) else colors.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(colors.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = household.householdCode,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(8.dp))

                    if (household.isArchived) {
                        Text(
                            text = "ARCHIVED",
                            fontFamily = Inter,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = StatusWarning,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(StatusWarning.copy(alpha = 0.12f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    } else {
                        Text(
                            text = if (isSynced) "SYNCED" else "PENDING",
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
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = household.purok,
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

                    Text(
                        text = household.street ?: "No street specified",
                        fontFamily = Inter,
                        fontSize = 12.sp,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (household.latitude != null && household.longitude != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "GPS: ${String.format("%.4f", household.latitude)}, ${String.format("%.4f", household.longitude)}",
                            fontFamily = Inter,
                            fontSize = 11.sp,
                            color = colors.textSecondary
                        )
                    }
                }
            }

            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = "Inspect household",
                tint = colors.textSecondary
            )
        }
    }
}

@Composable
private fun StaffHouseholdDetailsContent(
    household: Household,
    residents: List<Resident>,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onArchiveClick: () -> Unit,
    onRestoreClick: () -> Unit,
    onViewQrClick: () -> Unit,
    onAddResidentClick: () -> Unit,
    onInspectResidentClick: (Resident) -> Unit,
    colors: StaffColors
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Back Button
        OutlinedButton(
            onClick = onBackClick,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, colors.primary)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = colors.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Back to Households",
                color = colors.primary,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }

        // Hero Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = colors.heroBackground
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(colors.heroText.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = null,
                            tint = colors.heroText,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {
                        Text(
                            text = if (household.isArchived) "ARCHIVED HOUSEHOLD" else "HOUSEHOLD INSPECTION",
                            fontFamily = Inter,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            letterSpacing = 1.sp,
                            color = colors.heroText.copy(alpha = 0.85f)
                        )
                        Text(
                            text = household.householdCode,
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.heroText
                        )
                        Text(
                            text = "ID: ${household.householdId}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.heroText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Purok: ${household.purok}",
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = colors.heroText,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(colors.heroText.copy(alpha = 0.15f))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    )

                    val isSynced = household.syncStatus.equals("SYNCED", ignoreCase = true)
                    Text(
                        text = if (household.isArchived) "ARCHIVED" else if (isSynced) "SYNCED" else "PENDING",
                        fontFamily = Inter,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = colors.heroText,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(colors.heroText.copy(alpha = 0.15f))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Action Buttons Row (QR, Edit, Archive/Restore)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onViewQrClick,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
            ) {
                Icon(imageVector = Icons.Default.QrCode, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("QR Code", fontSize = 13.sp)
            }

            if (!household.isArchived) {
                OutlinedButton(
                    onClick = onEditClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colors.primary)
                ) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Edit", color = colors.primary, fontSize = 13.sp)
                }

                OutlinedButton(
                    onClick = onArchiveClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, StatusWarning)
                ) {
                    Icon(imageVector = Icons.Default.Archive, contentDescription = null, tint = StatusWarning, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Archive", color = StatusWarning, fontSize = 13.sp)
                }
            } else {
                Button(
                    onClick = onRestoreClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
                ) {
                    Icon(imageVector = Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Restore", fontSize = 13.sp)
                }
            }
        }

        // Info Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, colors.border)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Household Details",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )

                Row(modifier = Modifier.fillMaxWidth()) {
                    Text("Purok", fontFamily = Inter, fontSize = 13.sp, color = colors.textSecondary, modifier = Modifier.weight(0.4f))
                    Text(household.purok, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary, modifier = Modifier.weight(0.6f))
                }

                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(colors.border))

                Row(modifier = Modifier.fillMaxWidth()) {
                    Text("Street / Sitio", fontFamily = Inter, fontSize = 13.sp, color = colors.textSecondary, modifier = Modifier.weight(0.4f))
                    Text(household.street ?: "Not specified", style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary, modifier = Modifier.weight(0.6f))
                }

                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(colors.border))

                Row(modifier = Modifier.fillMaxWidth()) {
                    Text("Barangay", fontFamily = Inter, fontSize = 13.sp, color = colors.textSecondary, modifier = Modifier.weight(0.4f))
                    Text(household.barangay, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary, modifier = Modifier.weight(0.6f))
                }
            }
        }

        // Location Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, colors.border)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "GPS Coordinates",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                }

                Row(modifier = Modifier.fillMaxWidth()) {
                    Text("Latitude", fontFamily = Inter, fontSize = 13.sp, color = colors.textSecondary, modifier = Modifier.weight(0.4f))
                    Text(household.latitude?.toString() ?: "Not recorded", style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary, modifier = Modifier.weight(0.6f))
                }

                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(colors.border))

                Row(modifier = Modifier.fillMaxWidth()) {
                    Text("Longitude", fontFamily = Inter, fontSize = 13.sp, color = colors.textSecondary, modifier = Modifier.weight(0.4f))
                    Text(household.longitude?.toString() ?: "Not recorded", style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary, modifier = Modifier.weight(0.6f))
                }
            }
        }

        // Members Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, colors.border)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(colors.primary.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Household Members (${residents.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                    }

                    if (!household.isArchived) {
                        Button(
                            onClick = onAddResidentClick,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = "Add Resident", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Member", fontSize = 12.sp)
                        }
                    }
                }

                if (residents.isEmpty()) {
                    Text(
                        text = "No residents registered in this household yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    residents.forEachIndexed { index, resident ->
                        if (index > 0) {
                            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(colors.border))
                        }
                        StaffResidentRow(
                            resident = resident,
                            colors = colors,
                            onClick = { onInspectResidentClick(resident) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StaffResidentRow(
    resident: Resident,
    colors: StaffColors,
    onClick: () -> Unit = {}
) {
    val fullName = listOf(resident.firstName, resident.middleName.orEmpty(), resident.lastName)
        .filter { it.isNotBlank() }
        .joinToString(" ")

    val initials = listOfNotNull(
        resident.firstName.firstOrNull(),
        resident.lastName.firstOrNull()
    ).joinToString("").uppercase()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(colors.primary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials.ifBlank { "R" },
                fontFamily = Inter,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = colors.primary
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = fullName,
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary
            )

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

                Text(
                    text = resident.sex,
                    fontFamily = Inter,
                    fontSize = 12.sp,
                    color = colors.textSecondary
                )
            }
        }

        Icon(imageVector = Icons.Default.KeyboardArrowRight, contentDescription = "Inspect resident", tint = colors.textSecondary)
    }
}

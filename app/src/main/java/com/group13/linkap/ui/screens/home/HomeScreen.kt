package com.group13.linkap.ui.screens.home

import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.ui.graphics.Brush
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.group13.linkap.R
import com.group13.linkap.data.local.entity.FollowUp
import com.group13.linkap.data.local.entity.Household
import com.group13.linkap.data.local.entity.Resident
import com.group13.linkap.data.local.entity.Visit
import com.group13.linkap.data.model.UserProfile
import com.group13.linkap.data.repository.AuthRepository
import com.group13.linkap.di.AppModule
import com.group13.linkap.sync.ConnectivityObserver
import com.group13.linkap.ui.components.BottomNavItem
import com.group13.linkap.ui.components.BottomNavigationBar
import com.group13.linkap.ui.components.LinKapTopBar
import com.group13.linkap.ui.components.SecondaryTopBar
import com.group13.linkap.ui.components.SyncStatusCard
import com.group13.linkap.ui.screens.followups.AddFollowUpScreen
import com.group13.linkap.ui.screens.followups.FollowUpScreen
import com.group13.linkap.ui.screens.followups.FollowUpViewModel
import com.group13.linkap.ui.screens.followups.FollowUpViewModelFactory
import com.group13.linkap.ui.screens.households.EditResidentScreen
import com.group13.linkap.ui.screens.households.EditResidentViewModel
import com.group13.linkap.ui.screens.households.EditResidentViewModelFactory
import com.group13.linkap.ui.screens.households.HouseholdDetailsScreen
import com.group13.linkap.ui.screens.households.HouseholdScreen
import com.group13.linkap.ui.screens.households.HouseholdViewModel
import com.group13.linkap.ui.screens.households.HouseholdViewModelFactory
import com.group13.linkap.ui.screens.households.RegisterHouseholdScreen
import com.group13.linkap.ui.screens.households.RegisterHouseholdViewModel
import com.group13.linkap.ui.screens.households.RegisterHouseholdViewModelFactory
import com.group13.linkap.ui.screens.households.RegisterResidentScreen
import com.group13.linkap.ui.screens.households.RegisterResidentViewModel
import com.group13.linkap.ui.screens.households.RegisterResidentViewModelFactory
import com.group13.linkap.ui.screens.map.CoverageMapViewModel
import com.group13.linkap.ui.screens.map.CoverageMapViewModelFactory
import com.group13.linkap.ui.screens.map.HouseholdCoverageMapScreen
import com.group13.linkap.ui.screens.profile.ProfileScreen
import com.group13.linkap.ui.screens.profile.ProfileViewModel
import com.group13.linkap.ui.screens.profile.ProfileViewModelFactory
import com.group13.linkap.ui.screens.scanner.QrScannerScreen
import com.group13.linkap.ui.screens.visits.FieldVisitScreen
import com.group13.linkap.ui.screens.visits.FieldVisitViewModel
import com.group13.linkap.ui.screens.visits.FieldVisitViewModelFactory
import com.group13.linkap.ui.screens.visits.VisitDetailsScreen
import com.group13.linkap.ui.screens.visits.VisitDetailsViewModel
import com.group13.linkap.ui.screens.visits.VisitDetailsViewModelFactory
import com.group13.linkap.ui.screens.visits.VisitHistoryScreen
import com.group13.linkap.ui.screens.visits.VisitHistoryViewModel
import com.group13.linkap.ui.screens.visits.VisitHistoryViewModelFactory
import com.group13.linkap.ui.theme.BackgroundDark
import com.group13.linkap.ui.theme.BackgroundLight
import com.group13.linkap.ui.theme.GreenPrimary
import com.group13.linkap.ui.theme.GreenPrimaryDark
import com.group13.linkap.ui.theme.GreenSecondaryDark
import com.group13.linkap.ui.theme.Inter
import com.group13.linkap.ui.theme.StatusError
import com.group13.linkap.ui.theme.StatusInfo
import com.group13.linkap.ui.theme.StatusWarning
import com.group13.linkap.ui.theme.SurfaceDark
import com.group13.linkap.ui.theme.SurfaceLight
import com.group13.linkap.ui.theme.TextPrimary
import com.group13.linkap.ui.theme.TextPrimaryDark
import com.group13.linkap.ui.theme.TextSecondary
import com.group13.linkap.ui.theme.TextSecondaryDark
import java.util.Calendar

// Colors that switch between light and dark, taken from the LinKap theme
private class HomeColors(
    val background: Color,
    val surface: Color,
    val primary: Color,
    val onPrimary: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val border: Color,
    val heroBackground: Color,
    val heroText: Color,
    val success: Color
)

@Composable
private fun rememberHomeColors(): HomeColors {
    val dark = isSystemInDarkTheme()
    return remember(dark) {
        if (dark) {
            HomeColors(
                background = BackgroundDark,
                surface = SurfaceDark,
                primary = GreenPrimaryDark,
                onPrimary = BackgroundDark,
                textPrimary = TextPrimaryDark,
                textSecondary = TextSecondaryDark,
                border = Color(0xFF2A3A30),
                heroBackground = GreenSecondaryDark,
                heroText = TextPrimaryDark,
                success = GreenPrimaryDark
            )
        } else {
            HomeColors(
                background = BackgroundLight,
                surface = SurfaceLight,
                primary = GreenPrimary,
                onPrimary = Color.White,
                textPrimary = TextPrimary,
                textSecondary = TextSecondary,
                border = Color(0xFFD5E5DB),
                heroBackground = GreenPrimary,
                heroText = Color.White,
                success = Color(0xFF256B00)
            )
        }
    }
}

enum class VisitSubTab {
    RECORD,
    HISTORY
}

private sealed class ActivityItem(val timestamp: Long) {
    class VisitActivity(val visit: Visit, val householdCode: String) : ActivityItem(visit.visitDate)
    class HouseholdActivity(val household: Household) : ActivityItem(household.createdAt)
    class FollowUpActivity(val followUp: FollowUp, val householdCode: String) : ActivityItem(followUp.createdAt)
}

private data class ActivityDisplayInfo(
    val title: String,
    val subtitle: String,
    val timeStr: String,
    val icon: ImageVector,
    val iconColor: Color
)

@Composable
fun HomeScreen(
    onLogout: () -> Unit
) {
    var selectedItem by remember {
        mutableStateOf(BottomNavItem.HOME)
    }
    var showScanner by remember {
        mutableStateOf(false)
    }
    var scannedHouseholdId by remember {
        mutableStateOf<String?>(null)
    }
    var visitHouseholdId by remember { mutableStateOf<String?>(null) }
    var isVisitScan by remember { mutableStateOf(false) }
    var selectedHouseholdDetails by remember {
        mutableStateOf<Household?>(null)
    }
    var showRegisterResident by remember {
        mutableStateOf(false)
    }
    var showVisitHistory by remember {
        mutableStateOf(false)
    }
    var selectedResident by remember { mutableStateOf<Resident?>(null) }
    var showEditResident by remember { mutableStateOf(false) }
    var selectedVisit by remember {
        mutableStateOf<Visit?>(null)
    }
    var showAddFollowUp by remember { mutableStateOf(false) }
    var showCoverageMap by remember { mutableStateOf(false) }
    var visitSubTab by remember { mutableStateOf(VisitSubTab.RECORD) }

    val context = LocalContext.current
    val profileViewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModelFactory(
            AuthRepository(context)
        )
    )
    val userProfile by profileViewModel.profile.collectAsState()

    val connectivityObserver = remember { ConnectivityObserver(context) }
    val isOnline by connectivityObserver.isConnected.collectAsState(initial = true)

    LaunchedEffect(Unit) {
        profileViewModel.loadProfile()
    }

    val householdViewModel: HouseholdViewModel = viewModel(
        factory = HouseholdViewModelFactory(
            AppModule.provideHouseholdRepository(context),
            AppModule.provideResidentRepository(context)
        )
    )
    val registerHouseholdViewModel: RegisterHouseholdViewModel = viewModel(
        factory = RegisterHouseholdViewModelFactory(
            AppModule.provideHouseholdRepository(context)
        )
    )
    val registerResidentViewModel: RegisterResidentViewModel = viewModel(
        factory = RegisterResidentViewModelFactory(
            AppModule.provideResidentRepository(context)
        )
    )
    val editResidentViewModel: EditResidentViewModel = viewModel(
        factory = EditResidentViewModelFactory(
            AppModule.provideResidentRepository(context)
        )
    )
    val fieldVisitViewModel: FieldVisitViewModel = viewModel(
        factory = FieldVisitViewModelFactory(
            AppModule.provideVisitRepository(context)
        )
    )
    val visitDetailsViewModel: VisitDetailsViewModel = viewModel(
        factory = VisitDetailsViewModelFactory(
            AppModule.provideVisitRepository(context)
        )
    )
    val followUpViewModel: FollowUpViewModel = viewModel(
        factory = FollowUpViewModelFactory(
            AppModule.provideFollowUpRepository(context)
        )
    )
    val coverageMapViewModel: CoverageMapViewModel = viewModel(
        factory = CoverageMapViewModelFactory(
            AppModule.provideHouseholdRepository(context),
            AppModule.provideVisitRepository(context)
        )
    )

    val followUps by followUpViewModel.followUps.collectAsState()
    val selectedHousehold by householdViewModel.selectedHousehold.collectAsState()
    val selectedResidents by householdViewModel.selectedResidents.collectAsState()
    val households by householdViewModel.households.collectAsState(
        initial = emptyList()
    )
    val allResidents by remember(context) {
        AppModule.provideResidentRepository(context).getAllResidents()
    }.collectAsState(initial = emptyList())
    val isSavingVisit by fieldVisitViewModel.isSaving.collectAsState()
    val visitSaveMessage by fieldVisitViewModel.saveMessage.collectAsState()
    val coverageMapState by coverageMapViewModel.state.collectAsState()

    var showRegisterHousehold by remember {
        mutableStateOf(false)
    }
    var isRegistering by remember { mutableStateOf(false) }
    var registrationSuccess by remember { mutableStateOf(false) }
    var registrationMessage by remember { mutableStateOf<String?>(null) }

    val visitHistoryViewModel: VisitHistoryViewModel = viewModel(
        factory = VisitHistoryViewModelFactory(
            AppModule.provideVisitRepository(context)
        )
    )

    val visitHistory by visitHistoryViewModel.visits.collectAsState(
        initial = emptyList()
    )

    val visitResidents by visitDetailsViewModel.residents.collectAsState()
    val isLoadingVisitResidents by visitDetailsViewModel.isLoading.collectAsState()

    fun closeVisitDetails() {
        selectedVisit = null
    }

    val colors = rememberHomeColors()

    val topBarTitle = when {
        showRegisterHousehold -> "Register Household"
        selectedHouseholdDetails != null -> "Household Details"
        showScanner -> "Scan QR Code"
        showCoverageMap -> "Coverage Map"
        showRegisterResident -> "Register Resident"
        showEditResident -> "Edit Resident"
        selectedVisit != null -> "Visit Details"
        showAddFollowUp -> "Add Follow-up"
        else -> null
    }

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
                    if (topBarTitle != null) {
                        SecondaryTopBar(
                            title = topBarTitle,
                            isOnline = isOnline,
                            onBackClick = {
                                when {
                                    showRegisterHousehold -> showRegisterHousehold = false
                                    selectedHouseholdDetails != null -> selectedHouseholdDetails = null
                                    showScanner -> showScanner = false
                                    showCoverageMap -> showCoverageMap = false
                                    showRegisterResident -> showRegisterResident = false
                                    showEditResident -> {
                                        showEditResident = false
                                        selectedResident = null
                                    }
                                    selectedVisit != null -> closeVisitDetails()
                                    showAddFollowUp -> showAddFollowUp = false
                                }
                            }
                        )
                    } else {
                        LinKapTopBar(isOnline = isOnline)
                    }
                }
            }
        },
        bottomBar = {
            if (!showScanner &&
                !showRegisterHousehold &&
                !showRegisterResident &&
                !showEditResident &&
                !showCoverageMap &&
                selectedHouseholdDetails == null &&
                selectedVisit == null
            ) {
                BottomNavigationBar(
                    selectedItem = selectedItem,
                    onItemSelected = { selectedItem = it }
                )
            }
        }
    ) { innerPadding ->

        if (showScanner) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                QrScannerScreen(
                    onBackClick = { showScanner = false },
                    onQrCodeScanned = { qrValue ->
                        showScanner = false
                        val activeBarangayId = AppModule.provideUserSessionManager(context).getBarangayId()

                        val matched = households.find {
                            it.householdId == qrValue || it.householdCode.equals(qrValue, ignoreCase = true)
                        }

                        if (matched == null) {
                            scannedHouseholdId = null
                            Toast.makeText(
                                context,
                                "Household not found in local records. Ensure sync is up to date.",
                                Toast.LENGTH_LONG
                            ).show()
                        } else if (matched.barangayId.isNotBlank() && matched.barangayId != activeBarangayId) {
                            scannedHouseholdId = null
                            Toast.makeText(
                                context,
                                "Access denied: Household belongs to another barangay (${matched.barangay}).",
                                Toast.LENGTH_LONG
                            ).show()
                        } else if (matched.isArchived) {
                            scannedHouseholdId = matched.householdId
                            householdViewModel.loadHousehold(matched.householdId)
                            if (isVisitScan) {
                                visitHouseholdId = matched.householdId
                            } else {
                                Toast.makeText(
                                    context,
                                    "Notice: Household '${matched.householdCode}' is archived.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        } else {
                            householdViewModel.loadHousehold(matched.householdId)

                            if (isVisitScan) {
                                visitHouseholdId = matched.householdId
                                scannedHouseholdId = null
                                Toast.makeText(
                                    context,
                                    "Selected household '${matched.householdCode}' for Field Visit.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                selectedHouseholdDetails = matched
                                scannedHouseholdId = matched.householdId
                                Toast.makeText(
                                    context,
                                    "Opened Household Details for '${matched.householdCode}'.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                )
            }
        } else if (showEditResident && selectedResident != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                EditResidentScreen(
                    resident = selectedResident!!,
                    onSaveClick = { firstName, middleName, lastName, birthDate, sex, relationship ->

                        editResidentViewModel.updateResident(
                            resident = selectedResident!!,
                            firstName = firstName,
                            middleName = middleName,
                            lastName = lastName,
                            birthDate = birthDate,
                            sex = sex,
                            relationship = relationship
                        ) { success, message ->

                            Toast.makeText(
                                context,
                                message,
                                Toast.LENGTH_SHORT
                            ).show()

                            if (success) {
                                showEditResident = false
                                selectedResident = null
                            }
                        }
                    }
                )
            }
        } else if (showRegisterHousehold) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                RegisterHouseholdScreen(
                    onBackClick = {
                        showRegisterHousehold = false
                    },
                    isLoading = isRegistering,
                    resultMessage = registrationMessage,
                    isSuccess = registrationSuccess,
                    onContinueClick = { householdCode, purok, street, barangay ->

                        isRegistering = true
                        registrationMessage = null

                        registerHouseholdViewModel.registerHousehold(
                            householdCode = householdCode,
                            purok = purok,
                            street = street,
                            barangay = barangay
                        ) { success, message ->

                            isRegistering = false
                            registrationSuccess = success
                            registrationMessage = message
                        }
                    },
                    onResetForm = {
                        registrationMessage = null
                        registrationSuccess = false
                    },
                )
            }
        } else if (showRegisterResident) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                RegisterResidentScreen(
                    onSaveClick = { firstName, middleName, lastName, birthDate, sex, relationship ->

                        selectedHouseholdDetails?.let { household ->

                            registerResidentViewModel.registerResident(
                                householdId = household.householdId,
                                firstName = firstName,
                                middleName = middleName,
                                lastName = lastName,
                                birthDate = birthDate,
                                sex = sex,
                                relationship = relationship
                            ) { success, message ->

                                Toast.makeText(
                                    context,
                                    message,
                                    Toast.LENGTH_SHORT
                                ).show()

                                if (success) {
                                    showRegisterResident = false
                                }
                            }
                        }
                    }
                )
            }
        } else if (showCoverageMap) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                HouseholdCoverageMapScreen(
                    state = coverageMapState,
                    onBackClick = { showCoverageMap = false },
                    onRecordVisitClick = { householdId ->
                        showCoverageMap = false
                        visitHouseholdId = householdId
                        selectedItem = BottomNavItem.VISITS
                    },
                    onInspectHouseholdClick = { household ->
                        showCoverageMap = false
                        householdViewModel.loadHousehold(household.householdId)
                        selectedHouseholdDetails = household
                    }
                )
            }
        } else if (selectedHouseholdDetails != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                HouseholdDetailsScreen(
                    household = selectedHouseholdDetails!!,
                    residents = selectedResidents,
                    onBackClick = {
                        selectedHouseholdDetails = null
                    },
                    onAddResidentClick = {
                        showRegisterResident = true
                    },
                    onEditResidentClick = { resident ->
                        selectedResident = resident
                        showEditResident = true
                    }
                )
            }
        } else if (selectedVisit != null) {
            // Its own page, outside the scrolling column below. VisitDetailsScreen scrolls
            // by itself, so showing it inside that column caused the infinite-height crash.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                VisitDetailsScreen(
                    visit = selectedVisit!!,
                    household = selectedHousehold?.takeIf {
                        it.householdId == selectedVisit?.householdId
                    },
                    residents = visitResidents,
                    isLoadingResidents = isLoadingVisitResidents,
                    onBackClick = { closeVisitDetails() }
                )
            }
        } else if (selectedItem == BottomNavItem.HOUSEHOLDS) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                HouseholdScreen(
                    modifier = Modifier.fillMaxSize(),
                    households = households,
                    onScanClick = {
                        isVisitScan = false
                        showScanner = true
                    },
                    onHouseholdClick = { household ->
                        householdViewModel.loadHousehold(household.householdId)
                        selectedHouseholdDetails = household
                    }
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                // Scanned household details are shown first so they are not hidden below a long list
                scannedHouseholdId?.let {
                    ScannedHouseholdCard(
                        household = selectedHousehold?.let { h ->
                            ScannedHouseholdInfo(
                                code = h.householdCode,
                                purok = h.purok.toString(),
                                street = h.street ?: "Not specified",
                                barangay = h.barangay.toString()
                            )
                        },
                        onClose = { scannedHouseholdId = null },
                        onClick = {
                            selectedHousehold?.let { h ->
                                selectedHouseholdDetails = h
                            }
                        },
                        colors = colors
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                }

                when (selectedItem) {

                    BottomNavItem.HOME -> {
                        DashboardContent(
                            households = households,
                            residents = allResidents,
                            visits = visitHistory,
                            followUps = followUps,
                            userProfile = userProfile,
                            onRegisterHouseholdClick = { showRegisterHousehold = true },
                            onScanClick = {
                                isVisitScan = true
                                showScanner = true
                            },
                            onRecordVisitClick = {
                                selectedItem = BottomNavItem.VISITS
                                visitSubTab = VisitSubTab.RECORD
                                visitHouseholdId = null
                            },
                            onCoverageMapClick = {
                                showCoverageMap = true
                            },
                            colors = colors
                        )
                    }

                    BottomNavItem.HOUSEHOLDS -> {}

                    BottomNavItem.VISITS -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            VisitTabSwitch(
                                showHistory = showVisitHistory,
                                onSelect = { showVisitHistory = it },
                                colors = colors
                            )

                            if (showVisitHistory) {
                                VisitHistoryScreen(
                                    visits = visitHistory,
                                    households = households,
                                    onVisitClick = { visit ->
                                        selectedVisit = visit
                                        householdViewModel.loadHousehold(visit.householdId)
                                        visitDetailsViewModel.loadResidents(visit.visitId)
                                    }
                                )
                            } else {
                                FieldVisitScreen(
                                    visitHouseholdId = visitHouseholdId,
                                    household = selectedHousehold,
                                    residents = selectedResidents,
                                    onScanClick = {
                                        isVisitScan = true
                                        showScanner = true
                                    },
                                    onSearchClick = {
                                        selectedItem = BottomNavItem.HOUSEHOLDS
                                    },
                                    onSaveVisit = { householdId, residentIds, category, notes, visitDate, latitude, longitude ->
                                        fieldVisitViewModel.saveVisit(
                                            householdId = householdId,
                                            residentIds = residentIds,
                                            category = category,
                                            notes = notes,
                                            visitDate = visitDate,
                                            latitude = latitude,
                                            longitude = longitude
                                        )
                                    },
                                    isSaving = isSavingVisit,
                                    saveMessage = visitSaveMessage,
                                    onMessageShown = { fieldVisitViewModel.clearSaveMessage() }
                                )
                            }
                        }
                    }



                    BottomNavItem.FOLLOW_UPS -> {
                        if (showAddFollowUp) {
                            AddFollowUpScreen(
                                households = households,
                                onSave = { householdId, title, description, dueDate ->
                                    followUpViewModel.createFollowUp(
                                        householdId = householdId,
                                        title = title,
                                        description = description,
                                        dueDate = dueDate
                                    )
                                    showAddFollowUp = false
                                },
                                onBack = {
                                    showAddFollowUp = false
                                }
                            )
                        } else {
                            FollowUpScreen(
                                followUps = followUps,
                                households = households,
                                onAddClick = {
                                    showAddFollowUp = true
                                },
                                onComplete = { followUp ->
                                    followUpViewModel.updateFollowUp(followUp)
                                },
                                onDelete = { followUp ->
                                    followUpViewModel.deleteFollowUp(followUp)
                                }
                            )
                        }
                    }

                    BottomNavItem.PROFILE -> ProfileScreen(
                        viewModel = profileViewModel,
                        onLogout = onLogout
                    )
                }
            }
        }
    }
}

@Composable
private fun greeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 0..11 -> "GOOD MORNING"
        in 12..17 -> "GOOD AFTERNOON"
        else -> "GOOD EVENING"
    }
}

private fun formatRelativeDate(timestamp: Long): String {
    val now = Calendar.getInstance()
    val then = Calendar.getInstance().apply { timeInMillis = timestamp }

    val isToday = now.get(Calendar.YEAR) == then.get(Calendar.YEAR) &&
            now.get(Calendar.DAY_OF_YEAR) == then.get(Calendar.DAY_OF_YEAR)

    val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    val isYesterday = yesterday.get(Calendar.YEAR) == then.get(Calendar.YEAR) &&
            yesterday.get(Calendar.DAY_OF_YEAR) == then.get(Calendar.DAY_OF_YEAR)

    val timeFormatter = SimpleDateFormat("h:mm a", Locale.getDefault())
    val timeStr = timeFormatter.format(Date(timestamp))

    return when {
        isToday -> "Today · $timeStr"
        isYesterday -> "Yesterday · $timeStr"
        else -> SimpleDateFormat("MMM dd · h:mm a", Locale.getDefault()).format(Date(timestamp))
    }
}

private data class ScannedHouseholdInfo(
    val code: String,
    val purok: String,
    val street: String,
    val barangay: String
)

@Composable
private fun ScannedHouseholdCard(
    household: ScannedHouseholdInfo?,
    onClose: () -> Unit,
    onClick: () -> Unit = {},
    colors: HomeColors
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(Icons.Default.Check, colors.primary)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Household Details",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
            }

            if (household != null) {
                DetailRow("Household Code", household.code, colors)
                DetailRow("Purok", household.purok, colors)
                DetailRow("Street", household.street, colors)
                DetailRow("Barangay", household.barangay, colors)
            } else {
                Text(
                    text = "Household not found in the local database.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }

            TextButton(
                onClick = onClose,
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(
                    text = "Close",
                    color = colors.primary,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String, colors: HomeColors) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            fontFamily = Inter,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            color = colors.textSecondary,
            modifier = Modifier.weight(0.42f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textPrimary,
            modifier = Modifier.weight(0.58f)
        )
    }
}

@Composable
private fun DashboardContent(
    households: List<Household>,
    residents: List<Resident>,
    visits: List<Visit>,
    followUps: List<FollowUp>,
    userProfile: UserProfile?,
    onRegisterHouseholdClick: () -> Unit,
    onScanClick: () -> Unit,
    onRecordVisitClick: () -> Unit,
    onCoverageMapClick: () -> Unit,
    colors: HomeColors
) {
    val recentActivities = remember(visits, households, followUps) {
        val visitItems = visits.map { v ->
            val hCode = households.find { it.householdId == v.householdId }?.householdCode ?: "Unknown Household"
            ActivityItem.VisitActivity(v, hCode)
        }
        val householdItems = households.map { h ->
            ActivityItem.HouseholdActivity(h)
        }
        val followUpItems = followUps.map { f ->
            val hCode = households.find { it.householdId == f.householdId }?.householdCode ?: "Unknown Household"
            ActivityItem.FollowUpActivity(f, hCode)
        }

        (visitItems + householdItems + followUpItems)
            .sortedByDescending { it.timestamp }
            .take(5)
    }

    val rawBarangay = userProfile?.barangayId?.takeIf { it.isNotBlank() } ?: "Alangilan"
    val formattedBarangay = if (rawBarangay.startsWith("Barangay", ignoreCase = true)) rawBarangay else "Barangay $rawBarangay"
    val barangayAddress = "$formattedBarangay, Batangas City"
    val userName = userProfile?.fullName?.takeIf { it.isNotBlank() } ?: "BHW User"

    Column {

        // Welcome card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            shadowElevation = 2.dp,
            color = Color.Transparent
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF076B70),
                                Color(0xFF087F83),
                                Color(0xFF59AC87)
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                // Decorative healthcare illustration watermark
                Icon(
                    imageVector = Icons.Default.LocalHospital,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.08f),
                    modifier = Modifier
                        .size(130.dp)
                        .align(Alignment.CenterEnd)
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = greeting(),
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        letterSpacing = 1.5.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "Welcome back, $userName!",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = barangayAddress,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Cloud Sync Status Card
        SyncStatusCard(
            households = households,
            residents = residents,
            visits = visits,
            followUps = followUps
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Overview
        SectionTitle("Your Overview", colors)

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DashboardStatCard(
                title = "Households",
                value = households.size.toString(),
                accentColor = colors.primary,
                icon = Icons.Default.Home,
                colors = colors,
                modifier = Modifier.weight(1f)
            )
            DashboardStatCard(
                title = "Residents",
                value = residents.size.toString(),
                accentColor = Color(0xFF2196F3), // Blue
                icon = Icons.Default.People,
                colors = colors,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DashboardStatCard(
                title = "Pending Visits",
                value = visits.count { it.syncStatus == "PENDING" }.toString(),
                accentColor = Color(0xFFFFA000), // Amber
                icon = Icons.AutoMirrored.Filled.Assignment,
                colors = colors,
                modifier = Modifier.weight(1f)
            )
            DashboardStatCard(
                title = "Follow-ups",
                value = followUps.count { it.status == "PENDING" }.toString(),
                accentColor = Color(0xFFFF5252), // Coral
                icon = Icons.Default.Alarm,
                colors = colors,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Quick Actions
        SectionTitle("Quick Actions", colors)

        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickActionCard(
                title = "Household Coverage Map",
                description = "View barangay household markers and visit status.",
                icon = Icons.Default.Map,
                colors = colors,
                onClick = onCoverageMapClick
            )

            QuickActionCard(
                title = "Register Household",
                description = "Add a new household and its members.",
                icon = Icons.Default.Add,
                colors = colors,
                onClick = onRegisterHouseholdClick
            )

            QuickActionCard(
                title = "Record Field Visit",
                description = "Document a household health visit.",
                icon = Icons.Default.Edit,
                colors = colors,
                onClick = onRecordVisitClick
            )

            QuickActionCard(
                title = "Scan Household QR",
                description = "Quickly access a household profile.",
                icon = Icons.Default.QrCodeScanner,
                colors = colors,
                onClick = onScanClick
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Recent Activity
        SectionTitle("Recent Activity", colors)

        Spacer(modifier = Modifier.height(12.dp))

        if (recentActivities.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, colors.border),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No recent activity yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                recentActivities.forEach { activity ->
                    val info = when (activity) {
                        is ActivityItem.VisitActivity -> {
                            val time = formatRelativeDate(activity.visit.visitDate)
                            ActivityDisplayInfo(
                                title = "Visit: ${activity.visit.visitCategory}",
                                subtitle = "Household ${activity.householdCode}",
                                timeStr = time,
                                icon = Icons.Default.Check,
                                iconColor = colors.success
                            )
                        }
                        is ActivityItem.HouseholdActivity -> {
                            val time = formatRelativeDate(activity.household.createdAt)
                            ActivityDisplayInfo(
                                title = "Household Registered",
                                subtitle = "Code: ${activity.household.householdCode} (Purok ${activity.household.purok})",
                                timeStr = time,
                                icon = Icons.Default.Home,
                                iconColor = colors.primary
                            )
                        }
                        is ActivityItem.FollowUpActivity -> {
                            val time = formatRelativeDate(activity.followUp.createdAt)
                            ActivityDisplayInfo(
                                title = "Follow-up: ${activity.followUp.title}",
                                subtitle = "Household ${activity.householdCode}",
                                timeStr = time,
                                icon = Icons.Default.Alarm,
                                iconColor = Color(0xFFFFA000)
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = colors.surface),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, colors.border),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(info.iconColor.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = info.icon,
                                    contentDescription = null,
                                    tint = info.iconColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = info.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary
                                )

                                Text(
                                    text = info.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = info.timeStr,
                                fontFamily = Inter,
                                fontSize = 11.sp,
                                color = colors.textSecondary.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, colors: HomeColors) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = colors.textPrimary
    )
}

@Composable
private fun DashboardStatCard(
    title: String,
    value: String,
    accentColor: Color,
    icon: ImageVector,
    colors: HomeColors,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, colors.border),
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
                Text(
                    text = title,
                    fontFamily = Inter,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = colors.textSecondary
                )
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    description: String,
    icon: ImageVector,
    colors: HomeColors,
    onClick: () -> Unit = {}
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, colors.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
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
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.textSecondary.copy(alpha = 0.6f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun PlaceholderScreen(
    title: String,
    description: String,
    colors: HomeColors
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(60.dp))

        Image(
            painter = painterResource(R.drawable.linkap_logo),
            contentDescription = null,
            modifier = Modifier.size(72.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = colors.textPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = description,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        )
    }
}

@Composable
private fun IconBadge(icon: ImageVector, color: Color) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun VisitTabSwitch(
    showHistory: Boolean,
    onSelect: (Boolean) -> Unit,
    colors: HomeColors
) {
    val shape = RoundedCornerShape(14.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.border, shape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        listOf("Record Visit" to false, "Visit History" to true).forEach { (label, isHistory) ->
            val selected = showHistory == isHistory

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selected) colors.primary else Color.Transparent)
                    .selectable(
                        selected = selected,
                        role = Role.Tab,
                        onClick = { onSelect(isHistory) }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontFamily = Inter,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = if (selected) colors.onPrimary else colors.textSecondary
                )
            }
        }
    }
}
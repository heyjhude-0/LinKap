package com.group13.linkap.ui.screens.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.group13.linkap.data.local.entity.Household
import com.group13.linkap.data.repository.HouseholdRepository
import com.group13.linkap.data.repository.VisitRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HouseholdWithCoverage(
    val household: Household,
    val isVisited: Boolean,
    val visitCount: Int,
    val lastVisitDate: Long?,
    val effectiveLatitude: Double? = null,
    val effectiveLongitude: Double? = null
)

data class CoverageMapState(
    val householdsWithGps: List<HouseholdWithCoverage> = emptyList(),
    val householdsWithoutGps: List<HouseholdWithCoverage> = emptyList(),
    val totalCount: Int = 0,
    val visitedCount: Int = 0,
    val notVisitedCount: Int = 0,
    val unmappedCount: Int = 0,
    val coveragePercentage: Int = 0,
    val isLoading: Boolean = true
)

class CoverageMapViewModel(
    householdRepository: HouseholdRepository,
    visitRepository: VisitRepository
) : ViewModel() {

    val state: StateFlow<CoverageMapState> = combine(
        householdRepository.getAllHouseholds(),
        visitRepository.getAllVisits()
    ) { households, visits ->
        val coverageList = households.map { household ->
            val householdVisits = visits.filter { it.householdId == household.householdId }
            val isVisited = householdVisits.isNotEmpty()
            val visitCount = householdVisits.size
            val lastVisitDate = householdVisits.maxOfOrNull { it.visitDate }

            // Derive GPS coordinates from the latest field visit with valid GPS
            val latestGpsVisit = householdVisits
                .filter { it.latitude != null && it.longitude != null }
                .maxByOrNull { it.visitDate }

            val effectiveLat = latestGpsVisit?.latitude ?: household.latitude
            val effectiveLng = latestGpsVisit?.longitude ?: household.longitude

            val mappedHousehold = if (effectiveLat != null && effectiveLng != null) {
                household.copy(latitude = effectiveLat, longitude = effectiveLng)
            } else {
                household.copy(latitude = null, longitude = null)
            }

            HouseholdWithCoverage(
                household = mappedHousehold,
                isVisited = isVisited,
                visitCount = visitCount,
                lastVisitDate = lastVisitDate,
                effectiveLatitude = effectiveLat,
                effectiveLongitude = effectiveLng
            )
        }

        val withGps = coverageList.filter { it.effectiveLatitude != null && it.effectiveLongitude != null }
        val withoutGps = coverageList.filter { it.effectiveLatitude == null || it.effectiveLongitude == null }

        val total = coverageList.size
        val visited = coverageList.count { it.isVisited }
        val notVisited = total - visited
        val unmapped = withoutGps.size
        val percentage = if (total > 0) ((visited.toDouble() / total.toDouble()) * 100).toInt() else 0

        CoverageMapState(
            householdsWithGps = withGps,
            householdsWithoutGps = withoutGps,
            totalCount = total,
            visitedCount = visited,
            notVisitedCount = notVisited,
            unmappedCount = unmapped,
            coveragePercentage = percentage,
            isLoading = false
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        CoverageMapState(isLoading = true)
    )
}

class CoverageMapViewModelFactory(
    private val householdRepository: HouseholdRepository,
    private val visitRepository: VisitRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CoverageMapViewModel::class.java)) {
            return CoverageMapViewModel(householdRepository, visitRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

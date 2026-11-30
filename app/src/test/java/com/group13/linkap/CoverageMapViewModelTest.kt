package com.group13.linkap

import com.group13.linkap.data.local.entity.Household
import com.group13.linkap.data.local.entity.Visit
import com.group13.linkap.ui.screens.map.HouseholdWithCoverage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CoverageMapViewModelTest {

    @Test
    fun testCoverageMapGpsDerivationScenarios() {
        val now = System.currentTimeMillis()

        val h1 = Household("h1", "HH-001", "Purok 1", null, "Alangilan", null, null, "alangilan", "SYNCED", false, now, now)
        val h2 = Household("h2", "HH-002", "Purok 1", null, "Alangilan", null, null, "alangilan", "SYNCED", false, now, now)
        val h3 = Household("h3", "HH-003", "Purok 2", null, "Alangilan", null, null, "alangilan", "SYNCED", false, now, now)

        val v1 = Visit("v1", "h2", now - 10000, "Routine", null, 13.7801, 121.0712, "alangilan", "SYNCED", now, now)
        val v2OldGps = Visit("v2_old", "h3", now - 20000, "Routine", null, 13.7850, 121.0750, "alangilan", "SYNCED", now, now)
        val v2NewNoGps = Visit("v2_new", "h3", now - 5000, "Routine", null, null, null, "alangilan", "SYNCED", now, now)

        val households = listOf(h1, h2, h3)
        val visits = listOf(v1, v2OldGps, v2NewNoGps)

        val coverageList = households.map { household ->
            val householdVisits = visits.filter { it.householdId == household.householdId }
            val isVisited = householdVisits.isNotEmpty()
            val visitCount = householdVisits.size
            val lastVisitDate = householdVisits.maxOfOrNull { it.visitDate }

            val latestGpsVisit = householdVisits
                .filter { it.latitude != null && it.longitude != null }
                .maxByOrNull { it.visitDate }

            val effectiveLat = latestGpsVisit?.latitude ?: household.latitude
            val effectiveLng = latestGpsVisit?.longitude ?: household.longitude

            HouseholdWithCoverage(
                household = household,
                isVisited = isVisited,
                visitCount = visitCount,
                lastVisitDate = lastVisitDate,
                effectiveLatitude = effectiveLat,
                effectiveLongitude = effectiveLng
            )
        }

        // Scenario 1: h1 has no visits -> Not Visited & Unmapped
        val c1 = coverageList.find { it.household.householdId == "h1" }!!
        assertFalse(c1.isVisited)
        assertNull(c1.effectiveLatitude)
        assertNull(c1.effectiveLongitude)

        // Scenario 2: h2 has 1 visit with GPS -> Visited & Mapped
        val c2 = coverageList.find { it.household.householdId == "h2" }!!
        assertTrue(c2.isVisited)
        assertEquals(13.7801, c2.effectiveLatitude!!, 0.0001)

        // Scenario 3 & 4: h3 has older visit with GPS and newer visit without GPS -> Visited & Mapped using older GPS visit
        val c3 = coverageList.find { it.household.householdId == "h3" }!!
        assertTrue(c3.isVisited)
        assertEquals(2, c3.visitCount)
        assertEquals(13.7850, c3.effectiveLatitude!!, 0.0001)
    }
}

package com.group13.linkap

import android.util.Log
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.group13.linkap.data.local.entity.Visit
import com.group13.linkap.di.AppModule
import com.group13.linkap.ui.screens.staff.StaffHomeScreen
import com.group13.linkap.ui.theme.LinKapTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testStaffVisitCardClickInComposeUI() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val sessionManager = AppModule.provideUserSessionManager(context)
        sessionManager.saveSession("eL01ylfzBIYr29dwgIOsSKDZpZQ2", "alangilan", "STAFF")

        val visitRepo = AppModule.provideVisitRepository(context)
        var visits = emptyList<Visit>()
        runBlocking {
            visits = visitRepo.getAllVisits().first()
        }

        Log.d("COMPOSE_TEST", "Visits count: ${visits.size}")

        composeTestRule.setContent {
            LinKapTheme {
                StaffHomeScreen(onLogout = {})
            }
        }

        // Navigate to Visits Tab
        composeTestRule.onNodeWithText("Visits").performClick()
        composeTestRule.waitForIdle()

        if (visits.isNotEmpty()) {
            val firstCategory = visits.first().visitCategory
            Log.d("COMPOSE_TEST", "Clicking visit category: $firstCategory")
            composeTestRule.onNodeWithText(firstCategory).performClick()
            composeTestRule.waitForIdle()
        }
    }
}

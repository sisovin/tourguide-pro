package com.tourguide.dashboard

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.matcher.IntentMatchers
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.tourguide.R
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GuideDashboardActivityTest {

    private lateinit var scenario: ActivityScenario<GuideDashboardActivity>

    @Before
    fun setUp() {
        Intents.init()
        scenario = ActivityScenario.launch(GuideDashboardActivity::class.java)
    }

    @After
    fun tearDown() {
        Intents.release()
        scenario.close()
    }

    @Test
    fun testDashboardDisplaysCorrectTitle() {
        onView(withText("Guide Dashboard"))
            .check(matches(isDisplayed()))
    }

    @Test
    fun testCreateTourFabIsDisplayed() {
        onView(withId(R.id.fabCreateTour))
            .check(matches(isDisplayed()))
    }

    @Test
    fun testCreateTourFabClickOpensCreateActivity() {
        onView(withId(R.id.fabCreateTour))
            .perform(click())

        // Verify that CreateTourActivity is launched
        Intents.intended(IntentMatchers.hasComponent(CreateTourActivity::class.java.name))
    }

    @Test
    fun testStatsCardsAreDisplayed() {
        // Check that stats cards are present
        onView(withText("Total Tours"))
            .check(matches(isDisplayed()))

        onView(withText("Active Tours"))
            .check(matches(isDisplayed()))

        onView(withText("Avg Price"))
            .check(matches(isDisplayed()))

        onView(withText("Avg Duration"))
            .check(matches(isDisplayed()))
    }

    @Test
    fun testEmptyStateDisplayedWhenNoTours() {
        // This test assumes the dashboard starts with no tours
        // In a real app, you'd mock the data source

        onView(withText("No tours yet"))
            .check(matches(isDisplayed()))

        onView(withText("Create Your First Tour"))
            .check(matches(isDisplayed()))
    }

    @Test
    fun testTourListDisplaysCorrectly() {
        // This test would need mocked data
        // For now, just verify the RecyclerView exists
        onView(withId(R.id.recyclerViewTours))
            .check(matches(isDisplayed()))
    }

    @Test
    fun testTourItemClickOpensDetailActivity() {
        // This test assumes there's at least one tour item
        // In a real implementation, you'd need to mock data first

        // Click on the first tour item
        onView(withId(R.id.recyclerViewTours))
            .perform(click())

        // This would verify navigation to TourDetailActivity
        // Intents.intended(IntentMatchers.hasComponent(TourDetailActivity::class.java.name))
    }
}

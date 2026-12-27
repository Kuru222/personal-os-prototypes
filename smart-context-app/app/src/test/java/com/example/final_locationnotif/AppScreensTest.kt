package com.example.final_locationnotif

import android.app.Notification
import android.os.Process
import android.service.notification.StatusBarNotification
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.final_locationnotif.common.datastore.DatabaseProvider
import com.example.final_locationnotif.location.database.LocationEntity
import com.example.final_locationnotif.notification.service.SmartNotificationListenerService
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric

/** Drives the real activity and databases. Only the phone itself is simulated. */
@RunWith(AndroidJUnit4::class)
class AppScreensTest {

    @get:Rule
    val app = createAndroidComposeRule<MainActivity>()

    private val locations by lazy { DatabaseProvider.locationDatabase(app.activity).locationDao() }
    private val notifications by lazy { DatabaseProvider.notificationDatabase(app.activity).notificationDao() }

    @Before
    fun addHistory() {
        runBlocking {
            locations.clear()
            notifications.clear()
            locations.insert(
                LocationEntity(
                    latitude = 26.5123, longitude = 80.2329, accuracy = 12f, altitude = null, speed = null,
                    bearing = null, timestamp = 1_000, source = "GPS", status = "FRESH"
                )
            )
        }
        val notification = Notification.Builder(app.activity, "test")
            .setContentTitle("Lab moved").setContentText("Now at 4 pm").build()
        Robolectric.buildService(SmartNotificationListenerService::class.java).create().get().onNotificationPosted(
            StatusBarNotification(
                app.activity.packageName, app.activity.packageName, 1, null, 0, 0, 0,
                notification, Process.myUserHandle(), 2_000
            )
        )
        app.waitUntil(5_000) { runBlocking { notifications.getAllNotifications().first().size == 1 } }
    }

    private fun tap(text: String) = app.onNodeWithText(text).performScrollTo().performClick()

    private fun waitFor(text: String) {
        app.waitUntil(5_000) { app.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun back() = app.runOnUiThread { app.activity.onBackPressedDispatcher.onBackPressed() }

    @Test
    fun dashboardShowsSavedDataAndClearsIt() {
        tap("Dashboard")
        waitFor("Locations : 1")
        waitFor("Notifications : 1")
        waitFor("Latitude : 26.5123")
        tap("Clear History")
        app.onNodeWithText("Delete").performClick()
        waitFor("Locations : 0")
        waitFor("Notifications : 0")
        assertEquals(0, runBlocking { locations.getAllLocations().first().size })
    }

    @Test
    fun timelineCombinesBothNewestFirst() {
        tap("Unified Timeline")
        waitFor("Lab moved")
        waitFor("GPS • 12.0 m")
        val notificationTop = app.onNodeWithText("Lab moved").fetchSemanticsNode().positionInRoot.y
        val locationTop = app.onNodeWithText("GPS • 12.0 m").fetchSemanticsNode().positionInRoot.y
        assert(notificationTop < locationTop)
    }

    @Test
    fun backReturnsToTheDashboard() {
        tap("Dashboard")
        waitFor("Saved History")
        tap("Notification History")
        waitFor("Now at 4 pm")
        back()
        waitFor("Saved History")
        back()
        waitFor("Smart Context Engine")
        app.onNodeWithText("Smart Context Engine").assertIsDisplayed()
    }
}

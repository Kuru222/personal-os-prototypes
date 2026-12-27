package com.example.final_locationnotif

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.final_locationnotif.common.datastore.DatabaseProvider
import com.example.final_locationnotif.context.engine.TimelineEngine
import com.example.final_locationnotif.dashboard.DashboardViewModel
import com.example.final_locationnotif.dashboard.DashboardViewModelFactory
import com.example.final_locationnotif.dashboard.ui.DashboardScreen
import com.example.final_locationnotif.location.ui.LocationHistoryScreen
import com.example.final_locationnotif.notification.ui.NotificationHistoryScreen
import com.example.final_locationnotif.ui.HomeScreen
import com.example.final_locationnotif.ui.TimelineScreen
import com.example.final_locationnotif.ui.theme.Final_LocationNotifTheme
import com.example.final_locationnotif.viewmodel.MainViewModel
import com.example.final_locationnotif.viewmodel.MainViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {

            Final_LocationNotifTheme {

                val context = LocalContext.current

                val backStack = remember { mutableStateListOf("home") }

                val currentScreen = backStack.last()

                val factory = remember {

                    MainViewModelFactory(
                        context.applicationContext
                    )

                }

                val viewModel: MainViewModel =
                    viewModel(factory = factory)

                val dashboardFactory = remember {

                    DashboardViewModelFactory(
                        context.applicationContext
                    )

                }

                val dashboardViewModel: DashboardViewModel =
                    viewModel(factory = dashboardFactory)

                val permissionLauncher =
                    rememberLauncherForActivityResult(

                        ActivityResultContracts.RequestMultiplePermissions()

                    ) { permissions ->

                        val fine = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
                        val coarse = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false

                        if (fine || coarse) {

                            viewModel.fetchLocation()

                        }

                    }

                val requestLocation: () -> Unit = {

                    val fine = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED

                    val coarse = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED

                    if (fine || coarse) {

                        viewModel.fetchLocation()

                    } else {

                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )

                    }

                }

                LaunchedEffect(Unit) {

                    viewModel.refreshCachedLocation()

                    requestLocation()

                }

                val locationDao = remember {
                    DatabaseProvider.locationDatabase(context).locationDao()
                }

                val notificationDao = remember {
                    DatabaseProvider.notificationDatabase(context).notificationDao()
                }

                val locationHistory by locationDao.getAllLocations().collectAsState(initial = emptyList())
                val notificationHistory by notificationDao.getAllNotifications().collectAsState(initial = emptyList())

                if (currentScreen != "home") {
                    BackHandler {
                        backStack.removeAt(backStack.lastIndex)
                    }
                }

                val openNotificationAccess: () -> Unit = {
                    startActivity(
                        Intent(
                            Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS
                        )
                    )
                }

                Scaffold { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (currentScreen) {
                            "dashboard" -> {
                                DashboardScreen(
                                    viewModel = dashboardViewModel,
                                    onNotificationAccess = openNotificationAccess,
                                    onLocationHistory = {
                                        backStack.add("locationHistory")
                                    },
                                    onNotificationHistory = {
                                        backStack.add("notificationHistory")
                                    },
                                    onTimeline = {
                                        backStack.add("timeline")
                                    }
                                )
                            }
                            "timeline" -> {
                                TimelineScreen(
                                    items = remember(locationHistory, notificationHistory) {
                                        TimelineEngine.buildTimeline(locationHistory, notificationHistory)
                                    }
                                )
                            }
                            "locationHistory" -> {
                                LocationHistoryScreen(locations = locationHistory)
                            }
                            "notificationHistory" -> {
                                NotificationHistoryScreen(notifications = notificationHistory)
                            }
                            else -> {
                                HomeScreen(
                                    viewModel = viewModel,
                                    onFetchLocation = requestLocation,
                                    onNotificationPermission = openNotificationAccess,
                                    onLocationHistory = {
                                        backStack.add("locationHistory")
                                    },
                                    onNotificationHistory = {
                                        backStack.add("notificationHistory")
                                    },
                                    onDashboard = {
                                        backStack.add("dashboard")
                                    },
                                    onTimeline = {
                                        backStack.add("timeline")
                                    }
                                )
                            }
                        }
                    }
                }

            }

        }

    }

}

package com.example.final_locationnotif.dashboard.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.final_locationnotif.dashboard.DashboardViewModel

@Composable
fun DashboardScreen(

    viewModel: DashboardViewModel,

    onNotificationAccess: () -> Unit,

    onLocationHistory: () -> Unit,

    onNotificationHistory: () -> Unit,

    onTimeline: () -> Unit

) {

    val state by viewModel.state.collectAsState()

    val location = state.currentLocation

    var confirmClear by remember { mutableStateOf(false) }

    if (confirmClear) {

        AlertDialog(

            onDismissRequest = { confirmClear = false },

            title = { Text("Clear saved history?") },

            text = { Text("This deletes all saved locations and notifications from this phone.") },

            confirmButton = {

                TextButton(onClick = {

                    confirmClear = false

                    viewModel.clearHistory()

                }) { Text("Delete") }

            },

            dismissButton = {

                TextButton(onClick = { confirmClear = false }) { Text("Cancel") }

            }

        )

    }

    Column(

        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp)

    ) {

        Text(

            text = "Dashboard",

            style = MaterialTheme.typography.headlineMedium

        )

        Card(

            modifier = Modifier.fillMaxWidth(),

            elevation = CardDefaults.cardElevation(6.dp)

        ) {

            Column(

                modifier = Modifier.padding(16.dp)

            ) {

                Text("Current Location")

                Spacer(modifier = Modifier.height(8.dp))

                if (location == null) {

                    Text("No Location Available")

                } else {

                    Text("Latitude : ${location.latitude}")

                    Text("Longitude : ${location.longitude}")

                    Text("Accuracy : ${location.accuracy} m")

                    Text("Source : ${location.source}")

                    Text("Age : ${location.ageSeconds()} sec")

                }

            }

        }

        Card(

            modifier = Modifier.fillMaxWidth(),

            elevation = CardDefaults.cardElevation(6.dp)

        ) {

            Column(

                modifier = Modifier.padding(16.dp)

            ) {

                Text("Saved History")

                Spacer(modifier = Modifier.height(8.dp))

                Text("Locations : ${state.totalLocations}")

                Text("Notifications : ${state.totalNotifications}")

                Text("Battery Strategy : ${state.batteryStrategy}")

            }

        }

        if (state.loading) {

            CircularProgressIndicator()

        }

        state.error?.let {

            Spacer(modifier = Modifier.height(8.dp))

            Text(

                text = it,

                color = MaterialTheme.colorScheme.error

            )

        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(

            modifier = Modifier.fillMaxWidth(),

            onClick = {

                viewModel.refreshLocation()

            }

        ) {

            Text("Get Current Location")

        }

        Button(

            modifier = Modifier.fillMaxWidth(),

            onClick = onNotificationAccess

        ) {

            Text("Enable Notification Access")

        }

        Button(

            modifier = Modifier.fillMaxWidth(),

            onClick = onLocationHistory

        ) {

            Text("Location History")

        }

        Button(

            modifier = Modifier.fillMaxWidth(),

            onClick = onNotificationHistory

        ) {

            Text("Notification History")

        }

        Button(

            modifier = Modifier.fillMaxWidth(),

            onClick = onTimeline

        ) {

            Text("Unified Timeline")

        }

        Button(

            modifier = Modifier.fillMaxWidth(),

            onClick = { confirmClear = true }

        ) {

            Text("Clear History")

        }

    }

}

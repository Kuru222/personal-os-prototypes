package com.example.final_locationnotif.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.final_locationnotif.location.models.SmartLocation
import com.example.final_locationnotif.viewmodel.MainViewModel

@Composable
fun HomeScreen(

    viewModel: MainViewModel,

    onFetchLocation: () -> Unit = { viewModel.fetchLocation() },

    onNotificationPermission: () -> Unit,

    onLocationHistory: () -> Unit,

    onNotificationHistory: () -> Unit,

    onDashboard: () -> Unit,

    onTimeline: () -> Unit

) {

    val location by viewModel.currentLocation.collectAsState()

    val loading by viewModel.isLoading.collectAsState()

    val status by viewModel.status.collectAsState()

    Column(

        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp)

    ) {

        Text(

            text = "Smart Context Engine",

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

                Spacer(modifier = Modifier.height(12.dp))

                LocationCard(location)

            }

        }

        Card(

            modifier = Modifier.fillMaxWidth(),

            elevation = CardDefaults.cardElevation(6.dp)

        ) {

            Column(

                modifier = Modifier.padding(16.dp)

            ) {

                Text("Status")

                Spacer(modifier = Modifier.height(8.dp))

                Text(status)

                if (loading) {

                    Spacer(modifier = Modifier.height(12.dp))

                    CircularProgressIndicator()

                }

            }

        }

        Button(

            modifier = Modifier.fillMaxWidth(),

            onClick = onFetchLocation

        ) {

            Text("Get Location")

        }

        Button(

            modifier = Modifier.fillMaxWidth(),

            onClick = onNotificationPermission

        ) {

            Text("Notification Access")

        }

        Button(

            modifier = Modifier.fillMaxWidth(),

            onClick = onLocationHistory

        ) {

            Text("Location Timeline")

        }

        Button(

            modifier = Modifier.fillMaxWidth(),

            onClick = onNotificationHistory

        ) {

            Text("Notification Timeline")

        }

        Button(

            modifier = Modifier.fillMaxWidth(),

            onClick = onTimeline

        ) {

            Text("Unified Timeline")

        }

        Button(

            modifier = Modifier.fillMaxWidth(),

            onClick = onDashboard

        ) {

            Text("Dashboard")

        }

    }

}

@Composable
private fun LocationCard(

    location: SmartLocation?

) {

    if (location == null) {

        Text("No location available")

        return

    }

    Text("Latitude : ${location.latitude}")

    Text("Longitude : ${location.longitude}")

    Text("Accuracy : ${location.accuracy} m")

    Text("Source : ${location.source}")

    Text("Status : ${location.status}")

    Text("Age : ${location.ageSeconds()} sec")

}
package com.example.final_locationnotif.location.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.final_locationnotif.location.database.LocationEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LocationHistoryScreen(

    locations: List<LocationEntity>

) {

    if (locations.isEmpty()) {

        Text(

            text = "No locations saved yet",

            modifier = Modifier.padding(16.dp)

        )

        return

    }

    LazyColumn(

        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),

        verticalArrangement = Arrangement.spacedBy(12.dp)

    ) {

        items(locations) { location ->

            LocationCard(location)

        }

    }

}

@Composable
private fun LocationCard(

    location: LocationEntity

) {

    Card(

        modifier = Modifier.fillMaxWidth(),

        elevation = CardDefaults.cardElevation(4.dp)

    ) {

        Column(

            modifier = Modifier.padding(16.dp)

        ) {

            Text(

                "📍 ${location.source}",

                style = MaterialTheme.typography.titleMedium

            )

            Text("Latitude : ${location.latitude}")

            Text("Longitude : ${location.longitude}")

            Text("Accuracy : ${location.accuracy} m")

            location.altitude?.let {

                Text("Altitude : $it m")

            }

            location.speed?.let {

                Text("Speed : $it m/s")

            }

            Text(

                SimpleDateFormat(

                    "dd MMM yyyy HH:mm:ss",

                    Locale.getDefault()

                ).format(

                    Date(location.timestamp)

                )

            )

        }

    }

}

package com.example.final_locationnotif.ui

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
import com.example.final_locationnotif.context.models.TimelineItem
import com.example.final_locationnotif.context.models.TimelineType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TimelineScreen(
    items: List<TimelineItem>
) {
    if (items.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "No timeline events recorded yet",
                style = MaterialTheme.typography.bodyLarge
            )
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items) { item ->
            TimelineCard(item)
        }
    }
}

@Composable
private fun TimelineCard(item: TimelineItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            val icon = if (item.type == TimelineType.LOCATION) "📍" else "🔔"
            Text(
                text = "$icon ${item.title}",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = item.subtitle,
                style = MaterialTheme.typography.bodyMedium
            )
            if (item.latitude != null && item.longitude != null) {
                Text(
                    text = "Lat: ${item.latitude}, Lng: ${item.longitude}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text(
                text = SimpleDateFormat("dd MMM yyyy HH:mm:ss", Locale.getDefault()).format(Date(item.timestamp)),
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}
package com.example.final_locationnotif.notification.ui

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
import com.example.final_locationnotif.notification.database.NotificationEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotificationHistoryScreen(

    notifications: List<NotificationEntity>

) {

    if (notifications.isEmpty()) {

        Text(

            text = "No notifications saved yet",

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

        items(notifications) { notification ->

            NotificationCard(notification)

        }

    }

}

@Composable
private fun NotificationCard(

    notification: NotificationEntity

) {

    Card(

        modifier = Modifier.fillMaxWidth(),

        elevation = CardDefaults.cardElevation(4.dp)

    ) {

        Column(

            modifier = Modifier.padding(16.dp)

        ) {

            Text(

                notification.appName,

                style = MaterialTheme.typography.titleMedium

            )

            notification.title?.let {

                Text(it)

            }

            notification.content?.let {

                Text(it)

            }

            Text("Package : ${notification.packageName}")

            notification.category?.let {

                Text("Category : $it")

            }

            Text("Priority : ${notification.priority}")

            Text(

                SimpleDateFormat(

                    "dd MMM yyyy HH:mm:ss",

                    Locale.getDefault()

                ).format(

                    Date(notification.timestamp)

                )

            )

        }

    }

}

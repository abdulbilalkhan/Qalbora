package com.meriibadat.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
actual fun PrayerNotificationSettings(prayerTimes: List<Pair<String, String>>, dateLabel: String, cityLabel: String, timeZoneId: String) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF4EF))) {
        Column(Modifier.padding(16.dp)) {
            Text("Prayer notifications", color = Color(0xFF087653))
            Text("iOS notification scheduling is not enabled in this release. Your countdown remains available while Qalbora is open.", color = Color(0xFF68766F), fontSize = 12.sp)
        }
    }
}

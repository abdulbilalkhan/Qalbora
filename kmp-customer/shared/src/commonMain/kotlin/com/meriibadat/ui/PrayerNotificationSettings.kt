package com.meriibadat.ui

import androidx.compose.runtime.Composable

@Composable
expect fun PrayerNotificationSettings(
    prayerTimes: List<Pair<String, String>>,
    dateLabel: String,
    cityLabel: String,
    timeZoneId: String
)

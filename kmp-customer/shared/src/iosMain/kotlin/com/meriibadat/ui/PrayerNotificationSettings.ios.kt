package com.meriibadat.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.russhwolf.settings.Settings
import platform.Foundation.NSCalendar
import platform.Foundation.NSDateComponents
import platform.Foundation.NSTimeZone
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNUserNotificationCenter
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound

private const val IOS_REMINDER_PREFIX = "qalbora.prayer."

@Composable
actual fun PrayerNotificationSettings(
    prayerTimes: List<Pair<String, String>>,
    dateLabel: String,
    cityLabel: String,
    timeZoneId: String
) {
    val preferences = remember { Settings() }
    val names = listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha")
    val enabled = remember {
        mutableStateListOf<Boolean>().apply {
            names.forEach { add(preferences.getBoolean("ios_enabled_$it", false)) }
        }
    }
    var permissionMessage by remember { mutableStateOf("") }

    LaunchedEffect(prayerTimes, dateLabel, timeZoneId) {
        names.forEachIndexed { index, name ->
            if (enabled[index]) {
                val time = prayerTimes.firstOrNull { it.first == name }?.second
                if (time != null) scheduleIosPrayer(name, time, timeZoneId, preferences)
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF4EF))
    ) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text("PRAYER NOTIFICATIONS", color = Color(0xFF087653), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            names.forEachIndexed { index, name ->
                val time = prayerTimes.firstOrNull { it.first == name }?.second ?: return@forEachIndexed
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(name, color = Color(0xFF1D2B25), fontWeight = FontWeight.SemiBold)
                        Text(time, color = Color(0xFF68766F), fontSize = 11.sp)
                    }
                    Switch(
                        checked = enabled[index],
                        onCheckedChange = { turnOn ->
                            if (!turnOn) {
                                enabled[index] = false
                                preferences.putBoolean("ios_enabled_$name", false)
                                cancelIosPrayer(name)
                            } else {
                                UNUserNotificationCenter.currentNotificationCenter()
                                    .requestAuthorizationWithOptions(
                                        UNAuthorizationOptionAlert or UNAuthorizationOptionSound or UNAuthorizationOptionBadge
                                    ) { granted, error ->
                                        if (granted && error == null) {
                                            val scheduled = scheduleIosPrayer(name, time, timeZoneId, preferences)
                                            enabled[index] = scheduled
                                            preferences.putBoolean("ios_enabled_$name", scheduled)
                                            permissionMessage = if (scheduled) "" else "This prayer time has passed. Refresh the timetable to schedule the next reminder."
                                        } else {
                                            enabled[index] = false
                                            permissionMessage = "Allow notifications for Qalbora in iOS Settings to enable prayer reminders."
                                        }
                                    }
                            }
                        }
                    )
                }
            }
            Text(
                permissionMessage.ifBlank { "Reminders follow the selected date and location: $dateLabel • $cityLabel." },
                color = Color(0xFF68766F),
                fontSize = 11.sp
            )
        }
    }
}

private fun scheduleIosPrayer(
    prayer: String,
    time: String,
    timeZoneId: String,
    preferences: Settings
): Boolean {
    if (!preferences.getBoolean("prayer_notifications_enabled", true)) return false
    val parts = time.trim().substringBefore(" ").split(":")
    if (parts.size < 2) return false
    val hour = parts[0].toIntOrNull() ?: return false
    val minute = parts[1].toIntOrNull() ?: return false
    if (hour !in 0..23 || minute !in 0..59) return false

    val components = NSDateComponents().apply {
        setHour(hour.toLong())
        setMinute(minute.toLong())
        setSecond(0)
        setTimeZone(NSTimeZone.timeZoneWithName(timeZoneId) ?: NSTimeZone.localTimeZone)
    }
    val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(components, repeats = false)
    val content = UNMutableNotificationContent().apply {
        setTitle("$prayer prayer time")
        setBody("The calculated $prayer prayer time has arrived.")
        if (preferences.getBoolean("prayer_alarm_enabled", true)) {
            setSound(UNNotificationSound.defaultSound)
        } else {
            setSound(null)
        }
    }
    val request = UNNotificationRequest.requestWithIdentifier(
        IOS_REMINDER_PREFIX + prayer.lowercase(),
        content,
        trigger
    )
    UNUserNotificationCenter.currentNotificationCenter().addNotificationRequest(request) { }
    return true
}

private fun cancelIosPrayer(prayer: String) {
    UNUserNotificationCenter.currentNotificationCenter()
        .removePendingNotificationRequestsWithIdentifiers(listOf(IOS_REMINDER_PREFIX + prayer.lowercase()))
}

package com.meriibadat.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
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
    var permissionMessage by remember { mutableStateOf("") }
    LaunchedEffect(prayerTimes, dateLabel, timeZoneId) {
        names.forEach { prayerName ->
            if (preferences.getBoolean("enabled_$prayerName", false)) {
                prayerTimes.firstOrNull { it.first == prayerName }?.second?.let { scheduleIosPrayer(prayerName, it, timeZoneId, preferences) }
            } else cancelIosPrayer(prayerName)
        }
    }
    Column(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        names.forEach { name ->
            val time = prayerTimes.firstOrNull { it.first == name }?.second ?: return@forEach
            var reminderOn by remember(name) { mutableStateOf(preferences.getBoolean("enabled_$name", false)) }
            var alarmOn by remember(name) { mutableStateOf(preferences.getBoolean("prayer_alarm_$name", false)) }
            Column(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(name, modifier = Modifier.weight(1f), color = Color(0xFF1D2B25), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text(displayPrayerTime(time), color = Color(0xFF087653), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Notification", color = Color(0xFF1D2B25), fontSize = 12.sp)
                    androidx.compose.material3.Switch(checked = reminderOn, onCheckedChange = { turnOn ->
                        if (turnOn) {
                            UNUserNotificationCenter.currentNotificationCenter().requestAuthorizationWithOptions(UNAuthorizationOptionAlert or UNAuthorizationOptionSound or UNAuthorizationOptionBadge) { granted, error ->
                                dispatch_async(dispatch_get_main_queue()) {
                                    if (granted && error == null) {
                                        preferences.putBoolean("enabled_$name", true)
                                        val scheduled = scheduleIosPrayer(name, time, timeZoneId, preferences)
                                        reminderOn = scheduled
                                        if (!scheduled) { preferences.putBoolean("enabled_$name", false); permissionMessage = "Could not schedule prayer reminder. Refresh prayer times and try again." }
                                    } else { reminderOn = false; permissionMessage = "Allow notifications for Qalbora in iOS Settings." }
                                }
                            }
                        } else { reminderOn = false; preferences.putBoolean("enabled_$name", false); cancelIosPrayer(name) }
                    })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) { Text("Alarm sound", color = Color(0xFF1D2B25), fontSize = 12.sp); if (!alarmOn) Text("Vibration follows iPhone notification settings when sound is off", color = Color(0xFF68766F), fontSize = 10.sp) }
                    androidx.compose.material3.Switch(checked = alarmOn, enabled = reminderOn, onCheckedChange = { turnOn -> alarmOn = turnOn; preferences.putBoolean("prayer_alarm_$name", turnOn); if (reminderOn) scheduleIosPrayer(name, time, timeZoneId, preferences) })
                }
            }
        }
        if (permissionMessage.isNotEmpty()) Text(permissionMessage, color = Color(0xFF68766F), fontSize = 10.sp)
    }
}

private fun scheduleIosPrayer(
    prayer: String,
    time: String,
    timeZoneId: String,
    preferences: Settings
): Boolean {
    if (!preferences.getBoolean("enabled_$prayer", false)) return false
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
    val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(components, repeats = true)
    val content = UNMutableNotificationContent().apply {
        setTitle("$prayer prayer time")
        setBody("The calculated $prayer prayer time has arrived.")
        // iOS vibration follows the user's system notification settings.
        val alarmOn = preferences.getBoolean("prayer_alarm_$prayer", false)
        if (alarmOn) setSound(UNNotificationSound.defaultSound) else setSound(null)
        // iOS controls notification haptics through system settings; app cannot force a custom vibration pattern.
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

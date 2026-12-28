package com.meriibadat.ui

import android.Manifest
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.media.AudioAttributes
import android.media.RingtoneManager
import java.util.Locale
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.core.content.ContextCompat
import java.time.LocalDate

private const val PREFS = "qalbora_prayer_reminders"
private fun parsePrayerLocalTime(value: String): java.time.LocalTime? {
    val normalized = value.trim().uppercase(Locale.US)
    val match = Regex("""^(\d{1,2}):(\d{2})(?::\d{2})?\s*(AM|PM)?$""").matchEntire(normalized) ?: return null
    var hour = match.groupValues[1].toIntOrNull() ?: return null
    val minute = match.groupValues[2].toIntOrNull() ?: return null
    val suffix = match.groupValues[3]
    if (minute !in 0..59) return null
    if (suffix.isNotEmpty()) {
        if (hour !in 1..12) return null
        hour = when { suffix == "AM" && hour == 12 -> 0; suffix == "PM" && hour != 12 -> hour + 12; else -> hour }
    } else if (hour !in 0..23) return null
    return java.time.LocalTime.of(hour, minute)
}

@Composable
actual fun PrayerNotificationSettings(
    prayerTimes: List<Pair<String, String>>,
    dateLabel: String,
    cityLabel: String,
    timeZoneId: String
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    val names = listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha")
    var permissionDenied by remember { androidx.compose.runtime.mutableStateOf(false) }
    var scheduleMessage by remember { androidx.compose.runtime.mutableStateOf("") }
    var pendingPrayer by remember { androidx.compose.runtime.mutableStateOf<String?>(null) }
    val reminderStates = remember { mutableStateListOf<Boolean>().apply { names.forEach { add(prefs.getBoolean("enabled_$it", false)) } } }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val prayerName = pendingPrayer
        val time = prayerName?.let { target -> prayerTimes.firstOrNull { it.first == target }?.second }
        if (granted && prayerName != null && time != null) {
            val scheduled = PrayerReminderScheduler.schedule(context, prayerName, time, timeZoneId)
            val index = names.indexOf(prayerName)
            if (index >= 0) reminderStates[index] = scheduled
            prefs.edit().putBoolean("enabled_$prayerName", scheduled).apply()
            if (!scheduled) scheduleMessage = "The next daily reminder will be scheduled after today's prayer time."
        } else if (!granted) permissionDenied = true
        pendingPrayer = null
    }
    LaunchedEffect(prayerTimes, dateLabel) {
        names.forEach { name ->
            if (prefs.getBoolean("enabled_$name", false)) prayerTimes.firstOrNull { it.first == name }?.second?.let { PrayerReminderScheduler.schedule(context, name, it, timeZoneId) }
        }
    }
    Column(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        names.forEach { name ->
            val time = prayerTimes.firstOrNull { it.first == name }?.second ?: return@forEach
            val prayerIndex = names.indexOf(name)
            val reminderOn = reminderStates[prayerIndex]
            var alarmOn by remember(name) { androidx.compose.runtime.mutableStateOf(prefs.getBoolean("prayer_alarm_$name", false)) }
            Column(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Text(name, modifier = Modifier.weight(1f), color = Color(0xFF1D2B25), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text(displayPrayerTime(time), color = Color(0xFF087653), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Text("Notification", color = Color(0xFF1D2B25), fontSize = 12.sp)
                    Switch(checked = reminderOn, onCheckedChange = { turnOn ->
                        if (turnOn && Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                            pendingPrayer = name
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            reminderStates[prayerIndex] = turnOn
                            prefs.edit().putBoolean("enabled_$name", turnOn).apply()
                            if (turnOn) {
                                val scheduled = PrayerReminderScheduler.schedule(context, name, time, timeZoneId)
                                if (!scheduled) { reminderStates[prayerIndex] = false; prefs.edit().putBoolean("enabled_$name", false).apply(); scheduleMessage = "The next daily reminder will be scheduled after today’s prayer time." }
                            } else PrayerReminderScheduler.cancel(context, name)
                        }
                    })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) { Text("Alarm sound", color = Color(0xFF1D2B25), fontSize = 12.sp); if (!alarmOn) Text("Vibration is enabled while sound is off", color = Color(0xFF68766F), fontSize = 10.sp) }
                    Switch(checked = alarmOn, enabled = reminderOn, onCheckedChange = { turnOn -> alarmOn = turnOn; prefs.edit().putBoolean("prayer_alarm_$name", turnOn).putBoolean("prayer_vibration_$name", !turnOn).apply() })
                }
            }
        }
        if (permissionDenied || scheduleMessage.isNotEmpty()) Text(if (permissionDenied) "Allow Qalbora notifications in Android settings." else scheduleMessage, color = Color(0xFF68766F), fontSize = 10.sp)
    }
}

internal object PrayerReminderScheduler {
    fun schedule(context: Context, prayer: String, time: String, timeZoneId: String): Boolean {
        val parsed = parsePrayerLocalTime(time) ?: return false
        val clean = "%02d:%02d".format(parsed.hour, parsed.minute)
        val zone = runCatching { java.time.ZoneId.of(timeZoneId) }.getOrElse { java.time.ZoneId.systemDefault() }
        val now = java.time.ZonedDateTime.now(zone)
        val todayTrigger = now.toLocalDate().atTime(parsed).atZone(zone)
        val trigger = if (todayTrigger.isAfter(now)) todayTrigger else now.toLocalDate().plusDays(1).atTime(parsed).atZone(zone)
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit()
            .putString("time_$prayer", clean)
            .putString("scheduled_date", now.toLocalDate().toString())
            .putString("scheduled_timezone", zone.id)
            .apply()
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            action = "com.qalbora.app.PRAYER_REMINDER"
            putExtra("prayer_name", prayer)
        }
        val pending = PendingIntent.getBroadcast(
            context, prayer.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerAt = trigger.toInstant().toEpochMilli()
        try {
            alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        } catch (_: SecurityException) {
            alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        }
        return true
    }

    fun cancel(context: Context, prayer: String) {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            action = "com.qalbora.app.PRAYER_REMINDER"
        }
        val pending = PendingIntent.getBroadcast(
            context, prayer.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pending)
        (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).cancel(prayer.hashCode())
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove("time_$prayer").apply()
    }

    fun scheduleNextDay(context: Context, prayer: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!prefs.getBoolean("enabled_$prayer", false)) return
        val time = prefs.getString("time_$prayer", null) ?: return
        val zone = runCatching { java.time.ZoneId.of(prefs.getString("scheduled_timezone", null) ?: "UTC") }.getOrElse { java.time.ZoneId.systemDefault() }
        val parsed = parsePrayerLocalTime(time) ?: return
        val next = java.time.ZonedDateTime.now(zone).toLocalDate().plusDays(1).atTime(parsed).atZone(zone)
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply { action = "com.qalbora.app.PRAYER_REMINDER"; putExtra("prayer_name", prayer) }
        val pending = PendingIntent.getBroadcast(context, prayer.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerAt = next.toInstant().toEpochMilli()
        try {
            alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        } catch (_: SecurityException) {
            alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        }
    }

    fun rescheduleSaved(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val zone = runCatching { java.time.ZoneId.of(prefs.getString("scheduled_timezone", null) ?: "UTC") }
            .getOrElse { java.time.ZoneId.systemDefault() }
        val now = java.time.ZonedDateTime.now(zone)
        listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha").forEach { name ->
            if (prefs.getBoolean("enabled_$name", false)) {
                prefs.getString("time_$name", null)?.let { savedTime ->
                    val parsed = parsePrayerLocalTime(savedTime)
                    if (parsed != null && now.toLocalDate().atTime(parsed).atZone(zone).isAfter(now)) {
                        schedule(context, name, savedTime, zone.id)
                    } else {
                        scheduleNextDay(context, name)
                    }
                }
            }
        }
    }

    fun ensureChannel(context: Context, prayer: String, alarmEnabled: Boolean, vibrationEnabled: Boolean): String {
        val channelId = "qalbora_prayer_" + prayer.lowercase() + "_" + (if (alarmEnabled) "sound" else "silent") + "_" + (if (vibrationEnabled) "vibrate" else "novibrate")
        if (Build.VERSION.SDK_INT >= 26) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val attributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).build()
            manager.createNotificationChannel(
                NotificationChannel(channelId, "$prayer prayer reminder", NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = "Qalbora reminder for $prayer"
                    setSound(if (alarmEnabled) RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION) else null, attributes)
                    enableVibration(vibrationEnabled)
                    vibrationPattern = if (vibrationEnabled) longArrayOf(0, 450, 250, 450) else null
                }
            )
        }
        return channelId
    }
}

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayer = intent.getStringExtra("prayer_name") ?: return
        val preferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!preferences.getBoolean("enabled_$prayer", false)) return
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val contentIntent = launch?.let {
            PendingIntent.getActivity(context, 9001, it, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }
        val alarmEnabled = preferences.getBoolean("prayer_alarm_$prayer", false)
        val vibrationEnabled = preferences.getBoolean("prayer_vibration_$prayer", !alarmEnabled)
        val channelId = PrayerReminderScheduler.ensureChannel(context, prayer, alarmEnabled, vibrationEnabled)
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(context, channelId)
            else Notification.Builder(context).setPriority(Notification.PRIORITY_DEFAULT)
        if (Build.VERSION.SDK_INT < 26) {
            if (alarmEnabled) builder.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)) else builder.setSound(null)
            if (vibrationEnabled) builder.setVibrate(longArrayOf(0, 450, 250, 450)) else builder.setVibrate(null)
        }
        builder.setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("$prayer prayer time")
            .setContentText("The calculated $prayer prayer time has arrived.")
            .setAutoCancel(true)
        if (contentIntent != null) builder.setContentIntent(contentIntent)
        manager.notify(prayer.hashCode(), builder.build())
        PrayerReminderScheduler.scheduleNextDay(context, prayer)
    }
}

class PrayerReminderRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        PrayerReminderScheduler.rescheduleSaved(context)
    }
}

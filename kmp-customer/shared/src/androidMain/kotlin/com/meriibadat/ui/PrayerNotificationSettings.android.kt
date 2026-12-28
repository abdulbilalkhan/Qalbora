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
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.mutableIntStateOf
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
private const val CHANNEL_ID = "qalbora_prayer_times"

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
    val values = remember {
        mutableStateListOf<Boolean>().apply {
            names.forEach { add(prefs.getBoolean("enabled_$it", false)) }
        }
    }
    var pendingIndex by remember { mutableIntStateOf(-1) }
    var permissionDenied by remember { androidx.compose.runtime.mutableStateOf(false) }
    var scheduleMessage by remember { androidx.compose.runtime.mutableStateOf("") }
    LaunchedEffect(prayerTimes, dateLabel) {
        names.forEachIndexed { index, name ->
            if (values[index]) prayerTimes.firstOrNull { it.first == name }?.second?.let { time ->
                if (!PrayerReminderScheduler.schedule(context, name, time, timeZoneId)) {
                    values[index] = false
                    prefs.edit().putBoolean("enabled_$name", false).apply()
                }
            }
        }
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val index = pendingIndex
        if (granted && index in names.indices) {
            values[index] = true
            prefs.edit().putBoolean("enabled_${names[index]}", true).apply()
            val scheduled = PrayerReminderScheduler.schedule(context, names[index], prayerTimes.first { it.first == names[index] }.second, timeZoneId)
            if (!scheduled) {
                values[index] = false
                prefs.edit().putBoolean("enabled_${names[index]}", false).apply()
                scheduleMessage = "That prayer time has passed today. Refresh tomorrow's schedule to set its reminder."
            }
        } else if (!granted) permissionDenied = true
        pendingIndex = -1
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF4EF))
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("PRAYER NOTIFICATIONS", color = Color(0xFF087653), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text("Choose which calculated prayer times should trigger a local notification. The sound follows your Android notification settings; a selectable Adhan recording is not included yet.", color = Color(0xFF68766F), fontSize = 12.sp)
            names.forEachIndexed { index, name ->
                val time = prayerTimes.firstOrNull { it.first == name }?.second ?: return@forEachIndexed
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(name, color = Color(0xFF1D2B25), fontWeight = FontWeight.SemiBold)
                        Text(time, color = Color(0xFF68766F), fontSize = 11.sp)
                    }
                    Switch(
                        checked = values[index],
                        onCheckedChange = { enabled ->
                            if (!enabled) {
                                values[index] = false
                                prefs.edit().putBoolean("enabled_$name", false).apply()
                                PrayerReminderScheduler.cancel(context, name)
                            } else if (Build.VERSION.SDK_INT >= 33 &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            ) {
                                pendingIndex = index
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                val scheduled = PrayerReminderScheduler.schedule(context, name, time, timeZoneId)
                                values[index] = scheduled
                                prefs.edit().putBoolean("enabled_$name", scheduled).apply()
                                scheduleMessage = if (scheduled) "" else "That prayer time has passed today. Refresh tomorrow's schedule to set its reminder."
                            }
                        }
                    )
                }
            }
            Text(
                when {
                    permissionDenied -> "Notifications are disabled in Android settings. Allow Qalbora notifications to enable reminders."
                    scheduleMessage.isNotEmpty() -> scheduleMessage
                    else -> "Schedule: $dateLabel • $cityLabel. Android may delay inexact alarms to save battery. Open Qalbora daily to refresh the next day's schedule."
                },
                color = Color(0xFF68766F), fontSize = 11.sp
            )
        }
    }
}

internal object PrayerReminderScheduler {
    fun schedule(context: Context, prayer: String, time: String, timeZoneId: String): Boolean {
        val clean = time.trim().substringBefore(" ")
        val parsed = runCatching { java.time.LocalTime.parse(clean) }.getOrNull() ?: return false
        val zone = runCatching { java.time.ZoneId.of(timeZoneId) }.getOrElse { java.time.ZoneId.systemDefault() }
        val now = java.time.ZonedDateTime.now(zone)
        val trigger = now.toLocalDate().atTime(parsed).atZone(zone)
        if (!trigger.isAfter(now)) return false
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit()
            .putString("time_$prayer", clean)
            .putString("scheduled_date", now.toLocalDate().toString())
            .putString("scheduled_timezone", zone.id)
            .apply()
        ensureChannel(context)
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            action = "com.qalbora.app.PRAYER_REMINDER"
            putExtra("prayer_name", prayer)
        }
        val pending = PendingIntent.getBroadcast(
            context, prayer.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger.toInstant().toEpochMilli(), pending)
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
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove("time_$prayer").apply()
    }

    fun rescheduleSaved(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val zone = runCatching { java.time.ZoneId.of(prefs.getString("scheduled_timezone", null) ?: "UTC") }
            .getOrElse { java.time.ZoneId.systemDefault() }
        if (prefs.getString("scheduled_date", null) != LocalDate.now(zone).toString()) return
        listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha").forEach { name ->
            if (prefs.getBoolean("enabled_$name", false)) {
                prefs.getString("time_$name", null)?.let { schedule(context, name, it, zone.id) }
            }
        }
    }

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= 26) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Prayer reminders", NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = "Local reminders for selected Qalbora prayer times"
                }
            )
        }
    }
}

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayer = intent.getStringExtra("prayer_name") ?: return
        val preferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!preferences.getBoolean("prayer_notifications_enabled", true)) return
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val contentIntent = launch?.let {
            PendingIntent.getActivity(context, 9001, it, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(context, CHANNEL_ID)
            else Notification.Builder(context).setPriority(Notification.PRIORITY_DEFAULT)
        val alarmEnabled = preferences.getBoolean("prayer_alarm_enabled", true)
        val vibrationEnabled = preferences.getBoolean("prayer_vibration_enabled", false)
        if (!alarmEnabled) builder.setSilent(true).setSound(null)
        if (vibrationEnabled) builder.setVibrate(longArrayOf(0, 450, 250, 450))
        else builder.setVibrate(null)
        builder.setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("$prayer prayer time")
            .setContentText("The calculated $prayer prayer time has arrived.")
            .setAutoCancel(true)
        if (contentIntent != null) builder.setContentIntent(contentIntent)
        manager.notify(prayer.hashCode(), builder.build())
    }
}

class PrayerReminderRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        PrayerReminderScheduler.rescheduleSaved(context)
    }
}

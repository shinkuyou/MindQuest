package com.example.mindquest

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import java.util.Calendar
import java.util.Locale

internal class DailyReminder : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == DELIVER && enabled(context) && canNotify(context) &&
            Store.current?.let { !Game.dailyDone(it) } == true) {
            post(context)
        }
        sync(context)
    }

    companion object {
        const val OPEN_DAILY = "com.example.mindquest.OPEN_DAILY"
        private const val DELIVER = "com.example.mindquest.DAILY_REMINDER"
        private const val CHANNEL = "daily_puzzles"
        private const val NOTIFICATION_ID = 101
        private const val HOUR = 19

        fun enabled(context: Context): Boolean =
            DisplaySettings.prefs(context).getBoolean("dailyReminder", false)

        fun setEnabled(context: Context, enabled: Boolean) {
            DisplaySettings.prefs(context).edit().putBoolean("dailyReminder", enabled).apply()
            sync(context)
        }

        fun canNotify(context: Context): Boolean {
            if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return true
            val manager = context.getSystemService(NotificationManager::class.java)
            return manager.getNotificationChannel(CHANNEL)?.importance != NotificationManager.IMPORTANCE_NONE
        }

        fun sync(context: Context) {
            val user = if (enabled(context)) Store.current else null
            val alarm = context.getSystemService(AlarmManager::class.java)
            val operation = PendingIntent.getBroadcast(context, 0,
                Intent(context, DailyReminder::class.java).setAction(DELIVER),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
            if (user != null) ensureChannel(context)
            if (user == null || !canNotify(context)) {
                alarm.cancel(operation)
                NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
                return
            }
            if (Game.dailyDone(user)) NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
            val now = Calendar.getInstance()
            val next = (now.clone() as Calendar).apply {
                set(Calendar.HOUR_OF_DAY, HOUR)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (!after(now)) add(Calendar.DAY_OF_YEAR, 1)
            }
            alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.timeInMillis, operation)
        }

        private fun post(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED) return
            val localized = localized(context)
            ensureChannel(context)
            val open = PendingIntent.getActivity(context, NOTIFICATION_ID,
                Intent(context, HomeActivity::class.java).setAction(OPEN_DAILY)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
            val notification = NotificationCompat.Builder(localized, CHANNEL)
                .setSmallIcon(R.drawable.mq_notification_icon)
                .setContentTitle(localized.getString(R.string.daily_title))
                .setContentText(localized.getString(R.string.profile_reminder_message))
                .setContentIntent(open)
                .setAutoCancel(true)
                .setOnlyAlertOnce(true)
                .build()
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        }

        private fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            val manager = context.getSystemService(NotificationManager::class.java)
            val name = localized(context).getString(R.string.daily_title)
            val existing = manager.getNotificationChannel(CHANNEL)
            if (existing == null) {
                manager.createNotificationChannel(NotificationChannel(CHANNEL, name, NotificationManager.IMPORTANCE_LOW))
            } else if (existing.name != name) {
                existing.name = name
                manager.createNotificationChannel(existing)
            }
        }

        private fun localized(context: Context): Context {
            val config = Configuration(context.resources.configuration).apply {
                setLocale(Locale.forLanguageTag(DisplaySettings.language(context)))
            }
            return context.createConfigurationContext(config)
        }
    }
}

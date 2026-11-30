package com.example.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

data class ReminderReliabilityStatus(
    val postNotificationGranted: Boolean,
    val appNotificationsEnabled: Boolean,
    val exactAlarmPermitted: Boolean,
    val ignoringBatteryOptimizations: Boolean
) {
    val shouldShowPermissionPrompt: Boolean
        get() = !postNotificationGranted || !appNotificationsEnabled

    val shouldShowBatteryOrDelayGuidance: Boolean
        get() = !ignoringBatteryOptimizations || !exactAlarmPermitted
}

/**
 * Pengelola NotificationChannel, pemeriksaan izin Android 13+ / Exact Alarm / Battery Optimization,
 * serta pengiriman notifikasi sistem Android yang terdeduplikasi.
 */
object IxhNotificationHelper {
    const val CHANNEL_TASK_H1 = "ixh_channel_tugas_h1"
    const val CHANNEL_NIGHT_SCHEDULE = "ixh_channel_jadwal_malam"
    const val EXTRA_TARGET_ROUTE = "ixh_target_route"

    private const val PREFS_NAME = "ixh_hub_prefs"
    private const val KEY_NOTIF_DISPATCHED_PREFIX = "notif_dispatched_"
    private const val KEY_NOTIF_TUGAS = "notif_tugas"
    private const val KEY_NOTIF_JADWAL = "notif_jadwal"
    private const val KEY_AUTO_REMINDER = "auto_reminder_enabled"
    private const val KEY_DEFAULT_REMINDER_TIME = "default_reminder_time"
    private const val KEY_RATIONALE_SHOWN = "notif_rationale_dismissed"

    fun ensureNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val taskChannel = NotificationChannel(
            CHANNEL_TASK_H1,
            "Pengingat Tugas (H-1)",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Notifikasi H-1 sebelum tenggat pengumpulan tugas kelas IX-H."
            enableVibration(true)
        }

        val nightChannel = NotificationChannel(
            CHANNEL_NIGHT_SCHEDULE,
            "Pengingat Persiapan Malam (20.00 WIB)",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Pengingat jadwal pelajaran & persiapan buku esok hari pukul 20.00 WIB."
        }

        manager.createNotificationChannel(taskChannel)
        manager.createNotificationChannel(nightChannel)
    }

    fun hasPostNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun canUseExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
        return alarmManager.canScheduleExactAlarms()
    }

    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return true
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    fun getReliabilityStatus(context: Context): ReminderReliabilityStatus {
        val enabledByOs = NotificationManagerCompat.from(context).areNotificationsEnabled()
        return ReminderReliabilityStatus(
            postNotificationGranted = hasPostNotificationPermission(context),
            appNotificationsEnabled = enabledByOs,
            exactAlarmPermitted = canUseExactAlarms(context),
            ignoringBatteryOptimizations = isIgnoringBatteryOptimizations(context)
        )
    }

    fun shouldOfferNotificationRationale(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false
        if (hasPostNotificationPermission(context)) return false
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return !prefs.getBoolean(KEY_RATIONALE_SHOWN, false)
    }

    fun markRationaleHandled(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_RATIONALE_SHOWN, true)
            .apply()
    }

    fun isTaskReminderPreferenceEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_NOTIF_TUGAS, true)
    }

    fun isNightReminderPreferenceEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_NOTIF_JADWAL, true) && prefs.getBoolean(KEY_AUTO_REMINDER, true)
    }

    fun savedNightReminderTimeLabel(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_DEFAULT_REMINDER_TIME, "20.00 WIB") ?: "20.00 WIB"
    }

    fun hasAlreadyDispatched(context: Context, dedupKey: String): Boolean {
        if (dedupKey.isBlank()) return false
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean("$KEY_NOTIF_DISPATCHED_PREFIX$dedupKey", false)
    }

    fun markDispatched(context: Context, dedupKey: String) {
        if (dedupKey.isBlank()) return
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean("$KEY_NOTIF_DISPATCHED_PREFIX$dedupKey", true)
            .apply()
    }

    fun clearDispatchedKey(context: Context, dedupKey: String) {
        if (dedupKey.isBlank()) return
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove("$KEY_NOTIF_DISPATCHED_PREFIX$dedupKey")
            .apply()
    }

    @SuppressLint("MissingPermission")
    fun postSystemNotificationIfPermitted(
        context: Context,
        channelId: String,
        dedupKey: String,
        title: String,
        body: String,
        targetRoute: String
    ): Boolean {
        if (hasAlreadyDispatched(context, dedupKey)) return false
        if (!hasPostNotificationPermission(context)) return false
        val notifManager = NotificationManagerCompat.from(context)
        if (!notifManager.areNotificationsEnabled()) return false

        ensureNotificationChannels(context)

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_ROUTE, targetRoute)
        }
        val tapPendingIntent = PendingIntent.getActivity(
            context,
            dedupKey.hashCode(),
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(
                if (channelId == CHANNEL_TASK_H1) NotificationCompat.PRIORITY_HIGH
                else NotificationCompat.PRIORITY_DEFAULT
            )
            .setContentIntent(tapPendingIntent)
            .setAutoCancel(true)
            .build()

        notifManager.notify(dedupKey.hashCode(), notification)
        markDispatched(context, dedupKey)
        return true
    }

    fun openAppNotificationSettingsIntent(context: Context): Intent {
        return Intent().apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                action = Settings.ACTION_APP_NOTIFICATION_SETTINGS
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            } else {
                action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                data = Uri.fromParts("package", context.packageName, null)
            }
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun openExactAlarmSettingsIntent(context: Context): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Intent(
                Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                Uri.fromParts("package", context.packageName, null)
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        } else {
            openAppDetailsSettingsIntent(context)
        }
    }

    fun openAppDetailsSettingsIntent(context: Context): Intent {
        return Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null)
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}

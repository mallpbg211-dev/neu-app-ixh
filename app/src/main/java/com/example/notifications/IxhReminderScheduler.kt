package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.local.AssignmentEntity
import com.example.data.local.IxHubDatabase
import com.example.data.local.TaskDeadlineUtils
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Penjadwal pengingat H-1 Tugas dan pengingat persiapan malam (default 20.00 WIB)
 * menggunakan AlarmManager yang adaptif terhadap izin exact alarm (Android 12+),
 * deduplikasi kunci kejadian, serta penjadwalan ulang pasca-reboot.
 */
object IxhReminderScheduler {
    const val ACTION_TASK_H1_REMINDER = "com.example.action.TASK_H1_REMINDER"
    const val ACTION_NIGHT_REMINDER = "com.example.action.NIGHT_REMINDER"
    const val EXTRA_TASK_ID = "extra_task_id"

    private const val REQUEST_CODE_NIGHT_REMINDER = 92000
    private const val REQUEST_CODE_TASK_BASE = 71000
    private const val ONE_DAY_MILLIS = 86_400_000L
    private const val MIN_SCHEDULE_LEAD_MILLIS = 60_000L

    /**
     * Mengecek apakah tugas layak menerima notifikasi H-1.
     * Tugas selesai, reminder non-aktif, sudah lewat deadline, atau tanpa tanggal valid dianggap tidak relevan.
     */
    fun isTaskEligibleForH1Reminder(
        assignment: AssignmentEntity,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Boolean {
        if (assignment.id <= 0) return false
        if (assignment.isCompleted || !assignment.reminderEnabled) return false

        val deadlineMillis = TaskDeadlineUtils.parseDeadlineMillis(assignment.deadlineLabel, fallbackTimeZone = timeZone)
            ?: return false
        // Tugas yang sudah melewati deadline tidak relevan dijadwalkan sebagai H-1
        if (deadlineMillis <= nowMillis) return false

        val h1TriggerMillis = computeTaskH1TriggerMillis(
            deadlineEpochMillis = deadlineMillis,
            nowMillis = nowMillis
        )
        return h1TriggerMillis != null
    }

    /**
     * Menghitung waktu pemicu H-1 (24 jam sebelum tenggat) apabila waktu pemicu masih di masa depan
     * (minimal 1 menit ke depan agar tidak langsung memicu saat pengguna baru menekan Simpan).
     */
    fun computeTaskH1TriggerMillis(
        deadlineEpochMillis: Long,
        nowMillis: Long = System.currentTimeMillis()
    ): Long? {
        if (deadlineEpochMillis <= nowMillis) return null
        val trigger = deadlineEpochMillis - ONE_DAY_MILLIS
        return if (trigger > nowMillis + MIN_SCHEDULE_LEAD_MILLIS) trigger else null
    }

    /**
     * Kunci dedup unik untuk setiap event pengingat tugas H-1 per versi tenggatnya.
     */
    fun buildTaskH1DedupKey(assignment: AssignmentEntity): String {
        val cleanDeadline = assignment.deadlineLabel.trim().lowercase(Locale.US).hashCode()
        return "H1-TASK-${assignment.id}-$cleanDeadline"
    }

    /**
     * Mem-parsing jam & menit pengingat malam (mis. "20.00 WIB" atau "19:30 WIB") -> Pair(20, 0).
     */
    fun parseNightReminderHourMinute(timeLabel: String): Pair<Int, Int> {
        val match = Regex("""(\d{1,2})[:.](\d{2})""").find(timeLabel.trim())
        val hour = match?.groupValues?.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 23) ?: 20
        val minute = match?.groupValues?.getOrNull(2)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
        return hour to minute
    }

    /**
     * Menghitung waktu pemicu berikutnya untuk pengingat malam (Minggu–Jumat untuk jadwal Senin–Sabtu).
     * Melewati malam Sabtu karena hari Minggu tidak ada jadwal pelajaran reguler.
     */
    fun computeNextNightReminderTriggerMillis(
        timeLabel: String = "20.00 WIB",
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val (hour, minute) = parseNightReminderHourMinute(timeLabel)
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (cal.timeInMillis <= nowMillis + 5_000L) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        // Pastikan tidak berbunyi pada malam Minggu (Sabtu malam -> persiapan hari Minggu libur)
        while (cal.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }

    /**
     * Mengembalikan kode hari (Sen..Sab) untuk tanggal keesokan harinya dari timestamp yang diberikan.
     */
    fun tomorrowScheduleDayCode(
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): String? {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, 1)
        }
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "Sen"
            Calendar.TUESDAY -> "Sel"
            Calendar.WEDNESDAY -> "Rab"
            Calendar.THURSDAY -> "Kam"
            Calendar.FRIDAY -> "Jum"
            Calendar.SATURDAY -> "Sab"
            else -> null
        }
    }

    fun buildNightReminderDedupKey(
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { this.timeZone = timeZone }
        return "NIGHT-${sdf.format(Date(nowMillis))}"
    }

    fun scheduleOrCancelTaskReminder(context: Context, assignment: AssignmentEntity) {
        IxhNotificationHelper.ensureNotificationChannels(context)
        if (!IxhNotificationHelper.isTaskReminderPreferenceEnabled(context)) {
            cancelTaskReminder(context, assignment.id)
            return
        }

        val deadlineMillis = TaskDeadlineUtils.parseDeadlineMillis(assignment.deadlineLabel)
        val triggerMillis = if (deadlineMillis != null) {
            computeTaskH1TriggerMillis(deadlineMillis)
        } else null

        if (!isTaskEligibleForH1Reminder(assignment) || triggerMillis == null) {
            cancelTaskReminder(context, assignment.id)
            return
        }

        val pendingIntent = buildTaskPendingIntent(context, assignment.id)
        scheduleAdaptiveAlarm(context, triggerMillis, pendingIntent)
    }

    fun cancelTaskReminder(context: Context, assignmentId: Int) {
        if (assignmentId <= 0) return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        alarmManager.cancel(buildTaskPendingIntent(context, assignmentId))
    }

    fun scheduleOrCancelNightReminder(
        context: Context,
        enabled: Boolean = IxhNotificationHelper.isNightReminderPreferenceEnabled(context),
        timeWib: String = IxhNotificationHelper.savedNightReminderTimeLabel(context)
    ) {
        IxhNotificationHelper.ensureNotificationChannels(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = buildNightPendingIntent(context)
        if (!enabled) {
            alarmManager.cancel(pendingIntent)
            return
        }
        val triggerMillis = computeNextNightReminderTriggerMillis(timeLabel = timeWib)
        scheduleAdaptiveAlarm(context, triggerMillis, pendingIntent)
    }

    suspend fun rescheduleAllFromDatabase(context: Context) {
        IxhNotificationHelper.ensureNotificationChannels(context)
        scheduleOrCancelNightReminder(context)

        val dao = IxHubDatabase.getInstance(context).dao()
        val assignments = dao.getAllAssignmentsOnce()
        assignments.forEach { task ->
            scheduleOrCancelTaskReminder(context, task)
        }
    }

    private fun buildTaskPendingIntent(context: Context, assignmentId: Int): PendingIntent {
        val intent = Intent(context, IxhReminderReceiver::class.java).apply {
            action = ACTION_TASK_H1_REMINDER
            putExtra(EXTRA_TASK_ID, assignmentId)
        }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_TASK_BASE + assignmentId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun buildNightPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, IxhReminderReceiver::class.java).apply {
            action = ACTION_NIGHT_REMINDER
        }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_NIGHT_REMINDER,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun scheduleAdaptiveAlarm(
        context: Context,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        alarmManager.cancel(pendingIntent)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                } else {
                    // Fallback aman tanpa crash SecurityException bila izin exact alarm belum diberikan
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pendingIntent
                    )
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }
}

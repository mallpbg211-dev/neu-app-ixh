package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.IxHubDatabase
import com.example.data.local.TaskDeadlineUtils
import com.example.data.local.TaskUrgencyLevel
import com.example.data.repository.IxHubRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * BroadcastReceiver untuk mengeksekusi pengingat Tugas H-1 dan Pengingat Malam (20.00 WIB).
 * Memverifikasi status terbaru dari Room SQLite sebelum mengirim notifikasi agar tugas selesai,
 * terhapus, atau tidak relevan tidak memunculkan notifikasi duplikat.
 */
class IxhReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (action) {
                    IxhReminderScheduler.ACTION_TASK_H1_REMINDER -> {
                        val taskId = intent.getIntExtra(IxhReminderScheduler.EXTRA_TASK_ID, -1)
                        handleTaskH1Reminder(context.applicationContext, taskId)
                    }

                    IxhReminderScheduler.ACTION_NIGHT_REMINDER -> {
                        handleNightScheduleReminder(context.applicationContext)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun handleTaskH1Reminder(context: Context, taskId: Int) {
        if (taskId <= 0) return
        if (!IxhNotificationHelper.isTaskReminderPreferenceEnabled(context)) return

        val dao = IxHubDatabase.getInstance(context).dao()
        val task = dao.getAllAssignmentsOnce().firstOrNull { it.id == taskId } ?: return
        if (task.isCompleted || !task.reminderEnabled) return

        val eval = TaskDeadlineUtils.evaluateAssignment(task)
        if (eval.isOverdue || eval.urgency == TaskUrgencyLevel.SELESAI) return

        val dedupKey = IxhReminderScheduler.buildTaskH1DedupKey(task)
        val title = "Pengingat H-1: ${task.subject}"
        val body = "${task.title} • Tenggat ${task.deadlineLabel}"

        IxhNotificationHelper.postSystemNotificationIfPermitted(
            context = context,
            channelId = IxhNotificationHelper.CHANNEL_TASK_H1,
            dedupKey = dedupKey,
            title = title,
            body = body,
            targetRoute = "tugas"
        )

        IxHubRepository(dao).emitNotificationIfAbsent(
            eventKey = "NOTIF-$dedupKey",
            title = title,
            subtitle = body,
            category = "Tugas",
            targetRoute = "tugas"
        )
    }

    private suspend fun handleNightScheduleReminder(context: Context) {
        val appContext = context.applicationContext
        val enabled = IxhNotificationHelper.isNightReminderPreferenceEnabled(appContext)
        // Selalu jadwalkan malam berikutnya selama fitur masih aktif
        IxhReminderScheduler.scheduleOrCancelNightReminder(appContext, enabled = enabled)
        if (!enabled) return

        val tomorrowCode = IxhReminderScheduler.tomorrowScheduleDayCode() ?: return
        val dao = IxHubDatabase.getInstance(appContext).dao()
        val tomorrowLessons = dao.getAllSchedulesOnce().filter {
            it.dayCode == tomorrowCode && !it.isBreak && it.reminderEnabled
        }
        val activeAssignmentsTomorrow = dao.getAllAssignmentsOnce().count {
            !it.isCompleted && TaskDeadlineUtils.evaluateAssignment(it).effectiveDaysRemaining in 0..1
        }

        if (tomorrowLessons.isEmpty() && activeAssignmentsTomorrow == 0) return

        val dedupKey = IxhReminderScheduler.buildNightReminderDedupKey()
        val timeLabel = IxhNotificationHelper.savedNightReminderTimeLabel(appContext)
        val title = "Persiapan Besok ($tomorrowCode) • $timeLabel"
        val body = buildString {
            if (tomorrowLessons.isNotEmpty()) {
                append("Ada ${tomorrowLessons.size} mata pelajaran besok")
            } else {
                append("Persiapan belajar kelas IX-H")
            }
            if (activeAssignmentsTomorrow > 0) {
                append(" dan $activeAssignmentsTomorrow tugas mendekati tenggat")
            }
            append(". Siapkan buku & perlengkapan malam ini.")
        }

        IxhNotificationHelper.postSystemNotificationIfPermitted(
            context = appContext,
            channelId = IxhNotificationHelper.CHANNEL_NIGHT_SCHEDULE,
            dedupKey = dedupKey,
            title = title,
            body = body,
            targetRoute = "jadwal"
        )

        IxHubRepository(dao).emitNotificationIfAbsent(
            eventKey = "NOTIF-$dedupKey",
            title = title,
            subtitle = body,
            category = "Jadwal",
            targetRoute = "jadwal"
        )
    }
}

/**
 * Menjadwalkan ulang pengingat H-1 & pengingat malam 20.00 WIB saat perangkat reboot,
 * update paket aplikasi, perubahan jam/zona waktu, atau saat izin exact alarm diaktifkan.
 */
class IxhBootRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val supportedActions = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            "android.intent.action.QUICKBOOT_POWERON",
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED"
        )
        if (action !in supportedActions) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                IxhReminderScheduler.rescheduleAllFromDatabase(context.applicationContext)
            } finally {
                pendingResult.finish()
            }
        }
    }
}

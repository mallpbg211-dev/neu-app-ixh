package com.example

import com.example.data.local.AssignmentEntity
import com.example.notifications.IxhReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class IxhReminderSchedulerTest {
    private val wibTz: TimeZone = TimeZone.getTimeZone("Asia/Jakarta")

    private fun calMillis(
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int
    ): Long {
        return Calendar.getInstance(wibTz).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    @Test
    fun completedDisabledOverdueAndUnsavedTasksAreNotEligibleForH1() {
        val now = calMillis(2026, Calendar.MAY, 10, 10, 0)

        val unsaved = AssignmentEntity(
            id = 0,
            title = "PR Aljabar",
            subject = "Matematika",
            teacher = "Pak Hendra",
            deadlineLabel = "12 Mei 2026 • 23:59",
            daysRemaining = 2,
            isCompleted = false,
            reminderEnabled = true
        )
        assertFalse(IxhReminderScheduler.isTaskEligibleForH1Reminder(unsaved, now, wibTz))

        val completed = unsaved.copy(id = 12, isCompleted = true)
        assertFalse(IxhReminderScheduler.isTaskEligibleForH1Reminder(completed, now, wibTz))

        val reminderOff = unsaved.copy(id = 13, reminderEnabled = false)
        assertFalse(IxhReminderScheduler.isTaskEligibleForH1Reminder(reminderOff, now, wibTz))

        val overdue = unsaved.copy(id = 14, deadlineLabel = "09 Mei 2026 • 23:59")
        assertFalse(IxhReminderScheduler.isTaskEligibleForH1Reminder(overdue, now, wibTz))
    }

    @Test
    fun futureTaskOver24HoursIsEligibleAndComputesExactH1Trigger() {
        val now = calMillis(2026, Calendar.MAY, 10, 10, 0)
        val deadline = calMillis(2026, Calendar.MAY, 12, 23, 59)
        val task = AssignmentEntity(
            id = 7,
            title = "Laporan IPA",
            subject = "IPA",
            teacher = "Bu Sari",
            deadlineLabel = "12 Mei 2026 • 23:59",
            daysRemaining = 2,
            isCompleted = false,
            reminderEnabled = true
        )

        assertTrue(IxhReminderScheduler.isTaskEligibleForH1Reminder(task, now, wibTz))
        val trigger = IxhReminderScheduler.computeTaskH1TriggerMillis(deadline, now)
        assertNotNull(trigger)
        assertEquals(deadline - 86_400_000L, trigger)
    }

    @Test
    fun taskWithin24HoursHasNullH1TriggerSinceH1AlreadyPassed() {
        val now = calMillis(2026, Calendar.MAY, 10, 10, 0)
        val nearDeadline = calMillis(2026, Calendar.MAY, 11, 8, 0)
        assertNull(IxhReminderScheduler.computeTaskH1TriggerMillis(nearDeadline, now))

        val nearTask = AssignmentEntity(
            id = 8,
            title = "Ringkasan Bahasa",
            subject = "Bahasa Indonesia",
            teacher = "Bu Rina",
            deadlineLabel = "11 Mei 2026 • 08:00",
            daysRemaining = 1,
            isCompleted = false,
            reminderEnabled = true
        )
        assertFalse(IxhReminderScheduler.isTaskEligibleForH1Reminder(nearTask, now, wibTz))
    }

    @Test
    fun dedupKeyDiffersWhenDeadlineChanges() {
        val base = AssignmentEntity(
            id = 5,
            title = "Esai PKN",
            subject = "PKN",
            teacher = "Pak Budi",
            deadlineLabel = "15 Mei 2026 • 23:59",
            daysRemaining = 4
        )
        val sameKey = IxhReminderScheduler.buildTaskH1DedupKey(base)
        val changedDeadlineKey = IxhReminderScheduler.buildTaskH1DedupKey(
            base.copy(deadlineLabel = "16 Mei 2026 • 23:59")
        )
        val otherTaskKey = IxhReminderScheduler.buildTaskH1DedupKey(base.copy(id = 6))

        assertEquals(sameKey, IxhReminderScheduler.buildTaskH1DedupKey(base.copy(deadlineLabel = " 15 Mei 2026 • 23:59 ")))
        assertNotEquals(sameKey, changedDeadlineKey)
        assertNotEquals(sameKey, otherTaskKey)
    }

    @Test
    fun parseNightReminderHourMinuteHandlesMultipleFormatsAndFallback() {
        assertEquals(20 to 0, IxhReminderScheduler.parseNightReminderHourMinute("20.00 WIB"))
        assertEquals(19 to 30, IxhReminderScheduler.parseNightReminderHourMinute("19:30 WIB"))
        assertEquals(20 to 0, IxhReminderScheduler.parseNightReminderHourMinute("tidak valid"))
    }

    @Test
    fun computeNextNightReminderSkipsSaturdayNightAndAdvancesAfterTargetTime() {
        // Senin 11 Mei 2026 pukul 18:00 WIB -> malam yang sama pukul 20:00 WIB
        val mondayBefore = calMillis(2026, Calendar.MAY, 11, 18, 0)
        val expectedMonday = calMillis(2026, Calendar.MAY, 11, 20, 0)
        assertEquals(
            expectedMonday,
            IxhReminderScheduler.computeNextNightReminderTriggerMillis("20.00 WIB", mondayBefore, wibTz)
        )

        // Senin 11 Mei 2026 pukul 20:05 WIB -> Selasa 12 Mei pukul 20:00 WIB
        val mondayAfter = calMillis(2026, Calendar.MAY, 11, 20, 5)
        val expectedTuesday = calMillis(2026, Calendar.MAY, 12, 20, 0)
        assertEquals(
            expectedTuesday,
            IxhReminderScheduler.computeNextNightReminderTriggerMillis("20.00 WIB", mondayAfter, wibTz)
        )

        // Sabtu 16 Mei 2026 pukul 10:00 WIB -> lompati malam Minggu ke Minggu 17 Mei 20:00 WIB (untuk jadwal Senin)
        val saturdayMorning = calMillis(2026, Calendar.MAY, 16, 10, 0)
        val expectedSunday = calMillis(2026, Calendar.MAY, 17, 20, 0)
        assertEquals(
            expectedSunday,
            IxhReminderScheduler.computeNextNightReminderTriggerMillis("20.00 WIB", saturdayMorning, wibTz)
        )
    }

    @Test
    fun tomorrowScheduleDayCodeAndNightDedupKeyMatchWibCalendar() {
        // Minggu 17 Mei 2026 pukul 20:00 WIB -> besok Senin ("Sen")
        val sundayNight = calMillis(2026, Calendar.MAY, 17, 20, 0)
        assertEquals("Sen", IxhReminderScheduler.tomorrowScheduleDayCode(sundayNight, wibTz))
        assertEquals("NIGHT-2026-05-17", IxhReminderScheduler.buildNightReminderDedupKey(sundayNight, wibTz))

        // Sabtu 16 Mei 2026 pukul 20:00 WIB -> besok Minggu (libur -> null)
        val saturdayNight = calMillis(2026, Calendar.MAY, 16, 20, 0)
        assertNull(IxhReminderScheduler.tomorrowScheduleDayCode(saturdayNight, wibTz))
    }
}

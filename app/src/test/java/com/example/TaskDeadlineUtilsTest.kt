package com.example

import com.example.data.local.AssignmentEntity
import com.example.data.local.TaskDeadlineUtils
import com.example.data.local.TaskUrgencyLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class TaskDeadlineUtilsTest {

    private val wibTz: TimeZone = TimeZone.getTimeZone("Asia/Jakarta")
    private val utcTz: TimeZone = TimeZone.getTimeZone("UTC")
    private val witTz: TimeZone = TimeZone.getTimeZone("Asia/Jayapura")

    private fun instantAt(
        year: Int,
        monthZeroBased: Int,
        day: Int,
        hour: Int,
        minute: Int,
        tz: TimeZone = wibTz
    ): Long = Calendar.getInstance(tz).apply {
        clear()
        set(year, monthZeroBased, day, hour, minute, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    @Test
    fun overdueDeadlineSameDayEarlierHourReturnsMendesakAndOverdue() {
        val now = instantAt(2026, Calendar.NOVEMBER, 30, 14, 30, wibTz)
        val deadline = instantAt(2026, Calendar.NOVEMBER, 30, 10, 0, wibTz)

        val eval = TaskDeadlineUtils.evaluateDeadline(deadline, nowMillis = now, timeZone = wibTz)

        assertEquals(TaskUrgencyLevel.MENDESAK, eval.urgency)
        assertTrue(eval.isOverdue)
        assertFalse(eval.isDueToday)
        assertEquals(0, eval.effectiveDaysRemaining)
        assertEquals("Terlewat", eval.chipLabel)
    }

    @Test
    fun overdueDeadlinePreviousDayReturnsMendesakAndNegativeEffectiveDays() {
        val now = instantAt(2026, Calendar.NOVEMBER, 30, 8, 0, wibTz)
        val deadline = instantAt(2026, Calendar.NOVEMBER, 28, 23, 59, wibTz)

        val eval = TaskDeadlineUtils.evaluateDeadline(deadline, nowMillis = now, timeZone = wibTz)

        assertEquals(TaskUrgencyLevel.MENDESAK, eval.urgency)
        assertTrue(eval.isOverdue)
        assertEquals(-2, eval.effectiveDaysRemaining)
        assertEquals("Terlewat", eval.chipLabel)
    }

    @Test
    fun deadlineTodayLaterHourReturnsMendesakAndDueToday() {
        val now = instantAt(2026, Calendar.NOVEMBER, 30, 9, 0, wibTz)
        val deadline = instantAt(2026, Calendar.NOVEMBER, 30, 23, 59, wibTz)

        val eval = TaskDeadlineUtils.evaluateDeadline(deadline, nowMillis = now, timeZone = wibTz)

        assertEquals(TaskUrgencyLevel.MENDESAK, eval.urgency)
        assertFalse(eval.isOverdue)
        assertTrue(eval.isDueToday)
        assertEquals(0, eval.effectiveDaysRemaining)
        assertEquals("Hari ini", eval.chipLabel)
    }

    @Test
    fun deadlineTomorrowMorningOrNightStillMendesakEvenOver24HoursDiff() {
        val nowMorning = instantAt(2026, Calendar.NOVEMBER, 30, 7, 30, wibTz)
        val tomorrowNight = instantAt(2026, Calendar.DECEMBER, 1, 23, 59, wibTz)

        val eval = TaskDeadlineUtils.evaluateDeadline(tomorrowNight, nowMillis = nowMorning, timeZone = wibTz)

        assertEquals(TaskUrgencyLevel.MENDESAK, eval.urgency)
        assertFalse(eval.isOverdue)
        assertEquals(1, eval.effectiveDaysRemaining)
        assertEquals("1 hari lagi", eval.chipLabel)
    }

    @Test
    fun deadlineTwoToThreeDaysReturnsSedangRegardlessOfHourOffset() {
        val nowLate = instantAt(2026, Calendar.NOVEMBER, 30, 23, 30, wibTz)
        val twoDaysEarly = instantAt(2026, Calendar.DECEMBER, 2, 7, 0, wibTz)
        val threeDaysLate = instantAt(2026, Calendar.DECEMBER, 3, 23, 59, wibTz)

        val eval2 = TaskDeadlineUtils.evaluateDeadline(twoDaysEarly, nowMillis = nowLate, timeZone = wibTz)
        val eval3 = TaskDeadlineUtils.evaluateDeadline(threeDaysLate, nowMillis = nowLate, timeZone = wibTz)

        assertEquals(TaskUrgencyLevel.SEDANG, eval2.urgency)
        assertEquals(2, eval2.effectiveDaysRemaining)
        assertEquals(TaskUrgencyLevel.SEDANG, eval3.urgency)
        assertEquals(3, eval3.effectiveDaysRemaining)
    }

    @Test
    fun deadlineFourOrMoreDaysReturnsNormalEvenUnder96Hours() {
        val nowEvening = instantAt(2026, Calendar.NOVEMBER, 30, 21, 0, wibTz)
        val fourDaysMorning = instantAt(2026, Calendar.DECEMBER, 4, 7, 0, wibTz)

        val eval = TaskDeadlineUtils.evaluateDeadline(fourDaysMorning, nowMillis = nowEvening, timeZone = wibTz)

        assertEquals(TaskUrgencyLevel.NORMAL, eval.urgency)
        assertEquals(4, eval.effectiveDaysRemaining)
        assertEquals("4 hari lagi", eval.chipLabel)
    }

    @Test
    fun timezoneBoundaryAndUtcDatePickerRoundTripPreserveExactDayAndTime() {
        // Material3 DatePicker returns UTC midnight 2026-12-01 00:00:00Z
        val pickerUtcMillis = TaskDeadlineUtils.toUtcPickerMillis(2026, Calendar.DECEMBER, 1)
        val parts = TaskDeadlineUtils.extractDatePartsFromUtcPickerMillis(pickerUtcMillis)
        assertEquals(2026, parts.year)
        assertEquals(Calendar.DECEMBER, parts.month)
        assertEquals(1, parts.dayOfMonth)

        // Build deadline at 01:00 WIB on 1 Dec 2026 (= 30 Nov 2026 18:00 UTC)
        val dueWibMillis = TaskDeadlineUtils.buildDeadlineEpochMillis(
            parts.year, parts.month, parts.dayOfMonth, 1, 0, wibTz
        )
        val savedLabel = TaskDeadlineUtils.formatDeadlineLabel(dueWibMillis, wibTz)
        val parsedMillis = TaskDeadlineUtils.parseDeadlineMillis(savedLabel, utcTz)
        assertNotNull(parsedMillis)
        assertEquals(dueWibMillis, parsedMillis)

        // Evaluated at 02:30 WIT (= 00:30 WIB, 30 minutes before deadline) -> NOT overdue, same day WIB
        val nowSameWibDay = instantAt(2026, Calendar.DECEMBER, 1, 0, 30, wibTz)
        val evalBefore = TaskDeadlineUtils.evaluateDeadline(parsedMillis!!, nowMillis = nowSameWibDay, timeZone = witTz)
        assertFalse(evalBefore.isOverdue)
        assertEquals(TaskUrgencyLevel.MENDESAK, evalBefore.urgency)

        // Evaluated 5 minutes after deadline in WIB -> overdue!
        val nowAfterDue = instantAt(2026, Calendar.DECEMBER, 1, 1, 5, wibTz)
        val evalAfter = TaskDeadlineUtils.evaluateDeadline(parsedMillis, nowMillis = nowAfterDue, timeZone = witTz)
        assertTrue(evalAfter.isOverdue)
        assertEquals(TaskUrgencyLevel.MENDESAK, evalAfter.urgency)
    }

    @Test
    fun evaluateAssignmentSupportsBothFormattedDeadlineAndLegacyFallback() {
        val now = instantAt(2026, Calendar.NOVEMBER, 30, 12, 0, wibTz)
        val dueInFiveDaysMillis = instantAt(2026, Calendar.DECEMBER, 5, 16, 0, wibTz)
        val formattedTask = AssignmentEntity(
            title = "Makalah Sejarah",
            subject = "IPS",
            teacher = "Bu Ani",
            deadlineLabel = TaskDeadlineUtils.formatDeadlineLabel(dueInFiveDaysMillis, wibTz),
            daysRemaining = 99, // intentionally stale to verify dynamic recomputation
            isCompleted = false,
            description = "Kumpulkan PDF"
        )
        val evalFormatted = TaskDeadlineUtils.evaluateAssignment(formattedTask, nowMillis = now, timeZone = wibTz)
        assertEquals(TaskUrgencyLevel.NORMAL, evalFormatted.urgency)
        assertEquals(5, evalFormatted.effectiveDaysRemaining)

        val completedTask = formattedTask.copy(isCompleted = true)
        assertEquals(TaskUrgencyLevel.SELESAI, TaskDeadlineUtils.evaluateAssignment(completedTask, nowMillis = now, timeZone = wibTz).urgency)
    }
}

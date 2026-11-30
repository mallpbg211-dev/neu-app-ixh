package com.example.data.local

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Tingkat urgensi otomatis untuk tugas kelas berdasarkan tenggat waktu:
 * - <= 1 hari (termasuk hari ini & terlewat) -> MENDESAK (Merah)
 * - 2..3 hari -> SEDANG (Kuning)
 * - >= 4 hari -> NORMAL (Biru)
 */
enum class TaskUrgencyLevel(
    val label: String,
    val ruleLabel: String
) {
    MENDESAK("Mendesak", "Merah • Mendesak (≤1 hari)"),
    SEDANG("Sedang", "Kuning • Sedang (2–3 hari)"),
    NORMAL("Normal", "Biru • Normal (≥4 hari)"),
    SELESAI("Selesai", "Hijau • Selesai")
}

data class TaskDeadlineEvaluation(
    val urgency: TaskUrgencyLevel,
    val effectiveDaysRemaining: Int,
    val isOverdue: Boolean,
    val isDueToday: Boolean,
    val chipLabel: String
)

object TaskDeadlineUtils {
    private const val MILLIS_PER_DAY = 86_400_000L
    private val ID_LOCALE = Locale("id", "ID")
    private val UTC_TZ: TimeZone = TimeZone.getTimeZone("UTC")

    private val INDONESIAN_MONTH_INDEX: Map<String, Int> = mapOf(
        "jan" to Calendar.JANUARY, "januari" to Calendar.JANUARY,
        "feb" to Calendar.FEBRUARY, "februari" to Calendar.FEBRUARY,
        "mar" to Calendar.MARCH, "maret" to Calendar.MARCH,
        "apr" to Calendar.APRIL, "april" to Calendar.APRIL,
        "mei" to Calendar.MAY, "may" to Calendar.MAY,
        "jun" to Calendar.JUNE, "juni" to Calendar.JUNE,
        "jul" to Calendar.JULY, "juli" to Calendar.JULY,
        "agu" to Calendar.AUGUST, "agt" to Calendar.AUGUST, "agust" to Calendar.AUGUST,
        "agustus" to Calendar.AUGUST, "aug" to Calendar.AUGUST,
        "sep" to Calendar.SEPTEMBER, "sept" to Calendar.SEPTEMBER, "september" to Calendar.SEPTEMBER,
        "okt" to Calendar.OCTOBER, "oct" to Calendar.OCTOBER, "oktober" to Calendar.OCTOBER,
        "nov" to Calendar.NOVEMBER, "november" to Calendar.NOVEMBER,
        "des" to Calendar.DECEMBER, "dec" to Calendar.DECEMBER, "desember" to Calendar.DECEMBER
    )

    private val MONTH_SHORT_ID = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )

    private val DAY_FULL_ID = mapOf(
        Calendar.SUNDAY to "Minggu",
        Calendar.MONDAY to "Senin",
        Calendar.TUESDAY to "Selasa",
        Calendar.WEDNESDAY to "Rabu",
        Calendar.THURSDAY to "Kamis",
        Calendar.FRIDAY to "Jumat",
        Calendar.SATURDAY to "Sabtu"
    )

    data class DateParts(
        val year: Int,
        val month: Int,
        val dayOfMonth: Int
    )

    /**
     * Label zona waktu Indonesia yang konsisten agar deadline jelas bagi siswa.
     */
    fun shortTimeZoneLabel(timeZone: TimeZone = TimeZone.getDefault()): String {
        val rawOffsetHours = timeZone.rawOffset / 3_600_000
        return when (timeZone.id) {
            "Asia/Jakarta", "Asia/Pontianak" -> "WIB"
            "Asia/Makassar", "Asia/Ujung_Pandang" -> "WITA"
            "Asia/Jayapura" -> "WIT"
            else -> when (rawOffsetHours) {
                7 -> "WIB"
                8 -> "WITA"
                9 -> "WIT"
                else -> timeZone.getDisplayName(false, TimeZone.SHORT, ID_LOCALE)
            }
        }
    }

    /**
     * Mengubah label zona waktu tersimpan ("WIB", "WITA", "WIT") kembali ke TimeZone terkait.
     */
    fun resolveTimeZoneFromSuffix(suffix: String?, fallback: TimeZone = TimeZone.getDefault()): TimeZone {
        return when (suffix?.trim()?.uppercase(Locale.US)) {
            "WIB" -> TimeZone.getTimeZone("Asia/Jakarta")
            "WITA" -> TimeZone.getTimeZone("Asia/Makassar")
            "WIT" -> TimeZone.getTimeZone("Asia/Jayapura")
            "UTC", "GMT" -> UTC_TZ
            else -> fallback
        }
    }

    /**
     * Mengekstrak tahun/bulan/hari dari selectedDateMillis milik Material3 DatePicker (selalu UTC midnight).
     */
    fun extractDatePartsFromUtcPickerMillis(utcPickerMillis: Long): DateParts {
        val cal = Calendar.getInstance(UTC_TZ).apply { timeInMillis = utcPickerMillis }
        return DateParts(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH),
            dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    /**
     * Menghasilkan epoch UTC midnight (untuk inisialisasi Material3 DatePicker) dari komponen tanggal lokal.
     */
    fun toUtcPickerMillis(year: Int, monthZeroBased: Int, dayOfMonth: Int): Long {
        val cal = Calendar.getInstance(UTC_TZ).apply {
            clear()
            set(year, monthZeroBased, dayOfMonth, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    /**
     * Mengambil tanggal default (besok pada zona waktu target) dalam millis UTC DatePicker.
     */
    fun defaultDeadlineUtcPickerMillis(
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault(),
        daysAhead: Int = 1
    ): Long {
        val localCal = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, daysAhead)
        }
        return toUtcPickerMillis(
            year = localCal.get(Calendar.YEAR),
            monthZeroBased = localCal.get(Calendar.MONTH),
            dayOfMonth = localCal.get(Calendar.DAY_OF_MONTH)
        )
    }

    /**
     * Menggabungkan tanggal lokal + jam & menit menjadi epoch millis pada zona waktu tertentu.
     */
    fun buildDeadlineEpochMillis(
        year: Int,
        monthZeroBased: Int,
        dayOfMonth: Int,
        hour24: Int,
        minute: Int,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val cal = Calendar.getInstance(timeZone).apply {
            clear()
            set(year, monthZeroBased, dayOfMonth, hour24.coerceIn(0, 23), minute.coerceIn(0, 59), 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    /**
     * Memformat tanggal deadline untuk tampil read-only di field Tanggal Tenggat.
     */
    fun formatDateDisplay(
        year: Int,
        monthZeroBased: Int,
        dayOfMonth: Int,
        timeZone: TimeZone = TimeZone.getDefault()
    ): String {
        val cal = Calendar.getInstance(timeZone).apply {
            clear()
            set(year, monthZeroBased, dayOfMonth, 12, 0, 0)
        }
        val dayName = DAY_FULL_ID[cal.get(Calendar.DAY_OF_WEEK)] ?: ""
        val monthShort = MONTH_SHORT_ID[monthZeroBased.coerceIn(0, 11)]
        val dayStr = "%02d".format(dayOfMonth)
        return if (dayName.isNotEmpty()) "$dayName, $dayStr $monthShort $year" else "$dayStr $monthShort $year"
    }

    /**
     * Memformat jam deadline dengan label zona waktu (mis. "23:59 WIB").
     */
    fun formatTimeDisplay(
        hour24: Int,
        minute: Int,
        timeZone: TimeZone = TimeZone.getDefault()
    ): String {
        return "%02d:%02d %s".format(
            hour24.coerceIn(0, 23),
            minute.coerceIn(0, 59),
            shortTimeZoneLabel(timeZone)
        )
    }

    /**
     * Format penyimpanan standar deadlineLabel pada model AssignmentEntity (kompatibel penuh dengan format proyek).
     * Contoh: "Selasa, 01 Des 2026 • 23:59 WIB"
     */
    fun formatDeadlineLabel(
        deadlineEpochMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): String {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = deadlineEpochMillis }
        val dateStr = formatDateDisplay(
            year = cal.get(Calendar.YEAR),
            monthZeroBased = cal.get(Calendar.MONTH),
            dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
            timeZone = timeZone
        )
        val timeStr = formatTimeDisplay(
            hour24 = cal.get(Calendar.HOUR_OF_DAY),
            minute = cal.get(Calendar.MINUTE),
            timeZone = timeZone
        )
        return "$dateStr • $timeStr"
    }

    /**
     * Mem-parsing deadlineLabel tersimpan kembali ke epoch millis bila memuat tanggal & jam eksplisit.
     * Menangani variasi singkatan bulan Indonesia/Inggris serta suffix zona waktu (WIB/WITA/WIT).
     */
    fun parseDeadlineMillis(
        deadlineLabel: String,
        fallbackTimeZone: TimeZone = TimeZone.getDefault()
    ): Long? {
        val trimmed = deadlineLabel.trim()
        if (trimmed.isEmpty()) return null

        // Format standar: "(Hari, )dd MMM yyyy • HH:mm (TZ)" (mendukung pemisah jam ':' atau '.')
        val regex = Regex(
            pattern = """(?i)(?:[a-z]+\s*,\s*)?(\d{1,2})\s+([a-z]+)\s+(\d{4})\s*[•\-]\s*(\d{1,2})[:.](\d{2})(?:\s+([a-z0-9/+\-]+))?"""
        )
        val match = regex.find(trimmed)
        if (match != null) {
            val day = match.groupValues[1].toIntOrNull() ?: return null
            val monthToken = match.groupValues[2].lowercase(Locale.US)
            val year = match.groupValues[3].toIntOrNull() ?: return null
            val hour = match.groupValues[4].toIntOrNull() ?: return null
            val minute = match.groupValues[5].toIntOrNull() ?: return null
            val tzSuffix = match.groupValues.getOrNull(6)?.takeIf { it.isNotBlank() }

            val month = INDONESIAN_MONTH_INDEX[monthToken] ?: return null
            if (day !in 1..31 || hour !in 0..23 || minute !in 0..59) return null

            val effectiveTz = resolveTimeZoneFromSuffix(tzSuffix, fallbackTimeZone)
            val cal = Calendar.getInstance(effectiveTz).apply {
                isLenient = false
                clear()
                set(year, month, day, hour, minute, 0)
                set(Calendar.MILLISECOND, 0)
            }
            return runCatching { cal.timeInMillis }.getOrNull()
        }

        // Fallback format SimpleDateFormat bila ada format standar tanggal lain
        val patterns = listOf("dd/MM/yyyy HH:mm", "yyyy-MM-dd HH:mm")
        for (pattern in patterns) {
            val sdf = SimpleDateFormat(pattern, ID_LOCALE).apply {
                timeZone = fallbackTimeZone
                isLenient = false
            }
            val parsed: Date? = runCatching { sdf.parse(trimmed) }.getOrNull()
            if (parsed != null) return parsed.time
        }
        return null
    }

    /**
     * Menghitung evaluasi tenggat & tingkat urgensi dari epoch millis:
     * - Menangani perbedaan zona waktu dengan membandingkan koordinat kalender lokal pada zona waktu target
     *   dan epoch millis aktual untuk mendeteksi deadline terlewat maupun hari ini.
     */
    fun evaluateDeadline(
        deadlineEpochMillis: Long,
        isCompleted: Boolean = false,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): TaskDeadlineEvaluation {
        if (isCompleted) {
            return TaskDeadlineEvaluation(
                urgency = TaskUrgencyLevel.SELESAI,
                effectiveDaysRemaining = 0,
                isOverdue = false,
                isDueToday = false,
                chipLabel = "Selesai ✓"
            )
        }

        val nowCal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        val dueCal = Calendar.getInstance(timeZone).apply { timeInMillis = deadlineEpochMillis }

        val nowDayIndex = toUtcPickerMillis(
            nowCal.get(Calendar.YEAR),
            nowCal.get(Calendar.MONTH),
            nowCal.get(Calendar.DAY_OF_MONTH)
        ) / MILLIS_PER_DAY
        val dueDayIndex = toUtcPickerMillis(
            dueCal.get(Calendar.YEAR),
            dueCal.get(Calendar.MONTH),
            dueCal.get(Calendar.DAY_OF_MONTH)
        ) / MILLIS_PER_DAY

        val calendarDaysDiff = (dueDayIndex - nowDayIndex).toInt()
        val isOverdue = deadlineEpochMillis < nowMillis
        val isDueToday = !isOverdue && calendarDaysDiff == 0

        if (isOverdue) {
            val effectiveDays = if (calendarDaysDiff < 0) calendarDaysDiff else 0
            return TaskDeadlineEvaluation(
                urgency = TaskUrgencyLevel.MENDESAK,
                effectiveDaysRemaining = effectiveDays,
                isOverdue = true,
                isDueToday = false,
                chipLabel = "Terlewat"
            )
        }

        if (calendarDaysDiff == 0) {
            return TaskDeadlineEvaluation(
                urgency = TaskUrgencyLevel.MENDESAK,
                effectiveDaysRemaining = 0,
                isOverdue = false,
                isDueToday = true,
                chipLabel = "Hari ini"
            )
        }

        val urgency = when {
            calendarDaysDiff <= 1 -> TaskUrgencyLevel.MENDESAK
            calendarDaysDiff in 2..3 -> TaskUrgencyLevel.SEDANG
            else -> TaskUrgencyLevel.NORMAL
        }
        return TaskDeadlineEvaluation(
            urgency = urgency,
            effectiveDaysRemaining = calendarDaysDiff,
            isOverdue = false,
            isDueToday = false,
            chipLabel = "$calendarDaysDiff hari lagi"
        )
    }

    /**
     * Mengevaluasi entitas tugas yang tersimpan: memakai tanggal eksplisit di deadlineLabel bila tersedia,
     * atau fallback ke daysRemaining untuk entri lama/fixture tanpa tanggal kalender lengkap.
     */
    fun evaluateAssignment(
        assignment: AssignmentEntity,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): TaskDeadlineEvaluation {
        if (assignment.isCompleted) {
            return TaskDeadlineEvaluation(
                urgency = TaskUrgencyLevel.SELESAI,
                effectiveDaysRemaining = assignment.daysRemaining,
                isOverdue = false,
                isDueToday = false,
                chipLabel = "Selesai ✓"
            )
        }

        val parsedMillis = parseDeadlineMillis(assignment.deadlineLabel, fallbackTimeZone = timeZone)
        if (parsedMillis != null) {
            return evaluateDeadline(
                deadlineEpochMillis = parsedMillis,
                isCompleted = false,
                nowMillis = nowMillis,
                timeZone = timeZone
            )
        }

        val days = assignment.daysRemaining
        return when {
            days < 0 -> TaskDeadlineEvaluation(
                urgency = TaskUrgencyLevel.MENDESAK,
                effectiveDaysRemaining = days,
                isOverdue = true,
                isDueToday = false,
                chipLabel = "Terlewat"
            )
            days == 0 -> TaskDeadlineEvaluation(
                urgency = TaskUrgencyLevel.MENDESAK,
                effectiveDaysRemaining = 0,
                isOverdue = false,
                isDueToday = true,
                chipLabel = "Hari ini"
            )
            days == 1 -> TaskDeadlineEvaluation(
                urgency = TaskUrgencyLevel.MENDESAK,
                effectiveDaysRemaining = 1,
                isOverdue = false,
                isDueToday = false,
                chipLabel = "1 hari lagi"
            )
            days in 2..3 -> TaskDeadlineEvaluation(
                urgency = TaskUrgencyLevel.SEDANG,
                effectiveDaysRemaining = days,
                isOverdue = false,
                isDueToday = false,
                chipLabel = "$days hari lagi"
            )
            else -> TaskDeadlineEvaluation(
                urgency = TaskUrgencyLevel.NORMAL,
                effectiveDaysRemaining = days,
                isOverdue = false,
                isDueToday = false,
                chipLabel = "$days hari lagi"
            )
        }
    }
}

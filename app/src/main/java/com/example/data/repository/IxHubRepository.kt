package com.example.data.repository

import com.example.data.local.ActivityLogEntity
import com.example.data.local.AnnouncementEntity
import com.example.data.local.AssignmentEntity
import com.example.data.local.AttendanceStatus
import com.example.data.local.BillPaymentStatus
import com.example.data.local.BotDispatchLogEntity
import com.example.data.local.BotTemplateEntity
import com.example.data.local.CashTransactionEntity
import com.example.data.local.IxHubDao
import com.example.data.local.NotificationEntity
import com.example.data.local.ScheduleEntity
import com.example.data.local.SyncQueueEntity
import com.example.data.local.TaskDeadlineUtils
import com.example.data.local.UserEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DatabaseBackupPackage(
    val jsonContent: String,
    val checksum: String,
    val schemaVersion: Int,
    val createdAtLabel: String,
    val totalRecords: Int
)

data class GlobalSearchItem(
    val id: String,
    val category: String, // Siswa, Tugas, Jadwal, Kas, Pengumuman, Absensi
    val title: String,
    val subtitle: String,
    val badgeText: String,
    val targetRouteName: String,
    val entityId: Int = 0
)

/**
 * Facade utama data IX-H HUB 1.0 yang mengorkestrasi operasi operasional kelas
 * serta mendelegasikan autentikasi/user, backup/search, dan VPS/bot ke modul terpisah.
 */
class IxHubRepository(private val dao: IxHubDao) {

    private val audit = RepositoryAuditSupport(dao)
    private val authUsers = AuthUserDelegate(dao, audit)
    private val backupAndSearch = BackupAndSearchDelegate(dao, audit)
    private val vpsAndBot = VpsAndBotDelegate(dao)

    val users: Flow<List<UserEntity>> = dao.observeUsers()
    val transactions: Flow<List<CashTransactionEntity>> = dao.observeTransactions()
    val schedules: Flow<List<ScheduleEntity>> = dao.observeSchedules()
    val assignments: Flow<List<AssignmentEntity>> = dao.observeAssignments()
    val announcements: Flow<List<AnnouncementEntity>> = dao.observeAnnouncements()
    val notifications: Flow<List<NotificationEntity>> = dao.observeNotifications()
    val activityLogs: Flow<List<ActivityLogEntity>> = dao.observeActivityLogs()
    val botTemplates: Flow<List<BotTemplateEntity>> = dao.observeBotTemplates()
    val botDispatchLogs: Flow<List<BotDispatchLogEntity>> = dao.observeBotDispatchLogs()
    val syncQueue: Flow<List<SyncQueueEntity>> = dao.observeSyncQueue()

    /**
     * Database v2/v3 Policy:
     * Operational tables remain empty until the First Admin is created via FirstRunAdminSetupScreen.
     */
    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (dao.getAllBotTemplatesOnce().isEmpty()) {
            dao.insertBotTemplates(vpsAndBot.defaultBotTemplates())
        }
    }

    suspend fun emitNotificationIfAbsent(
        eventKey: String,
        title: String,
        subtitle: String,
        category: String,
        targetRoute: String,
        timeLabel: String = "Baru saja"
    ) = audit.emitNotificationIfAbsent(eventKey, title, subtitle, category, targetRoute, timeLabel)

    // --- Auth & Users ---
    suspend fun updateUserPassword(
        user: UserEntity,
        newRawPassword: String,
        actorName: String = user.fullName,
        clearMustChange: Boolean = true
    ): Result<UserEntity> = authUsers.updateUserPassword(user, newRawPassword, actorName, clearMustChange)

    suspend fun hasAdminAccount(): Boolean = authUsers.hasAdminAccount()

    suspend fun getUserCount(): Int = authUsers.getUserCount()

    suspend fun createFirstAdmin(
        fullName: String,
        username: String,
        phoneWa: String,
        rawPassword: String,
        subRoleTitle: String = "Ketua Kelas & Admin"
    ): Result<UserEntity> = authUsers.createFirstAdmin(fullName, username, phoneWa, rawPassword, subRoleTitle)

    suspend fun authenticateUser(
        usernameInput: String,
        rawPasswordInput: String
    ): Result<UserEntity> = authUsers.authenticateUser(usernameInput, rawPasswordInput)

    suspend fun recordLogout(actorName: String, actorRole: String) = authUsers.recordLogout(actorName, actorRole)

    suspend fun updateUserRole(
        user: UserEntity,
        newRole: String,
        newSubTitle: String,
        actorName: String
    ) = authUsers.updateUserRole(user, newRole, newSubTitle, actorName)

    suspend fun saveOrUpdateUser(
        user: UserEntity,
        actorName: String = "Admin",
        actorRole: String = "Admin"
    ) = authUsers.saveOrUpdateUser(user, actorName, actorRole)

    suspend fun deleteUser(user: UserEntity, actorName: String) = authUsers.deleteUser(user, actorName)

    suspend fun setStudentWaPreference(user: UserEntity, enableMessages: Boolean) =
        authUsers.setStudentWaPreference(user, enableMessages)

    // --- Operational Class Actions ---
    suspend fun resetAllOperationalData() = withContext(Dispatchers.IO) {
        dao.clearAllUsers()
        dao.clearAllTransactions()
        dao.clearAllSchedules()
        dao.clearAllAssignments()
        dao.clearAllAnnouncements()
        dao.clearAllNotifications()
        dao.clearAllActivityLogs()
        dao.clearAllBotDispatchLogs()
        dao.clearAllBotTemplates()
        dao.clearAllSyncQueue()
    }

    suspend fun saveAttendanceBatch(
        updatedUsers: List<UserEntity>,
        actorName: String,
        actorRole: String
    ) = withContext(Dispatchers.IO) {
        if (updatedUsers.isEmpty()) return@withContext
        val existingById = dao.getAllUsersOnce().associateBy { it.id }
        val normalized = updatedUsers.map { user ->
            val prevStatus = existingById[user.id]?.attendanceToday.orEmpty()
            val isNewHad = user.attendanceToday == AttendanceStatus.HADIR.name
            val wasPrevHad = prevStatus == AttendanceStatus.HADIR.name
            if (prevStatus.isBlank()) {
                val incPresent = if (isNewHad) 1 else 0
                user.copy(
                    presentDaysCount = (user.presentDaysCount + incPresent).coerceAtLeast(0),
                    totalEffectiveDays = (user.totalEffectiveDays + 1).coerceAtLeast(1)
                )
            } else {
                // Koreksi absensi pada hari yang sama tidak menggandakan totalEffectiveDays
                val deltaPresent = when {
                    !wasPrevHad && isNewHad -> 1
                    wasPrevHad && !isNewHad -> -1
                    else -> 0
                }
                val totalEff = user.totalEffectiveDays.coerceAtLeast(1)
                user.copy(
                    presentDaysCount = (user.presentDaysCount + deltaPresent).coerceIn(0, totalEff),
                    totalEffectiveDays = totalEff
                )
            }
        }
        dao.insertUsers(normalized)
        val h = normalized.count { it.attendanceToday == AttendanceStatus.HADIR.name }
        val i = normalized.count { it.attendanceToday == AttendanceStatus.IZIN.name }
        val s = normalized.count { it.attendanceToday == AttendanceStatus.SAKIT.name }
        val a = normalized.count { it.attendanceToday == AttendanceStatus.ALPHA.name }
        audit.logActivity(
            category = "Absensi",
            operationType = "UPDATE",
            statusLabel = "BERHASIL",
            actorName = actorName,
            actorRole = actorRole,
            actionTitle = "Menyimpan absensi IX-H",
            detailText = "Hadir $h • Izin $i • Sakit $s • Alpha $a",
            targetUser = "Kelas IX-H (${normalized.size} Siswa)",
            beforeValue = "Draft Absensi",
            afterValue = "$h H / $i I / $s S / $a A",
            reason = "Penyimpanan absensi harian"
        )
        val dayKey = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
        audit.enqueueSyncMutation(
            eventId = "ABS-$dayKey-${normalized.size}",
            entityType = "Absensi",
            operation = "UPDATE",
            summary = "Absensi harian IX-H ($h H, $i I, $s S, $a A)",
            conflictRule = "SERVER_AUTHORITATIVE_MERGE",
            actorName = actorName
        )
        emitNotificationIfAbsent(
            eventKey = "NOTIF-ABS-$dayKey-$h-$i-$s-$a",
            title = "Rekap Absensi IX-H Diperbarui",
            subtitle = "Hadir $h • Izin $i • Sakit $s • Alpha $a (Dicatat oleh $actorName)",
            category = "Absensi",
            targetRoute = "absensi"
        )
    }

    suspend fun markStudentBillPaid(
        student: UserEntity,
        method: String,
        note: String,
        actorName: String,
        actorRole: String
    ) = withContext(Dispatchers.IO) {
        if (student.billStatus == BillPaymentStatus.LUNAS.name) return@withContext
        val nominal = if (student.billAmount > 0) student.billAmount else 6000
        val updated = student.copy(
            billStatus = BillPaymentStatus.LUNAS.name,
            billAmount = nominal,
            paidDate = "Hari ini",
            paidMethod = method
        )
        dao.updateUser(updated)
        dao.insertTransaction(
            CashTransactionEntity(
                title = student.fullName,
                amount = nominal,
                isIncome = true,
                isFromBill = true,
                dateTimeLabel = "Hari ini",
                studentName = student.fullName,
                paymentMethod = method,
                confirmedBy = actorName,
                proofNote = note.ifBlank { "Terkonfirmasi lunas via $method" }
            )
        )
        audit.logActivity(
            category = "Lunas",
            operationType = "UPDATE",
            statusLabel = "BERHASIL",
            actorName = actorName,
            actorRole = actorRole,
            actionTitle = "Menandai lunas: ${student.fullName}",
            detailText = "Kas Kelas IX-H • Rp$nominal • $method",
            targetUser = student.fullName,
            beforeValue = student.billStatus,
            afterValue = "Lunas ($method)",
            reason = note.ifBlank { "Bukti pembayaran diverifikasi pengurus" }
        )
        audit.enqueueSyncMutation(
            eventId = "KAS-BILL-${student.id}-${System.currentTimeMillis() / 1000}",
            entityType = "Kas",
            operation = "CREATE",
            summary = "Pembayaran kas ${student.fullName} Rp$nominal ($method)",
            conflictRule = "APPEND_LEDGER",
            actorName = actorName
        )
        emitNotificationIfAbsent(
            eventKey = "NOTIF-BILL-PAID-${student.id}-${System.currentTimeMillis() / 60000}",
            title = "Kas Lunas: ${student.fullName}",
            subtitle = "Iuran kas Rp$nominal via $method telah diverifikasi oleh $actorName",
            category = "Kas",
            targetRoute = "kas"
        )
    }

    suspend fun addManualCashTransaction(
        title: String,
        amount: Int,
        isIncome: Boolean,
        dateLabel: String,
        proofNote: String,
        actorName: String,
        actorRole: String = "Pengurus"
    ) = withContext(Dispatchers.IO) {
        val cleanTitle = title.trim()
        dao.insertTransaction(
            CashTransactionEntity(
                title = cleanTitle,
                amount = amount,
                isIncome = isIncome,
                isFromBill = false,
                dateTimeLabel = dateLabel.ifBlank { "Hari ini" },
                paymentMethod = "Tunai",
                confirmedBy = actorName,
                proofNote = proofNote
            )
        )
        val kind = if (isIncome) "Pemasukan" else "Pengeluaran"
        audit.logActivity(
            category = "Lunas",
            operationType = "CREATE",
            statusLabel = "BERHASIL",
            actorName = actorName,
            actorRole = actorRole,
            actionTitle = "Mencatat $kind Kas: $cleanTitle",
            detailText = "$kind Rp$amount • ${dateLabel.ifBlank { "Hari ini" }}",
            targetUser = "Kas Kelas IX-H",
            beforeValue = "-",
            afterValue = "${if (isIncome) "+" else "-"}Rp$amount",
            reason = proofNote.ifBlank { "Pencatatan transaksi kas manual" }
        )
        audit.enqueueSyncMutation(
            eventId = "KAS-MANUAL-${cleanTitle.hashCode()}-$amount-${System.currentTimeMillis() / 1000}",
            entityType = "Kas",
            operation = "CREATE",
            summary = "$kind kas: $cleanTitle (Rp$amount)",
            conflictRule = "APPEND_LEDGER",
            actorName = actorName
        )
    }

    suspend fun toggleAssignmentComplete(item: AssignmentEntity) = withContext(Dispatchers.IO) {
        val next = !item.isCompleted
        dao.updateAssignment(item.copy(isCompleted = next))
        audit.enqueueSyncMutation(
            eventId = "TUGAS-TOGGLE-${item.id}",
            entityType = "Tugas",
            operation = "UPDATE",
            summary = "Status tugas '${item.title}' -> ${if (next) "Selesai" else "Aktif"}",
            conflictRule = "LAST_WRITE_WINS",
            actorName = "Anggota IX-H"
        )
    }

    suspend fun saveAssignment(
        item: AssignmentEntity,
        actorName: String = "Pengurus",
        actorRole: String = "Pengurus"
    ): Int = withContext(Dispatchers.IO) {
        val isUpdate = item.id > 0
        val savedId = if (isUpdate) {
            dao.updateAssignment(item)
            item.id
        } else {
            dao.insertAssignment(item).toInt()
        }
        audit.logActivity(
            category = "Sistem",
            operationType = if (isUpdate) "UPDATE" else "CREATE",
            statusLabel = "BERHASIL",
            actorName = actorName,
            actorRole = actorRole,
            actionTitle = if (isUpdate) "Memperbarui tugas: ${item.title}" else "Menambah tugas: ${item.title}",
            detailText = "${item.subject} • Tenggat ${item.deadlineLabel}",
            targetUser = "Kelas IX-H",
            beforeValue = "-",
            afterValue = "${item.title} (${item.subject})",
            reason = if (isUpdate) "Pembaruan tugas kelas" else "Penambahan tugas kelas"
        )
        val eval = TaskDeadlineUtils.evaluateAssignment(item)
        if (!item.isCompleted && !eval.isOverdue) {
            emitNotificationIfAbsent(
                eventKey = "NOTIF-TUGAS-$savedId-${item.deadlineLabel.lowercase()}",
                title = if (isUpdate) "Pembaruan Tugas: ${item.subject}" else "Tugas Baru: ${item.subject}",
                subtitle = "${item.title} • Tenggat ${item.deadlineLabel}",
                category = "Tugas",
                targetRoute = "tugas"
            )
        }
        audit.enqueueSyncMutation(
            eventId = "TUGAS-SAVE-$savedId-${item.title.hashCode()}",
            entityType = "Tugas",
            operation = if (isUpdate) "UPDATE" else "CREATE",
            summary = "Tugas ${item.subject}: ${item.title}",
            conflictRule = "LAST_WRITE_WINS",
            actorName = actorName
        )
        savedId
    }

    suspend fun deleteAssignment(
        id: Int,
        actorName: String = "Pengurus",
        actorRole: String = "Pengurus"
    ) = withContext(Dispatchers.IO) {
        dao.deleteAssignment(id)
        audit.logActivity(
            category = "Hapus",
            operationType = "DELETE",
            statusLabel = "BERHASIL",
            actorName = actorName,
            actorRole = actorRole,
            actionTitle = "Menghapus tugas ID #$id",
            detailText = "Tugas & pengingat H-1 dibatalkan",
            targetUser = "Kelas IX-H",
            beforeValue = "ID #$id",
            afterValue = "Dihapus",
            reason = "Penghapusan tugas oleh $actorName"
        )
        audit.enqueueSyncMutation(
            eventId = "TUGAS-DEL-$id",
            entityType = "Tugas",
            operation = "DELETE",
            summary = "Menghapus tugas ID #$id",
            conflictRule = "LAST_WRITE_WINS",
            actorName = actorName
        )
    }

    suspend fun saveSchedule(
        item: ScheduleEntity,
        actorName: String = "Pengurus",
        actorRole: String = "Pengurus"
    ) = withContext(Dispatchers.IO) {
        dao.insertSchedule(item)
        audit.logActivity(
            category = "Sistem",
            operationType = "CREATE",
            statusLabel = "BERHASIL",
            actorName = actorName,
            actorRole = actorRole,
            actionTitle = "Menyimpan jadwal: ${item.subject}",
            detailText = "Hari ${item.dayCode} • ${item.startTime}–${item.endTime} (${item.room})",
            targetUser = "Jadwal IX-H (${item.dayCode})",
            beforeValue = "-",
            afterValue = "${item.subject} (${item.startTime}–${item.endTime})",
            reason = "Pembaruan jadwal pelajaran"
        )
        audit.enqueueSyncMutation(
            eventId = "JADWAL-${item.dayCode}-${item.startTime}-${item.subject.hashCode()}",
            entityType = "Jadwal",
            operation = "CREATE",
            summary = "Jadwal ${item.dayCode}: ${item.subject} (${item.startTime}–${item.endTime})",
            conflictRule = "LAST_WRITE_WINS",
            actorName = actorName
        )
    }

    suspend fun deleteSchedule(id: Int, actorName: String = "Pengurus", actorRole: String = "Pengurus") =
        withContext(Dispatchers.IO) {
            dao.deleteSchedule(id)
            audit.logActivity(
                category = "Hapus",
                operationType = "DELETE",
                statusLabel = "BERHASIL",
                actorName = actorName,
                actorRole = actorRole,
                actionTitle = "Menghapus sesi jadwal #$id",
                detailText = "Sesi pelajaran dihapus dari jadwal aktif",
                targetUser = "Jadwal IX-H",
                beforeValue = "Aktif",
                afterValue = "Dihapus",
                reason = "Penghapusan jadwal pelajaran"
            )
            audit.enqueueSyncMutation(
                eventId = "JADWAL-DEL-$id",
                entityType = "Jadwal",
                operation = "DELETE",
                summary = "Menghapus jadwal ID #$id",
                conflictRule = "LAST_WRITE_WINS",
                actorName = actorName
            )
        }

    suspend fun updateScheduleReminder(item: ScheduleEntity, enabled: Boolean, time: String) =
        withContext(Dispatchers.IO) {
            dao.updateSchedule(item.copy(reminderEnabled = enabled, reminderTime = time))
        }

    suspend fun saveAnnouncement(
        item: AnnouncementEntity,
        clearOtherPins: List<AnnouncementEntity>
    ) = withContext(Dispatchers.IO) {
        if (item.isPinned) {
            clearOtherPins.filter { it.isPinned && it.id != item.id }.forEach {
                dao.updateAnnouncement(it.copy(isPinned = false))
            }
        }
        dao.insertAnnouncement(item)
        audit.logActivity(
            category = "Sistem",
            operationType = if (item.id == 0) "CREATE" else "UPDATE",
            statusLabel = "BERHASIL",
            actorName = item.authorName,
            actorRole = item.authorRole,
            actionTitle = if (item.isDraft) "Menyimpan draf: ${item.title}" else "Menerbitkan pengumuman: ${item.title}",
            detailText = "Kategori ${item.category} • ${if (item.isPinned) "Disematkan" else "Standar"}",
            targetUser = "Papan Pengumuman IX-H",
            beforeValue = "-",
            afterValue = if (item.isDraft) "Draf" else "Terbit (${item.category})",
            reason = "Publikasi informasi kelas"
        )
        if (!item.isDraft) {
            emitNotificationIfAbsent(
                eventKey = "NOTIF-ANN-${item.category.lowercase()}-${item.title.lowercase()}",
                title = "Pengumuman ${item.category}: ${item.title}",
                subtitle = "Oleh ${item.authorName} • Ketuk untuk membaca selengkapnya",
                category = "Pengumuman",
                targetRoute = "pengumuman"
            )
        }
        audit.enqueueSyncMutation(
            eventId = "ANN-${item.title.hashCode()}",
            entityType = "Pengumuman",
            operation = if (item.id == 0) "CREATE" else "UPDATE",
            summary = "Pengumuman: ${item.title} (${item.category})",
            conflictRule = "LAST_WRITE_WINS",
            actorName = item.authorName
        )
    }

    suspend fun deleteAnnouncement(item: AnnouncementEntity, actorName: String) =
        withContext(Dispatchers.IO) {
            dao.deleteAnnouncement(item.id)
            audit.logActivity(
                category = "Hapus",
                operationType = "DELETE",
                statusLabel = "BERHASIL",
                actorName = actorName,
                actorRole = "Admin",
                actionTitle = "Menghapus pengumuman: ${item.title}",
                detailText = "Kategori ${item.category}",
                targetUser = item.title,
                beforeValue = "Terbit",
                afterValue = "Dihapus",
                reason = "Dihapus dari papan pengumuman"
            )
            audit.enqueueSyncMutation(
                eventId = "ANN-DEL-${item.id}",
                entityType = "Pengumuman",
                operation = "DELETE",
                summary = "Hapus pengumuman: ${item.title}",
                conflictRule = "LAST_WRITE_WINS",
                actorName = actorName
            )
        }

    // --- Notifications ---
    suspend fun markAllNotificationsRead() = withContext(Dispatchers.IO) {
        dao.markAllNotificationsRead()
    }

    suspend fun markNotificationRead(id: Int) = withContext(Dispatchers.IO) {
        dao.markNotificationRead(id)
    }

    suspend fun deleteNotification(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteNotification(id)
    }

    suspend fun deleteReadNotifications() = withContext(Dispatchers.IO) {
        dao.deleteReadNotifications()
    }

    // --- Bot & VPS Sync ---
    suspend fun saveBotTemplate(template: BotTemplateEntity) = vpsAndBot.saveBotTemplate(template)

    suspend fun resetBotTemplateToDefault(templateId: String) = vpsAndBot.resetBotTemplateToDefault(templateId)

    fun defaultBotTemplates(): List<BotTemplateEntity> = vpsAndBot.defaultBotTemplates()

    suspend fun recordBotDispatch(log: BotDispatchLogEntity) = vpsAndBot.recordBotDispatch(log)

    suspend fun retryFailedDispatch(log: BotDispatchLogEntity) = vpsAndBot.retryFailedDispatch(log)

    suspend fun clearSyncedQueueItems() = vpsAndBot.clearSyncedQueueItems()

    suspend fun testVpsConnection(baseUrl: String, apiKey: String): Result<String> =
        vpsAndBot.testVpsConnection(baseUrl, apiKey)

    suspend fun syncWithVps(
        baseUrl: String,
        apiKey: String,
        totalStudents: Int,
        confirmedCash: Int,
        presentCount: Int
    ): Result<String> = vpsAndBot.syncWithVps(baseUrl, apiKey, totalStudents, confirmedCash, presentCount)

    suspend fun sendPterodactylSignal(
        baseUrl: String,
        apiKey: String,
        signal: String
    ): Result<String> = vpsAndBot.sendPterodactylSignal(baseUrl, apiKey, signal)

    // --- Backup/Restore & Global Search ---
    suspend fun exportDatabaseBackupJson(
        actorName: String,
        actorRole: String
    ): Result<DatabaseBackupPackage> = backupAndSearch.exportDatabaseBackupJson(actorName, actorRole)

    suspend fun restoreDatabaseBackupJson(
        rawJson: String,
        actorName: String,
        actorRole: String
    ): Result<String> = backupAndSearch.restoreDatabaseBackupJson(rawJson, actorName, actorRole)

    fun performGlobalSearch(
        query: String,
        activeRole: String,
        activeUsername: String,
        usersList: List<UserEntity>,
        assignmentsList: List<AssignmentEntity>,
        schedulesList: List<ScheduleEntity>,
        transactionsList: List<CashTransactionEntity>,
        announcementsList: List<AnnouncementEntity>
    ): List<GlobalSearchItem> = backupAndSearch.performGlobalSearch(
        query = query,
        activeRole = activeRole,
        activeUsername = activeUsername,
        usersList = usersList,
        assignmentsList = assignmentsList,
        schedulesList = schedulesList,
        transactionsList = transactionsList,
        announcementsList = announcementsList
    )
}

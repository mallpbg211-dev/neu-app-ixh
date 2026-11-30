package com.example.data.repository

import com.example.data.local.AnnouncementEntity
import com.example.data.local.AssignmentEntity
import com.example.data.local.BillPaymentStatus
import com.example.data.local.BotTemplateEntity
import com.example.data.local.CashTransactionEntity
import com.example.data.local.IxHubDao
import com.example.data.local.IxHubDatabase
import com.example.data.local.PasswordSecurity
import com.example.data.local.ScheduleEntity
import com.example.data.local.TaskDeadlineUtils
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.data.local.WaNumberStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * Delegasi ekspor/impor backup database (Schema v3 + SHA-256) dan Global Search berbasis RBAC.
 */
internal class BackupAndSearchDelegate(
    private val dao: IxHubDao,
    private val audit: RepositoryAuditSupport
) {

    private suspend fun logRestoreFailure(
        actorName: String,
        actorRole: String,
        actionTitle: String,
        detailText: String,
        beforeValue: String,
        afterValue: String,
        reason: String
    ) {
        audit.logActivity(
            category = "Backup",
            operationType = "RESTORE",
            statusLabel = "GAGAL",
            actorName = actorName,
            actorRole = actorRole,
            actionTitle = actionTitle,
            detailText = detailText,
            targetUser = "Database IX-H HUB 1.0",
            beforeValue = beforeValue,
            afterValue = afterValue,
            reason = reason
        )
    }

    suspend fun exportDatabaseBackupJson(
        actorName: String,
        actorRole: String
    ): Result<DatabaseBackupPackage> = withContext(Dispatchers.IO) {
        try {
            val allUsers = dao.getAllUsersOnce()
            val allTx = dao.getAllTransactionsOnce()
            val allSchedules = dao.getAllSchedulesOnce()
            val allAssignments = dao.getAllAssignmentsOnce()
            val allAnnouncements = dao.getAllAnnouncementsOnce()
            val allTemplates = dao.getAllBotTemplatesOnce()

            val dataPayload = JSONObject().apply {
                put("users", JSONArray().apply {
                    allUsers.forEach { u ->
                        put(JSONObject().apply {
                            put("id", u.id)
                            put("absenNo", u.absenNo)
                            put("fullName", u.fullName)
                            put("username", u.username)
                            put("email", u.email)
                            put("gender", u.gender)
                            put("role", u.role)
                            put("subRoleTitle", u.subRoleTitle)
                            put("phoneWa", u.phoneWa)
                            put("waStatus", u.waStatus)
                            put("attendanceToday", u.attendanceToday)
                            put("presentDaysCount", u.presentDaysCount)
                            put("totalEffectiveDays", u.totalEffectiveDays)
                            put("billStatus", u.billStatus)
                            put("billAmount", u.billAmount)
                            put("paidDate", u.paidDate)
                            put("paidMethod", u.paidMethod)
                            put("deliveryStatus", u.deliveryStatus)
                            put("isActiveAccount", u.isActiveAccount)
                            put("mustChangePassword", u.mustChangePassword)
                            put("passwordHash", u.passwordHash)
                            put("lastLogin", u.lastLogin)
                            put("waStopTimestamp", u.waStopTimestamp)
                        })
                    }
                })
                put("cash_transactions", JSONArray().apply {
                    allTx.forEach { t ->
                        put(JSONObject().apply {
                            put("id", t.id)
                            put("title", t.title)
                            put("amount", t.amount)
                            put("isIncome", t.isIncome)
                            put("isFromBill", t.isFromBill)
                            put("dateTimeLabel", t.dateTimeLabel)
                            put("studentName", t.studentName)
                            put("paymentMethod", t.paymentMethod)
                            put("confirmedBy", t.confirmedBy)
                            put("proofNote", t.proofNote)
                            put("periodName", t.periodName)
                        })
                    }
                })
                put("schedules", JSONArray().apply {
                    allSchedules.forEach { s ->
                        put(JSONObject().apply {
                            put("id", s.id)
                            put("dayCode", s.dayCode)
                            put("startTime", s.startTime)
                            put("endTime", s.endTime)
                            put("subject", s.subject)
                            put("teacher", s.teacher)
                            put("room", s.room)
                            put("notes", s.notes)
                            put("isBreak", s.isBreak)
                            put("reminderEnabled", s.reminderEnabled)
                            put("reminderTime", s.reminderTime)
                        })
                    }
                })
                put("assignments", JSONArray().apply {
                    allAssignments.forEach { a ->
                        put(JSONObject().apply {
                            put("id", a.id)
                            put("title", a.title)
                            put("subject", a.subject)
                            put("teacher", a.teacher)
                            put("deadlineLabel", a.deadlineLabel)
                            put("daysRemaining", a.daysRemaining)
                            put("isCompleted", a.isCompleted)
                            put("description", a.description)
                            put("attachmentName", a.attachmentName)
                            put("attachmentSize", a.attachmentSize)
                            put("reminderEnabled", a.reminderEnabled)
                        })
                    }
                })
                put("announcements", JSONArray().apply {
                    allAnnouncements.forEach { an ->
                        put(JSONObject().apply {
                            put("id", an.id)
                            put("title", an.title)
                            put("content", an.content)
                            put("authorName", an.authorName)
                            put("authorRole", an.authorRole)
                            put("timeLabel", an.timeLabel)
                            put("category", an.category)
                            put("isPinned", an.isPinned)
                            put("isDraft", an.isDraft)
                            put("readCount", an.readCount)
                            put("attachmentName", an.attachmentName)
                            put("attachmentSize", an.attachmentSize)
                        })
                    }
                })
                put("bot_templates", JSONArray().apply {
                    allTemplates.forEach { bt ->
                        put(JSONObject().apply {
                            put("id", bt.id)
                            put("name", bt.name)
                            put("subtitle", bt.subtitle)
                            put("bodyText", bt.bodyText)
                            put("isModified", bt.isModified)
                            put("tone", bt.tone)
                        })
                    }
                })
            }

            val canonicalDataString = dataPayload.toString()
            val checksum = PasswordSecurity.sha256Hex("IXH_BACKUP_V3:$canonicalDataString")
            val createdAtWib = audit.currentWibTimeLabel()
            val totalRecords = allUsers.size + allTx.size + allSchedules.size +
                allAssignments.size + allAnnouncements.size + allTemplates.size

            val envelope = JSONObject().apply {
                put("app", "IX-H HUB 1.0")
                put("schemaVersion", IxHubDatabase.SCHEMA_VERSION)
                put("createdAtWib", createdAtWib)
                put("createdBy", actorName)
                put("totalRecords", totalRecords)
                put("checksum", checksum)
                put("data", dataPayload)
            }

            audit.logActivity(
                category = "Backup",
                operationType = "BACKUP",
                statusLabel = "BERHASIL",
                actorName = actorName,
                actorRole = actorRole,
                actionTitle = "Membuat cadangan database (Backup V3)",
                detailText = "$totalRecords entitas dicadangkan • Checksum ${checksum.take(12)}...",
                targetUser = "Database IX-H HUB 1.0",
                beforeValue = "Data Aktif",
                afterValue = "Snapshot V3 ($totalRecords item)",
                reason = "Backup manual oleh Admin",
                timeWib = createdAtWib
            )

            Result.success(
                DatabaseBackupPackage(
                    jsonContent = envelope.toString(2),
                    checksum = checksum,
                    schemaVersion = IxHubDatabase.SCHEMA_VERSION,
                    createdAtLabel = createdAtWib,
                    totalRecords = totalRecords
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun restoreDatabaseBackupJson(
        rawJson: String,
        actorName: String,
        actorRole: String
    ): Result<String> = withContext(Dispatchers.IO) {
        if (rawJson.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Data backup kosong."))
        }
        try {
            val root = JSONObject(rawJson.trim())
            val appId = root.optString("app", "")
            val schemaVer = root.optInt("schemaVersion", -1)
            val providedChecksum = root.optString("checksum", "")
            val dataObj = root.optJSONObject("data")

            if (appId != "IX-H HUB 1.0" || dataObj == null) {
                logRestoreFailure(
                    actorName = actorName,
                    actorRole = actorRole,
                    actionTitle = "Gagal restore: Format backup tidak dikenali",
                    detailText = "File/JSON bukan format cadangan resmi IX-H HUB 1.0",
                    beforeValue = "Data Aktif",
                    afterValue = "Ditolak (Format Rusak)",
                    reason = "Validasi format gagal"
                )
                return@withContext Result.failure(
                    IllegalArgumentException("Format backup tidak valid atau bukan milik IX-H HUB 1.0.")
                )
            }

            if (schemaVer != IxHubDatabase.SCHEMA_VERSION) {
                logRestoreFailure(
                    actorName = actorName,
                    actorRole = actorRole,
                    actionTitle = "Gagal restore: Versi skema tidak kompatibel (v$schemaVer)",
                    detailText = "Dibutuhkan schemaVersion=${IxHubDatabase.SCHEMA_VERSION}",
                    beforeValue = "Schema v${IxHubDatabase.SCHEMA_VERSION}",
                    afterValue = "Ditolak (Schema v$schemaVer)",
                    reason = "Versi skema tidak cocok"
                )
                return@withContext Result.failure(
                    IllegalArgumentException(
                        "Versi skema backup (v$schemaVer) tidak kompatibel dengan aplikasi saat ini (v${IxHubDatabase.SCHEMA_VERSION})."
                    )
                )
            }

            val canonicalData = JSONObject().apply {
                put("users", dataObj.optJSONArray("users") ?: JSONArray())
                put("cash_transactions", dataObj.optJSONArray("cash_transactions") ?: JSONArray())
                put("schedules", dataObj.optJSONArray("schedules") ?: JSONArray())
                put("assignments", dataObj.optJSONArray("assignments") ?: JSONArray())
                put("announcements", dataObj.optJSONArray("announcements") ?: JSONArray())
                put("bot_templates", dataObj.optJSONArray("bot_templates") ?: JSONArray())
            }.toString()

            val expectedChecksum = PasswordSecurity.sha256Hex("IXH_BACKUP_V3:$canonicalData")
            if (!PasswordSecurity.constantTimeEquals(providedChecksum, expectedChecksum)) {
                logRestoreFailure(
                    actorName = actorName,
                    actorRole = actorRole,
                    actionTitle = "Gagal restore: Checksum integritas tidak cocok",
                    detailText = "Data cadangan terdeteksi rusak atau telah dimodifikasi",
                    beforeValue = "Data Aktif",
                    afterValue = "Ditolak (Checksum Mismatch)",
                    reason = "Integritas SHA-256 gagal"
                )
                return@withContext Result.failure(
                    IllegalArgumentException("Integritas backup gagal diverifikasi (Checksum SHA-256 tidak cocok / file rusak).")
                )
            }

            val parsedUsers = parseUsers(dataObj.optJSONArray("users") ?: JSONArray())
            val parsedTx = parseTransactions(dataObj.optJSONArray("cash_transactions") ?: JSONArray())
            val parsedSchedules = parseSchedules(dataObj.optJSONArray("schedules") ?: JSONArray())
            val parsedAssignments = parseAssignments(dataObj.optJSONArray("assignments") ?: JSONArray())
            val parsedAnnouncements = parseAnnouncements(dataObj.optJSONArray("announcements") ?: JSONArray())
            val parsedTemplates = parseTemplates(dataObj.optJSONArray("bot_templates") ?: JSONArray())

            dao.replaceOperationalDataAtomically(
                users = parsedUsers,
                transactions = parsedTx,
                schedules = parsedSchedules,
                assignments = parsedAssignments,
                announcements = parsedAnnouncements,
                botTemplates = parsedTemplates
            )

            val restoredCount = parsedUsers.size + parsedTx.size + parsedSchedules.size +
                parsedAssignments.size + parsedAnnouncements.size + parsedTemplates.size

            audit.logActivity(
                category = "Backup",
                operationType = "RESTORE",
                statusLabel = "BERHASIL",
                actorName = actorName,
                actorRole = actorRole,
                actionTitle = "Memulihkan database dari Backup V3",
                detailText = "${parsedUsers.size} pengguna, ${parsedTx.size} kas, ${parsedSchedules.size} jadwal, ${parsedAssignments.size} tugas, ${parsedAnnouncements.size} pengumuman",
                targetUser = "Database IX-H HUB 1.0",
                beforeValue = "Data Sebelumnya",
                afterValue = "Pulih ($restoredCount entitas)",
                reason = "Restore terverifikasi SHA-256"
            )
            Result.success("Berhasil memulihkan $restoredCount data (${parsedUsers.size} anggota, ${parsedTx.size} transaksi, ${parsedSchedules.size} jadwal, ${parsedAssignments.size} tugas).")
        } catch (e: Exception) {
            logRestoreFailure(
                actorName = actorName,
                actorRole = actorRole,
                actionTitle = "Gagal memulihkan backup JSON",
                detailText = e.message?.take(80) ?: "JSON tidak valid",
                beforeValue = "Data Aktif",
                afterValue = "Ditolak (JSON Error)",
                reason = "Kesalahan parsing JSON backup"
            )
            Result.failure(IllegalArgumentException("File backup rusak atau bukan format JSON yang valid: ${e.message}"))
        }
    }

    private fun parseUsers(usersArr: JSONArray): List<UserEntity> =
        List(usersArr.length()) { i ->
            val u = usersArr.getJSONObject(i)
            UserEntity(
                id = u.optInt("id", i + 1),
                absenNo = u.optInt("absenNo", i + 1),
                fullName = u.optString("fullName", ""),
                username = u.optString("username", ""),
                email = u.optString("email", ""),
                gender = u.optString("gender", "Laki-laki"),
                role = u.optString("role", UserRole.SISWA.name),
                subRoleTitle = u.optString("subRoleTitle", "Siswa"),
                phoneWa = u.optString("phoneWa", ""),
                waStatus = u.optString("waStatus", WaNumberStatus.BELUM_DICEK.name),
                attendanceToday = u.optString("attendanceToday", ""),
                presentDaysCount = u.optInt("presentDaysCount", 0),
                totalEffectiveDays = u.optInt("totalEffectiveDays", 0),
                billStatus = u.optString("billStatus", BillPaymentStatus.BELUM.name),
                billAmount = u.optInt("billAmount", 0),
                paidDate = u.optString("paidDate", ""),
                paidMethod = u.optString("paidMethod", ""),
                deliveryStatus = u.optString("deliveryStatus", "Belum dikirim"),
                isActiveAccount = u.optBoolean("isActiveAccount", true),
                mustChangePassword = u.optBoolean("mustChangePassword", false),
                passwordHash = u.optString("passwordHash", ""),
                lastLogin = u.optString("lastLogin", "Dipulihkan dari backup"),
                waStopTimestamp = u.optString("waStopTimestamp", "")
            )
        }

    private fun parseTransactions(txArr: JSONArray): List<CashTransactionEntity> =
        List(txArr.length()) { i ->
            val t = txArr.getJSONObject(i)
            CashTransactionEntity(
                id = t.optInt("id", 0),
                title = t.optString("title", ""),
                amount = t.optInt("amount", 0),
                isIncome = t.optBoolean("isIncome", true),
                isFromBill = t.optBoolean("isFromBill", false),
                dateTimeLabel = t.optString("dateTimeLabel", "Hari ini"),
                studentName = t.optString("studentName", ""),
                paymentMethod = t.optString("paymentMethod", "Tunai"),
                confirmedBy = t.optString("confirmedBy", ""),
                proofNote = t.optString("proofNote", ""),
                periodName = t.optString("periodName", "Kas Kelas IX-H")
            )
        }

    private fun parseSchedules(schArr: JSONArray): List<ScheduleEntity> =
        List(schArr.length()) { i ->
            val s = schArr.getJSONObject(i)
            ScheduleEntity(
                id = s.optInt("id", 0),
                dayCode = s.optString("dayCode", "Sen"),
                startTime = s.optString("startTime", "07.00"),
                endTime = s.optString("endTime", "08.20"),
                subject = s.optString("subject", ""),
                teacher = s.optString("teacher", ""),
                room = s.optString("room", ""),
                notes = s.optString("notes", ""),
                isBreak = s.optBoolean("isBreak", false),
                reminderEnabled = s.optBoolean("reminderEnabled", true),
                reminderTime = s.optString("reminderTime", "20.00 WIB")
            )
        }

    private fun parseAssignments(asgArr: JSONArray): List<AssignmentEntity> =
        List(asgArr.length()) { i ->
            val a = asgArr.getJSONObject(i)
            AssignmentEntity(
                id = a.optInt("id", 0),
                title = a.optString("title", ""),
                subject = a.optString("subject", ""),
                teacher = a.optString("teacher", ""),
                deadlineLabel = a.optString("deadlineLabel", ""),
                daysRemaining = a.optInt("daysRemaining", 3),
                isCompleted = a.optBoolean("isCompleted", false),
                description = a.optString("description", ""),
                attachmentName = a.optString("attachmentName", ""),
                attachmentSize = a.optString("attachmentSize", ""),
                reminderEnabled = a.optBoolean("reminderEnabled", true)
            )
        }

    private fun parseAnnouncements(annArr: JSONArray): List<AnnouncementEntity> =
        List(annArr.length()) { i ->
            val an = annArr.getJSONObject(i)
            AnnouncementEntity(
                id = an.optInt("id", 0),
                title = an.optString("title", ""),
                content = an.optString("content", ""),
                authorName = an.optString("authorName", ""),
                authorRole = an.optString("authorRole", ""),
                timeLabel = an.optString("timeLabel", "Baru saja"),
                category = an.optString("category", "Info"),
                isPinned = an.optBoolean("isPinned", false),
                isDraft = an.optBoolean("isDraft", false),
                readCount = an.optInt("readCount", 0),
                attachmentName = an.optString("attachmentName", ""),
                attachmentSize = an.optString("attachmentSize", "")
            )
        }

    private fun parseTemplates(tplArr: JSONArray): List<BotTemplateEntity> =
        List(tplArr.length()) { i ->
            val bt = tplArr.getJSONObject(i)
            BotTemplateEntity(
                id = bt.optString("id", "tpl_$i"),
                name = bt.optString("name", ""),
                subtitle = bt.optString("subtitle", ""),
                bodyText = bt.optString("bodyText", ""),
                isModified = bt.optBoolean("isModified", false),
                tone = bt.optString("tone", "Biasa")
            )
        }

    fun performGlobalSearch(
        query: String,
        activeRole: String,
        activeUsername: String,
        usersList: List<UserEntity>,
        assignmentsList: List<AssignmentEntity>,
        schedulesList: List<ScheduleEntity>,
        transactionsList: List<CashTransactionEntity>,
        announcementsList: List<AnnouncementEntity>
    ): List<GlobalSearchItem> {
        val q = query.trim().lowercase()
        if (q.isBlank()) return emptyList()

        val isManager = activeRole == UserRole.ADMIN.name || activeRole == UserRole.PENGURUS.name
        val results = mutableListOf<GlobalSearchItem>()

        assignmentsList.filter {
            it.title.lowercase().contains(q) ||
                it.subject.lowercase().contains(q) ||
                it.teacher.lowercase().contains(q) ||
                it.description.lowercase().contains(q)
        }.forEach { item ->
            results.add(
                GlobalSearchItem(
                    id = "tugas_${item.id}",
                    category = "Tugas",
                    title = "${item.subject} — ${item.title}",
                    subtitle = "${item.teacher} • Tenggat ${item.deadlineLabel}",
                    badgeText = TaskDeadlineUtils.evaluateAssignment(item).chipLabel,
                    targetRouteName = "TUGAS",
                    entityId = item.id
                )
            )
        }

        schedulesList.filter {
            it.subject.lowercase().contains(q) ||
                it.teacher.lowercase().contains(q) ||
                it.room.lowercase().contains(q) ||
                it.dayCode.lowercase().contains(q)
        }.forEach { item ->
            results.add(
                GlobalSearchItem(
                    id = "jadwal_${item.id}",
                    category = "Jadwal",
                    title = "${item.subject} (${item.dayCode})",
                    subtitle = "${item.startTime}–${item.endTime} • ${item.teacher} • ${item.room}",
                    badgeText = item.dayCode,
                    targetRouteName = "JADWAL",
                    entityId = item.id
                )
            )
        }

        announcementsList.filter { ann ->
            (isManager || !ann.isDraft) && (
                ann.title.lowercase().contains(q) ||
                    ann.content.lowercase().contains(q) ||
                    ann.category.lowercase().contains(q) ||
                    ann.authorName.lowercase().contains(q)
                )
        }.forEach { ann ->
            results.add(
                GlobalSearchItem(
                    id = "ann_${ann.id}",
                    category = "Pengumuman",
                    title = ann.title,
                    subtitle = "Oleh ${ann.authorName} • ${ann.timeLabel}",
                    badgeText = if (ann.isDraft) "Draf" else ann.category,
                    targetRouteName = "PENGUMUMAN",
                    entityId = ann.id
                )
            )
        }

        val activeUserObj = usersList.firstOrNull { it.username.equals(activeUsername, ignoreCase = true) }
        transactionsList.filter { tx ->
            val allowedForRole = isManager || !tx.isFromBill ||
                (activeUserObj != null && tx.studentName.equals(activeUserObj.fullName, ignoreCase = true))
            allowedForRole && (
                tx.title.lowercase().contains(q) ||
                    tx.studentName.lowercase().contains(q) ||
                    tx.paymentMethod.lowercase().contains(q) ||
                    tx.proofNote.lowercase().contains(q)
                )
        }.forEach { tx ->
            val sign = if (tx.isIncome) "+" else "-"
            results.add(
                GlobalSearchItem(
                    id = "kas_${tx.id}",
                    category = "Kas",
                    title = tx.title,
                    subtitle = "${tx.dateTimeLabel} • ${tx.paymentMethod} • Oleh ${tx.confirmedBy.ifBlank { "Bendahara" }}",
                    badgeText = "${sign}Rp${tx.amount}",
                    targetRouteName = "KAS",
                    entityId = tx.id
                )
            )
        }

        usersList.filter { u ->
            u.fullName.lowercase().contains(q) ||
                u.username.lowercase().contains(q) ||
                u.subRoleTitle.lowercase().contains(q) ||
                u.role.lowercase().contains(q)
        }.forEach { u ->
            val isSelf = u.username.equals(activeUsername, ignoreCase = true)
            if (isManager || isSelf) {
                results.add(
                    GlobalSearchItem(
                        id = "user_${u.id}",
                        category = "Siswa",
                        title = "${u.fullName} (@${u.username})",
                        subtitle = "Absen #${u.absenNo} • ${u.subRoleTitle.ifBlank { u.role }} • Kas: ${u.billStatus}",
                        badgeText = u.role,
                        targetRouteName = if (isManager) "USER_DETAIL" else "PROFIL",
                        entityId = u.id
                    )
                )
                if (u.attendanceToday.isNotBlank()) {
                    results.add(
                        GlobalSearchItem(
                            id = "abs_${u.id}",
                            category = "Absensi",
                            title = "Absensi: ${u.fullName}",
                            subtitle = "Status Hari Ini: ${u.attendanceToday} • Hadir ${u.presentDaysCount}/${u.totalEffectiveDays} hari",
                            badgeText = u.attendanceToday,
                            targetRouteName = "ABSENSI",
                            entityId = u.id
                        )
                    )
                }
            } else {
                results.add(
                    GlobalSearchItem(
                        id = "user_pub_${u.id}",
                        category = "Siswa",
                        title = u.fullName,
                        subtitle = "Anggota Kelas IX-H • Absen #${u.absenNo} • ${u.subRoleTitle.ifBlank { u.role }}",
                        badgeText = u.role,
                        targetRouteName = "BERANDA",
                        entityId = u.id
                    )
                )
            }
        }

        return results
    }
}

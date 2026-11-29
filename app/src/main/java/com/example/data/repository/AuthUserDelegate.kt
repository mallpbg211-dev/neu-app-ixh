package com.example.data.repository

import com.example.data.local.BillPaymentStatus
import com.example.data.local.IxHubDao
import com.example.data.local.PasswordSecurity
import com.example.data.local.UserEntity
import com.example.data.local.UserRole
import com.example.data.local.WaNumberStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Delegasi autentikasi, manajemen akun pengguna, role, dan preferensi WA STOP/MULAI.
 */
internal class AuthUserDelegate(
    private val dao: IxHubDao,
    private val audit: RepositoryAuditSupport
) {

    suspend fun updateUserPassword(
        user: UserEntity,
        newRawPassword: String,
        actorName: String = user.fullName,
        clearMustChange: Boolean = true
    ): Result<UserEntity> = withContext(Dispatchers.IO) {
        if (!PasswordSecurity.isStrongEnough(newRawPassword)) {
            return@withContext Result.failure(
                IllegalArgumentException("Password minimal 8 karakter dengan kombinasi huruf dan angka.")
            )
        }
        val updated = user.copy(
            passwordHash = PasswordSecurity.hashPassword(user.username, newRawPassword),
            tempPassword = "",
            mustChangePassword = if (clearMustChange) false else user.mustChangePassword
        )
        dao.updateUser(updated)
        audit.logActivity(
            category = "Sistem",
            operationType = "UPDATE",
            statusLabel = "BERHASIL",
            actorName = actorName,
            actorRole = user.role,
            actionTitle = "Memperbarui password akun: @${user.username}",
            detailText = "Hash password diperbarui (kredensial tidak dicatat)",
            targetUser = user.fullName,
            beforeValue = "Password Lama",
            afterValue = "Password Baru Aktif",
            reason = "Pembaruan keamanan akun"
        )
        Result.success(updated)
    }

    suspend fun hasAdminAccount(): Boolean = withContext(Dispatchers.IO) {
        dao.getAdminCount() > 0
    }

    suspend fun getUserCount(): Int = withContext(Dispatchers.IO) {
        dao.getUserCount()
    }

    suspend fun createFirstAdmin(
        fullName: String,
        username: String,
        phoneWa: String,
        rawPassword: String,
        subRoleTitle: String = "Ketua Kelas & Admin"
    ): Result<UserEntity> = withContext(Dispatchers.IO) {
        if (dao.getAdminCount() > 0) {
            return@withContext Result.failure(
                IllegalStateException("Akun Admin pertama sudah terdaftar. Silakan masuk melalui halaman Login.")
            )
        }
        val cleanName = fullName.trim()
        val cleanUsername = username.trim().lowercase()
        val rawPhone = phoneWa.trim()
        val cleanPhone = if (rawPhone.startsWith("08")) {
            "+62 " + rawPhone.removePrefix("0")
        } else {
            rawPhone
        }

        if (cleanName.length < 3) {
            return@withContext Result.failure(IllegalArgumentException("Nama lengkap minimal 3 karakter."))
        }
        if (cleanUsername.length < 3 || cleanUsername.contains(" ")) {
            return@withContext Result.failure(
                IllegalArgumentException("Username minimal 3 karakter dan tidak boleh mengandung spasi.")
            )
        }
        if (rawPhone.length < 9) {
            return@withContext Result.failure(
                IllegalArgumentException("Nomor WhatsApp tidak valid (minimal 9 digit).")
            )
        }
        if (!PasswordSecurity.isStrongEnough(rawPassword)) {
            return@withContext Result.failure(
                IllegalArgumentException("Password minimal 8 karakter dengan kombinasi huruf dan angka.")
            )
        }

        val hashed = PasswordSecurity.hashPassword(cleanUsername, rawPassword)
        val firstAdmin = UserEntity(
            id = 1,
            absenNo = 1,
            fullName = cleanName,
            username = cleanUsername,
            email = "$cleanUsername@spensari.sch.id",
            gender = "Laki-laki",
            role = UserRole.ADMIN.name,
            subRoleTitle = subRoleTitle.ifBlank { "Admin Utama IX-H" },
            phoneWa = cleanPhone,
            waStatus = WaNumberStatus.BELUM_DICEK.name,
            attendanceToday = "",
            presentDaysCount = 0,
            totalEffectiveDays = 0,
            billStatus = BillPaymentStatus.BELUM.name,
            billAmount = 0,
            paidDate = "",
            paidMethod = "",
            deliveryStatus = "Belum dikirim",
            isActiveAccount = true,
            mustChangePassword = false,
            tempPassword = "",
            passwordHash = hashed,
            lastLogin = "Baru saja"
        )
        dao.insertUser(firstAdmin)
        audit.logActivity(
            category = "Sistem",
            operationType = "CREATE",
            statusLabel = "BERHASIL",
            actorName = cleanName,
            actorRole = "Admin",
            actionTitle = "Inisialisasi Admin Pertama: $cleanName",
            detailText = "Username @$cleanUsername • Setup awal IX-H HUB 1.0 selesai",
            targetUser = cleanName,
            beforeValue = "Database Kosong",
            afterValue = "Admin Aktif (@$cleanUsername)",
            reason = "Setup Admin Pertama",
            dayHeader = "SETUP AWAL SISTEM"
        )
        audit.enqueueSyncMutation(
            eventId = "USR-FIRST-ADMIN-$cleanUsername",
            entityType = "Pengguna",
            operation = "CREATE",
            summary = "Setup Admin Pertama: $cleanName (@$cleanUsername)",
            conflictRule = "LAST_WRITE_WINS",
            actorName = cleanName
        )
        Result.success(firstAdmin)
    }

    suspend fun authenticateUser(
        usernameInput: String,
        rawPasswordInput: String
    ): Result<UserEntity> = withContext(Dispatchers.IO) {
        val cleanUser = usernameInput.trim().lowercase()
        if (cleanUser.isBlank() || rawPasswordInput.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Username dan password wajib diisi."))
        }

        val user = dao.findUserByUsername(cleanUser)
            ?: return@withContext Result.failure(
                IllegalArgumentException("Akun @$cleanUser tidak ditemukan. Periksa kembali username Anda.")
            )

        if (!user.isActiveAccount) {
            audit.logActivity(
                category = "Login",
                operationType = "LOGIN",
                statusLabel = "GAGAL",
                actorName = user.fullName,
                actorRole = user.role,
                actionTitle = "Percobaan login akun terkunci: @${user.username}",
                detailText = "Akses ditolak karena akun dinonaktifkan",
                targetUser = user.fullName,
                beforeValue = "Nonaktif",
                afterValue = "Ditolak",
                reason = "Akun dinonaktifkan Admin"
            )
            return@withContext Result.failure(
                IllegalStateException("Akun @$cleanUser sedang dinonaktifkan oleh Admin kelas.")
            )
        }

        val isHashValid = PasswordSecurity.verifyPassword(user.username, rawPasswordInput, user.passwordHash)
        val isTempPasswordValid = user.passwordHash.isBlank() &&
            user.tempPassword.isNotBlank() &&
            PasswordSecurity.constantTimeEquals(rawPasswordInput, user.tempPassword)

        if (!isHashValid && !isTempPasswordValid) {
            audit.logActivity(
                category = "Login",
                operationType = "LOGIN",
                statusLabel = "GAGAL",
                actorName = user.fullName,
                actorRole = user.role,
                actionTitle = "Gagal autentikasi: @${user.username}",
                detailText = "Kredensial tidak cocok (password disensor)",
                targetUser = user.fullName,
                beforeValue = "Sesi Kosong",
                afterValue = "Gagal Login",
                reason = "Password salah"
            )
            return@withContext Result.failure(
                IllegalArgumentException("Password yang Anda masukkan salah.")
            )
        }

        val upgradedHash = if (user.passwordHash.isBlank() || PasswordSecurity.needsRehash(user.passwordHash)) {
            PasswordSecurity.hashPassword(user.username, rawPasswordInput)
        } else {
            user.passwordHash
        }
        val updatedUser = user.copy(
            passwordHash = upgradedHash,
            tempPassword = "",
            lastLogin = "Baru saja"
        )
        dao.updateUser(updatedUser)
        audit.logActivity(
            category = "Login",
            operationType = "LOGIN",
            statusLabel = "BERHASIL",
            actorName = updatedUser.fullName,
            actorRole = updatedUser.role,
            actionTitle = "Login berhasil: ${updatedUser.fullName}",
            detailText = "Masuk sebagai ${updatedUser.role} (@${updatedUser.username})",
            targetUser = updatedUser.fullName,
            beforeValue = "Offline",
            afterValue = "Sesi Aktif (${updatedUser.role})",
            reason = "Autentikasi pengguna"
        )
        Result.success(updatedUser)
    }

    suspend fun recordLogout(actorName: String, actorRole: String) = withContext(Dispatchers.IO) {
        if (actorName.isBlank()) return@withContext
        audit.logActivity(
            category = "Login",
            operationType = "LOGOUT",
            statusLabel = "BERHASIL",
            actorName = actorName,
            actorRole = actorRole,
            actionTitle = "Logout sesi: $actorName",
            detailText = "Sesi pengguna diakhiri secara aman",
            targetUser = actorName,
            beforeValue = "Sesi Aktif",
            afterValue = "Logout",
            reason = "Pengguna keluar dari aplikasi"
        )
    }

    suspend fun updateUserRole(
        user: UserEntity,
        newRole: String,
        newSubTitle: String,
        actorName: String
    ) = withContext(Dispatchers.IO) {
        val oldRoleLabel = user.role
        dao.updateUser(user.copy(role = newRole, subRoleTitle = newSubTitle))
        audit.logActivity(
            category = "Role",
            operationType = "ROLE_CHANGE",
            statusLabel = "BERHASIL",
            actorName = actorName,
            actorRole = "Admin",
            actionTitle = "Mengubah role: ${user.fullName}",
            detailText = "$oldRoleLabel → $newRole ($newSubTitle)",
            targetUser = user.fullName,
            beforeValue = oldRoleLabel,
            afterValue = newRole,
            reason = "Perubahan hak akses oleh Admin"
        )
        audit.enqueueSyncMutation(
            eventId = "ROLE-${user.username}-$newRole",
            entityType = "Pengguna",
            operation = "UPDATE",
            summary = "Perubahan role ${user.fullName}: $oldRoleLabel -> $newRole",
            conflictRule = "LAST_WRITE_WINS",
            actorName = actorName
        )
    }

    suspend fun saveOrUpdateUser(
        user: UserEntity,
        actorName: String = "Admin",
        actorRole: String = "Admin"
    ) = withContext(Dispatchers.IO) {
        val normalized = if (user.passwordHash.isBlank() && user.tempPassword.isNotBlank()) {
            user.copy(
                passwordHash = PasswordSecurity.hashPassword(user.username, user.tempPassword),
                tempPassword = ""
            )
        } else {
            user.copy(tempPassword = "")
        }
        dao.insertUser(normalized)
        audit.logActivity(
            category = "Sistem",
            operationType = "UPDATE",
            statusLabel = "BERHASIL",
            actorName = actorName,
            actorRole = actorRole,
            actionTitle = "Menyimpan data anggota: ${normalized.fullName}",
            detailText = "Username @${normalized.username} • Role ${normalized.role}",
            targetUser = normalized.fullName,
            beforeValue = "-",
            afterValue = "${normalized.fullName} (${normalized.role})",
            reason = "Pembaruan data anggota kelas"
        )
        audit.enqueueSyncMutation(
            eventId = "USR-SAVE-${normalized.username}",
            entityType = "Pengguna",
            operation = "UPDATE",
            summary = "Simpan data pengguna: ${normalized.fullName} (@${normalized.username})",
            conflictRule = "LAST_WRITE_WINS",
            actorName = actorName
        )
    }

    suspend fun deleteUser(user: UserEntity, actorName: String) = withContext(Dispatchers.IO) {
        dao.deleteUserById(user.id)
        audit.logActivity(
            category = "Hapus",
            operationType = "DELETE",
            statusLabel = "BERHASIL",
            actorName = actorName,
            actorRole = "Admin",
            actionTitle = "Menghapus anggota: ${user.fullName}",
            detailText = "Username @${user.username}",
            targetUser = user.fullName,
            beforeValue = user.role,
            afterValue = "Dihapus",
            reason = "Dihapus oleh Admin"
        )
        audit.enqueueSyncMutation(
            eventId = "USR-DEL-${user.username}",
            entityType = "Pengguna",
            operation = "DELETE",
            summary = "Hapus anggota: ${user.fullName} (@${user.username})",
            conflictRule = "LAST_WRITE_WINS",
            actorName = actorName
        )
    }

    suspend fun setStudentWaPreference(
        user: UserEntity,
        enableMessages: Boolean
    ) = withContext(Dispatchers.IO) {
        val newStatus = if (enableMessages) WaNumberStatus.VALID.name else WaNumberStatus.BERHENTI.name
        val updated = user.copy(
            waStatus = newStatus,
            waStopTimestamp = if (enableMessages) "Aktif kembali" else "Berhenti menerima pesan"
        )
        dao.updateUser(updated)
        audit.logActivity(
            category = "Berhenti",
            operationType = "UPDATE",
            statusLabel = "BERHASIL",
            actorName = user.fullName,
            actorRole = user.role,
            actionTitle = if (enableMessages) "Mengaktifkan kembali pesan WA: ${user.fullName}" else "Menghentikan pesan WA: ${user.fullName}",
            detailText = "Status nomor WA -> $newStatus",
            targetUser = user.fullName,
            beforeValue = user.waStatus,
            afterValue = newStatus,
            reason = if (enableMessages) "Perintah MULAI" else "Perintah STOP"
        )
        audit.emitNotificationIfAbsent(
            eventKey = "NOTIF-WA-${user.username}-$newStatus",
            title = if (enableMessages) "${user.fullName} aktif kembali" else "${user.fullName} berhenti menerima pesan",
            subtitle = if (enableMessages) "Membalas MULAI • pesan bot aktif lagi" else "Membalas STOP • bot tidak mengirim pesan lagi",
            category = "Bot",
            targetRoute = "bot"
        )
    }
}

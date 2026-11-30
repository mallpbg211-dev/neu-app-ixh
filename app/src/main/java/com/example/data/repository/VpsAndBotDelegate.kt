package com.example.data.repository

import com.example.data.local.BotDispatchLogEntity
import com.example.data.local.BotTemplateEntity
import com.example.data.local.IxHubDao
import com.example.data.remote.PterodactylPowerRequest
import com.example.data.remote.VpsNetworkClient
import com.example.data.remote.VpsSyncPayload
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Delegasi template/log Bot WhatsApp, antrean sinkronisasi VPS, dan kendali Pterodactyl.
 */
internal class VpsAndBotDelegate(private val dao: IxHubDao) {

    fun defaultBotTemplates(): List<BotTemplateEntity> = listOf(
        BotTemplateEntity(
            id = "tagihan",
            name = "Tagihan",
            subtitle = "Pesan tagihan kas per siswa",
            bodyText = "Halo {nama}, ini tagihan kas IX-H:\nNominal: {nominal}\nJatuh tempo: {jatuh_tempo}\nBayar ke bendahara, lalu balas LUNAS + foto bukti.\nBalas STOP untuk berhenti menerima pesan.",
            isModified = false,
            tone = "Biasa"
        ),
        BotTemplateEntity(
            id = "pengingat_ramah",
            name = "Pengingat • Ramah",
            subtitle = "Nada santai",
            bodyText = "Halo {nama} pengingat ya, kas IX-H {nominal} jatuh tempo {jatuh_tempo}. Kalau sudah bayar, balas LUNAS + foto bukti. Terima kasih!\nBalas STOP untuk berhenti menerima pesan.",
            isModified = false,
            tone = "Ramah"
        ),
        BotTemplateEntity(
            id = "pengingat_biasa",
            name = "Pengingat • Biasa",
            subtitle = "Nada netral",
            bodyText = "Halo {nama}, pengingat iuran kas IX-H sebesar {nominal} jatuh tempo pada {jatuh_tempo}. Silakan bayar ke bendahara.\nBalas STOP untuk berhenti menerima pesan.",
            isModified = false,
            tone = "Biasa"
        ),
        BotTemplateEntity(
            id = "pengingat_tegas",
            name = "Pengingat • Tegas",
            subtitle = "Untuk tunggakan",
            bodyText = "Halo {nama}, kas IX-H {nominal} sudah melewati jatuh tempo ({jatuh_tempo}). Mohon segera dilunasi ke bendahara kelas.\nBalas STOP untuk berhenti menerima pesan.",
            isModified = false,
            tone = "Tegas"
        ),
        BotTemplateEntity(
            id = "konfirmasi_lunas",
            name = "Konfirmasi Lunas",
            subtitle = "Dikirim setelah verifikasi",
            bodyText = "Terima kasih {nama}! Pembayaran kas IX-H sebesar {nominal} untuk periode {jatuh_tempo} telah dikonfirmasi LUNAS oleh bendahara.\nBalas STOP untuk berhenti menerima pesan.",
            isModified = false,
            tone = "Ramah"
        ),
        BotTemplateEntity(
            id = "pesan_tes",
            name = "Pesan Tes",
            subtitle = "Cek koneksi bot",
            bodyText = "Halo {nama}, ini pesan percobaan dari IX-H Hub kelas IX-H. Nomor ini akan dipakai untuk info tagihan kas dan kelas.\nBalas STOP untuk berhenti menerima pesan.",
            isModified = false,
            tone = "Biasa"
        )
    )

    suspend fun saveBotTemplate(template: BotTemplateEntity) = withContext(Dispatchers.IO) {
        dao.updateBotTemplate(template)
    }

    suspend fun resetBotTemplateToDefault(templateId: String) = withContext(Dispatchers.IO) {
        val defaultItem = defaultBotTemplates().find { it.id == templateId }
        if (defaultItem != null) {
            dao.updateBotTemplate(defaultItem.copy(isModified = false))
        }
    }

    suspend fun recordBotDispatch(log: BotDispatchLogEntity) = withContext(Dispatchers.IO) {
        dao.insertBotDispatchLog(log)
    }

    suspend fun retryFailedDispatch(log: BotDispatchLogEntity) = withContext(Dispatchers.IO) {
        dao.updateBotDispatchLog(
            log.copy(
                sentCount = log.totalTarget,
                failedCount = 0,
                statusLabel = "Terkirim",
                dateTimeLabel = "Baru saja • ${log.totalTarget}/${log.totalTarget} terkirim",
                failureReason = ""
            )
        )
    }

    suspend fun clearSyncedQueueItems() = withContext(Dispatchers.IO) {
        dao.clearSyncedQueueItems()
    }

    suspend fun testVpsConnection(baseUrl: String, apiKey: String): Result<String> =
        withContext(Dispatchers.IO) {
            if (baseUrl.isBlank() || apiKey.isBlank()) {
                return@withContext Result.failure(
                    IllegalArgumentException("URL VPS dan Token API belum dikonfigurasi.")
                )
            }
            val validUrlResult = VpsNetworkClient.validateAndNormalizeVpsUrl(baseUrl)
            if (validUrlResult.isFailure) {
                return@withContext Result.failure(
                    validUrlResult.exceptionOrNull() ?: IllegalArgumentException("Format URL VPS tidak valid.")
                )
            }
            try {
                val api = VpsNetworkClient.create(validUrlResult.getOrThrow())
                val response = api.checkHealth("Bearer ${apiKey.trim()}")
                if (response.isSuccessful) {
                    val body = response.body()
                    Result.success("Terhubung ke ${body?.serverName ?: baseUrl.trim()} (Sesi: ${body?.botSession ?: "Aktif"})")
                } else {
                    Result.failure(Exception("Server VPS merespons HTTP ${response.code()}."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(IllegalStateException(VpsNetworkClient.mapNetworkErrorMessage(e), e))
            }
        }

    suspend fun syncWithVps(
        baseUrl: String,
        apiKey: String,
        totalStudents: Int,
        confirmedCash: Int,
        presentCount: Int
    ): Result<String> = withContext(Dispatchers.IO) {
        val pendingCount = runCatching { dao.getPendingSyncCount() }.getOrDefault(0)
        if (baseUrl.isBlank() || apiKey.isBlank()) {
            return@withContext Result.failure(
                IllegalArgumentException("URL VPS dan Token API belum diisi di Pengaturan. ($pendingCount perubahan tersimpan aman di antrean lokal)")
            )
        }
        val validUrlResult = VpsNetworkClient.validateAndNormalizeVpsUrl(baseUrl)
        if (validUrlResult.isFailure) {
            return@withContext Result.failure(
                validUrlResult.exceptionOrNull() ?: IllegalArgumentException("Format URL VPS tidak valid.")
            )
        }
        try {
            val todayDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val api = VpsNetworkClient.create(validUrlResult.getOrThrow())
            val response = api.syncClassData(
                authHeader = "Bearer ${apiKey.trim()}",
                payload = VpsSyncPayload(
                    totalStudents = totalStudents,
                    confirmedCashBalance = confirmedCash,
                    attendanceDate = todayDate,
                    presentCount = presentCount
                )
            )
            if (response.isSuccessful) {
                dao.markAllSyncQueueSynced()
                Result.success("Sinkronisasi VPS berhasil ($pendingCount antrean lokal disinkronkan • ${response.body()?.message ?: "200 OK"})")
            } else {
                val errText = "Server VPS menolak permintaan (HTTP ${response.code()})."
                runCatching { dao.markPendingSyncQueueFailed(errText) }
                Result.failure(IllegalStateException(errText))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val friendly = VpsNetworkClient.mapNetworkErrorMessage(e)
            runCatching { dao.markPendingSyncQueueFailed(friendly) }
            Result.failure(IllegalStateException(friendly, e))
        }
    }

    suspend fun sendPterodactylSignal(
        baseUrl: String,
        apiKey: String,
        signal: String
    ): Result<String> = withContext(Dispatchers.IO) {
        if (baseUrl.isBlank() || apiKey.isBlank()) {
            return@withContext Result.failure(
                IllegalArgumentException("Panel Pterodactyl belum dikonfigurasi (URL/Token kosong).")
            )
        }
        val validUrlResult = VpsNetworkClient.validateAndNormalizeVpsUrl(baseUrl)
        if (validUrlResult.isFailure) {
            return@withContext Result.failure(
                validUrlResult.exceptionOrNull() ?: IllegalArgumentException("Format URL VPS tidak valid.")
            )
        }
        try {
            val api = VpsNetworkClient.create(validUrlResult.getOrThrow())
            val response = api.sendPterodactylPower(
                authHeader = "Bearer ${apiKey.trim()}",
                request = PterodactylPowerRequest(signal = signal)
            )
            if (response.isSuccessful) {
                Result.success("Perintah '$signal' diterima oleh node Pterodactyl")
            } else {
                Result.failure(IllegalStateException("Panel Pterodactyl merespons HTTP ${response.code()}."))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(VpsNetworkClient.mapNetworkErrorMessage(e), e))
        }
    }
}

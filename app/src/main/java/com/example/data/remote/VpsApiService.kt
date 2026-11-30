package com.example.data.remote

import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.JsonDataException
import com.squareup.moshi.JsonEncodingException
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import java.io.EOFException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLException

@JsonClass(generateAdapter = true)
data class VpsHealthResponse(
    val status: String = "ok",
    val serverName: String = "Pterodactyl IX-H Node",
    val botSession: String = "WangLinMD",
    val connected: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class PterodactylPowerRequest(
    val signal: String, // "start", "restart", "stop"
    val serverId: String = "ixh-wa-bot-01"
)

@JsonClass(generateAdapter = true)
data class VpsSyncPayload(
    val className: String = "IX-H • SMP Spensari",
    val totalStudents: Int,
    val confirmedCashBalance: Int,
    val attendanceDate: String = "",
    val presentCount: Int,
    val syncTimestamp: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class VpsActionResponse(
    val success: Boolean = true,
    val message: String = "OK"
)

interface VpsApiService {
    @GET("api/v1/health")
    suspend fun checkHealth(
        @Header("Authorization") authHeader: String
    ): Response<VpsHealthResponse>

    @POST("api/v1/pterodactyl/power")
    suspend fun sendPterodactylPower(
        @Header("Authorization") authHeader: String,
        @Body request: PterodactylPowerRequest
    ): Response<VpsActionResponse>

    @POST("api/v1/sync")
    suspend fun syncClassData(
        @Header("Authorization") authHeader: String,
        @Body payload: VpsSyncPayload
    ): Response<VpsActionResponse>
}

object VpsNetworkClient {
    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val sharedClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(6, TimeUnit.SECONDS)
            .writeTimeout(6, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
    }

    fun validateAndNormalizeVpsUrl(baseUrl: String): Result<String> {
        val raw = baseUrl.trim()
        if (raw.isEmpty()) {
            return Result.failure(IllegalArgumentException("Endpoint URL VPS belum diisi."))
        }
        if (raw.any { it.isWhitespace() }) {
            return Result.failure(IllegalArgumentException("Endpoint URL VPS tidak boleh mengandung spasi."))
        }
        val withScheme = when {
            raw.startsWith("http://", ignoreCase = true) -> "http://" + raw.substring(7)
            raw.startsWith("https://", ignoreCase = true) -> "https://" + raw.substring(8)
            raw.contains("://") -> {
                return Result.failure(
                    IllegalArgumentException("Skema URL VPS tidak didukung. Gunakan https:// atau http://localhost.")
                )
            }
            else -> "https://$raw"
        }
        val withTrailingSlash = if (withScheme.endsWith("/")) withScheme else "$withScheme/"
        val parsed = withTrailingSlash.toHttpUrlOrNull()
            ?: return Result.failure(
                IllegalArgumentException("Format URL VPS tidak valid. Contoh: https://api.ixh-spensari.my.id/v1")
            )

        if (parsed.scheme == "http") {
            val host = parsed.host.lowercase()
            val isLoopback = host == "localhost" || host == "127.0.0.1" || host == "10.0.2.2"
            if (!isLoopback) {
                return Result.failure(
                    IllegalArgumentException("Demi keamanan token API, endpoint VPS jarak jauh wajib menggunakan HTTPS.")
                )
            }
        }
        return Result.success(parsed.toString())
    }

    fun mapNetworkErrorMessage(error: Throwable): String = when (error) {
        is IllegalArgumentException -> error.message?.takeIf { it.isNotBlank() }
            ?: "Konfigurasi endpoint VPS tidak valid."
        is UnknownHostException -> "Alamat server VPS tidak ditemukan. Periksa koneksi internet atau URL endpoint."
        is SocketTimeoutException -> "Koneksi ke server VPS habis waktu (timeout). Coba beberapa saat lagi."
        is ConnectException -> "Server VPS menolak atau belum merespons koneksi."
        is SSLException -> "Sertifikat SSL/HTTPS server VPS tidak valid atau tidak terpercaya."
        is JsonDataException, is JsonEncodingException, is EOFException ->
            "Respons dari server VPS bukan format JSON yang sesuai."
        else -> error.message?.takeIf { it.isNotBlank() }?.take(120)
            ?: "Gagal terhubung ke server VPS."
    }

    fun create(baseUrl: String): VpsApiService {
        val normalizedUrl = validateAndNormalizeVpsUrl(baseUrl).getOrThrow()

        return Retrofit.Builder()
            .baseUrl(normalizedUrl)
            .client(sharedClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(VpsApiService::class.java)
    }
}

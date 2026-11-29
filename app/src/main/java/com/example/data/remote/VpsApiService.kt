package com.example.data.remote

import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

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

    fun create(baseUrl: String): VpsApiService {
        val raw = baseUrl.trim()
        val normalizedUrl = raw.let {
            if (!it.startsWith("http://") && !it.startsWith("https://")) {
                "https://$it"
            } else {
                it
            }
        }.let {
            if (it.endsWith("/")) it else "$it/"
        }

        if (normalizedUrl.startsWith("http://")) {
            val host = normalizedUrl.removePrefix("http://").substringBefore("/").substringBefore(":").lowercase()
            val isLoopback = host == "localhost" || host == "127.0.0.1" || host == "10.0.2.2"
            require(isLoopback) {
                "Demi keamanan token API, endpoint VPS jarak jauh wajib menggunakan HTTPS."
            }
        }

        return Retrofit.Builder()
            .baseUrl(normalizedUrl)
            .client(sharedClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(VpsApiService::class.java)
    }
}

package com.example

import com.example.data.remote.VpsNetworkClient
import com.squareup.moshi.JsonDataException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

class VpsAndAuditStabilityTest {

    @Test
    fun validateAndNormalizeVpsUrlHandlesMalformedAndInsecureInputsGracefully() {
        assertTrue(VpsNetworkClient.validateAndNormalizeVpsUrl("").isFailure)
        assertTrue(VpsNetworkClient.validateAndNormalizeVpsUrl("   ").isFailure)
        assertTrue(VpsNetworkClient.validateAndNormalizeVpsUrl("https://api.example.com/path with spaces").isFailure)
        assertTrue(VpsNetworkClient.validateAndNormalizeVpsUrl("ftp://api.example.com").isFailure)
        assertTrue(VpsNetworkClient.validateAndNormalizeVpsUrl("http://remote-vps.example.com/v1").isFailure)

        val autoHttps = VpsNetworkClient.validateAndNormalizeVpsUrl("api.ixh-spensari.my.id/v1")
        assertTrue(autoHttps.isSuccess)
        assertEquals("https://api.ixh-spensari.my.id/v1/", autoHttps.getOrNull())

        val loopbackHttp = VpsNetworkClient.validateAndNormalizeVpsUrl("http://127.0.0.1:8080")
        assertTrue(loopbackHttp.isSuccess)
        assertEquals("http://127.0.0.1:8080/", loopbackHttp.getOrNull())
    }

    @Test
    fun mapNetworkErrorMessageReturnsFriendlyIndonesianMessages() {
        val unknownHostMsg = VpsNetworkClient.mapNetworkErrorMessage(UnknownHostException("bad.host"))
        assertTrue(unknownHostMsg.contains("tidak ditemukan", ignoreCase = true))

        val timeoutMsg = VpsNetworkClient.mapNetworkErrorMessage(SocketTimeoutException("timeout"))
        assertTrue(timeoutMsg.contains("timeout", ignoreCase = true))

        val connectMsg = VpsNetworkClient.mapNetworkErrorMessage(ConnectException("refused"))
        assertTrue(connectMsg.contains("menolak", ignoreCase = true))

        val sslMsg = VpsNetworkClient.mapNetworkErrorMessage(SSLException("handshake failed"))
        assertTrue(sslMsg.contains("SSL", ignoreCase = true))

        val jsonMsg = VpsNetworkClient.mapNetworkErrorMessage(JsonDataException("expected object"))
        assertTrue(jsonMsg.contains("JSON", ignoreCase = true))

        val blankFallback = VpsNetworkClient.mapNetworkErrorMessage(RuntimeException())
        assertTrue(blankFallback.isNotBlank())
    }
}

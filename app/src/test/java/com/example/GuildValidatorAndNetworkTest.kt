package com.example

import com.example.data.remote.BackendClientFactory
import com.example.data.remote.BackendErrorKind
import com.example.data.remote.NetworkErrorMapper
import com.example.domain.model.GuildValidationResult
import com.example.domain.validation.GuildInputValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

class GuildValidatorAndNetworkTest {

    @Test
    fun `validateGuildId accepts valid 8 to 12 digit numeric IDs`() {
        assertTrue(GuildInputValidator.validateGuildId("12345678") is GuildValidationResult.Valid)
        assertTrue(GuildInputValidator.validateGuildId("3048291045") is GuildValidationResult.Valid)
        assertTrue(GuildInputValidator.validateGuildId("123456789012") is GuildValidationResult.Valid)
    }

    @Test
    fun `validateGuildId rejects empty short long non-numeric and all-zero IDs`() {
        assertTrue(GuildInputValidator.validateGuildId("") is GuildValidationResult.Invalid)
        assertTrue(GuildInputValidator.validateGuildId("1234567") is GuildValidationResult.Invalid)
        assertTrue(GuildInputValidator.validateGuildId("1234567890123") is GuildValidationResult.Invalid)
        assertTrue(GuildInputValidator.validateGuildId("3048AB1045") is GuildValidationResult.Invalid)
        assertTrue(GuildInputValidator.validateGuildId("00000000") is GuildValidationResult.Invalid)
    }

    @Test
    fun `sanitizeDigitsOnly strips non-digits and caps at 12`() {
        assertEquals("3048291045", GuildInputValidator.sanitizeDigitsOnly("30-48AB291045"))
        assertEquals("123456789012", GuildInputValidator.sanitizeDigitsOnly("123456789012345"))
    }

    @Test
    fun `validateBackendUrl enforces https`() {
        assertNull(GuildInputValidator.validateBackendUrl("https://api.example.com"))
        assertNotNull(GuildInputValidator.validateBackendUrl("http://api.example.com"))
        assertNotNull(GuildInputValidator.validateBackendUrl(""))
        assertNotNull(GuildInputValidator.validateBackendUrl("not-a-url"))
    }

    @Test
    fun `BackendClientFactory rejects insecure http base URL`() {
        val factory = BackendClientFactory()
        val res = factory.createApi("http://insecure.example.com", "", 10)
        assertTrue(res.isFailure)
        val ok = factory.createApi("https://api.example.com", "token123", 10)
        assertTrue(ok.isSuccess)
    }

    @Test
    fun `NetworkErrorMapper maps timeout host and tls errors deterministically`() {
        val timeout = NetworkErrorMapper.fromThrowable(SocketTimeoutException("read timed out"), 10_000L)
        assertEquals(BackendErrorKind.TIMEOUT, timeout.kind)

        val host = NetworkErrorMapper.fromThrowable(UnknownHostException("unresolved"), 50L)
        assertEquals(BackendErrorKind.HOST_UNREACHABLE, host.kind)

        val ssl = NetworkErrorMapper.fromThrowable(SSLException("handshake failed"), 120L)
        assertEquals(BackendErrorKind.TLS_SECURITY_ERROR, ssl.kind)
    }
}

package com.example.data.remote

import com.squareup.moshi.JsonDataException
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

enum class BackendErrorKind {
    NETWORK_UNAVAILABLE,
    TIMEOUT,
    HOST_UNREACHABLE,
    TLS_SECURITY_ERROR,
    HTTP_ERROR,
    SERIALIZATION_ERROR,
    INVALID_CONFIGURATION,
    UNKNOWN
}

sealed interface ApiResult<out T> {
    data class Success<T>(
        val data: T,
        val httpCode: Int,
        val latencyMs: Long
    ) : ApiResult<T>

    data class Failure(
        val kind: BackendErrorKind,
        val httpCode: Int? = null,
        val latencyMs: Long = 0L,
        val userMessage: String,
        val technicalDetail: String
    ) : ApiResult<Nothing>
}

object NetworkErrorMapper {
    fun fromThrowable(throwable: Throwable, latencyMs: Long): ApiResult.Failure {
        return when (throwable) {
            is SocketTimeoutException -> ApiResult.Failure(
                kind = BackendErrorKind.TIMEOUT,
                latencyMs = latencyMs,
                userMessage = "Backend request timed out. Check endpoint latency or increase timeout in Settings.",
                technicalDetail = throwable.message ?: "SocketTimeoutException"
            )
            is UnknownHostException -> ApiResult.Failure(
                kind = BackendErrorKind.HOST_UNREACHABLE,
                latencyMs = latencyMs,
                userMessage = "Authorized backend host unreachable. Configure a reachable HTTPS endpoint in Settings.",
                technicalDetail = throwable.message ?: "UnknownHostException"
            )
            is ConnectException -> ApiResult.Failure(
                kind = BackendErrorKind.HOST_UNREACHABLE,
                latencyMs = latencyMs,
                userMessage = "Connection refused by backend server.",
                technicalDetail = throwable.message ?: "ConnectException"
            )
            is SSLException -> ApiResult.Failure(
                kind = BackendErrorKind.TLS_SECURITY_ERROR,
                latencyMs = latencyMs,
                userMessage = "TLS/SSL verification failed. Secure HTTPS certificate required.",
                technicalDetail = throwable.message ?: "SSLException"
            )
            is HttpException -> ApiResult.Failure(
                kind = BackendErrorKind.HTTP_ERROR,
                httpCode = throwable.code(),
                latencyMs = latencyMs,
                userMessage = "Backend returned HTTP ${throwable.code()}.",
                technicalDetail = throwable.message()
            )
            is JsonDataException -> ApiResult.Failure(
                kind = BackendErrorKind.SERIALIZATION_ERROR,
                latencyMs = latencyMs,
                userMessage = "Malformed JSON payload received from backend.",
                technicalDetail = throwable.message ?: "JsonDataException"
            )
            is IOException -> ApiResult.Failure(
                kind = BackendErrorKind.NETWORK_UNAVAILABLE,
                latencyMs = latencyMs,
                userMessage = "Network I/O failure during backend transmission.",
                technicalDetail = throwable.message ?: "IOException"
            )
            else -> ApiResult.Failure(
                kind = BackendErrorKind.UNKNOWN,
                latencyMs = latencyMs,
                userMessage = "Unexpected transmission error: ${throwable.localizedMessage ?: "unknown"}",
                technicalDetail = throwable::class.java.simpleName
            )
        }
    }
}

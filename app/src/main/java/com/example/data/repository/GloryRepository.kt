package com.example.data.repository

import android.os.SystemClock
import com.example.data.local.RequestHistoryDao
import com.example.data.local.RequestHistoryEntity
import com.example.data.remote.ApiResult
import com.example.data.remote.BackendClientFactory
import com.example.data.remote.BackendErrorKind
import com.example.data.remote.BackendHealthResponse
import com.example.data.remote.GlorySyncRequest
import com.example.data.remote.GlorySyncResponse
import com.example.data.remote.NetworkErrorMapper
import com.example.domain.model.AppSettings
import com.example.domain.model.RegionCountry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

class GloryRepository(
    private val clientFactory: BackendClientFactory,
    private val historyDao: RequestHistoryDao
) {
    val historyFlow: Flow<List<RequestHistoryEntity>> = historyDao.observeHistory()

    suspend fun checkHealth(
        settings: AppSettings,
        country: RegionCountry
    ): ApiResult<BackendHealthResponse> = withContext(Dispatchers.IO) {
        val apiResult = clientFactory.createApi(
            baseUrl = settings.backendBaseUrl,
            bearerToken = settings.bearerToken,
            timeoutSeconds = settings.timeoutSeconds
        )
        val api = apiResult.getOrElse { err ->
            return@withContext ApiResult.Failure(
                kind = BackendErrorKind.INVALID_CONFIGURATION,
                userMessage = err.message ?: "Invalid backend configuration.",
                technicalDetail = err::class.java.simpleName
            )
        }

        val startMs = SystemClock.elapsedRealtime()
        try {
            val response = api.checkHealth(country.code)
            val latency = (SystemClock.elapsedRealtime() - startMs).coerceAtLeast(1L)
            if (response.isSuccessful) {
                val body = response.body() ?: BackendHealthResponse(status = "OK", region = country.code)
                ApiResult.Success(data = body, httpCode = response.code(), latencyMs = latency)
            } else {
                ApiResult.Failure(
                    kind = BackendErrorKind.HTTP_ERROR,
                    httpCode = response.code(),
                    latencyMs = latency,
                    userMessage = "Health probe rejected with HTTP ${response.code()}.",
                    technicalDetail = response.message().ifBlank { "HTTP ${response.code()}" }
                )
            }
        } catch (t: Throwable) {
            val latency = (SystemClock.elapsedRealtime() - startMs).coerceAtLeast(1L)
            NetworkErrorMapper.fromThrowable(t, latency)
        }
    }

    suspend fun submitGuildSync(
        settings: AppSettings,
        guildId: String,
        country: RegionCountry,
        bdDirectActive: Boolean,
        overlayActive: Boolean
    ): ApiResult<GlorySyncResponse> = withContext(Dispatchers.IO) {
        val host = settings.backendBaseUrl.toHttpUrlOrNull()?.host ?: settings.backendBaseUrl
        val apiResult = clientFactory.createApi(
            baseUrl = settings.backendBaseUrl,
            bearerToken = settings.bearerToken,
            timeoutSeconds = settings.timeoutSeconds
        )
        val api = apiResult.getOrElse { err ->
            val msg = err.message ?: "Invalid backend URL configuration."
            historyDao.insert(
                RequestHistoryEntity(
                    guildId = guildId,
                    countryCode = country.code,
                    bdDirectActive = bdDirectActive,
                    overlayActive = overlayActive,
                    success = false,
                    httpStatusCode = null,
                    latencyMs = 0L,
                    endpointHost = host,
                    statusSummary = msg
                )
            )
            return@withContext ApiResult.Failure(
                kind = BackendErrorKind.INVALID_CONFIGURATION,
                userMessage = msg,
                technicalDetail = err::class.java.simpleName
            )
        }

        val payload = GlorySyncRequest(
            guildId = guildId,
            country = country.code,
            bdDirect = bdDirectActive,
            overlayMode = overlayActive,
            timestampUtc = System.currentTimeMillis() / 1000L
        )

        val startMs = SystemClock.elapsedRealtime()
        val result: ApiResult<GlorySyncResponse> = try {
            val response = api.submitGlorySync(payload)
            val latency = (SystemClock.elapsedRealtime() - startMs).coerceAtLeast(1L)
            if (response.isSuccessful) {
                val body = response.body() ?: GlorySyncResponse(
                    status = "ACKNOWLEDGED",
                    guildId = guildId,
                    routeNode = country.nodeLabel
                )
                ApiResult.Success(data = body, httpCode = response.code(), latencyMs = latency)
            } else {
                ApiResult.Failure(
                    kind = BackendErrorKind.HTTP_ERROR,
                    httpCode = response.code(),
                    latencyMs = latency,
                    userMessage = "Backend rejected request (HTTP ${response.code()}).",
                    technicalDetail = response.message().ifBlank { "HTTP ${response.code()}" }
                )
            }
        } catch (t: Throwable) {
            val latency = (SystemClock.elapsedRealtime() - startMs).coerceAtLeast(1L)
            NetworkErrorMapper.fromThrowable(t, latency)
        }

        when (result) {
            is ApiResult.Success -> {
                val summary = buildString {
                    append("HTTP ${result.httpCode} • ${result.data.status}")
                    result.data.gloryPoints?.let { append(" • Glory $it") }
                }
                historyDao.insert(
                    RequestHistoryEntity(
                        guildId = guildId,
                        countryCode = country.code,
                        bdDirectActive = bdDirectActive,
                        overlayActive = overlayActive,
                        success = true,
                        httpStatusCode = result.httpCode,
                        latencyMs = result.latencyMs,
                        endpointHost = host,
                        statusSummary = summary
                    )
                )
            }
            is ApiResult.Failure -> {
                historyDao.insert(
                    RequestHistoryEntity(
                        guildId = guildId,
                        countryCode = country.code,
                        bdDirectActive = bdDirectActive,
                        overlayActive = overlayActive,
                        success = false,
                        httpStatusCode = result.httpCode,
                        latencyMs = result.latencyMs,
                        endpointHost = host,
                        statusSummary = result.userMessage
                    )
                )
            }
        }

        result
    }

    suspend fun deleteHistoryEntry(id: Long) {
        historyDao.deleteById(id)
    }

    suspend fun clearHistory() {
        historyDao.clearAll()
    }
}

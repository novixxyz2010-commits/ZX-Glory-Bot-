package com.example.data.remote

import com.example.domain.validation.GuildInputValidator
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.ConnectionSpec
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

class BackendClientFactory {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    fun createApi(
        baseUrl: String,
        bearerToken: String,
        timeoutSeconds: Int
    ): Result<GloryBackendApi> {
        val validationError = GuildInputValidator.validateBackendUrl(baseUrl)
        if (validationError != null) {
            return Result.failure(IllegalArgumentException(validationError))
        }

        val normalizedUrl = GuildInputValidator.normalizeBaseUrl(baseUrl)
        val safeTimeout = timeoutSeconds.toLong().coerceIn(5L, 60L)

        val authAndHeaderInterceptor = Interceptor { chain ->
            val builder = chain.request().newBuilder()
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .header("X-Client-App", "ZX-GLORY-OB56")
            if (bearerToken.isNotBlank()) {
                builder.header("Authorization", "Bearer ${bearerToken.trim()}")
            }
            chain.proceed(builder.build())
        }

        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
            redactHeader("Authorization")
        }

        val client = OkHttpClient.Builder()
            .connectionSpecs(listOf(ConnectionSpec.MODERN_TLS, ConnectionSpec.COMPATIBLE_TLS))
            .connectTimeout(safeTimeout, TimeUnit.SECONDS)
            .readTimeout(safeTimeout, TimeUnit.SECONDS)
            .writeTimeout(safeTimeout, TimeUnit.SECONDS)
            .callTimeout(safeTimeout + 5L, TimeUnit.SECONDS)
            .retryOnConnectionFailure(false)
            .addInterceptor(authAndHeaderInterceptor)
            .addInterceptor(loggingInterceptor)
            .build()

        return runCatching {
            Retrofit.Builder()
                .baseUrl(normalizedUrl)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(GloryBackendApi::class.java)
        }
    }
}

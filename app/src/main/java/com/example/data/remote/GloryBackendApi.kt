package com.example.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface GloryBackendApi {
    @GET("v1/health")
    suspend fun checkHealth(
        @Query("country") country: String
    ): Response<BackendHealthResponse>

    @POST("v1/guild/glory-sync")
    suspend fun submitGlorySync(
        @Body request: GlorySyncRequest
    ): Response<GlorySyncResponse>
}

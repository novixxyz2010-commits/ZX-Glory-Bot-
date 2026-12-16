package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GlorySyncRequest(
    @Json(name = "guild_id") val guildId: String,
    @Json(name = "country") val country: String,
    @Json(name = "bd_direct") val bdDirect: Boolean,
    @Json(name = "overlay_mode") val overlayMode: Boolean,
    @Json(name = "client_build") val clientBuild: String = "ZX_GLORY_OB56",
    @Json(name = "timestamp_utc") val timestampUtc: Long
)

@JsonClass(generateAdapter = true)
data class GlorySyncResponse(
    @Json(name = "status") val status: String,
    @Json(name = "request_id") val requestId: String? = null,
    @Json(name = "guild_id") val guildId: String? = null,
    @Json(name = "guild_name") val guildName: String? = null,
    @Json(name = "glory_points") val gloryPoints: Long? = null,
    @Json(name = "member_count") val memberCount: Int? = null,
    @Json(name = "route_node") val routeNode: String? = null,
    @Json(name = "message") val message: String? = null
)

@JsonClass(generateAdapter = true)
data class BackendHealthResponse(
    @Json(name = "status") val status: String,
    @Json(name = "region") val region: String? = null,
    @Json(name = "bd_direct_available") val bdDirectAvailable: Boolean = false,
    @Json(name = "api_version") val apiVersion: String? = null
)

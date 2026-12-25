package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GraphErrorEnvelope(
    val error: GraphError?
)

@JsonClass(generateAdapter = true)
data class GraphError(
    val message: String? = null,
    val type: String? = null,
    val code: Int? = null,
    @Json(name = "error_subcode") val errorSubcode: Int? = null
)

@JsonClass(generateAdapter = true)
data class AccountsResponse(
    val data: List<MetaPageDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class MetaPageDto(
    val id: String,
    val name: String,
    val category: String? = null,
    @Json(name = "access_token") val accessToken: String? = null,
    @Json(name = "followers_count") val followersCount: Long? = null,
    @Json(name = "fan_count") val fanCount: Long? = null,
    val picture: MetaPictureEnvelope? = null
)

@JsonClass(generateAdapter = true)
data class MetaPictureEnvelope(
    val data: MetaPictureData? = null
)

@JsonClass(generateAdapter = true)
data class MetaPictureData(
    val url: String? = null
)

@JsonClass(generateAdapter = true)
data class InsightsResponse(
    val data: List<InsightMetricDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class InsightMetricDto(
    val name: String,
    val period: String? = null,
    val values: List<InsightValueDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class InsightValueDto(
    val value: Any? = null,
    @Json(name = "end_time") val endTime: String? = null
)

@JsonClass(generateAdapter = true)
data class ReelsResponse(
    val data: List<MetaReelDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class MetaReelDto(
    val id: String,
    val description: String? = null,
    @Json(name = "created_time") val createdTime: String? = null,
    val length: Double? = null,
    val views: Long? = null,
    val picture: String? = null,
    val likes: SummaryEnvelope? = null,
    val comments: SummaryEnvelope? = null
)

@JsonClass(generateAdapter = true)
data class SummaryEnvelope(
    val summary: SummaryCount? = null
)

@JsonClass(generateAdapter = true)
data class SummaryCount(
    @Json(name = "total_count") val totalCount: Long? = null
)

/**
 * Official Meta Graph API v21.0 interface.
 * Uses only documented endpoints & permitted creator Page insights.
 * Never performs scraping or stores Facebook passwords.
 */
interface MetaGraphApi {

    @GET("v21.0/me/accounts")
    suspend fun getManagedPages(
        @Query("fields") fields: String = "id,name,category,access_token,followers_count,fan_count,picture{url}",
        @Query("access_token") userAccessToken: String
    ): Response<AccountsResponse>

    @GET("v21.0/{pageId}/insights")
    suspend fun getPageInsights(
        @Path("pageId") pageId: String,
        @Query("metric") metric: String,
        @Query("period") period: String = "day",
        @Query("since") sinceUnix: Long? = null,
        @Query("until") untilUnix: Long? = null,
        @Query("access_token") pageAccessToken: String
    ): Response<InsightsResponse>

    @GET("v21.0/{pageId}/video_reels")
    suspend fun getPageReels(
        @Path("pageId") pageId: String,
        @Query("fields") fields: String = "id,description,created_time,length,views,picture,likes.summary(true),comments.summary(true)",
        @Query("limit") limit: Int = 25,
        @Query("access_token") pageAccessToken: String
    ): Response<ReelsResponse>

    companion object {
        private const val BASE_URL = "https://graph.facebook.com/"

        fun create(): MetaGraphApi {
            // Note: Deliberately omit HTTP body logging interceptor so OAuth tokens never leak to logcat.
            val client = OkHttpClient.Builder()
                .connectTimeout(20, TimeUnit.SECONDS)
                .readTimeout(25, TimeUnit.SECONDS)
                .build()

            val moshi = Moshi.Builder()
                .addLast(KotlinJsonAdapterFactory())
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(MetaGraphApi::class.java)
        }

        fun friendlyErrorMessage(response: Response<*>): String {
            val raw = try {
                response.errorBody()?.string()
            } catch (_: Exception) {
                null
            }
            if (!raw.isNullOrBlank()) {
                try {
                    val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
                    val parsed = moshi.adapter(GraphErrorEnvelope::class.java).fromJson(raw)?.error
                    if (parsed != null) {
                        return when (parsed.code) {
                            190 -> "Session expired. Please reconnect your Facebook account."
                            10, 200 -> "Missing Meta API permission (pages_read_engagement / read_insights). Reconnect and approve required permissions."
                            4, 17, 32 -> "Meta API rate limit reached. Please wait a few minutes and refresh."
                            else -> parsed.message ?: "Meta API error (${parsed.code})."
                        }
                    }
                } catch (_: Exception) {
                    // Fall back to HTTP code
                }
            }
            return "Meta API request failed (HTTP ${response.code()}). Check permissions and network connectivity."
        }
    }
}

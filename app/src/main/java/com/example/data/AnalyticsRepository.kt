package com.example.data

import android.content.Context
import com.example.core.AlertNotifier
import com.example.core.Formatters
import com.example.core.SecureTokenStore
import com.example.data.local.AnalyticsDao
import com.example.data.local.AppDatabase
import com.example.data.local.AudienceCountryEntity
import com.example.data.local.ConnectedPageEntity
import com.example.data.local.DailyInsightEntity
import com.example.data.local.MonetizationProduct
import com.example.data.local.PerformanceAlertEntity
import com.example.data.local.RecordSource
import com.example.data.local.ReelMetricEntity
import com.example.data.preferences.PreferencesRepository
import com.example.data.remote.MetaGraphApi
import com.example.data.remote.MetaOAuthManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

sealed class SyncResult {
    data class Success(val message: String, val pageCount: Int = 0) : SyncResult()
    data class Error(val message: String) : SyncResult()
}

class AnalyticsRepository(private val context: Context) {

    private val db = AppDatabase.getInstance(context)
    val dao: AnalyticsDao = db.analyticsDao()
    val prefs = PreferencesRepository(context)
    val tokenStore = SecureTokenStore(context)
    val oauthManager = MetaOAuthManager(tokenStore)
    private val metaApi = MetaGraphApi.create()

    val connectedPagesFlow: Flow<List<ConnectedPageEntity>> = dao.observeConnectedPages()
    val alertsFlow: Flow<List<PerformanceAlertEntity>> = dao.observeAlerts()

    fun observeDailyInsights(pageId: String): Flow<List<DailyInsightEntity>> =
        dao.observeDailyInsights(pageId)

    fun observeReels(pageId: String): Flow<List<ReelMetricEntity>> =
        dao.observeReels(pageId)

    fun observeAudienceCountries(pageId: String): Flow<List<AudienceCountryEntity>> =
        dao.observeAudienceCountries(pageId)

    suspend fun syncManagedPages(alertsEnabled: Boolean): SyncResult = withContext(Dispatchers.IO) {
        val userToken = tokenStore.getUserAccessToken()
            ?: return@withContext SyncResult.Error("No Facebook account connected. Tap Connect Facebook to sign in via Meta OAuth.")

        try {
            val response = metaApi.getManagedPages(userAccessToken = userToken)
            if (!response.isSuccessful) {
                return@withContext SyncResult.Error(MetaGraphApi.friendlyErrorMessage(response))
            }

            val dtoList = response.body()?.data.orEmpty()
            if (dtoList.isEmpty()) {
                return@withContext SyncResult.Error("No eligible Facebook Pages were returned for this account. Ensure you manage a Page and granted pages_show_list permission.")
            }

            val now = System.currentTimeMillis()
            val entities = dtoList.map { dto ->
                if (!dto.accessToken.isNullOrBlank()) {
                    tokenStore.savePageAccessToken(dto.id, dto.accessToken)
                }
                ConnectedPageEntity(
                    pageId = dto.id,
                    pageName = dto.name,
                    category = dto.category ?: "Creator Page",
                    avatarUrl = dto.picture?.data?.url,
                    followerCount = dto.followersCount ?: dto.fanCount ?: 0L,
                    fanCount = dto.fanCount ?: 0L,
                    lastSyncedMillis = now,
                    hasInsightsPermission = true
                )
            }
            dao.upsertPages(entities)
            prefs.setDemoMode(false)
            prefs.setSelectedPageId(entities.first().pageId)

            val alert = PerformanceAlertEntity(
                title = "Facebook Pages synced",
                body = "Connected ${entities.size} eligible Page(s) via official Meta Graph API.",
                severity = "INFO"
            )
            dao.insertAlert(alert)
            if (alertsEnabled) {
                AlertNotifier.notifyPerformanceAlert(context, 1001, alert.title, alert.body)
            }

            // Pull initial insights for the first page
            syncPageInsights(entities.first().pageId, alertsEnabled)
            SyncResult.Success("Connected ${entities.size} Facebook Page(s)", entities.size)
        } catch (e: Exception) {
            SyncResult.Error("Network error while contacting Meta Graph API: ${e.localizedMessage ?: "check connection"}")
        }
    }

    suspend fun syncPageInsights(pageId: String, alertsEnabled: Boolean): SyncResult = withContext(Dispatchers.IO) {
        val pageToken = tokenStore.getPageAccessToken(pageId)
            ?: return@withContext SyncResult.Error("Page access token missing. Please reconnect your Facebook account.")

        try {
            val nowSec = System.currentTimeMillis() / 1000L
            val sinceSec = nowSec - (28L * 86400L)

            // Only query documented v21.0 Page Insight metrics
            val metricsResp = metaApi.getPageInsights(
                pageId = pageId,
                metric = "page_media_view,page_impressions_unique,page_post_engagements,page_daily_follows_unique,page_daily_unfollows_unique",
                period = "day",
                sinceUnix = sinceSec,
                untilUnix = nowSec,
                pageAccessToken = pageToken
            )

            val dayMap = mutableMapOf<String, MutableDayBucket>()
            var insightWarning: String? = null

            if (metricsResp.isSuccessful) {
                val metrics = metricsResp.body()?.data.orEmpty()
                metrics.forEach { m ->
                    m.values.forEach { v ->
                        val dateKey = v.endTime?.take(10) ?: return@forEach
                        val num = (v.value as? Number)?.toLong() ?: 0L
                        val bucket = dayMap.getOrPut(dateKey) { MutableDayBucket() }
                        when (m.name) {
                            "page_media_view" -> bucket.views = num
                            "page_impressions_unique" -> bucket.reach = num
                            "page_post_engagements" -> bucket.engagement = num
                            "page_daily_follows_unique" -> bucket.newFollowers = num
                            "page_daily_unfollows_unique" -> bucket.lostFollowers = num
                        }
                    }
                }
                if (dayMap.isNotEmpty()) {
                    dao.clearInsightsForPageBySource(pageId, RecordSource.META_API)
                    val entries = dayMap.entries.sortedBy { it.key }.map { (dateKey, b) ->
                        DailyInsightEntity(
                            pageId = pageId,
                            dateKey = dateKey,
                            source = RecordSource.META_API,
                            views = b.views,
                            reach = b.reach,
                            engagement = b.engagement,
                            reelsViews = 0L, // Provided at reel level or via manual entry
                            newFollowers = b.newFollowers,
                            lostFollowers = b.lostFollowers,
                            totalFollowers = 0L,
                            earningsUsd = 0.0, // Monetization payouts are only logged if API grants revenue scope or entered manually
                            monetizationProduct = MonetizationProduct.IN_STREAM_ADS,
                            note = "Synced from Meta Graph API"
                        )
                    }
                    dao.insertDailyInsights(entries)
                }
            } else {
                insightWarning = MetaGraphApi.friendlyErrorMessage(metricsResp)
            }

            // Sync Reels where permitted
            val reelsResp = metaApi.getPageReels(pageId = pageId, pageAccessToken = pageToken)
            if (reelsResp.isSuccessful) {
                val reels = reelsResp.body()?.data.orEmpty().map { dto ->
                    ReelMetricEntity(
                        reelId = dto.id,
                        pageId = pageId,
                        title = dto.description?.take(80)?.ifBlank { "Untitled Reel" } ?: "Untitled Reel",
                        publishedDate = dto.createdTime?.take(10) ?: Formatters.dateKeyDaysAgo(0),
                        thumbnailUrl = dto.picture,
                        views = dto.views ?: 0L,
                        reach = dto.views ?: 0L,
                        likes = dto.likes?.summary?.totalCount ?: 0L,
                        comments = dto.comments?.summary?.totalCount ?: 0L,
                        shares = 0L,
                        durationSec = (dto.length ?: 0.0).toInt(),
                        source = RecordSource.META_API
                    )
                }
                dao.clearApiReelsForPage(pageId)
                if (reels.isNotEmpty()) {
                    dao.upsertReels(reels)
                }
            }

            if (insightWarning != null) {
                return@withContext SyncResult.Error(insightWarning)
            }

            val msg = "Synced ${dayMap.size} daily insight record(s) from Meta API."
            if (alertsEnabled) {
                AlertNotifier.notifyPerformanceAlert(context, 1002, "Page insights updated", msg)
            }
            SyncResult.Success(msg)
        } catch (e: Exception) {
            SyncResult.Error("Sync failed: ${e.localizedMessage ?: "network error"}")
        }
    }

    suspend fun disconnectPage(pageId: String) = withContext(Dispatchers.IO) {
        tokenStore.removePageAccessToken(pageId)
        dao.clearInsightsForPageBySource(pageId, RecordSource.META_API)
        dao.clearApiReelsForPage(pageId)
        dao.deletePage(pageId)
    }

    suspend fun disconnectAll() = withContext(Dispatchers.IO) {
        tokenStore.clearAll()
        dao.observeConnectedPages()
    }

    suspend fun saveManualDailyEntry(
        pageId: String,
        dateKey: String,
        views: Long,
        reach: Long,
        engagement: Long,
        reelsViews: Long,
        newFollowers: Long,
        lostFollowers: Long,
        totalFollowers: Long,
        earningsUsd: Double,
        monetizationProduct: String,
        note: String
    ) = withContext(Dispatchers.IO) {
        val targetPage = pageId.ifBlank { "manual_local_page" }
        dao.insertDailyInsight(
            DailyInsightEntity(
                pageId = targetPage,
                dateKey = dateKey,
                source = RecordSource.MANUAL,
                views = views,
                reach = reach,
                engagement = engagement,
                reelsViews = reelsViews,
                newFollowers = newFollowers,
                lostFollowers = lostFollowers,
                totalFollowers = totalFollowers,
                earningsUsd = earningsUsd,
                monetizationProduct = monetizationProduct,
                note = note.ifBlank { "Manually entered" }
            )
        )
        dao.insertAlert(
            PerformanceAlertEntity(
                title = "Manual entry saved",
                body = "Logged $dateKey metrics locally (${Formatters.compactNumber(views)} views).",
                severity = "INFO"
            )
        )
    }

    suspend fun saveManualReel(
        pageId: String,
        title: String,
        publishedDate: String,
        views: Long,
        reach: Long,
        likes: Long,
        comments: Long,
        shares: Long,
        durationSec: Int
    ) = withContext(Dispatchers.IO) {
        val targetPage = pageId.ifBlank { "manual_local_page" }
        dao.upsertReel(
            ReelMetricEntity(
                reelId = "manual_${System.currentTimeMillis()}",
                pageId = targetPage,
                title = title,
                publishedDate = publishedDate,
                thumbnailUrl = null,
                views = views,
                reach = reach,
                likes = likes,
                comments = comments,
                shares = shares,
                durationSec = durationSec,
                source = RecordSource.MANUAL
            )
        )
    }

    suspend fun saveManualCountry(
        pageId: String,
        countryCode: String,
        countryName: String,
        views: Long
    ) = withContext(Dispatchers.IO) {
        val targetPage = pageId.ifBlank { "manual_local_page" }
        dao.upsertAudienceCountries(
            listOf(
                AudienceCountryEntity(
                    pageId = targetPage,
                    countryCode = countryCode,
                    countryName = countryName,
                    views = views,
                    source = RecordSource.MANUAL
                )
            )
        )
    }

    suspend fun deleteManualInsight(id: Long) = withContext(Dispatchers.IO) {
        dao.deleteDailyInsightById(id)
    }

    suspend fun deleteReel(reelId: String) = withContext(Dispatchers.IO) {
        dao.deleteReelById(reelId)
    }

    suspend fun deleteAudienceEntry(id: Long) = withContext(Dispatchers.IO) {
        dao.deleteAudienceById(id)
    }

    suspend fun markAllAlertsRead() = withContext(Dispatchers.IO) {
        dao.markAllAlertsRead()
    }

    suspend fun clearAlerts() = withContext(Dispatchers.IO) {
        dao.clearAlerts()
    }

    private data class MutableDayBucket(
        var views: Long = 0,
        var reach: Long = 0,
        var engagement: Long = 0,
        var newFollowers: Long = 0,
        var lostFollowers: Long = 0
    )
}

package com.example.data

import com.example.core.Formatters
import com.example.data.local.AudienceCountryEntity
import com.example.data.local.ConnectedPageEntity
import com.example.data.local.DailyInsightEntity
import com.example.data.local.MonetizationProduct
import com.example.data.local.PerformanceAlertEntity
import com.example.data.local.RecordSource
import com.example.data.local.ReelMetricEntity
import kotlin.math.sin

/**
 * Clearly labelled Demo Mode sample dataset.
 * Never presented as real Facebook API metrics; every screen displays a DEMO DATA badge
 * and prominent banner whenever Demo Mode is active.
 */
object DemoDataProvider {

    const val DEMO_PAGE_ID = "demo_creator_studio"

    val demoPages = listOf(
        ConnectedPageEntity(
            pageId = DEMO_PAGE_ID,
            pageName = "Creator Lab Studio (Demo)",
            category = "Digital Creator",
            avatarUrl = null,
            followerCount = 184_320L,
            fanCount = 179_850L,
            lastSyncedMillis = System.currentTimeMillis(),
            hasInsightsPermission = true
        ),
        ConnectedPageEntity(
            pageId = "demo_tech_reels",
            pageName = "Daily Tech Reels (Demo)",
            category = "Video Creator",
            avatarUrl = null,
            followerCount = 62_480L,
            fanCount = 61_010L,
            lastSyncedMillis = System.currentTimeMillis(),
            hasInsightsPermission = true
        )
    )

    fun buildDailyInsights(pageId: String = DEMO_PAGE_ID): List<DailyInsightEntity> {
        val scale = if (pageId == DEMO_PAGE_ID) 1.0 else 0.42
        val baseFollowers = if (pageId == DEMO_PAGE_ID) 171_000L else 56_800L
        var runningFollowers = baseFollowers
        val list = mutableListOf<DailyInsightEntity>()

        for (daysAgo in 89 downTo 0) {
            val idx = 89 - daysAgo
            val wave = 1.0 + 0.28 * sin(idx * 0.24) + 0.16 * sin(idx * 0.65)
            val weekendBoost = if (idx % 7 == 5 || idx % 7 == 6) 1.22 else 1.0
            val growthTrend = 1.0 + (idx / 90.0) * 0.34
            val factor = scale * wave * weekendBoost * growthTrend

            val views = (148_000 * factor).toLong().coerceAtLeast(18_000L)
            val reelsViews = (views * 0.78).toLong()
            val reach = (views * 0.56).toLong()
            val engagement = (reach * 0.084).toLong()
            val newFollowers = (142 * factor).toLong().coerceAtLeast(24L)
            val lostFollowers = (16 * wave * scale).toLong().coerceAtLeast(3L)
            runningFollowers += (newFollowers - lostFollowers)

            val dateKey = Formatters.dateKeyDaysAgo(daysAgo)

            // Distribute revenue across monetization products so Earnings breakdown is rich & realistic
            val reelsAdsUsd = 46.5 * factor
            val inStreamUsd = 28.0 * factor
            val starsUsd = 11.4 * factor
            val subsUsd = 19.2 * factor
            val bonusUsd = if (idx % 3 == 0) 14.5 * factor else 6.0 * factor

            list.add(
                DailyInsightEntity(
                    id = -(idx * 10L + 1L),
                    pageId = pageId,
                    dateKey = dateKey,
                    source = RecordSource.DEMO,
                    views = views,
                    reach = reach,
                    engagement = engagement,
                    reelsViews = reelsViews,
                    newFollowers = newFollowers,
                    lostFollowers = lostFollowers,
                    totalFollowers = runningFollowers,
                    earningsUsd = reelsAdsUsd,
                    monetizationProduct = MonetizationProduct.ADS_ON_REELS,
                    note = "Sample data"
                )
            )
            list.add(
                DailyInsightEntity(
                    id = -(idx * 10L + 2L),
                    pageId = pageId,
                    dateKey = dateKey,
                    source = RecordSource.DEMO,
                    views = 0,
                    reach = 0,
                    engagement = 0,
                    reelsViews = 0,
                    newFollowers = 0,
                    lostFollowers = 0,
                    totalFollowers = runningFollowers,
                    earningsUsd = inStreamUsd,
                    monetizationProduct = MonetizationProduct.IN_STREAM_ADS,
                    note = "Sample data"
                )
            )
            list.add(
                DailyInsightEntity(
                    id = -(idx * 10L + 3L),
                    pageId = pageId,
                    dateKey = dateKey,
                    source = RecordSource.DEMO,
                    views = 0,
                    reach = 0,
                    engagement = 0,
                    reelsViews = 0,
                    newFollowers = 0,
                    lostFollowers = 0,
                    totalFollowers = runningFollowers,
                    earningsUsd = starsUsd,
                    monetizationProduct = MonetizationProduct.STARS,
                    note = "Sample data"
                )
            )
            list.add(
                DailyInsightEntity(
                    id = -(idx * 10L + 4L),
                    pageId = pageId,
                    dateKey = dateKey,
                    source = RecordSource.DEMO,
                    views = 0,
                    reach = 0,
                    engagement = 0,
                    reelsViews = 0,
                    newFollowers = 0,
                    lostFollowers = 0,
                    totalFollowers = runningFollowers,
                    earningsUsd = subsUsd,
                    monetizationProduct = MonetizationProduct.SUBSCRIPTIONS,
                    note = "Sample data"
                )
            )
            list.add(
                DailyInsightEntity(
                    id = -(idx * 10L + 5L),
                    pageId = pageId,
                    dateKey = dateKey,
                    source = RecordSource.DEMO,
                    views = 0,
                    reach = 0,
                    engagement = 0,
                    reelsViews = 0,
                    newFollowers = 0,
                    lostFollowers = 0,
                    totalFollowers = runningFollowers,
                    earningsUsd = bonusUsd,
                    monetizationProduct = MonetizationProduct.PERFORMANCE_BONUS,
                    note = "Sample data"
                )
            )
        }
        return list
    }

    fun buildReels(pageId: String = DEMO_PAGE_ID): List<ReelMetricEntity> {
        val mult = if (pageId == DEMO_PAGE_ID) 1.0 else 0.45
        return listOf(
            ReelMetricEntity(
                reelId = "${pageId}_r1",
                pageId = pageId,
                title = "5 Lighting Tricks That Doubled My Reels Retention",
                publishedDate = Formatters.dateKeyDaysAgo(3),
                thumbnailUrl = null,
                views = (2_840_500 * mult).toLong(),
                reach = (1_420_000 * mult).toLong(),
                likes = (148_200 * mult).toLong(),
                comments = (6_420 * mult).toLong(),
                shares = (21_840 * mult).toLong(),
                durationSec = 42,
                source = RecordSource.DEMO
            ),
            ReelMetricEntity(
                reelId = "${pageId}_r2",
                pageId = pageId,
                title = "How I Edit Vertical Stories in Under 10 Minutes",
                publishedDate = Formatters.dateKeyDaysAgo(7),
                thumbnailUrl = null,
                views = (1_920_300 * mult).toLong(),
                reach = (980_400 * mult).toLong(),
                likes = (96_500 * mult).toLong(),
                comments = (4_120 * mult).toLong(),
                shares = (14_300 * mult).toLong(),
                durationSec = 55,
                source = RecordSource.DEMO
            ),
            ReelMetricEntity(
                reelId = "${pageId}_r3",
                pageId = pageId,
                title = "Camera Settings Breakdown for Moody Desk B-Roll",
                publishedDate = Formatters.dateKeyDaysAgo(12),
                thumbnailUrl = null,
                views = (1_485_100 * mult).toLong(),
                reach = (735_000 * mult).toLong(),
                likes = (68_900 * mult).toLong(),
                comments = (2_840 * mult).toLong(),
                shares = (9_720 * mult).toLong(),
                durationSec = 38,
                source = RecordSource.DEMO
            ),
            ReelMetricEntity(
                reelId = "${pageId}_r4",
                pageId = pageId,
                title = "RPM Explained Simply for New Facebook Creators",
                publishedDate = Formatters.dateKeyDaysAgo(18),
                thumbnailUrl = null,
                views = (1_120_800 * mult).toLong(),
                reach = (605_000 * mult).toLong(),
                likes = (59_100 * mult).toLong(),
                comments = (3_960 * mult).toLong(),
                shares = (12_400 * mult).toLong(),
                durationSec = 61,
                source = RecordSource.DEMO
            ),
            ReelMetricEntity(
                reelId = "${pageId}_r5",
                pageId = pageId,
                title = "Audio Upgrade Comparison: Budget vs Studio Mic",
                publishedDate = Formatters.dateKeyDaysAgo(24),
                thumbnailUrl = null,
                views = (842_400 * mult).toLong(),
                reach = (428_200 * mult).toLong(),
                likes = (38_200 * mult).toLong(),
                comments = (1_510 * mult).toLong(),
                shares = (4_950 * mult).toLong(),
                durationSec = 47,
                source = RecordSource.DEMO
            )
        )
    }

    fun buildCountries(pageId: String = DEMO_PAGE_ID): List<AudienceCountryEntity> {
        val mult = if (pageId == DEMO_PAGE_ID) 1.0 else 0.45
        return listOf(
            AudienceCountryEntity(1, pageId, "US", "United States", (4_620_000 * mult).toLong(), RecordSource.DEMO),
            AudienceCountryEntity(2, pageId, "IN", "India", (3_940_000 * mult).toLong(), RecordSource.DEMO),
            AudienceCountryEntity(3, pageId, "GB", "United Kingdom", (1_780_000 * mult).toLong(), RecordSource.DEMO),
            AudienceCountryEntity(4, pageId, "CA", "Canada", (1_150_000 * mult).toLong(), RecordSource.DEMO),
            AudienceCountryEntity(5, pageId, "OTHER", "Other Countries", (2_445_441 * mult).toLong(), RecordSource.DEMO)
        )
    }

    val demoAlerts = listOf(
        PerformanceAlertEntity(
            id = -1,
            title = "Reels views surged +24% this week",
            body = "Sample alert: '5 Lighting Tricks' passed 2.8M views with a 12.4% engagement rate.",
            severity = "GROWTH",
            createdAt = System.currentTimeMillis() - 3_600_000L * 2
        ),
        PerformanceAlertEntity(
            id = -2,
            title = "Peak posting window detected",
            body = "Sample alert: Followers show highest activity around 8:00 PM on Fridays.",
            severity = "INFO",
            createdAt = System.currentTimeMillis() - 3_600_000L * 18
        ),
        PerformanceAlertEntity(
            id = -3,
            title = "USA RPM trending higher",
            body = "Sample alert: High-tier audience share lifted estimated blended RPM by +8.1%.",
            severity = "GROWTH",
            createdAt = System.currentTimeMillis() - 3_600_000L * 36
        )
    )
}

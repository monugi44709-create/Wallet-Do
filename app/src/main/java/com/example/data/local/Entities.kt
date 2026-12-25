package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

object RecordSource {
    const val META_API = "META_API"
    const val MANUAL = "MANUAL"
    const val DEMO = "DEMO"
}

object MonetizationProduct {
    const val IN_STREAM_ADS = "In-Stream Ads"
    const val ADS_ON_REELS = "Ads on Reels"
    const val STARS = "Stars"
    const val SUBSCRIPTIONS = "Subscriptions"
    const val PERFORMANCE_BONUS = "Performance Bonus"

    val all = listOf(
        IN_STREAM_ADS,
        ADS_ON_REELS,
        STARS,
        SUBSCRIPTIONS,
        PERFORMANCE_BONUS
    )
}

@Entity(tableName = "connected_pages")
data class ConnectedPageEntity(
    @PrimaryKey val pageId: String,
    val pageName: String,
    val category: String,
    val avatarUrl: String?,
    val followerCount: Long,
    val fanCount: Long,
    val lastSyncedMillis: Long,
    val hasInsightsPermission: Boolean = true,
    val lastError: String? = null
)

@Entity(tableName = "daily_insights")
data class DailyInsightEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pageId: String,
    val dateKey: String, // yyyy-MM-dd
    val source: String,  // META_API or MANUAL
    val views: Long,
    val reach: Long,
    val engagement: Long,
    val reelsViews: Long,
    val newFollowers: Long,
    val lostFollowers: Long,
    val totalFollowers: Long,
    val earningsUsd: Double,
    val monetizationProduct: String = MonetizationProduct.ADS_ON_REELS,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reel_metrics")
data class ReelMetricEntity(
    @PrimaryKey val reelId: String,
    val pageId: String,
    val title: String,
    val publishedDate: String,
    val thumbnailUrl: String?,
    val views: Long,
    val reach: Long,
    val likes: Long,
    val comments: Long,
    val shares: Long,
    val durationSec: Int,
    val source: String
)

@Entity(tableName = "audience_countries")
data class AudienceCountryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pageId: String,
    val countryCode: String,
    val countryName: String,
    val views: Long,
    val source: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "performance_alerts")
data class PerformanceAlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String,
    val severity: String, // INFO, GROWTH, WARNING
    val createdAt: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

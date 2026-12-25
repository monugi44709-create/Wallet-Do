package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AnalyticsDao {

    // Pages
    @Query("SELECT * FROM connected_pages ORDER BY lastSyncedMillis DESC")
    fun observeConnectedPages(): Flow<List<ConnectedPageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPages(pages: List<ConnectedPageEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPage(page: ConnectedPageEntity)

    @Query("DELETE FROM connected_pages WHERE pageId = :pageId")
    suspend fun deletePage(pageId: String)

    // Daily Insights
    @Query("SELECT * FROM daily_insights WHERE (:pageId = '' OR pageId = :pageId) ORDER BY dateKey ASC, id ASC")
    fun observeDailyInsights(pageId: String): Flow<List<DailyInsightEntity>>

    @Query("SELECT * FROM daily_insights WHERE source = 'MANUAL' ORDER BY dateKey DESC, createdAt DESC")
    fun observeManualInsights(): Flow<List<DailyInsightEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyInsight(entry: DailyInsightEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyInsights(entries: List<DailyInsightEntity>)

    @Query("DELETE FROM daily_insights WHERE id = :id")
    suspend fun deleteDailyInsightById(id: Long)

    @Query("DELETE FROM daily_insights WHERE pageId = :pageId AND source = :source")
    suspend fun clearInsightsForPageBySource(pageId: String, source: String)

    // Reels
    @Query("SELECT * FROM reel_metrics WHERE (:pageId = '' OR pageId = :pageId) ORDER BY views DESC")
    fun observeReels(pageId: String): Flow<List<ReelMetricEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReels(reels: List<ReelMetricEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReel(reel: ReelMetricEntity)

    @Query("DELETE FROM reel_metrics WHERE reelId = :reelId")
    suspend fun deleteReelById(reelId: String)

    @Query("DELETE FROM reel_metrics WHERE pageId = :pageId AND source = 'META_API'")
    suspend fun clearApiReelsForPage(pageId: String)

    // Audience Countries
    @Query("SELECT * FROM audience_countries WHERE (:pageId = '' OR pageId = :pageId) ORDER BY views DESC")
    fun observeAudienceCountries(pageId: String): Flow<List<AudienceCountryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAudienceCountries(items: List<AudienceCountryEntity>)

    @Query("DELETE FROM audience_countries WHERE pageId = :pageId AND source = :source")
    suspend fun clearAudienceBySource(pageId: String, source: String)

    @Query("DELETE FROM audience_countries WHERE id = :id")
    suspend fun deleteAudienceById(id: Long)

    // Alerts
    @Query("SELECT * FROM performance_alerts ORDER BY createdAt DESC LIMIT 50")
    fun observeAlerts(): Flow<List<PerformanceAlertEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: PerformanceAlertEntity)

    @Query("UPDATE performance_alerts SET isRead = 1")
    suspend fun markAllAlertsRead()

    @Query("DELETE FROM performance_alerts")
    suspend fun clearAlerts()
}

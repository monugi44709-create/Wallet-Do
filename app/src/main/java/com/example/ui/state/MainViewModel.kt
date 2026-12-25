package com.example.ui.state

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AppCurrency
import com.example.core.DateFilter
import com.example.core.ExportManager
import com.example.core.ExportRow
import com.example.core.Formatters
import com.example.data.AnalyticsRepository
import com.example.data.DemoDataProvider
import com.example.data.SyncResult
import com.example.data.local.AudienceCountryEntity
import com.example.data.local.ConnectedPageEntity
import com.example.data.local.DailyInsightEntity
import com.example.data.local.MonetizationProduct
import com.example.data.local.PerformanceAlertEntity
import com.example.data.local.RecordSource
import com.example.data.local.ReelMetricEntity
import com.example.data.preferences.UserPreferences
import com.example.data.remote.OAuthCallbackResult
import com.example.data.remote.OAuthLaunchResult
import com.example.ui.components.ChartPoint
import com.example.ui.components.DataSourceType
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardSummary(
    val totalViews: Long = 0,
    val totalFollowers: Long = 0,
    val newFollowers: Long = 0,
    val lostFollowers: Long = 0,
    val totalReach: Long = 0,
    val totalEngagement: Long = 0,
    val totalReelsViews: Long = 0,
    val estimatedEarningsUsd: Double = 0.0,
    val dailyEarningsUsd: Double = 0.0,
    val weeklyEarningsUsd: Double = 0.0,
    val monthlyEarningsUsd: Double = 0.0,
    val currentRpmUsd: Double = 0.0,
    val viewsGrowthPct: Double = 0.0,
    val followersGrowthPct: Double = 0.0,
    val engagementGrowthPct: Double = 0.0,
    val earningsGrowthPct: Double = 0.0,
    val weeklyFollowerGrowth: Long = 0,
    val monthlyFollowerGrowth: Long = 0,
    val sourceType: DataSourceType = DataSourceType.NONE,
    val hasApiEarnings: Boolean = false,
    val hasManualEarnings: Boolean = false,
    val earningsByProduct: Map<String, Double> = emptyMap(),
    val viewsSeries: List<ChartPoint> = emptyList(),
    val followersSeries: List<ChartPoint> = emptyList(),
    val earningsSeries: List<ChartPoint> = emptyList(),
    val engagementSeries: List<ChartPoint> = emptyList()
)

data class MainUiState(
    val prefs: UserPreferences = UserPreferences(),
    val pages: List<ConnectedPageEntity> = emptyList(),
    val activePage: ConnectedPageEntity? = null,
    val dailyInsights: List<DailyInsightEntity> = emptyList(),
    val filteredInsights: List<DailyInsightEntity> = emptyList(),
    val reels: List<ReelMetricEntity> = emptyList(),
    val countries: List<AudienceCountryEntity> = emptyList(),
    val alerts: List<PerformanceAlertEntity> = emptyList(),
    val unreadAlertCount: Int = 0,
    val summary: DashboardSummary = DashboardSummary(),
    val isLoading: Boolean = false,
    val statusBanner: String? = null,
    val errorMessage: String? = null,
    val showMetaSetupDialog: Boolean = false,
    val metaRedirectUri: String = "fbcreatoranalytics://oauth/callback",
    val isMetaConfigured: Boolean = false,
    val showManualEntrySheet: Boolean = false,
    val showCustomDatePicker: Boolean = false,
    val showAlertsSheet: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {

    val repository = AnalyticsRepository(application.applicationContext)

    private val isLoading = MutableStateFlow(false)
    private val statusBanner = MutableStateFlow<String?>(null)
    private val errorMessage = MutableStateFlow<String?>(null)
    private val showMetaSetupDialog = MutableStateFlow(false)
    private val showManualEntrySheet = MutableStateFlow(false)
    private val showCustomDatePicker = MutableStateFlow(false)
    private val showAlertsSheet = MutableStateFlow(false)

    private val selectedPageIdFlow = repository.prefs.preferencesFlow.flatMapLatest { prefs ->
        MutableStateFlow(prefs.selectedPageId)
    }

    private val realDataFlow = combine(
        repository.connectedPagesFlow,
        selectedPageIdFlow.flatMapLatest { repository.observeDailyInsights(it) },
        selectedPageIdFlow.flatMapLatest { repository.observeReels(it) },
        selectedPageIdFlow.flatMapLatest { repository.observeAudienceCountries(it) },
        repository.alertsFlow
    ) { pages, insights, reels, countries, alerts ->
        RealDataBundle(pages, insights, reels, countries, alerts)
    }

    private val dialogFlagsFlow = combine(
        showMetaSetupDialog,
        showManualEntrySheet,
        showCustomDatePicker,
        showAlertsSheet
    ) { metaSetup, manualEntry, datePicker, alerts ->
        DialogFlags(metaSetup, manualEntry, datePicker, alerts)
    }

    private val uiFlagsFlow = combine(
        isLoading,
        statusBanner,
        errorMessage,
        dialogFlagsFlow
    ) { loading, banner, error, dialogs ->
        UiFlags(
            isLoading = loading,
            statusBanner = banner,
            errorMessage = error,
            showMetaSetupDialog = dialogs.showMetaSetupDialog,
            showManualEntrySheet = dialogs.showManualEntrySheet,
            showCustomDatePicker = dialogs.showCustomDatePicker,
            showAlertsSheet = dialogs.showAlertsSheet
        )
    }

    val uiState: StateFlow<MainUiState> = combine(
        repository.prefs.preferencesFlow,
        realDataFlow,
        uiFlagsFlow
    ) { prefs, real, flags ->
        val isDemo = prefs.demoModeEnabled
        val pages = if (isDemo) DemoDataProvider.demoPages else real.pages
        val activePage = pages.firstOrNull { it.pageId == prefs.selectedPageId } ?: pages.firstOrNull()
        val effectivePageId = activePage?.pageId ?: DemoDataProvider.DEMO_PAGE_ID

        val rawInsights = if (isDemo) {
            DemoDataProvider.buildDailyInsights(effectivePageId)
        } else {
            real.insights
        }

        val reels = if (isDemo) {
            DemoDataProvider.buildReels(effectivePageId)
        } else {
            real.reels
        }

        val countries = if (isDemo) {
            DemoDataProvider.buildCountries(effectivePageId)
        } else {
            real.countries
        }

        val alerts = if (isDemo) {
            DemoDataProvider.demoAlerts + real.alerts
        } else {
            real.alerts
        }

        val filtered = filterByDateRange(rawInsights, prefs.dateFilter, prefs.customStartDate, prefs.customEndDate)
        val summary = computeSummary(rawInsights, filtered, activePage, isDemo, prefs.dateFilter)

        MainUiState(
            prefs = prefs,
            pages = pages,
            activePage = activePage,
            dailyInsights = rawInsights,
            filteredInsights = filtered,
            reels = reels,
            countries = countries,
            alerts = alerts,
            unreadAlertCount = alerts.count { !it.isRead },
            summary = summary,
            isLoading = flags.isLoading,
            statusBanner = flags.statusBanner,
            errorMessage = flags.errorMessage,
            showMetaSetupDialog = flags.showMetaSetupDialog,
            metaRedirectUri = repository.oauthManager.redirectUri,
            isMetaConfigured = repository.oauthManager.isConfigured,
            showManualEntrySheet = flags.showManualEntrySheet,
            showCustomDatePicker = flags.showCustomDatePicker,
            showAlertsSheet = flags.showAlertsSheet
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

    private fun filterByDateRange(
        all: List<DailyInsightEntity>,
        filter: DateFilter,
        customStart: String?,
        customEnd: String?
    ): List<DailyInsightEntity> {
        if (all.isEmpty()) return emptyList()
        val today = Formatters.dateKeyDaysAgo(0)
        val yesterday = Formatters.dateKeyDaysAgo(1)
        return when (filter) {
            DateFilter.TODAY -> all.filter { it.dateKey == today }
            DateFilter.YESTERDAY -> all.filter { it.dateKey == yesterday }
            DateFilter.LAST_7_DAYS -> {
                val cutoff = Formatters.dateKeyDaysAgo(6)
                all.filter { it.dateKey >= cutoff }
            }
            DateFilter.LAST_28_DAYS -> {
                val cutoff = Formatters.dateKeyDaysAgo(27)
                all.filter { it.dateKey >= cutoff }
            }
            DateFilter.LAST_90_DAYS -> {
                val cutoff = Formatters.dateKeyDaysAgo(89)
                all.filter { it.dateKey >= cutoff }
            }
            DateFilter.THIS_MONTH -> {
                val monthPrefix = today.take(7)
                all.filter { it.dateKey.startsWith(monthPrefix) }
            }
            DateFilter.CUSTOM -> {
                if (!customStart.isNullOrBlank() && !customEnd.isNullOrBlank()) {
                    all.filter { it.dateKey in customStart..customEnd }
                } else {
                    val cutoff = Formatters.dateKeyDaysAgo(13)
                    all.filter { it.dateKey >= cutoff }
                }
            }
        }
    }

    private fun computeSummary(
        allInsights: List<DailyInsightEntity>,
        filtered: List<DailyInsightEntity>,
        activePage: ConnectedPageEntity?,
        isDemo: Boolean,
        filter: DateFilter
    ): DashboardSummary {
        val groupedFiltered = filtered.groupBy { it.dateKey }.toSortedMap()
        val groupedAll = allInsights.groupBy { it.dateKey }.toSortedMap()

        val totalViews = filtered.sumOf { it.views }
        val totalReach = filtered.sumOf { it.reach }
        val totalEngagement = filtered.sumOf { it.engagement }
        val totalReelsViews = filtered.sumOf { it.reelsViews }
        val newFollowers = filtered.sumOf { it.newFollowers }
        val lostFollowers = filtered.sumOf { it.lostFollowers }
        val totalEarnings = filtered.sumOf { it.earningsUsd }

        val latestTotalFollowers = activePage?.followerCount
            ?.takeIf { it > 0 }
            ?: allInsights.maxByOrNull { it.dateKey }?.totalFollowers
            ?: 0L

        val todayKey = Formatters.dateKeyDaysAgo(0)
        val weekCutoff = Formatters.dateKeyDaysAgo(6)
        val monthCutoff = Formatters.dateKeyDaysAgo(29)

        val dailyEarnings = allInsights.filter { it.dateKey == todayKey }.sumOf { it.earningsUsd }
        val weeklyEarnings = allInsights.filter { it.dateKey >= weekCutoff }.sumOf { it.earningsUsd }
        val monthlyEarnings = allInsights.filter { it.dateKey >= monthCutoff }.sumOf { it.earningsUsd }

        val weeklyFollowerGrowth = allInsights.filter { it.dateKey >= weekCutoff }
            .sumOf { it.newFollowers - it.lostFollowers }
        val monthlyFollowerGrowth = allInsights.filter { it.dateKey >= monthCutoff }
            .sumOf { it.newFollowers - it.lostFollowers }

        val rpm = Formatters.calculateRpm(totalEarnings, totalViews)

        val productMap = MonetizationProduct.all.associateWith { product ->
            filtered.filter { it.monetizationProduct == product }.sumOf { it.earningsUsd }
        }.filterValues { it > 0.0 }

        // Compare first half vs second half of the selected window for growth deltas
        val sortedDates = groupedFiltered.keys.toList()
        val midpoint = (sortedDates.size / 2).coerceAtLeast(1)
        val firstHalf = sortedDates.take(midpoint).flatMap { groupedFiltered[it].orEmpty() }
        val secondHalf = sortedDates.drop(midpoint).flatMap { groupedFiltered[it].orEmpty() }

        fun growthPct(prev: Double, curr: Double): Double {
            if (prev <= 0.0) return if (curr > 0.0) 100.0 else 0.0
            return ((curr - prev) / prev) * 100.0
        }

        val vGrowth = if (sortedDates.size >= 2) {
            growthPct(firstHalf.sumOf { it.views }.toDouble(), secondHalf.sumOf { it.views }.toDouble())
        } else 0.0
        val eGrowth = if (sortedDates.size >= 2) {
            growthPct(firstHalf.sumOf { it.engagement }.toDouble(), secondHalf.sumOf { it.engagement }.toDouble())
        } else 0.0
        val fGrowth = if (sortedDates.size >= 2) {
            growthPct(firstHalf.sumOf { it.newFollowers }.toDouble(), secondHalf.sumOf { it.newFollowers }.toDouble())
        } else 0.0
        val rGrowth = if (sortedDates.size >= 2) {
            growthPct(firstHalf.sumOf { it.earningsUsd }, secondHalf.sumOf { it.earningsUsd })
        } else 0.0

        val hasManual = filtered.any { it.source == RecordSource.MANUAL }
        val hasApi = filtered.any { it.source == RecordSource.META_API }
        val hasApiEarnings = filtered.any { it.source == RecordSource.META_API && it.earningsUsd > 0 }
        val hasManualEarnings = filtered.any { it.source == RecordSource.MANUAL && it.earningsUsd > 0 }

        val sourceType = when {
            isDemo -> DataSourceType.DEMO
            hasApi -> DataSourceType.META_API
            hasManual -> DataSourceType.MANUAL
            else -> DataSourceType.NONE
        }

        val chartEntries = if (groupedFiltered.size >= 2) groupedFiltered else groupedAll.toList().takeLast(minOf(filter.days.coerceAtLeast(7), 14)).toMap().toSortedMap()

        val viewsSeries = chartEntries.map { (date, rows) ->
            ChartPoint(Formatters.shortDateLabel(date), rows.sumOf { it.views }.toFloat())
        }
        val followersSeries = chartEntries.map { (date, rows) ->
            val tot = rows.maxOfOrNull { it.totalFollowers }?.takeIf { it > 0 } ?: rows.sumOf { it.newFollowers }
            ChartPoint(Formatters.shortDateLabel(date), tot.toFloat())
        }
        val earningsSeries = chartEntries.map { (date, rows) ->
            ChartPoint(Formatters.shortDateLabel(date), rows.sumOf { it.earningsUsd }.toFloat())
        }
        val engagementSeries = chartEntries.map { (date, rows) ->
            ChartPoint(Formatters.shortDateLabel(date), rows.sumOf { it.engagement }.toFloat())
        }

        return DashboardSummary(
            totalViews = totalViews,
            totalFollowers = latestTotalFollowers,
            newFollowers = newFollowers,
            lostFollowers = lostFollowers,
            totalReach = totalReach,
            totalEngagement = totalEngagement,
            totalReelsViews = totalReelsViews,
            estimatedEarningsUsd = totalEarnings,
            dailyEarningsUsd = dailyEarnings,
            weeklyEarningsUsd = weeklyEarnings,
            monthlyEarningsUsd = monthlyEarnings,
            currentRpmUsd = rpm,
            viewsGrowthPct = vGrowth,
            followersGrowthPct = fGrowth,
            engagementGrowthPct = eGrowth,
            earningsGrowthPct = rGrowth,
            weeklyFollowerGrowth = weeklyFollowerGrowth,
            monthlyFollowerGrowth = monthlyFollowerGrowth,
            sourceType = sourceType,
            hasApiEarnings = hasApiEarnings,
            hasManualEarnings = hasManualEarnings,
            earningsByProduct = productMap,
            viewsSeries = viewsSeries,
            followersSeries = followersSeries,
            earningsSeries = earningsSeries,
            engagementSeries = engagementSeries
        )
    }

    // Actions
    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { repository.prefs.setThemeMode(mode) }
    }

    fun setCurrency(currency: AppCurrency) {
        viewModelScope.launch { repository.prefs.setCurrency(currency) }
    }

    fun setDateFilter(filter: DateFilter) {
        if (filter == DateFilter.CUSTOM) {
            showCustomDatePicker.value = true
        } else {
            viewModelScope.launch { repository.prefs.setDateFilter(filter) }
        }
    }

    fun setCustomDateRange(startKey: String, endKey: String) {
        showCustomDatePicker.value = false
        viewModelScope.launch { repository.prefs.setCustomDateRange(startKey, endKey) }
    }

    fun dismissCustomDatePicker() {
        showCustomDatePicker.value = false
    }

    fun selectPage(pageId: String) {
        viewModelScope.launch { repository.prefs.setSelectedPageId(pageId) }
    }

    fun setDemoMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.prefs.setDemoMode(enabled)
            statusBanner.value = if (enabled) {
                "Demo Mode enabled — showing labelled sample data."
            } else {
                "Live/Manual Mode active — showing only real & locally entered data."
            }
        }
    }

    fun setAlertsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.prefs.setAlertsEnabled(enabled) }
    }

    fun openManualEntrySheet() { showManualEntrySheet.value = true }
    fun closeManualEntrySheet() { showManualEntrySheet.value = false }
    fun openAlertsSheet() {
        showAlertsSheet.value = true
        viewModelScope.launch { repository.markAllAlertsRead() }
    }
    fun closeAlertsSheet() { showAlertsSheet.value = false }
    fun dismissMetaSetupDialog() { showMetaSetupDialog.value = false }
    fun clearMessages() {
        statusBanner.value = null
        errorMessage.value = null
    }

    fun startFacebookOAuth(context: Context) {
        when (val result = repository.oauthManager.launchOAuthDialog(context)) {
            OAuthLaunchResult.Launched -> {
                statusBanner.value = "Opening official Meta OAuth login..."
            }
            is OAuthLaunchResult.NotConfigured -> {
                showMetaSetupDialog.value = true
            }
            is OAuthLaunchResult.Error -> {
                errorMessage.value = result.message
            }
        }
    }

    fun handleOAuthRedirect(uri: Uri) {
        viewModelScope.launch {
            isLoading.value = true
            when (val parsed = repository.oauthManager.handleRedirectUri(uri)) {
                is OAuthCallbackResult.Success -> {
                    when (val sync = repository.syncManagedPages(uiState.value.prefs.alertsEnabled)) {
                        is SyncResult.Success -> statusBanner.value = sync.message
                        is SyncResult.Error -> errorMessage.value = sync.message
                    }
                }
                is OAuthCallbackResult.Error -> {
                    errorMessage.value = parsed.message
                }
            }
            isLoading.value = false
        }
    }

    fun refreshActivePage() {
        val state = uiState.value
        if (state.prefs.demoModeEnabled) {
            statusBanner.value = "Demo Mode is active. Connect Facebook for live API sync."
            return
        }
        val pageId = state.activePage?.pageId
        viewModelScope.launch {
            isLoading.value = true
            val result = if (pageId != null) {
                repository.syncPageInsights(pageId, state.prefs.alertsEnabled)
            } else {
                repository.syncManagedPages(state.prefs.alertsEnabled)
            }
            when (result) {
                is SyncResult.Success -> statusBanner.value = result.message
                is SyncResult.Error -> errorMessage.value = result.message
            }
            isLoading.value = false
        }
    }

    fun disconnectPage(pageId: String) {
        viewModelScope.launch {
            repository.disconnectPage(pageId)
            statusBanner.value = "Page disconnected and cached API tokens removed."
        }
    }

    fun disconnectAllFacebook() {
        viewModelScope.launch {
            repository.tokenStore.clearAll()
            uiState.value.pages.filter { !it.pageId.startsWith("demo_") }.forEach {
                repository.disconnectPage(it.pageId)
            }
            statusBanner.value = "All Facebook tokens cleared securely from device."
        }
    }

    fun saveManualDailyEntry(
        dateKey: String,
        views: Long,
        reach: Long,
        engagement: Long,
        reelsViews: Long,
        newFollowers: Long,
        lostFollowers: Long,
        totalFollowers: Long,
        earningsInSelectedCurrency: Double,
        product: String,
        note: String
    ) {
        val state = uiState.value
        val usdAmount = earningsInSelectedCurrency / state.prefs.currency.rateFromUsd
        viewModelScope.launch {
            if (state.prefs.demoModeEnabled) {
                repository.prefs.setDemoMode(false)
            }
            repository.saveManualDailyEntry(
                pageId = state.activePage?.pageId?.takeIf { !it.startsWith("demo_") }.orEmpty(),
                dateKey = dateKey,
                views = views,
                reach = reach,
                engagement = engagement,
                reelsViews = reelsViews,
                newFollowers = newFollowers,
                lostFollowers = lostFollowers,
                totalFollowers = totalFollowers,
                earningsUsd = usdAmount,
                monetizationProduct = product,
                note = note
            )
            showManualEntrySheet.value = false
            statusBanner.value = "Manual analytics saved locally (labelled MANUAL)."
        }
    }

    fun saveManualReel(
        title: String,
        publishedDate: String,
        views: Long,
        reach: Long,
        likes: Long,
        comments: Long,
        shares: Long,
        durationSec: Int
    ) {
        val state = uiState.value
        viewModelScope.launch {
            if (state.prefs.demoModeEnabled) repository.prefs.setDemoMode(false)
            repository.saveManualReel(
                pageId = state.activePage?.pageId?.takeIf { !it.startsWith("demo_") }.orEmpty(),
                title = title,
                publishedDate = publishedDate,
                views = views,
                reach = reach,
                likes = likes,
                comments = comments,
                shares = shares,
                durationSec = durationSec
            )
            statusBanner.value = "Manual Reel entry saved locally."
        }
    }

    fun saveManualCountry(code: String, name: String, views: Long) {
        val state = uiState.value
        viewModelScope.launch {
            if (state.prefs.demoModeEnabled) repository.prefs.setDemoMode(false)
            repository.saveManualCountry(
                pageId = state.activePage?.pageId?.takeIf { !it.startsWith("demo_") }.orEmpty(),
                countryCode = code,
                countryName = name,
                views = views
            )
            statusBanner.value = "Audience country entry saved locally."
        }
    }

    fun deleteManualInsight(id: Long) {
        viewModelScope.launch {
            repository.deleteManualInsight(id)
            statusBanner.value = "Manual entry removed."
        }
    }

    fun clearAllAlerts() {
        viewModelScope.launch { repository.clearAlerts() }
    }

    fun exportCsv(context: Context) {
        val state = uiState.value
        val rows = state.filteredInsights.map {
            ExportRow(
                date = it.dateKey,
                source = it.source,
                views = it.views,
                reach = it.reach,
                engagement = it.engagement,
                newFollowers = it.newFollowers,
                lostFollowers = it.lostFollowers,
                earningsUsd = it.earningsUsd,
                product = it.monetizationProduct
            )
        }
        if (rows.isEmpty()) {
            errorMessage.value = "No analytics records available to export for this date filter."
            return
        }
        val ok = ExportManager.shareCsvReport(
            context = context,
            pageName = state.activePage?.pageName ?: "Creator Page",
            currency = state.prefs.currency,
            isDemoMode = state.prefs.demoModeEnabled,
            rows = rows
        )
        if (!ok) errorMessage.value = "Failed to generate CSV file."
    }

    fun buildTextReport(): String {
        val state = uiState.value
        val s = state.summary
        val cur = state.prefs.currency
        val mode = if (state.prefs.demoModeEnabled) "DEMO SAMPLE DATA" else "LIVE/MANUAL DATA"
        val range = Formatters.displayDateRange(state.prefs.dateFilter, state.prefs.customStartDate, state.prefs.customEndDate)
        return buildString {
            appendLine("FB Creator Analytics Pro Report ($mode)")
            appendLine("Page: ${state.activePage?.pageName ?: "Not connected"}")
            appendLine("Range: $range")
            appendLine("-----------------------------------")
            appendLine("Total Views: ${Formatters.exactNumber(s.totalViews)}")
            appendLine("Reels Views: ${Formatters.exactNumber(s.totalReelsViews)}")
            appendLine("Total Reach: ${Formatters.exactNumber(s.totalReach)}")
            appendLine("Total Engagement: ${Formatters.exactNumber(s.totalEngagement)}")
            appendLine("Total Followers: ${Formatters.exactNumber(s.totalFollowers)}")
            appendLine("New Followers: +${Formatters.exactNumber(s.newFollowers)} (Lost: ${Formatters.exactNumber(s.lostFollowers)})")
            appendLine("Estimated Earnings: ${Formatters.formatCurrency(s.estimatedEarningsUsd, cur)}")
            appendLine("Current RPM: ${Formatters.formatCurrency(s.currentRpmUsd, cur)}")
        }
    }

    private data class RealDataBundle(
        val pages: List<ConnectedPageEntity>,
        val insights: List<DailyInsightEntity>,
        val reels: List<ReelMetricEntity>,
        val countries: List<AudienceCountryEntity>,
        val alerts: List<PerformanceAlertEntity>
    )

    private data class DialogFlags(
        val showMetaSetupDialog: Boolean,
        val showManualEntrySheet: Boolean,
        val showCustomDatePicker: Boolean,
        val showAlertsSheet: Boolean
    )

    private data class UiFlags(
        val isLoading: Boolean,
        val statusBanner: String?,
        val errorMessage: String?,
        val showMetaSetupDialog: Boolean,
        val showManualEntrySheet: Boolean,
        val showCustomDatePicker: Boolean,
        val showAlertsSheet: Boolean
    )
}

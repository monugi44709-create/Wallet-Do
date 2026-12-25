package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.DateFilter
import com.example.core.ExportManager
import com.example.core.Formatters
import com.example.ui.components.AmbientGlowBackground
import com.example.ui.components.BentoKpiCard
import com.example.ui.components.CreatorAvatar
import com.example.ui.components.DataSourceType
import com.example.ui.components.DateFilterBar
import com.example.ui.components.DemoModeBanner
import com.example.ui.components.EmptyAnalyticsCard
import com.example.ui.components.GrowthPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.SmoothAreaLineChart
import com.example.ui.components.SourceBadge
import com.example.ui.components.StyledCardContainer
import com.example.ui.state.MainUiState
import com.example.ui.theme.CreatorTheme

@Composable
fun OverviewScreen(
    state: MainUiState,
    onSelectFilter: (DateFilter) -> Unit,
    onOpenAlerts: () -> Unit,
    onOpenPages: () -> Unit,
    onOpenEarnings: () -> Unit,
    onOpenReels: () -> Unit,
    onOpenFollowers: () -> Unit,
    onOpenRpmCalculator: () -> Unit,
    onOpenManualEntry: () -> Unit,
    onConnectFacebook: () -> Unit,
    onToggleDemoMode: (Boolean) -> Unit,
    onRefresh: () -> Unit,
    onExportCsv: () -> Unit,
    onShareReport: () -> Unit,
    onCopyStats: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = CreatorTheme.colors
    val context = LocalContext.current
    val s = state.summary
    val cur = state.prefs.currency
    val hasAnyData = state.prefs.demoModeEnabled || state.dailyInsights.isNotEmpty() || state.activePage != null

    AmbientGlowBackground(modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("overview_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header row matching Reference Screenshot 1
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Overview",
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            SourceBadge(source = s.sourceType)
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = state.activePage?.pageName ?: "Connect a Facebook Page to start",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = onRefresh,
                            modifier = Modifier.testTag("overview_refresh_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(1.dp, ext.cardBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Refresh insights",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = onOpenAlerts,
                            modifier = Modifier.testTag("overview_alerts_button")
                        ) {
                            Box(contentAlignment = Alignment.TopEnd) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surface)
                                        .border(1.dp, ext.cardBorder, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Notifications,
                                        contentDescription = "Performance notifications",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                if (state.unreadAlertCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(ext.positive)
                                            .border(1.5.dp, MaterialTheme.colorScheme.background, CircleShape)
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = onOpenPages)
                                .padding(2.dp)
                                .testTag("overview_avatar_button")
                        ) {
                            CreatorAvatar(
                                imageUrl = state.activePage?.avatarUrl,
                                contentDescription = "Connected Facebook Page profile",
                                size = 42.dp
                            )
                        }
                    }
                }
            }

            // Explicit Demo Mode banner when sample data is displayed
            item {
                DemoModeBanner(
                    visible = state.prefs.demoModeEnabled,
                    onExitDemo = { onToggleDemoMode(false) }
                )
            }

            // Date Filter Pills
            item {
                DateFilterBar(
                    selectedFilter = state.prefs.dateFilter,
                    onSelectFilter = onSelectFilter
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = Formatters.displayDateRange(
                        state.prefs.dateFilter,
                        state.prefs.customStartDate,
                        state.prefs.customEndDate
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.textMuted
                )
            }

            if (!hasAnyData) {
                item {
                    EmptyAnalyticsCard(
                        title = "No Facebook Page Connected",
                        message = "Connect your Page via official Meta OAuth to view real permitted insights, log metrics manually, or preview charts in clearly labelled Demo Mode.",
                        onConnectClick = onConnectFacebook,
                        onEnableDemoClick = { onToggleDemoMode(true) },
                        onManualEntryClick = onOpenManualEntry
                    )
                }
            } else {
                // Hero 2-column cards mirroring Reference Screenshot 1
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BentoKpiCard(
                            title = "Total Engagement",
                            value = Formatters.compactNumber(s.totalEngagement),
                            subtitle = "vs previous period",
                            growthPercent = s.engagementGrowthPct,
                            icon = Icons.Rounded.Favorite,
                            iconTint = ext.accentBlue,
                            iconContainer = ext.accentBlueContainer,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("kpi_engagement_card"),
                            onClick = onOpenReels
                        )
                        BentoKpiCard(
                            title = "Total Followers",
                            value = Formatters.compactNumber(s.totalFollowers),
                            subtitle = "+${Formatters.compactNumber(s.newFollowers)} new",
                            growthPercent = s.followersGrowthPct,
                            icon = Icons.Rounded.Groups,
                            iconTint = ext.accentAmber,
                            iconContainer = ext.accentAmberContainer,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("kpi_followers_card"),
                            onClick = onOpenFollowers
                        )
                    }
                }

                // Hero Growth Line Chart Card mirroring Screenshot 1 (emerald line + bottom histogram ticks)
                item {
                    StyledCardContainer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("followers_growth_chart_card")
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column {
                                    Text(
                                        text = "Followers growth",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = Formatters.compactNumber(s.totalFollowers),
                                            style = MaterialTheme.typography.headlineLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        GrowthPill(percentChange = s.followersGrowthPct)
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Net ${if (s.newFollowers - s.lostFollowers >= 0) "+" else ""}${Formatters.compactNumber(s.newFollowers - s.lostFollowers)} in selected period",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.textMuted
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable(onClick = onOpenFollowers)
                                ) {
                                    Text(
                                        text = "Details",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ext.positive,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            SmoothAreaLineChart(
                                points = s.followersSeries,
                                lineColor = ext.positive,
                                showHistogramTicks = true,
                                chartHeight = 175.dp,
                                valueFormatter = { Formatters.compactNumber(it.toLong()) }
                            )
                        }
                    }
                }

                // Remaining core Dashboard metrics (Total Views, Reach, Reels Views, Est. Earnings, RPM, New Followers)
                item {
                    SectionHeader(
                        title = "Performance Metrics",
                        subtitle = if (s.sourceType == DataSourceType.DEMO) "Labelled sample figures" else "Live API & local manual records"
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BentoKpiCard(
                            title = "Total Views",
                            value = Formatters.compactNumber(s.totalViews),
                            growthPercent = s.viewsGrowthPct,
                            subtitle = state.prefs.dateFilter.label,
                            icon = Icons.Rounded.Visibility,
                            iconTint = ext.positive,
                            iconContainer = ext.positiveContainer,
                            modifier = Modifier.weight(1f)
                        )
                        BentoKpiCard(
                            title = "Total Reach",
                            value = Formatters.compactNumber(s.totalReach),
                            subtitle = "Unique accounts",
                            icon = Icons.Rounded.Radar,
                            iconTint = ext.accentCyan,
                            iconContainer = ext.accentBlueContainer,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BentoKpiCard(
                            title = "Estimated Earnings",
                            value = Formatters.formatCurrency(s.estimatedEarningsUsd, cur, compact = true),
                            growthPercent = s.earningsGrowthPct,
                            subtitle = if (s.sourceType == DataSourceType.DEMO) "Sample (${cur.code})"
                            else if (s.hasManualEarnings && !s.hasApiEarnings) "Manual entry"
                            else "Available data",
                            icon = Icons.Rounded.AccountBalanceWallet,
                            iconTint = ext.accentViolet,
                            iconContainer = ext.accentVioletContainer,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("kpi_earnings_card"),
                            onClick = onOpenEarnings
                        )
                        BentoKpiCard(
                            title = "Current RPM",
                            value = Formatters.formatCurrency(s.currentRpmUsd, cur),
                            subtitle = "Per 1,000 views",
                            icon = Icons.Rounded.Speed,
                            iconTint = ext.accentAmber,
                            iconContainer = ext.accentAmberContainer,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("kpi_rpm_card"),
                            onClick = onOpenRpmCalculator
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BentoKpiCard(
                            title = "Total Reels Views",
                            value = Formatters.compactNumber(s.totalReelsViews),
                            subtitle = "Tap for Reels breakdown",
                            icon = Icons.Rounded.PlayCircle,
                            iconTint = ext.accentViolet,
                            iconContainer = ext.accentVioletContainer,
                            modifier = Modifier.weight(1f),
                            onClick = onOpenReels
                        )
                        BentoKpiCard(
                            title = "New Followers",
                            value = "+${Formatters.compactNumber(s.newFollowers)}",
                            subtitle = "Lost: ${Formatters.compactNumber(s.lostFollowers)}",
                            icon = Icons.Rounded.GroupAdd,
                            iconTint = ext.positive,
                            iconContainer = ext.positiveContainer,
                            modifier = Modifier.weight(1f),
                            onClick = onOpenFollowers
                        )
                    }
                }

                // Views Trend Interactive Chart
                item {
                    StyledCardContainer(modifier = Modifier.fillMaxWidth()) {
                        Column {
                            SectionHeader(
                                title = "Views Trend",
                                subtitle = "Daily Page & video views",
                                trailing = { GrowthPill(percentChange = s.viewsGrowthPct, compact = true) }
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            SmoothAreaLineChart(
                                points = s.viewsSeries,
                                lineColor = ext.accentBlue,
                                chartHeight = 160.dp,
                                valueFormatter = { Formatters.compactNumber(it.toLong()) }
                            )
                        }
                    }
                }

                // Quick Actions Strip (Manual Entry, RPM Calc, CSV Export, Share, Copy)
                item {
                    SectionHeader(title = "Quick Actions")
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickActionTile(
                            label = "Log Data",
                            icon = Icons.Rounded.Add,
                            onClick = onOpenManualEntry,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_manual_entry")
                        )
                        QuickActionTile(
                            label = "RPM Calc",
                            icon = Icons.Rounded.Calculate,
                            onClick = onOpenRpmCalculator,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_rpm_calc")
                        )
                        QuickActionTile(
                            label = "CSV",
                            icon = Icons.Rounded.Download,
                            onClick = onExportCsv,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_export_csv")
                        )
                        QuickActionTile(
                            label = "Share",
                            icon = Icons.Rounded.Share,
                            onClick = onShareReport,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_share_report")
                        )
                        QuickActionTile(
                            label = "Copy",
                            icon = Icons.Rounded.ContentCopy,
                            onClick = {
                                onCopyStats()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_copy_stats")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = CreatorTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, ext.cardBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

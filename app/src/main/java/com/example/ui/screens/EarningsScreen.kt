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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Subscriptions
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.DateFilter
import com.example.core.Formatters
import com.example.data.local.MonetizationProduct
import com.example.data.local.RecordSource
import com.example.ui.components.AmbientGlowBackground
import com.example.ui.components.BentoKpiCard
import com.example.ui.components.DataSourceType
import com.example.ui.components.DateFilterBar
import com.example.ui.components.DemoModeBanner
import com.example.ui.components.GrowthPill
import com.example.ui.components.InfoNoteCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedProgressBar
import com.example.ui.components.SmoothAreaLineChart
import com.example.ui.components.SourceBadge
import com.example.ui.components.StyledCardContainer
import com.example.ui.state.MainUiState
import com.example.ui.theme.CreatorTheme

/**
 * Earnings Analytics matching Reference Screenshot 4:
 * Bold headline, pill date filters, 2x2 KPI grid with growth badges, Revenue Trend chart with right Y-axis,
 * and monetization product breakdown clearly distinguishing API vs Manual vs Demo earnings.
 */
@Composable
fun EarningsScreen(
    state: MainUiState,
    onSelectFilter: (DateFilter) -> Unit,
    onOpenRpmCalculator: () -> Unit,
    onOpenManualEntry: () -> Unit,
    onToggleDemoMode: (Boolean) -> Unit,
    onDeleteManualEntry: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = CreatorTheme.colors
    val s = state.summary
    val cur = state.prefs.currency
    val manualEarningsRows = state.filteredInsights.filter { it.source == RecordSource.MANUAL && it.earningsUsd > 0 }

    AmbientGlowBackground(modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("earnings_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Revenue Analytics",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Track your earnings and monetization growth",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    SourceBadge(
                        source = when {
                            state.prefs.demoModeEnabled -> DataSourceType.DEMO
                            s.hasApiEarnings -> DataSourceType.META_API
                            s.hasManualEarnings -> DataSourceType.MANUAL
                            else -> DataSourceType.NONE
                        }
                    )
                }
            }

            item {
                DemoModeBanner(
                    visible = state.prefs.demoModeEnabled,
                    onExitDemo = { onToggleDemoMode(false) }
                )
            }

            item {
                DateFilterBar(
                    selectedFilter = state.prefs.dateFilter,
                    onSelectFilter = onSelectFilter
                )
            }

            item {
                InfoNoteCard(
                    text = when {
                        state.prefs.demoModeEnabled -> "Showing clearly labelled DEMO sample revenue figures. Meta payout APIs require special partner permissions; log real payouts manually anytime."
                        s.hasManualEarnings && !s.hasApiEarnings -> "Displaying manually logged earnings stored locally on your device. No fake live API figures are invented."
                        else -> "Meta's standard public Page Insights API does not expose payout balances for all Pages. Enter earnings manually or toggle Demo Mode to preview."
                    }
                )
            }

            // 2x2 KPI Grid matching Screenshot 4
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BentoKpiCard(
                        title = "Total Estimated",
                        value = Formatters.formatCurrency(s.estimatedEarningsUsd, cur),
                        growthPercent = s.earningsGrowthPct,
                        icon = Icons.Rounded.MonetizationOn,
                        iconTint = ext.accentViolet,
                        iconContainer = ext.accentVioletContainer,
                        modifier = Modifier.weight(1f)
                    )
                    BentoKpiCard(
                        title = "Daily Earnings",
                        value = Formatters.formatCurrency(s.dailyEarningsUsd, cur),
                        subtitle = "Today",
                        icon = Icons.Rounded.AccountBalanceWallet,
                        iconTint = ext.positive,
                        iconContainer = ext.positiveContainer,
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
                        title = "Weekly Earnings",
                        value = Formatters.formatCurrency(s.weeklyEarningsUsd, cur),
                        subtitle = "Last 7 days",
                        icon = Icons.Rounded.Star,
                        iconTint = ext.accentBlue,
                        iconContainer = ext.accentBlueContainer,
                        modifier = Modifier.weight(1f)
                    )
                    BentoKpiCard(
                        title = "Monthly Earnings",
                        value = Formatters.formatCurrency(s.monthlyEarningsUsd, cur),
                        subtitle = "Last 30 days",
                        icon = Icons.Rounded.PlayArrow,
                        iconTint = ext.accentCyan,
                        iconContainer = ext.accentBlueContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Revenue Trend Card matching Screenshot 4 (right Y-axis, filled smooth violet/emerald curve)
            item {
                StyledCardContainer(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Revenue Trend",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "RPM: ${Formatters.formatCurrency(s.currentRpmUsd, cur)} per 1K views",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.textMuted
                                )
                            }
                            GrowthPill(percentChange = s.earningsGrowthPct)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        SmoothAreaLineChart(
                            points = s.earningsSeries,
                            lineColor = ext.accentViolet,
                            yAxisOnRight = true,
                            chartHeight = 190.dp,
                            valueFormatter = { Formatters.formatCurrency(it.toDouble(), cur, compact = true) }
                        )
                    }
                }
            }

            // Action buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onOpenManualEntry,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("earnings_log_manual_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Log Earnings")
                    }
                    OutlinedButton(
                        onClick = onOpenRpmCalculator,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("earnings_rpm_calc_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Calculate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("RPM Calc")
                    }
                }
            }

            // Revenue Breakdown by Monetization Product
            item {
                StyledCardContainer(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        SectionHeader(
                            title = "Revenue Breakdown",
                            subtitle = "By Facebook monetization product"
                        )
                        val total = s.estimatedEarningsUsd.coerceAtLeast(0.01)
                        val products = s.earningsByProduct.entries.sortedByDescending { it.value }
                        if (products.isEmpty()) {
                            Text(
                                text = "No monetization product entries yet. Tap \"Log Earnings\" to record In-Stream Ads, Ads on Reels, Stars, or Subscriptions locally.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            products.forEach { (product, amountUsd) ->
                                val share = (amountUsd / total).toFloat()
                                val (icon, tint) = productIconAndColor(product)
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .background(tint.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(icon, contentDescription = product, tint = tint, modifier = Modifier.size(17.dp))
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = product,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "${Formatters.formatPercent(share * 100.0, includeSign = false)} of total",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ext.textMuted
                                            )
                                        }
                                        Text(
                                            text = Formatters.formatCurrency(amountUsd, cur),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    SegmentedProgressBar(
                                        fraction = share,
                                        fillColor = tint,
                                        height = 8.dp,
                                        striped = true
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Editable Manual Entries list
            if (manualEarningsRows.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Manual Earnings Log",
                        subtitle = "Stored locally on this device"
                    )
                }
                items(manualEarningsRows, key = { it.id }) { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, ext.cardBorder, RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = row.monetizationProduct,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                SourceBadge(source = DataSourceType.MANUAL)
                            }
                            Text(
                                text = "${row.dateKey}${if (row.note.isNotBlank()) " • ${row.note}" else ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.textMuted
                            )
                        }
                        Text(
                            text = Formatters.formatCurrency(row.earningsUsd, cur),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = ext.positive
                        )
                        IconButton(onClick = { onDeleteManualEntry(row.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete manual entry",
                                tint = ext.textMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun productIconAndColor(product: String): Pair<ImageVector, Color> {
    val ext = CreatorTheme.colors
    return when (product) {
        MonetizationProduct.ADS_ON_REELS -> Icons.Rounded.Movie to ext.accentViolet
        MonetizationProduct.IN_STREAM_ADS -> Icons.Rounded.PlayArrow to ext.accentBlue
        MonetizationProduct.STARS -> Icons.Rounded.Star to ext.accentAmber
        MonetizationProduct.SUBSCRIPTIONS -> Icons.Rounded.Subscriptions to ext.positive
        else -> Icons.Rounded.AutoAwesome to ext.accentCyan
    }
}

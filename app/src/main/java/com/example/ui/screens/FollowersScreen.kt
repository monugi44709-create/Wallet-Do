package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.GroupRemove
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.DateFilter
import com.example.core.Formatters
import com.example.ui.components.AmbientGlowBackground
import com.example.ui.components.BentoKpiCard
import com.example.ui.components.DateFilterBar
import com.example.ui.components.DemoModeBanner
import com.example.ui.components.GrowthPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.SmoothAreaLineChart
import com.example.ui.components.StyledCardContainer
import com.example.ui.state.MainUiState
import com.example.ui.theme.CreatorTheme

@Composable
fun FollowersScreen(
    state: MainUiState,
    onSelectFilter: (DateFilter) -> Unit,
    onToggleDemoMode: (Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = CreatorTheme.colors
    val s = state.summary

    AmbientGlowBackground(modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("followers_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("followers_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text(
                            text = "Followers Analytics",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Growth, daily gains, and churn tracking",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BentoKpiCard(
                        title = "Total Followers",
                        value = Formatters.compactNumber(s.totalFollowers),
                        growthPercent = s.followersGrowthPct,
                        icon = Icons.Rounded.Groups,
                        iconTint = ext.positive,
                        iconContainer = ext.positiveContainer,
                        modifier = Modifier.weight(1f)
                    )
                    BentoKpiCard(
                        title = "Daily New",
                        value = "+${Formatters.compactNumber(state.filteredInsights.lastOrNull { it.newFollowers > 0 }?.newFollowers ?: 0L)}",
                        subtitle = "Latest day",
                        icon = Icons.Rounded.GroupAdd,
                        iconTint = ext.accentBlue,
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
                        title = "Lost Followers",
                        value = Formatters.compactNumber(s.lostFollowers),
                        subtitle = "When available",
                        icon = Icons.Rounded.GroupRemove,
                        iconTint = ext.negative,
                        iconContainer = ext.negativeContainer,
                        modifier = Modifier.weight(1f)
                    )
                    BentoKpiCard(
                        title = "Net Gain",
                        value = "${if (s.newFollowers - s.lostFollowers >= 0) "+" else ""}${Formatters.compactNumber(s.newFollowers - s.lostFollowers)}",
                        subtitle = state.prefs.dateFilter.label,
                        icon = Icons.Rounded.Groups,
                        iconTint = ext.accentViolet,
                        iconContainer = ext.accentVioletContainer,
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
                        title = "Weekly Growth",
                        value = "${if (s.weeklyFollowerGrowth >= 0) "+" else ""}${Formatters.compactNumber(s.weeklyFollowerGrowth)}",
                        subtitle = "Last 7 days",
                        icon = Icons.Rounded.CalendarToday,
                        iconTint = ext.accentCyan,
                        iconContainer = ext.accentBlueContainer,
                        modifier = Modifier.weight(1f)
                    )
                    BentoKpiCard(
                        title = "Monthly Growth",
                        value = "${if (s.monthlyFollowerGrowth >= 0) "+" else ""}${Formatters.compactNumber(s.monthlyFollowerGrowth)}",
                        subtitle = "Last 30 days",
                        icon = Icons.Rounded.CalendarMonth,
                        iconTint = ext.accentAmber,
                        iconContainer = ext.accentAmberContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                StyledCardContainer(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        SectionHeader(
                            title = "Follower Growth Chart",
                            subtitle = "Cumulative Page followers trend",
                            trailing = { GrowthPill(percentChange = s.followersGrowthPct, compact = true) }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        SmoothAreaLineChart(
                            points = s.followersSeries,
                            lineColor = ext.positive,
                            showHistogramTicks = true,
                            chartHeight = 200.dp,
                            valueFormatter = { Formatters.compactNumber(it.toLong()) }
                        )
                    }
                }
            }
        }
    }
}

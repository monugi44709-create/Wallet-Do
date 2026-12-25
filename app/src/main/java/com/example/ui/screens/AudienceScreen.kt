package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.DateFilter
import com.example.core.Formatters
import com.example.ui.components.AmbientGlowBackground
import com.example.ui.components.DataSourceType
import com.example.ui.components.DateFilterBar
import com.example.ui.components.DemoModeBanner
import com.example.ui.components.DonutSegment
import com.example.ui.components.DualDonutChart
import com.example.ui.components.InsightCalloutCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedProgressBar
import com.example.ui.components.SmoothAreaLineChart
import com.example.ui.components.SourceBadge
import com.example.ui.components.StyledCardContainer
import com.example.ui.state.MainUiState
import com.example.ui.theme.CreatorTheme

/**
 * Audience Insights matching Reference Screenshot 2:
 * Active-window insight banner, Audience Gender donut ring chart, Top Countries segmented striped bars
 * (USA, India, UK, Canada, Other), and Audience Growth trend chart.
 */
@Composable
fun AudienceScreen(
    state: MainUiState,
    onSelectFilter: (DateFilter) -> Unit,
    onToggleDemoMode: (Boolean) -> Unit,
    onAddManualCountry: (code: String, name: String, views: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = CreatorTheme.colors
    var showCountryDialog by remember { mutableStateOf(false) }

    val totalCountryViews = state.countries.sumOf { it.views }.coerceAtLeast(1L)
    val countryColors = listOf(ext.accentBlue, ext.positive, ext.accentCyan, ext.accentViolet, ext.accentAmber)

    val demoMaleCount = (state.summary.totalFollowers * 0.59).toLong()
    val demoFemaleCount = (state.summary.totalFollowers - demoMaleCount).coerceAtLeast(0L)

    AmbientGlowBackground(modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("audience_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Audience Insights",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Geography, activity & follower growth",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    SourceBadge(
                        source = when {
                            state.prefs.demoModeEnabled -> DataSourceType.DEMO
                            state.countries.any { it.source == "META_API" } -> DataSourceType.META_API
                            state.countries.any { it.source == "MANUAL" } -> DataSourceType.MANUAL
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

            // Peak activity highlight card matching Screenshot 2
            item {
                InsightCalloutCard(
                    text = if (state.prefs.demoModeEnabled) {
                        "Sample insight: Your followers are most active at 8:00 PM on Fridays."
                    } else if (state.countries.isNotEmpty()) {
                        "Top market: ${state.countries.first().countryName} accounts for ${
                            ((state.countries.first().views.toDouble() / totalCountryViews) * 100).toInt()
                        }% of logged audience views."
                    } else {
                        "Connect your Page or add country-level views manually to unlock audience distribution insights."
                    }
                )
            }

            // Audience Gender Donut Card matching Screenshot 2
            item {
                StyledCardContainer(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        SectionHeader(
                            title = "Audience gender",
                            subtitle = if (state.prefs.demoModeEnabled) "Labelled sample split" else "Estimated from Page followers (when available)"
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        if (state.prefs.demoModeEnabled) {
                            DualDonutChart(
                                centerTitle = "Total",
                                centerValue = Formatters.compactNumber(state.summary.totalFollowers),
                                segments = listOf(
                                    DonutSegment(
                                        label = "Male",
                                        value = 59f,
                                        color = ext.accentViolet,
                                        valueLabel = Formatters.compactNumber(demoMaleCount),
                                        growthLabel = "↑ 3.4%"
                                    ),
                                    DonutSegment(
                                        label = "Female",
                                        value = 41f,
                                        color = ext.accentBlue,
                                        valueLabel = Formatters.compactNumber(demoFemaleCount),
                                        growthLabel = "↑ 2.6%"
                                    )
                                )
                            )
                        } else {
                            Text(
                                text = "Meta's standard API restricts granular demographic gender buckets unless approved in App Review. Switch to Demo Mode to preview this layout.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Top Countries Card matching Screenshot 2 segmented bars
            item {
                StyledCardContainer(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        SectionHeader(
                            title = "Top countries",
                            subtitle = "USA, India, UK, Canada & Other",
                            trailing = {
                                OutlinedButton(
                                    onClick = { showCountryDialog = true },
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("add_country_button"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Log")
                                }
                            }
                        )

                        if (state.countries.isEmpty()) {
                            Text(
                                text = "No country-level audience data yet. Tap \"Log\" to enter USA, India, UK, Canada, or Other country views locally.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            state.countries.sortedByDescending { it.views }.forEachIndexed { index, country ->
                                val pct = (country.views.toDouble() / totalCountryViews.toDouble())
                                val barColor = countryColors[index % countryColors.size]
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = Formatters.countryFlag(country.countryCode),
                                            style = MaterialTheme.typography.titleLarge
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = country.countryName,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "${Formatters.compactNumber(country.views)} views",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ext.textMuted
                                            )
                                        }
                                        Text(
                                            text = Formatters.formatPercent(pct * 100.0, includeSign = false),
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    SegmentedProgressBar(
                                        fraction = pct.toFloat(),
                                        fillColor = barColor,
                                        height = 10.dp,
                                        striped = true
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Audience Growth Chart
            item {
                StyledCardContainer(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        SectionHeader(
                            title = "Audience growth",
                            subtitle = "Total followers & engagement trajectory"
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        SmoothAreaLineChart(
                            points = state.summary.engagementSeries,
                            lineColor = ext.accentCyan,
                            chartHeight = 165.dp,
                            valueFormatter = { Formatters.compactNumber(it.toLong()) }
                        )
                    }
                }
            }
        }
    }

    if (showCountryDialog) {
        AddCountryViewsDialog(
            onDismiss = { showCountryDialog = false },
            onSave = { code, name, views ->
                onAddManualCountry(code, name, views)
                showCountryDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddCountryViewsDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Long) -> Unit
) {
    val presets = listOf(
        "US" to "United States",
        "IN" to "India",
        "GB" to "United Kingdom",
        "CA" to "Canada",
        "OTHER" to "Other Countries"
    )
    var selected by remember { mutableStateOf(presets.first()) }
    var expanded by remember { mutableStateOf(false) }
    var viewsText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Country Views", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                    OutlinedTextField(
                        value = "${Formatters.countryFlag(selected.first)} ${selected.second}",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Country") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        presets.forEach { preset ->
                            DropdownMenuItem(
                                text = { Text("${Formatters.countryFlag(preset.first)} ${preset.second}") },
                                onClick = {
                                    selected = preset
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = viewsText,
                    onValueChange = { viewsText = it.filter(Char::isDigit) },
                    label = { Text("Views from ${selected.second}") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val v = viewsText.toLongOrNull() ?: 0L
                    if (v > 0L) onSave(selected.first, selected.second, v)
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

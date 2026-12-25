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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.AppCurrency
import com.example.core.ExportManager
import com.example.core.Formatters
import com.example.data.local.MonetizationProduct
import com.example.ui.components.AmbientGlowBackground
import com.example.ui.components.SectionHeader
import com.example.ui.components.StyledCardContainer
import com.example.ui.theme.CreatorTheme

/**
 * Professional RPM Calculator implementing:
 * RPM = (Estimated Earnings / Views) × 1000
 */
@Composable
fun RpmCalculatorScreen(
    currency: AppCurrency,
    prefillViews: Long,
    prefillEarningsUsd: Double,
    onCurrencyChange: (AppCurrency) -> Unit,
    onSaveToLog: (views: Long, earningsInCurrency: Double, product: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = CreatorTheme.colors
    val context = LocalContext.current

    var viewsInput by remember {
        mutableStateOf(if (prefillViews > 0) prefillViews.toString() else "100000")
    }
    var earningsInput by remember {
        mutableStateOf(
            if (prefillEarningsUsd > 0) {
                String.format(java.util.Locale.US, "%.2f", prefillEarningsUsd * currency.rateFromUsd)
            } else {
                String.format(java.util.Locale.US, "%.2f", 85.0 * currency.rateFromUsd)
            }
        )
    }
    var copiedNotice by remember { mutableStateOf(false) }

    val parsedViews = viewsInput.replace(",", "").toLongOrNull() ?: 0L
    val parsedEarnings = earningsInput.replace(",", "").toDoubleOrNull() ?: 0.0
    val rpm = Formatters.calculateRpm(parsedEarnings, parsedViews)
    val projectedPerMillion = rpm * 1000.0
    val projectedPer100k = rpm * 100.0

    AmbientGlowBackground(modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("rpm_calculator_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("rpm_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "RPM Calculator",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Revenue Per Mille (1,000 views)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            viewsInput = ""
                            earningsInput = ""
                            copiedNotice = false
                        }
                    ) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset inputs")
                    }
                }
            }

            // Currency Selector Pills
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppCurrency.entries.forEach { cur ->
                        val selected = cur == currency
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .border(
                                    1.dp,
                                    if (selected) Color.Transparent else ext.cardBorder,
                                    RoundedCornerShape(12.dp)
                                )
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onCurrencyChange(cur) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${cur.symbol} ${cur.code}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Hero Computed RPM Display Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    ext.accentBlueContainer,
                                    ext.positiveContainer
                                )
                            )
                        )
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
                        .padding(22.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Calculate,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "CALCULATED RPM",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = Formatters.formatRawCurrency(rpm, currency),
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("rpm_result_value")
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Formula: (Estimated Earnings ÷ Views) × 1,000",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Inputs Card
            item {
                StyledCardContainer(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeader(title = "Enter Your Metrics")
                        OutlinedTextField(
                            value = viewsInput,
                            onValueChange = { input ->
                                viewsInput = input.filter { it.isDigit() }
                                copiedNotice = false
                            },
                            label = { Text("Total Views") },
                            placeholder = { Text("e.g. 250000") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("rpm_views_input"),
                            shape = RoundedCornerShape(14.dp)
                        )
                        OutlinedTextField(
                            value = earningsInput,
                            onValueChange = { input ->
                                if (input.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                                    earningsInput = input
                                    copiedNotice = false
                                }
                            },
                            label = { Text("Estimated Earnings (${currency.code})") },
                            prefix = { Text("${currency.symbol} ") },
                            placeholder = { Text("e.g. 125.50") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("rpm_earnings_input"),
                            shape = RoundedCornerShape(14.dp)
                        )

                        // Quick scenario presets
                        Text(
                            text = "Quick View Presets",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.textMuted
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("10K" to "10000", "100K" to "100000", "500K" to "500000", "1M" to "1000000").forEach { (label, amountStr) ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { viewsInput = amountStr }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Earnings Projection Table
            item {
                StyledCardContainer(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(
                            title = "Projected Earnings",
                            subtitle = "At ${Formatters.formatRawCurrency(rpm, currency)} RPM"
                        )
                        ProjectionRow("Per 10,000 views", Formatters.formatRawCurrency(rpm * 10.0, currency))
                        ProjectionRow("Per 100,000 views", Formatters.formatRawCurrency(projectedPer100k, currency))
                        ProjectionRow("Per 1,000,000 views", Formatters.formatRawCurrency(projectedPerMillion, currency), highlight = true)
                    }
                }
            }

            // Copy & Save Actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val txt = "FB Creator RPM Calculation\nViews: ${Formatters.exactNumber(parsedViews)}\nEarnings: ${Formatters.formatRawCurrency(parsedEarnings, currency)}\nRPM: ${Formatters.formatRawCurrency(rpm, currency)}"
                            ExportManager.copyToClipboard(context, "RPM Calculation", txt)
                            copiedNotice = true
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("rpm_copy_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (copiedNotice) "Copied!" else "Copy")
                    }
                    Button(
                        onClick = {
                            if (parsedViews > 0L) {
                                onSaveToLog(parsedViews, parsedEarnings, MonetizationProduct.ADS_ON_REELS)
                            }
                        },
                        enabled = parsedViews > 0L && parsedEarnings >= 0.0,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("rpm_save_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save to Log")
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectionRow(
    label: String,
    value: String,
    highlight: Boolean = false
) {
    val ext = CreatorTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (highlight) ext.positiveContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = if (highlight) ext.positive else MaterialTheme.colorScheme.onSurface
        )
    }
}

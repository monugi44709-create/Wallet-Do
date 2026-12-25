package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.AppCurrency
import com.example.core.Formatters
import com.example.data.local.MonetizationProduct
import com.example.data.local.PerformanceAlertEntity
import com.example.ui.components.DataSourceType
import com.example.ui.components.InfoNoteCard
import com.example.ui.components.SourceBadge
import com.example.ui.theme.CreatorTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualEntrySheet(
    currency: AppCurrency,
    onDismiss: () -> Unit,
    onSave: (
        dateKey: String,
        views: Long,
        reach: Long,
        engagement: Long,
        reelsViews: Long,
        newFollowers: Long,
        lostFollowers: Long,
        totalFollowers: Long,
        earningsInCurrency: Double,
        product: String,
        note: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var dateKey by remember { mutableStateOf(Formatters.dateKeyDaysAgo(0)) }
    var views by remember { mutableStateOf("") }
    var reach by remember { mutableStateOf("") }
    var engagement by remember { mutableStateOf("") }
    var reelsViews by remember { mutableStateOf("") }
    var newFollowers by remember { mutableStateOf("") }
    var lostFollowers by remember { mutableStateOf("") }
    var totalFollowers by remember { mutableStateOf("") }
    var earnings by remember { mutableStateOf("") }
    var selectedProduct by remember { mutableStateOf(MonetizationProduct.ADS_ON_REELS) }
    var productExpanded by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp)
                .testTag("manual_entry_sheet"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Manual Data Entry", style = MaterialTheme.typography.headlineSmall)
                SourceBadge(source = DataSourceType.MANUAL)
            }
            Text(
                text = "Log any metrics not provided by your Meta API permissions. Entries are saved locally and always clearly labelled MANUAL.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = dateKey,
                onValueChange = { dateKey = it },
                label = { Text("Date (YYYY-MM-DD)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = views,
                    onValueChange = { views = it.filter(Char::isDigit) },
                    label = { Text("Total Views") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("manual_views_input")
                )
                OutlinedTextField(
                    value = reelsViews,
                    onValueChange = { reelsViews = it.filter(Char::isDigit) },
                    label = { Text("Reels Views") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = reach,
                    onValueChange = { reach = it.filter(Char::isDigit) },
                    label = { Text("Reach") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = engagement,
                    onValueChange = { engagement = it.filter(Char::isDigit) },
                    label = { Text("Engagement") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = newFollowers,
                    onValueChange = { newFollowers = it.filter(Char::isDigit) },
                    label = { Text("New Followers") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = lostFollowers,
                    onValueChange = { lostFollowers = it.filter(Char::isDigit) },
                    label = { Text("Lost Followers") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = totalFollowers,
                onValueChange = { totalFollowers = it.filter(Char::isDigit) },
                label = { Text("Total Followers (Optional)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = earnings,
                    onValueChange = { if (it.matches(Regex("^\\d*\\.?\\d{0,2}$"))) earnings = it },
                    label = { Text("Earnings (${currency.code})") },
                    prefix = { Text("${currency.symbol} ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("manual_earnings_input")
                )
                ExposedDropdownMenuBox(
                    expanded = productExpanded,
                    onExpandedChange = { productExpanded = it },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = selectedProduct,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Product") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = productExpanded) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(expanded = productExpanded, onDismissRequest = { productExpanded = false }) {
                        MonetizationProduct.all.forEach { prod ->
                            DropdownMenuItem(
                                text = { Text(prod) },
                                onClick = {
                                    selectedProduct = prod
                                    productExpanded = false
                                }
                            )
                        }
                    }
                }
            }
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (Optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = {
                    val safeDate = if (dateKey.matches(Regex("^\\d{4}-\\d{2}-\\d{2}$"))) dateKey else Formatters.dateKeyDaysAgo(0)
                    onSave(
                        safeDate,
                        views.toLongOrNull() ?: 0L,
                        reach.toLongOrNull() ?: 0L,
                        engagement.toLongOrNull() ?: 0L,
                        reelsViews.toLongOrNull() ?: 0L,
                        newFollowers.toLongOrNull() ?: 0L,
                        lostFollowers.toLongOrNull() ?: 0L,
                        totalFollowers.toLongOrNull() ?: 0L,
                        earnings.toDoubleOrNull() ?: 0.0,
                        selectedProduct,
                        note
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_manual_entry_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Save Local Entry", style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertsSheet(
    alerts: List<PerformanceAlertEntity>,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = CreatorTheme.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Performance Alerts", style = MaterialTheme.typography.headlineSmall)
                if (alerts.isNotEmpty()) {
                    TextButton(onClick = onClearAll) { Text("Clear") }
                }
            }
            if (alerts.isEmpty()) {
                Text(
                    text = "No performance alerts yet. You'll see growth spikes and Meta API sync updates here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                alerts.forEach { alert ->
                    val accent = when (alert.severity) {
                        "GROWTH" -> ext.positive
                        "WARNING" -> ext.accentAmber
                        else -> ext.accentBlue
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = alert.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = Formatters.fullDate(alert.createdAt),
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.textMuted
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = alert.body,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CustomDateRangeDialog(
    initialStart: String?,
    initialEnd: String?,
    onApply: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var start by remember { mutableStateOf(initialStart ?: Formatters.dateKeyDaysAgo(13)) }
    var end by remember { mutableStateOf(initialEnd ?: Formatters.dateKeyDaysAgo(0)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Custom Date Range", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Enter dates in YYYY-MM-DD format.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = start,
                    onValueChange = { start = it },
                    label = { Text("Start Date") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = end,
                    onValueChange = { end = it },
                    label = { Text("End Date") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val dateRx = Regex("^\\d{4}-\\d{2}-\\d{2}$")
                    if (dateRx.matches(start) && dateRx.matches(end)) {
                        val (s, e) = if (start <= end) start to end else end to start
                        onApply(s, e)
                    }
                }
            ) { Text("Apply") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun MetaOAuthSetupDialog(
    redirectUri: String,
    onEnableDemoMode: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Meta OAuth Setup Required", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "To connect live Facebook Pages using official Meta Graph API v21.0, configure your public Meta Developer App ID (META_APP_ID) in your project Secrets or Gradle properties and register this OAuth redirect URI in your Meta App Dashboard:",
                    style = MaterialTheme.typography.bodyMedium
                )
                InfoNoteCard(text = redirectUri)
                Text(
                    "For security, this app never asks for Facebook passwords and never embeds an App Secret in the APK. You can also explore every feature right now using clearly labelled Demo Mode.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                onEnableDemoMode()
                onDismiss()
            }) { Text("Use Demo Mode") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

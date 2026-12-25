package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppCurrency
import com.example.core.Formatters
import com.example.data.local.ConnectedPageEntity
import com.example.ui.components.AmbientGlowBackground
import com.example.ui.components.CreatorAvatar
import com.example.ui.components.DataSourceType
import com.example.ui.components.DemoModeBanner
import com.example.ui.components.InfoNoteCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SimpleConfirmDialog
import com.example.ui.components.SourceBadge
import com.example.ui.components.StyledCardContainer
import com.example.ui.state.MainUiState
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.CreatorTheme

/**
 * Combined "More / Tools & Settings" hub providing instant navigation to:
 * RPM Calculator, Followers Analytics, Connected Facebook Pages, Manual Entry,
 * Theme Mode (Dark/Light/System), Currency (INR/USD/EUR/GBP), Demo Mode, Notifications,
 * CSV Export, Share Report, and Copy Stats.
 */
@Composable
fun MoreToolsScreen(
    state: MainUiState,
    onOpenRpmCalculator: () -> Unit,
    onOpenFollowers: () -> Unit,
    onOpenPages: () -> Unit,
    onOpenManualEntry: () -> Unit,
    onThemeChange: (AppThemeMode) -> Unit,
    onCurrencyChange: (AppCurrency) -> Unit,
    onDemoModeChange: (Boolean) -> Unit,
    onAlertsToggle: (Boolean) -> Unit,
    onExportCsv: () -> Unit,
    onShareReport: () -> Unit,
    onCopyStats: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = CreatorTheme.colors
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onAlertsToggle(granted)
    }

    AmbientGlowBackground(modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("more_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Tools & Settings",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Accounts, calculators, exports & preferences",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                DemoModeBanner(
                    visible = state.prefs.demoModeEnabled,
                    onExitDemo = { onDemoModeChange(false) }
                )
            }

            // Creator Tools Menu
            item {
                StyledCardContainer(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        SectionHeader(title = "Creator Tools")
                        Spacer(modifier = Modifier.height(6.dp))
                        SettingsNavRow(
                            title = "Facebook Pages & OAuth",
                            subtitle = if (state.activePage != null) state.activePage.pageName else "Connect via Meta Graph API",
                            icon = Icons.Rounded.AccountCircle,
                            iconTint = ext.accentBlue,
                            onClick = onOpenPages,
                            testTag = "more_pages_row"
                        )
                        SettingsNavRow(
                            title = "RPM Calculator",
                            subtitle = "Calculate earnings per 1,000 views",
                            icon = Icons.Rounded.Calculate,
                            iconTint = ext.positive,
                            onClick = onOpenRpmCalculator,
                            testTag = "more_rpm_row"
                        )
                        SettingsNavRow(
                            title = "Followers Analytics",
                            subtitle = "Daily gains, lost followers & growth chart",
                            icon = Icons.Rounded.Groups,
                            iconTint = ext.accentViolet,
                            onClick = onOpenFollowers,
                            testTag = "more_followers_row"
                        )
                        SettingsNavRow(
                            title = "Manual Data Entry",
                            subtitle = "Log unavailable API metrics locally",
                            icon = Icons.Rounded.EditNote,
                            iconTint = ext.accentAmber,
                            onClick = onOpenManualEntry,
                            testTag = "more_manual_entry_row"
                        )
                    }
                }
            }

            // Export & Sharing
            item {
                StyledCardContainer(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        SectionHeader(title = "Reports & Export")
                        Spacer(modifier = Modifier.height(6.dp))
                        SettingsNavRow(
                            title = "Export Analytics to CSV",
                            subtitle = "Download or send spreadsheet for selected range",
                            icon = Icons.Rounded.Download,
                            iconTint = ext.positive,
                            onClick = onExportCsv,
                            testTag = "more_export_csv_row"
                        )
                        SettingsNavRow(
                            title = "Share Analytics Report",
                            subtitle = "Send text summary via Android share sheet",
                            icon = Icons.Rounded.Share,
                            iconTint = ext.accentBlue,
                            onClick = onShareReport,
                            testTag = "more_share_report_row"
                        )
                        SettingsNavRow(
                            title = "Copy Statistics",
                            subtitle = "Copy current KPI snapshot to clipboard",
                            icon = Icons.Rounded.ContentCopy,
                            iconTint = ext.accentCyan,
                            onClick = onCopyStats,
                            testTag = "more_copy_stats_row"
                        )
                    }
                }
            }

            // Currency Selector (INR, USD, EUR, GBP)
            item {
                StyledCardContainer(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Payments, contentDescription = null, tint = ext.positive)
                            Text("Display Currency", style = MaterialTheme.typography.titleLarge)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AppCurrency.entries.forEach { cur ->
                                val selected = state.prefs.currency == cur
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onCurrencyChange(cur) }
                                        .testTag("currency_${cur.code.lowercase()}")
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
                }
            }

            // Theme Mode (Dark / Light / System)
            item {
                StyledCardContainer(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Palette, contentDescription = null, tint = ext.accentBlue)
                            Text("Appearance", style = MaterialTheme.typography.titleLarge)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AppThemeMode.entries.forEach { mode ->
                                val selected = state.prefs.themeMode == mode
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) ext.accentBlue else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onThemeChange(mode) }
                                        .testTag("theme_${mode.name.lowercase()}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = mode.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Toggles: Demo Mode & Notifications
            item {
                StyledCardContainer(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Science, contentDescription = null, tint = ext.accentViolet)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Demo Mode (Sample Data)", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Displays clearly labelled sample charts before connecting Facebook",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.textMuted
                                )
                            }
                            Switch(
                                checked = state.prefs.demoModeEnabled,
                                onCheckedChange = onDemoModeChange,
                                modifier = Modifier.testTag("demo_mode_switch")
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Notifications, contentDescription = null, tint = ext.accentAmber)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Performance Alerts", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Notify on major view, follower, or sync updates",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.textMuted
                                )
                            }
                            Switch(
                                checked = state.prefs.alertsEnabled,
                                onCheckedChange = { enable ->
                                    if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        onAlertsToggle(enable)
                                    }
                                },
                                modifier = Modifier.testTag("alerts_switch")
                            )
                        }
                    }
                }
            }

            item {
                InfoNoteCard(
                    text = "Security: OAuth tokens are encrypted locally via Android Keystore (AES-256-GCM) and excluded from cloud backups. This app never asks for or stores Facebook passwords."
                )
            }
        }
    }
}

@Composable
private fun SettingsNavRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(iconTint.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = title, tint = iconTint, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = CreatorTheme.colors.textMuted)
        }
        Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = CreatorTheme.colors.textMuted
        )
    }
}

@Composable
fun PagesScreen(
    state: MainUiState,
    onConnectFacebook: () -> Unit,
    onRefresh: () -> Unit,
    onSelectPage: (String) -> Unit,
    onDisconnectPage: (String) -> Unit,
    onDisconnectAll: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = CreatorTheme.colors
    var pageToDisconnect by remember { mutableStateOf<ConnectedPageEntity?>(null) }

    AmbientGlowBackground(modifier = modifier) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("pages_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("pages_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text(
                            text = "Facebook Pages",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Official Meta Graph API & OAuth 2.0",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                StyledCardContainer(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(ext.accentBlueContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Security, contentDescription = null, tint = ext.accentBlue)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Official Meta OAuth", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    if (state.isMetaConfigured) "Ready to authenticate securely in browser"
                                    else "Configure META_APP_ID to enable live OAuth",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.textMuted
                                )
                            }
                            SourceBadge(
                                source = if (state.isMetaConfigured) DataSourceType.META_API else DataSourceType.NONE
                            )
                        }
                        Button(
                            onClick = onConnectFacebook,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("connect_facebook_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ext.accentBlue, contentColor = Color.White)
                        ) {
                            Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (state.pages.any { !it.pageId.startsWith("demo_") }) "Reconnect / Add Page" else "Connect Facebook",
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = onRefresh,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Sync Now")
                            }
                            OutlinedButton(
                                onClick = onDisconnectAll,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.LinkOff, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Clear Tokens")
                            }
                        }
                    }
                }
            }

            item {
                SectionHeader(
                    title = if (state.prefs.demoModeEnabled) "Demo Sample Pages" else "Connected Pages",
                    subtitle = "Switch between multiple Facebook Pages"
                )
            }

            if (state.pages.isEmpty()) {
                item {
                    StyledCardContainer(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "No Facebook Pages connected yet. Use the Connect Facebook button above to sign in with Meta OAuth.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(state.pages, key = { it.pageId }) { page ->
                    val isSelected = page.pageId == state.activePage?.pageId
                    val isDemoPage = page.pageId.startsWith("demo_")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else ext.cardBorder,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable { onSelectPage(page.pageId) }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CreatorAvatar(
                            imageUrl = page.avatarUrl,
                            contentDescription = page.pageName,
                            size = 48.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = page.pageName,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (isDemoPage) SourceBadge(source = DataSourceType.DEMO)
                            }
                            Text(
                                text = "${page.category} • ${Formatters.compactNumber(page.followerCount)} followers",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.textMuted
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Active page",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        if (!isDemoPage) {
                            IconButton(onClick = { pageToDisconnect = page }) {
                                Icon(
                                    imageVector = Icons.Rounded.LinkOff,
                                    contentDescription = "Disconnect page",
                                    tint = ext.negative
                                )
                            }
                        }
                    }
                }
            }

            item {
                InfoNoteCard(
                    text = "Requested Meta scopes: pages_show_list, pages_read_engagement, read_insights, pages_read_user_content. Passwords are never entered in this app. Redirect URI: ${state.metaRedirectUri}"
                )
            }
        }
    }

    pageToDisconnect?.let { page ->
        SimpleConfirmDialog(
            title = "Disconnect Page?",
            message = "Remove \"${page.pageName}\" and its cached API insights/tokens from this device? Your manual entries stay safe.",
            confirmLabel = "Disconnect",
            onConfirm = {
                onDisconnectPage(page.pageId)
                pageToDisconnect = null
            },
            onDismiss = { pageToDisconnect = null }
        )
    }
}

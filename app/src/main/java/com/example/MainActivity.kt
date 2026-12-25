package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.core.AlertNotifier
import com.example.core.ExportManager
import com.example.core.Formatters
import com.example.ui.screens.AlertsSheet
import com.example.ui.screens.AudienceScreen
import com.example.ui.screens.CustomDateRangeDialog
import com.example.ui.screens.EarningsScreen
import com.example.ui.screens.FollowersScreen
import com.example.ui.screens.ManualEntrySheet
import com.example.ui.screens.MetaOAuthSetupDialog
import com.example.ui.screens.MoreToolsScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.PagesScreen
import com.example.ui.screens.ReelsScreen
import com.example.ui.screens.RpmCalculatorScreen
import com.example.ui.state.MainViewModel
import com.example.ui.theme.CreatorTheme
import com.example.ui.theme.FBCreatorTheme

private object Routes {
    const val OVERVIEW = "overview"
    const val EARNINGS = "earnings"
    const val REELS = "reels"
    const val AUDIENCE = "audience"
    const val MORE = "more"
    const val RPM = "rpm"
    const val FOLLOWERS = "followers"
    const val PAGES = "pages"
}

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val primaryTabs = listOf(
    NavTab(Routes.OVERVIEW, "Overview", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    NavTab(Routes.EARNINGS, "Earnings", Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
    NavTab(Routes.REELS, "Reels", Icons.Rounded.PlayCircle, Icons.Outlined.PlayCircle),
    NavTab(Routes.AUDIENCE, "Audience", Icons.Rounded.Groups, Icons.Outlined.Groups),
    NavTab(Routes.MORE, "More", Icons.Rounded.Menu, Icons.Outlined.Menu)
)

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        AlertNotifier.ensureChannel(this)
        handleOAuthIntentIfPresent(intent)

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            FBCreatorTheme(themeMode = state.prefs.themeMode) {
                CreatorAnalyticsApp(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleOAuthIntentIfPresent(intent)
    }

    private fun handleOAuthIntentIfPresent(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme == "fbcreatoranalytics" && data.host == "oauth") {
            viewModel.handleOAuthRedirect(data)
        }
    }
}

@Composable
private fun CreatorAnalyticsApp(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val ext = CreatorTheme.colors

    LaunchedEffect(state.statusBanner, state.errorMessage) {
        val msg = state.errorMessage ?: state.statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    val showChrome = currentDestination?.route in primaryTabs.map { it.route }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val onShareReport: () -> Unit = {
        val report = viewModel.buildTextReport()
        ExportManager.shareTextReport(
            context = context,
            title = "FB Creator Analytics Report",
            reportText = report
        )
    }

    val onCopyStats: () -> Unit = {
        val report = viewModel.buildTextReport()
        ExportManager.copyToClipboard(context, "FB Creator Analytics", report)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showChrome && !useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp,
                        modifier = Modifier.testTag("bottom_nav_bar")
                    ) {
                        primaryTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = ext.positiveContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showChrome && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        primaryTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = ext.positiveContainer
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.OVERVIEW,
                        enterTransition = { fadeIn(tween(180)) },
                        exitTransition = { fadeOut(tween(140)) }
                    ) {
                        composable(Routes.OVERVIEW) {
                            OverviewScreen(
                                state = state,
                                onSelectFilter = viewModel::setDateFilter,
                                onOpenAlerts = viewModel::openAlertsSheet,
                                onOpenPages = { navController.navigate(Routes.PAGES) },
                                onOpenEarnings = { navigateToTab(Routes.EARNINGS) },
                                onOpenReels = { navigateToTab(Routes.REELS) },
                                onOpenFollowers = { navController.navigate(Routes.FOLLOWERS) },
                                onOpenRpmCalculator = { navController.navigate(Routes.RPM) },
                                onOpenManualEntry = viewModel::openManualEntrySheet,
                                onConnectFacebook = { viewModel.startFacebookOAuth(context) },
                                onToggleDemoMode = viewModel::setDemoMode,
                                onRefresh = viewModel::refreshActivePage,
                                onExportCsv = { viewModel.exportCsv(context) },
                                onShareReport = onShareReport,
                                onCopyStats = {
                                    onCopyStats()
                                    android.widget.Toast.makeText(context, "Statistics copied to clipboard", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            )
                        }

                        composable(Routes.EARNINGS) {
                            EarningsScreen(
                                state = state,
                                onSelectFilter = viewModel::setDateFilter,
                                onOpenRpmCalculator = { navController.navigate(Routes.RPM) },
                                onOpenManualEntry = viewModel::openManualEntrySheet,
                                onToggleDemoMode = viewModel::setDemoMode,
                                onDeleteManualEntry = viewModel::deleteManualInsight
                            )
                        }

                        composable(Routes.REELS) {
                            ReelsScreen(
                                state = state,
                                onSelectFilter = viewModel::setDateFilter,
                                onToggleDemoMode = viewModel::setDemoMode,
                                onAddManualReel = viewModel::saveManualReel
                            )
                        }

                        composable(Routes.AUDIENCE) {
                            AudienceScreen(
                                state = state,
                                onSelectFilter = viewModel::setDateFilter,
                                onToggleDemoMode = viewModel::setDemoMode,
                                onAddManualCountry = viewModel::saveManualCountry
                            )
                        }

                        composable(Routes.MORE) {
                            MoreToolsScreen(
                                state = state,
                                onOpenRpmCalculator = { navController.navigate(Routes.RPM) },
                                onOpenFollowers = { navController.navigate(Routes.FOLLOWERS) },
                                onOpenPages = { navController.navigate(Routes.PAGES) },
                                onOpenManualEntry = viewModel::openManualEntrySheet,
                                onThemeChange = viewModel::setThemeMode,
                                onCurrencyChange = viewModel::setCurrency,
                                onDemoModeChange = viewModel::setDemoMode,
                                onAlertsToggle = viewModel::setAlertsEnabled,
                                onExportCsv = { viewModel.exportCsv(context) },
                                onShareReport = onShareReport,
                                onCopyStats = {
                                    onCopyStats()
                                    android.widget.Toast.makeText(context, "Statistics copied to clipboard", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            )
                        }

                        composable(Routes.RPM) {
                            RpmCalculatorScreen(
                                currency = state.prefs.currency,
                                prefillViews = state.summary.totalViews,
                                prefillEarningsUsd = state.summary.estimatedEarningsUsd,
                                onCurrencyChange = viewModel::setCurrency,
                                onSaveToLog = { views, earningsInCurrency, product ->
                                    viewModel.saveManualDailyEntry(
                                        dateKey = Formatters.dateKeyDaysAgo(0),
                                        views = views,
                                        reach = 0L,
                                        engagement = 0L,
                                        reelsViews = 0L,
                                        newFollowers = 0L,
                                        lostFollowers = 0L,
                                        totalFollowers = 0L,
                                        earningsInSelectedCurrency = earningsInCurrency,
                                        product = product,
                                        note = "Logged from RPM Calculator"
                                    )
                                    navController.popBackStack()
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.FOLLOWERS) {
                            FollowersScreen(
                                state = state,
                                onSelectFilter = viewModel::setDateFilter,
                                onToggleDemoMode = viewModel::setDemoMode,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.PAGES) {
                            PagesScreen(
                                state = state,
                                onConnectFacebook = { viewModel.startFacebookOAuth(context) },
                                onRefresh = viewModel::refreshActivePage,
                                onSelectPage = viewModel::selectPage,
                                onDisconnectPage = viewModel::disconnectPage,
                                onDisconnectAll = viewModel::disconnectAllFacebook,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }

                    androidx.compose.animation.AnimatedVisibility(
                        visible = state.isLoading,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                    ) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }

    if (state.showManualEntrySheet) {
        ManualEntrySheet(
            currency = state.prefs.currency,
            onDismiss = viewModel::closeManualEntrySheet,
            onSave = viewModel::saveManualDailyEntry
        )
    }

    if (state.showAlertsSheet) {
        AlertsSheet(
            alerts = state.alerts,
            onClearAll = viewModel::clearAllAlerts,
            onDismiss = viewModel::closeAlertsSheet
        )
    }

    if (state.showCustomDatePicker) {
        CustomDateRangeDialog(
            initialStart = state.prefs.customStartDate,
            initialEnd = state.prefs.customEndDate,
            onApply = viewModel::setCustomDateRange,
            onDismiss = viewModel::dismissCustomDatePicker
        )
    }

    if (state.showMetaSetupDialog) {
        MetaOAuthSetupDialog(
            redirectUri = state.metaRedirectUri,
            onEnableDemoMode = { viewModel.setDemoMode(true) },
            onDismiss = viewModel::dismissMetaSetupDialog
        )
    }
}

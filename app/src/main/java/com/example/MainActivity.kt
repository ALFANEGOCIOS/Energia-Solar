package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.SolarSystemEntity
import com.example.ui.SolarViewModel
import com.example.ui.SolarViewModelFactory
import com.example.ui.screens.AnalysisScreen
import com.example.ui.screens.BatteryDetailScreen
import com.example.ui.screens.DirectoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OnboardingWizardScreen
import com.example.ui.screens.ProfileAlertsScreen
import com.example.ui.screens.SystemEditorDialog
import com.example.ui.screens.ToolsScreen
import com.example.ui.screens.ToolsSubTab
import com.example.ui.screens.WizardGoal
import com.example.ui.theme.EnergiaSolarCubaTheme
import com.example.ui.theme.IceBackground
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SolarEmerald
import com.example.ui.theme.SolarEmeraldDark
import com.example.ui.theme.SolarEmeraldSoft

private enum class MainTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("inicio", R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home),
    ANALYSIS("analisis", R.string.nav_analysis, Icons.Rounded.Analytics, Icons.Outlined.Analytics),
    DIRECTORY("directorio", R.string.nav_directory, Icons.Rounded.Storefront, Icons.Outlined.Storefront),
    TOOLS("herramientas", R.string.nav_tools, Icons.Rounded.Build, Icons.Outlined.Build),
    PROFILE("perfil", R.string.nav_profile, Icons.Rounded.Person, Icons.Outlined.Person)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as EnergiaSolarApp
        setContent {
            val vm: SolarViewModel = viewModel(
                factory = SolarViewModelFactory(app.container)
            )
            val state by vm.uiState.collectAsStateWithLifecycle()
            var pendingWizardGoal by remember { mutableStateOf<WizardGoal?>(null) }

            EnergiaSolarCubaTheme(darkTheme = state.isDarkTheme) {
                when (state.hasCompletedOnboarding) {
                    null -> Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(IceBackground),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = SolarEmerald)
                    }

                    false -> OnboardingWizardScreen(
                        initialName = state.userName,
                        initialCurrency = state.currency.active,
                        initialHouseModel = state.houseModel,
                        onComplete = { result ->
                            vm.completeOnboarding(result) { goal ->
                                pendingWizardGoal = goal
                            }
                        }
                    )

                    true -> EnergiaSolarRoot(
                        viewModel = vm,
                        pendingWizardGoal = pendingWizardGoal,
                        onConsumedWizardGoal = { pendingWizardGoal = null }
                    )
                }
            }
        }
    }
}

@Composable
private fun EnergiaSolarRoot(
    viewModel: SolarViewModel,
    pendingWizardGoal: WizardGoal?,
    onConsumedWizardGoal: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var toolsSubTab by remember { mutableStateOf(ToolsSubTab.CALCULATOR) }
    var showBatteryDetail by remember { mutableStateOf(false) }
    var editingSystem by remember { mutableStateOf<SolarSystemEntity?>(null) }
    var showNewSystemDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(pendingWizardGoal) {
        if (pendingWizardGoal == WizardGoal.WANTS_TO_BUY) {
            currentTab = MainTab.TOOLS
            toolsSubTab = ToolsSubTab.QUOTER
            onConsumedWizardGoal()
        } else if (pendingWizardGoal != null) {
            currentTab = MainTab.HOME
            onConsumedWizardGoal()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(currentTab) {
        if (currentTab == MainTab.DIRECTORY) {
            viewModel.syncCatalogAutomatically()
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.syncCatalogAutomatically()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (showBatteryDetail) {
        BackHandler { showBatteryDetail = false }
    } else if (currentTab != MainTab.HOME) {
        BackHandler { currentTab = MainTab.HOME }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 700.dp

        if (showBatteryDetail) {
            Scaffold(
                containerColor = PureWhite,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing
            ) { padding ->
                BatteryDetailScreen(
                    state = state,
                    onBack = { showBatteryDetail = false },
                    onUpdateBattery = viewModel::updateBatterySettings,
                    onEditSystem = { editingSystem = it },
                    modifier = Modifier.padding(padding)
                )
            }
        } else {
            Scaffold(
                containerColor = IceBackground,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!isExpanded) {
                        NavigationBar(
                            containerColor = PureWhite,
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = tab == currentTab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    modifier = Modifier.testTag("nav_tab_${tab.route}"),
                                    icon = {
                                        if (tab == MainTab.PROFILE && state.unreadAlertCount > 0) {
                                            BadgedBox(badge = {
                                                Badge { Text(state.unreadAlertCount.toString()) }
                                            }) {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = stringResource(tab.labelRes)
                                                )
                                            }
                                        } else {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = stringResource(tab.labelRes)
                                            )
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(tab.labelRes),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = SolarEmeraldDark,
                                        selectedTextColor = InkPrimary,
                                        indicatorColor = SolarEmeraldSoft,
                                        unselectedIconColor = InkSecondary,
                                        unselectedTextColor = InkSecondary
                                    )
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
                    if (isExpanded) {
                        NavigationRail(
                            containerColor = PureWhite,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = tab == currentTab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(tab.labelRes)) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = SolarEmeraldDark,
                                        selectedTextColor = InkPrimary,
                                        indicatorColor = SolarEmeraldSoft,
                                        unselectedIconColor = InkSecondary,
                                        unselectedTextColor = InkSecondary
                                    )
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        when (currentTab) {
                            MainTab.HOME -> HomeScreen(
                                state = state,
                                onSelectSystem = viewModel::selectActiveSystem,
                                onOpenBatteryDetail = { showBatteryDetail = true },
                                onOpenAnalysis = { currentTab = MainTab.ANALYSIS },
                                onOpenCalculator = {
                                    toolsSubTab = ToolsSubTab.CALCULATOR
                                    currentTab = MainTab.TOOLS
                                },
                                onOpenQuoter = {
                                    toolsSubTab = ToolsSubTab.QUOTER
                                    currentTab = MainTab.TOOLS
                                },
                                onOpenGuides = {
                                    toolsSubTab = ToolsSubTab.GUIDES
                                    currentTab = MainTab.TOOLS
                                },
                                onOpenAlerts = { currentTab = MainTab.PROFILE },
                                onRefreshWeather = { prov -> viewModel.refreshWeather(prov, silent = false) },
                                onCycleCurrency = viewModel::cycleCurrency,
                                onSelectHouseModel = viewModel::setHouseModel,
                                onEditSystem = { editingSystem = it },
                                onAddNewSystem = { showNewSystemDialog = true }
                            )

                            MainTab.ANALYSIS -> AnalysisScreen(
                                state = state,
                                onAddLog = viewModel::addEnergyLog,
                                onDeleteLog = viewModel::deleteEnergyLog,
                                onCycleCurrency = viewModel::cycleCurrency
                            )

                            MainTab.DIRECTORY -> DirectoryScreen(
                                state = state,
                                observeReviews = viewModel::observeReviews,
                                onAddReview = viewModel::addReview,
                                onCycleCurrency = viewModel::cycleCurrency
                            )

                            MainTab.TOOLS -> ToolsScreen(
                                state = state,
                                selectedTab = toolsSubTab,
                                onSelectTab = { toolsSubTab = it },
                                onSaveAppliance = viewModel::saveAppliance,
                                onToggleAppliance = viewModel::toggleAppliance,
                                onDeleteAppliance = viewModel::deleteAppliance,
                                onSaveQuote = viewModel::saveQuoteProposal,
                                onDeleteQuote = viewModel::deleteQuote,
                                onRecordQuoteRequest = viewModel::recordQuoteRequest,
                                onToggleOfflineGuide = viewModel::toggleOfflineGuide,
                                onCycleCurrency = viewModel::cycleCurrency
                            )

                            MainTab.PROFILE -> ProfileAlertsScreen(
                                state = state,
                                onSetCurrency = viewModel::setCurrency,
                                onSelectHouseModel = viewModel::setHouseModel,
                                onToggleEnergyPulse = viewModel::setShowEnergyPulse,
                                onToggleDarkTheme = viewModel::setDarkTheme,
                                onUpdateRates = viewModel::updateExchangeRates,
                                onUpdateProfile = viewModel::updateUserProfile,
                                onSelectSystem = viewModel::selectActiveSystem,
                                onEditSystem = { editingSystem = it },
                                onAddNewSystem = { showNewSystemDialog = true },
                                onDeleteSystem = viewModel::deleteSystem,
                                onMarkAlertRead = viewModel::markAlertRead,
                                onMarkAllRead = viewModel::markAllAlertsRead,
                                onDeleteAlert = viewModel::deleteAlert,
                                onExportBackup = viewModel::exportBackupText,
                                onRestartWizard = viewModel::restartOnboarding
                            )
                        }
                    }
                }
            }
        }
    }

    editingSystem?.let { sys ->
        SystemEditorDialog(
            initial = sys,
            onDismiss = { editingSystem = null },
            onSave = { updated ->
                viewModel.saveSystem(updated, makeActive = true)
                editingSystem = null
            }
        )
    }

    if (showNewSystemDialog) {
        SystemEditorDialog(
            initial = null,
            onDismiss = { showNewSystemDialog = false },
            onSave = { created ->
                viewModel.saveSystem(created, makeActive = true)
                showNewSystemDialog = false
            }
        )
    }
}

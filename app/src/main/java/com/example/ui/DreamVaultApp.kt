package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.preferences.ReminderMode
import com.example.data.repository.QuickSaveOutcome
import com.example.notifications.ReminderMessage
import com.example.ui.components.QuickSaveBottomSheet
import com.example.ui.screens.DreamsScreen
import com.example.ui.screens.GridScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.RoutinesScreen
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralMissed
import com.example.ui.theme.EmeraldVault
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.MetallicGoldContainer
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.util.InrFormatter

object DreamVaultRoutes {
    const val ROUTE_HOME = "home"
    const val ROUTE_GRID = "grid"
    const val ROUTE_ROUTINES = "routines"
    const val ROUTE_DREAMS = "dreams"
}

private data class NavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val destinations = listOf(
    NavDestination(
        route = DreamVaultRoutes.ROUTE_HOME,
        label = "Home",
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    NavDestination(
        route = DreamVaultRoutes.ROUTE_GRID,
        label = "Grid",
        selectedIcon = Icons.Rounded.GridView,
        unselectedIcon = Icons.Outlined.GridView
    ),
    NavDestination(
        route = DreamVaultRoutes.ROUTE_ROUTINES,
        label = "Routines",
        selectedIcon = Icons.Rounded.CheckBox,
        unselectedIcon = Icons.Outlined.CheckBox
    ),
    NavDestination(
        route = DreamVaultRoutes.ROUTE_DREAMS,
        label = "Dreams",
        selectedIcon = Icons.Rounded.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome
    )
)

@Composable
fun DreamVaultApp(
    viewModel: DreamVaultViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: DreamVaultRoutes.ROUTE_HOME

    val snackbarHostState = remember { SnackbarHostState() }
    var showQuickSaveSheet by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is UiFeedbackEvent.ToastMessage -> {
                    snackbarHostState.showSnackbar(event.message)
                }

                is UiFeedbackEvent.QuickSaveResult -> {
                    val msg = when (val o = event.outcome) {
                        is QuickSaveOutcome.Saved ->
                            "Cut & saved ${InrFormatter.format(o.dayNumber)} into DreamVault!"
                        is QuickSaveOutcome.AlreadySaved ->
                            if (o.suggestedDay != null) {
                                "₹${o.requestedDay} already saved. Try ₹${o.suggestedDay}!"
                            } else {
                                "All tiles are already saved!"
                            }
                        QuickSaveOutcome.InvalidAmount ->
                            "Enter an amount between ₹1 and ₹365."
                    }
                    snackbarHostState.showSnackbar(msg)
                }
            }
        }
    }

    val navigateTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(ObsidianBlack, ObsidianElevated, ObsidianBlack)
                )
            )
    ) {
        val useRail = maxWidth >= 720.dp

        Scaffold(
            containerColor = ObsidianBlack,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = { showQuickSaveSheet = true },
                    containerColor = MetallicGold,
                    contentColor = ObsidianBlack,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.testTag("fab_quick_save")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Quick Save",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            },
            bottomBar = {
                if (!useRail) {
                    Column {
                        HorizontalDivider(color = HairlineBorder.copy(alpha = 0.7f))
                        NavigationBar(
                            containerColor = ObsidianElevated.copy(alpha = 0.96f),
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            destinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTab(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = dest.label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MetallicGold,
                                        selectedTextColor = MetallicGold,
                                        indicatorColor = MetallicGoldContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_${dest.route}")
                                )
                            }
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
                if (useRail) {
                    NavigationRail(
                        containerColor = ObsidianElevated,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))
                        destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MetallicGold,
                                    selectedTextColor = MetallicGold,
                                    indicatorColor = MetallicGoldContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("rail_${dest.route}")
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = DreamVaultRoutes.ROUTE_HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(DreamVaultRoutes.ROUTE_HOME) {
                        HomeScreen(
                            state = state,
                            onOpenQuickSave = { showQuickSaveSheet = true },
                            onNavigateToGrid = { navigateTab(DreamVaultRoutes.ROUTE_GRID) },
                            onNavigateToRoutines = { navigateTab(DreamVaultRoutes.ROUTE_ROUTINES) },
                            onNavigateToDreams = { navigateTab(DreamVaultRoutes.ROUTE_DREAMS) },
                            onToggleRoutine = viewModel::toggleRoutineToday,
                            onDismissBanner = viewModel::dismissBannerForToday,
                            onUpdateChallengeDay = viewModel::setChallengeDayNumber
                        )
                    }
                    composable(DreamVaultRoutes.ROUTE_GRID) {
                        GridScreen(
                            state = state,
                            onUpdateTileStatus = viewModel::updateTileStatus
                        )
                    }
                    composable(DreamVaultRoutes.ROUTE_ROUTINES) {
                        RoutinesScreen(
                            state = state,
                            onAddRoutine = viewModel::addRoutine,
                            onToggleRoutineToday = viewModel::toggleRoutineToday,
                            onArchiveRoutine = viewModel::archiveRoutine
                        )
                    }
                    composable(DreamVaultRoutes.ROUTE_DREAMS) {
                        DreamsScreen(
                            state = state,
                            onAddDream = viewModel::addDream,
                            onSetActiveDream = viewModel::setActiveDream,
                            onDeleteDream = viewModel::deleteDream,
                            onSetDeadlineTime = viewModel::setDeadlineTime,
                            onSetReminderMode = viewModel::setReminderMode,
                            onSetNotificationsEnabled = viewModel::setNotificationsEnabled,
                            onSimulateReminder = { viewModel.simulateDeadlineReminder(true) }
                        )
                    }
                }
            }
        }
    }

    if (showQuickSaveSheet) {
        QuickSaveBottomSheet(
            state = state,
            onDismiss = { showQuickSaveSheet = false },
            onQuickSaveAmount = viewModel::quickSaveAmount
        )
    }

    state.simulatedPopupMessage?.let { popup ->
        SimulatedReminderPopup(
            message = popup,
            isSavage = state.preferences.reminderMode == ReminderMode.SAVAGE_DESI,
            onDismiss = viewModel::dismissSimulatedPopup,
            onQuickSave = {
                viewModel.dismissSimulatedPopup()
                showQuickSaveSheet = true
            }
        )
    }
}

@Composable
private fun SimulatedReminderPopup(
    message: ReminderMessage,
    isSavage: Boolean,
    onDismiss: () -> Unit,
    onQuickSave: () -> Unit
) {
    val accent = if (isSavage) CoralMissed else EmeraldVault
    val container = if (isSavage) CoralContainer else MetallicGoldContainer

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        icon = {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = container,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = accent
                    )
                }
            }
        },
        title = {
            Text(
                text = message.headline,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
        },
        text = {
            Text(
                text = message.body,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        confirmButton = {
            Button(
                onClick = onQuickSave,
                colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = ObsidianBlack),
                modifier = Modifier.testTag("popup_quick_save")
            ) {
                Text("Quick Save Now", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Later", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

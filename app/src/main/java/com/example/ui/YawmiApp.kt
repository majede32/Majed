package com.example.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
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
import com.example.domain.DhikrCategory
import com.example.domain.LibraryDestination
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.MuhasabahScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.SettingsScreen

object YawmiRoutes {
    const val HOME = "home"
    const val SCHEDULE = "schedule"
    const val LIBRARY = "library"
    const val MUHASABAH = "muhasabah"
    const val SETTINGS = "settings"
}

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val primaryTabs = listOf(
    NavTab(
        route = YawmiRoutes.HOME,
        label = "الرئيسية",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home"
    ),
    NavTab(
        route = YawmiRoutes.SCHEDULE,
        label = "البرنامج",
        selectedIcon = Icons.Filled.CalendarToday,
        unselectedIcon = Icons.Outlined.CalendarToday,
        testTag = "nav_schedule"
    ),
    NavTab(
        route = YawmiRoutes.LIBRARY,
        label = "المكتبة",
        selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
        unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
        testTag = "nav_library"
    ),
    NavTab(
        route = YawmiRoutes.MUHASABAH,
        label = "المحاسبة",
        selectedIcon = Icons.Filled.NightsStay,
        unselectedIcon = Icons.Outlined.NightsStay,
        testTag = "nav_muhasabah"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YawmiApp(
    viewModel: YawmiViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: YawmiRoutes.HOME
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.feedbackMessage) {
        val msg = state.feedbackMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openLibraryDestination(destination: LibraryDestination) {
        when (destination) {
            LibraryDestination.MORNING_ADHKAR -> {
                viewModel.setLibraryTab(0)
                viewModel.selectDhikrCategory(DhikrCategory.MORNING)
            }
            LibraryDestination.WORK_ADHKAR -> {
                viewModel.setLibraryTab(0)
                viewModel.selectDhikrCategory(DhikrCategory.WORK)
            }
            LibraryDestination.EVENING_ADHKAR -> {
                viewModel.setLibraryTab(0)
                viewModel.selectDhikrCategory(DhikrCategory.EVENING)
            }
            LibraryDestination.SLEEP_ADHKAR -> {
                viewModel.setLibraryTab(0)
                viewModel.selectDhikrCategory(DhikrCategory.SLEEP)
            }
            LibraryDestination.SCHOLARS -> {
                viewModel.setLibraryTab(1)
            }
            LibraryDestination.QURAN_HADITH -> {
                viewModel.setLibraryTab(2)
            }
        }
        navigateToTab(YawmiRoutes.LIBRARY)
    }

    val isSettings = currentRoute == YawmiRoutes.SETTINGS
    val isFocusChromeHidden = currentRoute == YawmiRoutes.LIBRARY &&
        state.selectedLibraryTab == 0 &&
        state.isAdhkarFocusMode
    val topBarTitle = when (currentRoute) {
        YawmiRoutes.SETTINGS -> "الإعدادات والتوقيت"
        YawmiRoutes.SCHEDULE -> "البرنامج اليومي"
        YawmiRoutes.LIBRARY -> "المكتبة والعلماء"
        YawmiRoutes.MUHASABAH -> "المحاسبة الهادئة"
        else -> "يومي مع الله"
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                if (!isFocusChromeHidden) {
                    CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = topBarTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        if (isSettings) {
                            IconButton(
                                onClick = { navController.popBackStack() },
                                modifier = Modifier.testTag("settings_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "رجوع"
                                )
                            }
                        }
                    },
                    actions = {
                        if (!isSettings) {
                            IconButton(
                                onClick = { navController.navigate(YawmiRoutes.SETTINGS) },
                                modifier = Modifier.testTag("open_settings_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Settings,
                                    contentDescription = "الإعدادات"
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.primary
                    )
                )
                }
            },
            bottomBar = {
                if (!useNavRail && !isSettings && !isFocusChromeHidden) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        primaryTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier.testTag(tab.testTag)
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
                if (useNavRail && !isSettings && !isFocusChromeHidden) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        primaryTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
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
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = YawmiRoutes.HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(YawmiRoutes.HOME) {
                        HomeScreen(
                            state = state,
                            onToggleItem = viewModel::toggleProgramItem,
                            onSaveDailyGoal = viewModel::saveDailyGoal,
                            onToggleRestDay = viewModel::toggleTodayRestDay,
                            onCyclePause = viewModel::cycleTodayPause,
                            onOpenFullSchedule = { navigateToTab(YawmiRoutes.SCHEDULE) },
                            onOpenLibraryDestination = ::openLibraryDestination,
                            onOpenMuhasabah = { navigateToTab(YawmiRoutes.MUHASABAH) },
                            onOpenSettings = { navController.navigate(YawmiRoutes.SETTINGS) }
                        )
                    }
                    composable(YawmiRoutes.SCHEDULE) {
                        ScheduleScreen(
                            state = state,
                            onToggleItem = viewModel::toggleProgramItem,
                            onToggleRestDay = viewModel::toggleTodayRestDay,
                            onOpenLibraryDestination = ::openLibraryDestination,
                            onOpenMuhasabah = { navigateToTab(YawmiRoutes.MUHASABAH) }
                        )
                    }
                    composable(YawmiRoutes.LIBRARY) {
                        LibraryScreen(
                            state = state,
                            onSelectTab = viewModel::setLibraryTab,
                            onSelectDhikrCategory = viewModel::selectDhikrCategory,
                            onSelectWisdomTopic = viewModel::selectWisdomTopic,
                            onIncrementDhikr = viewModel::incrementDhikr,
                            onResetDhikr = viewModel::resetDhikr,
                            onSetAdhkarFocusMode = viewModel::setAdhkarFocusMode
                        )
                    }
                    composable(YawmiRoutes.MUHASABAH) {
                        MuhasabahScreen(
                            state = state,
                            onSaveMuhasabah = viewModel::saveMuhasabah,
                            onOpenSleepAdhkar = { openLibraryDestination(LibraryDestination.SLEEP_ADHKAR) }
                        )
                    }
                    composable(YawmiRoutes.SETTINGS) {
                        SettingsScreen(
                            state = state,
                            onSelectCity = viewModel::selectCity,
                            onSetDeviceCoordinates = viewModel::setDeviceCoordinates,
                            onUpdateWorkHours = viewModel::updateWorkHours,
                            onToggleRestDay = viewModel::toggleRestDay,
                            onUpdateNotifications = viewModel::updateNotificationSettings
                        )
                    }
                }
            }
        }
    }
}

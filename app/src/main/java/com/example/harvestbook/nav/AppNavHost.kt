package com.example.harvestbook.nav

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.example.harvestbook.di.LocalAppContainer
import com.example.harvestbook.feature.onboarding.OnboardingViewModel
import com.example.harvestbook.feature.onboarding.onboardingGraph
import kotlinx.coroutines.launch

@Composable
fun AppNavHost() {
    val container = LocalAppContainer.current
    val complete by container.onboardingPrefs.observeComplete().collectAsState(initial = null)
    val scope = rememberCoroutineScope()

    if (complete == null) {
        Scaffold { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) { Text("Loading…") }
        }
        return
    }

    val navController = rememberNavController()
    val startDest = if (complete == true) Routes.TODAY else Routes.ONBOARDING_WELCOME

    val onboardingVm = remember {
        OnboardingViewModel(
            trackedApps = container.trackedAppRepository,
            installedPackages = container.installedAppLookup.installedPackages(),
        )
    }

    Scaffold(bottomBar = { BottomBar(navController) }) { padding ->
        Box(Modifier.padding(padding)) {
            NavHost(navController = navController, startDestination = startDest) {
                onboardingGraph(
                    navController = navController,
                    viewModel = onboardingVm,
                    isUsageAccessGranted = { container.permissionChecker.isGranted() },
                    onComplete = {
                        scope.launch {
                            container.onboardingPrefs.markComplete()
                            container.scheduler.schedule()
                            navController.navigate(Routes.TODAY) {
                                popUpTo(Routes.ONBOARDING_WELCOME) { inclusive = true }
                            }
                        }
                    },
                )
                composable(Routes.TODAY) {
                    TodayRoute(container, navController)
                }
                composable(Routes.LIBRARY) {
                    val vm = remember {
                        com.example.harvestbook.feature.library.LibraryViewModel(
                            getLibrary = container.getLibrary,
                            addBookUseCase = container.addBook,
                        )
                    }
                    com.example.harvestbook.feature.library.LibraryScreen(
                        viewModel = vm,
                        searchClient = container.bookSearch,
                        onClickBook = { id -> navController.navigate(Routes.bookDetail(id)) },
                    )
                }
                composable(Routes.STATS) {
                    val vm = remember {
                        com.example.harvestbook.ui.stats.StatsViewModel(
                            getStats = container.getReadingStats,
                            goalPrefs = container.goalPrefs,
                        )
                    }
                    com.example.harvestbook.ui.stats.StatsScreen(viewModel = vm)
                }
                composable(Routes.SETTINGS) {
                    val vm = remember {
                        com.example.harvestbook.ui.settings.SettingsViewModel(
                            trackedApps = container.trackedAppRepository,
                            reconciler = container.reconciler,
                            batteryHelper = container.batteryHelper,
                            installedAppLookup = container.installedAppLookup,
                            goalPrefs = container.goalPrefs,
                            goalScheduler = container.goalReminderScheduler,
                            isUsageGranted = { container.permissionChecker.isGranted() },
                        )
                    }
                    com.example.harvestbook.ui.settings.SettingsScreen(viewModel = vm)
                }
                composable(Routes.BOOK_DETAIL) { backStackEntry ->
                    val bookId = backStackEntry.arguments?.getString("bookId")?.toLongOrNull() ?: 0L
                    val vm = remember(bookId) {
                        com.example.harvestbook.feature.library.BookDetailViewModel(
                            books = container.bookRepository,
                            sessions = container.sessionRepository,
                            setDefaultApp = container.setBookDefaultApp,
                            updateNotes = container.updateSessionNotes,
                            markIntent = container.markIntentToRead,
                            bookId = bookId,
                        )
                    }
                    com.example.harvestbook.feature.library.BookDetailScreen(
                        viewModel = vm,
                        onBack = { navController.popBackStack() },
                    )
                }
                composable(
                    route = Routes.ATTRIBUTION,
                    arguments = listOf(navArgument("sessionId") { type = NavType.LongType }),
                    deepLinks = listOf(navDeepLink { uriPattern = "harvestbook://attribution/{sessionId}" }),
                ) { backStackEntry ->
                    val sessionId = backStackEntry.arguments?.getLong("sessionId") ?: return@composable
                    val vm = remember(sessionId) {
                        com.example.harvestbook.ui.attribution.AttributionViewModel(
                            sessions = container.sessionRepository,
                            books = container.bookRepository,
                            appState = container.appStateRepository,
                            attribute = container.attributeSession,
                            addBookUseCase = container.addBook,
                            sessionId = sessionId,
                        )
                    }
                    com.example.harvestbook.ui.attribution.AttributionSheet(
                        viewModel = vm,
                        searchClient = container.bookSearch,
                        onDone = { navController.popBackStack() },
                    )
                }
            }
        }
    }
}

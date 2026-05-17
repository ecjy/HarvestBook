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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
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
            val vm = remember {
                com.example.harvestbook.feature.today.TodayViewModel(
                    getTodaySummary = container.getTodaySummary,
                    isUsagePermissionGranted = { container.permissionChecker.isGranted() },
                )
            }
            com.example.harvestbook.feature.today.TodayScreen(
                viewModel = vm,
                onClickUnattributed = { id -> navController.navigate(Routes.attribution(id)) },
                onClickSettings = { navController.navigate(Routes.SETTINGS) },
            )
        }
        composable(Routes.LIBRARY) { Text("LIBRARY — todo") }
        composable(Routes.SETTINGS) { Text("SETTINGS — todo") }
        composable(Routes.BOOK_DETAIL) { Text("BOOK DETAIL — todo") }
        composable(Routes.ATTRIBUTION) { Text("ATTRIBUTION — todo") }
    }
}

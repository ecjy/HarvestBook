package com.example.harvestbook.feature.onboarding

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.harvestbook.feature.onboarding.screen.NotificationsScreen
import com.example.harvestbook.feature.onboarding.screen.PickAppsScreen
import com.example.harvestbook.feature.onboarding.screen.UsageAccessScreen
import com.example.harvestbook.feature.onboarding.screen.WelcomeScreen

fun NavGraphBuilder.onboardingGraph(
    navController: NavController,
    viewModel: OnboardingViewModel,
    isUsageAccessGranted: () -> Boolean,
    onComplete: () -> Unit,
) {
    composable("onboarding/welcome") {
        WelcomeScreen(onContinue = { navController.navigate("onboarding/usage") })
    }
    composable("onboarding/usage") {
        UsageAccessScreen(
            isGranted = isUsageAccessGranted,
            onContinue = { navController.navigate("onboarding/notifications") },
        )
    }
    composable("onboarding/notifications") {
        NotificationsScreen(onContinue = { navController.navigate("onboarding/apps") })
    }
    composable("onboarding/apps") {
        PickAppsScreen(viewModel = viewModel, onDone = onComplete)
    }
}

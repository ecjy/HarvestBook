package com.example.harvestbook.nav

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.harvestbook.di.LocalAppContainer

@Composable
fun AppNavHost() {
    val container = LocalAppContainer.current
    val complete by container.onboardingPrefs.observeComplete().collectAsState(initial = null)

    if (complete == null) {
        Scaffold { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) { Text("Loading…") }
        }
        return
    }

    val startDest = if (complete == true) Routes.TODAY else Routes.ONBOARDING_WELCOME
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = startDest) {
        composable(Routes.ONBOARDING_WELCOME) { Text("ONBOARDING WELCOME — todo") }
        composable(Routes.ONBOARDING_USAGE) { Text("ONBOARDING USAGE — todo") }
        composable(Routes.ONBOARDING_NOTIFICATIONS) { Text("ONBOARDING NOTIFICATIONS — todo") }
        composable(Routes.ONBOARDING_APPS) { Text("ONBOARDING APPS — todo") }
        composable(Routes.TODAY) { Text("TODAY — todo") }
        composable(Routes.LIBRARY) { Text("LIBRARY — todo") }
        composable(Routes.SETTINGS) { Text("SETTINGS — todo") }
        composable(Routes.BOOK_DETAIL) { Text("BOOK DETAIL — todo") }
        composable(Routes.ATTRIBUTION) { Text("ATTRIBUTION — todo") }
    }
}

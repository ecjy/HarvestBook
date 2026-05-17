package com.example.harvestbook.nav

import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState

private data class Tab(val route: String, val label: String, val emoji: String)

private val tabs = listOf(
    Tab(Routes.TODAY, "Today", "📖"),
    Tab(Routes.LIBRARY, "Bookshelves", "📚"),
    Tab(Routes.SETTINGS, "Settings", "⚙"),
)

@Composable
fun BottomBar(navController: NavHostController) {
    val backEntry by navController.currentBackStackEntryAsState()
    val current = backEntry?.destination?.route
    val show = current in tabs.map { it.route }
    if (!show) return
    NavigationBar {
        tabs.forEach { tab ->
            NavigationBarItem(
                selected = current == tab.route,
                onClick = {
                    if (current != tab.route) {
                        navController.navigate(tab.route) {
                            popUpTo(Routes.TODAY) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = { Text(tab.emoji) },
                label = { Text(tab.label) },
            )
        }
    }
}

package com.example.harvestbook.nav

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.harvestbook.di.AppContainer
import com.example.harvestbook.ui.manual.ActiveSessionCard
import com.example.harvestbook.ui.manual.ManualSessionViewModel
import com.example.harvestbook.ui.manual.StartHardcopySheet
import com.example.harvestbook.ui.manual.StopHardcopySheet

@Composable
fun TodayRoute(container: AppContainer, navController: NavHostController) {
    val todayVm = remember {
        com.example.harvestbook.feature.today.TodayViewModel(
            getTodaySummary = container.getTodaySummary,
            isUsagePermissionGranted = { container.permissionChecker.isGranted() },
        )
    }
    val manualVm = remember {
        ManualSessionViewModel(
            books = container.bookRepository,
            appState = container.appStateRepository,
            activePrefs = container.activeSessionPrefs,
            addBookUseCase = container.addBook,
            saveManualSession = container.saveManualSession,
            clock = container.clock,
        )
    }
    val active by manualVm.active.collectAsState(initial = null)

    var showStart by remember { mutableStateOf(false) }
    var showStop by remember { mutableStateOf(false) }

    val activeBook by produceState<com.example.harvestbook.core.domain.model.Book?>(
        initialValue = null,
        key1 = active?.bookId,
    ) {
        value = active?.let { manualVm.bookById(it.bookId) }
    }

    com.example.harvestbook.feature.today.TodayScreen(
        viewModel = todayVm,
        onClickUnattributed = { id -> navController.navigate(Routes.attribution(id)) },
        onClickSettings = { navController.navigate(Routes.SETTINGS) },
        headerSlot = {
            active?.let { a ->
                ActiveSessionCard(
                    active = a,
                    book = activeBook,
                    onStop = { showStop = true },
                    onCancel = { manualVm.cancelActive() },
                )
                Spacer(Modifier.height(12.dp))
            }
        },
        floatingActionButton = {
            if (active == null) {
                FloatingActionButton(onClick = {
                    manualVm.openStartSheet()
                    showStart = true
                }) {
                    Text("📖+")
                }
            }
        },
    )

    if (showStart) {
        StartHardcopySheet(
            viewModel = manualVm,
            searchClient = container.bookSearch,
            onDismiss = { showStart = false },
            onStarted = { showStart = false },
        )
    }

    if (showStop) {
        val current = active
        if (current != null) {
            StopHardcopySheet(
                viewModel = manualVm,
                active = current,
                book = activeBook,
                onDismiss = { showStop = false },
            )
        } else {
            LaunchedEffect(Unit) { showStop = false }
        }
    }
}

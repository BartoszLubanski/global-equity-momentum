package com.example.gem.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gem.data.model.BacktestStats
import com.example.gem.data.model.GemPreset
import com.example.gem.ui.backtest.BacktestResultScreen
import com.example.gem.ui.backtest.BacktestSetupScreen
import com.example.gem.ui.backtest.BacktestViewModel
import com.example.gem.ui.dashboard.DashboardScreen
import com.example.gem.ui.dashboard.DashboardViewModel
import com.example.gem.ui.history.HistoryScreen
import com.example.gem.ui.history.HistoryViewModel
import com.example.gem.ui.presets.PresetsScreen
import com.example.gem.ui.presets.PresetsViewModel
import com.example.gem.ui.theme.*

enum class Screen { DASHBOARD, PRESETS, BACKTEST, BACKTEST_RESULT, HISTORY }

@Composable
fun AppRoot(
    dashboardVm: DashboardViewModel,
    backtestVm: BacktestViewModel,
    presetsVm: PresetsViewModel,
    historyVm: HistoryViewModel
) {
    var screen by rememberSaveable { mutableStateOf(Screen.DASHBOARD) }
    var activePreset by remember { mutableStateOf<GemPreset?>(null) }
    var backtestResult by remember { mutableStateOf<BacktestStats?>(null) }

    val allPresets by presetsVm.allPresets.collectAsState()
    val currentPreset = activePreset ?: allPresets.firstOrNull() ?: return

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = CardBg, tonalElevation = 0.dp) {
                listOf(
                    Triple(Screen.DASHBOARD, Icons.Default.Home,     "Analiza"),
                    Triple(Screen.PRESETS,   Icons.Default.List,      "Presety"),
                    Triple(Screen.BACKTEST,  Icons.Default.DateRange, "Backtest"),
                    Triple(Screen.HISTORY,   Icons.Default.History,   "Historia")
                ).forEach { (s, icon, label) ->
                    val sel = screen == s || (s == Screen.BACKTEST && screen == Screen.BACKTEST_RESULT)
                    NavigationBarItem(
                        selected = sel, onClick = { screen = s },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor   = AccentBlue,
                            selectedTextColor   = AccentBlue,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                            indicatorColor      = AccentBlue.copy(alpha = 0.15f)
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (screen) {
                Screen.DASHBOARD -> DashboardScreen(currentPreset, dashboardVm)
                Screen.PRESETS -> PresetsScreen(
                    allPresets = allPresets,
                    activePreset = currentPreset,
                    onSelectPreset = { activePreset = it; screen = Screen.DASHBOARD },
                    onAddPreset    = { presetsVm.addPreset(it) },
                    onDeletePreset = { presetsVm.deletePreset(it.id) }
                )
                Screen.BACKTEST -> BacktestSetupScreen(
                    presets = allPresets,
                    activePreset = currentPreset,
                    vm = backtestVm,
                    onRunBacktest = { stats -> backtestResult = stats; screen = Screen.BACKTEST_RESULT }
                )
                Screen.BACKTEST_RESULT -> {
                    backtestResult?.let {
                        BacktestResultScreen(it) { screen = Screen.BACKTEST }
                    }
                }
                Screen.HISTORY -> HistoryScreen(historyVm)
            }
        }
    }
}

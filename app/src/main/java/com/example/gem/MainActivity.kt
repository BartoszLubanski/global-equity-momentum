package com.example.gem

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.Modifier
import com.example.gem.ui.backtest.BacktestViewModel
import com.example.gem.ui.dashboard.DashboardViewModel
import com.example.gem.ui.history.HistoryViewModel
import com.example.gem.ui.navigation.AppRoot
import com.example.gem.ui.presets.PresetsViewModel
import com.example.gem.ui.theme.*

class MainActivity : ComponentActivity() {

    private val factory by lazy { (application as GemApplication).container.viewModelFactory }

    private val dashboardVm: DashboardViewModel by viewModels { factory }
    private val backtestVm: BacktestViewModel by viewModels { factory }
    private val presetsVm: PresetsViewModel by viewModels { factory }
    private val historyVm: HistoryViewModel by viewModels { factory }

    private val notifPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* granted or not — silently continue */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background  = DarkBg,
                    surface     = CardBg,
                    primary     = AccentBlue,
                    onBackground = TextPrimary,
                    onSurface   = TextPrimary
                )
            ) {
                Surface(modifier = Modifier.fillMaxSize(), color = DarkBg) {
                    AppRoot(dashboardVm, backtestVm, presetsVm, historyVm)
                }
            }
        }
    }
}

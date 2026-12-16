package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.navigation.ZXGloryAppShell
import com.example.ui.theme.ZXGloryTheme
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels {
        val app = application as ZXGloryApplication
        MainViewModel.Factory(
            settingsRepository = app.settingsRepository,
            gloryRepository = app.gloryRepository,
            connectivityMonitor = app.connectivityMonitor
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            ZXGloryTheme {
                ZXGloryAppShell(viewModel = viewModel)
            }
        }
    }
}

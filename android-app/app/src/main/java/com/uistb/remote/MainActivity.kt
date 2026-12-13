package com.uistb.remote

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.uistb.remote.model.AppearanceMode
import com.uistb.remote.ui.RemoteScreen
import com.uistb.remote.ui.RemoteViewModel
import com.uistb.remote.ui.theme.CaroRemoteTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: RemoteViewModel = viewModel()
            val state by vm.uiState.collectAsState()
            val settings = state.settings

            val isDark = when (settings.appearanceMode) {
                AppearanceMode.SYSTEM -> isSystemInDarkTheme()
                AppearanceMode.DARK -> true
                AppearanceMode.LIGHT -> false
            }

            LaunchedEffect(settings.keepScreenOn) {
                if (settings.keepScreenOn) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            LaunchedEffect(settings.highRefreshRate120Fps) {
                applyPreferredRefreshRate(settings.highRefreshRate120Fps)
            }

            LaunchedEffect(isDark) {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }

            CaroRemoteTheme(settings = settings) {
                RemoteScreen(viewModel = vm)
            }
        }
    }

    private fun applyPreferredRefreshRate(enableMaxRefresh: Boolean) {
        val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            display
        } else {
            @Suppress("DEPRECATION")
            windowManager.defaultDisplay
        } ?: return

        val attrs = window.attributes
        if (enableMaxRefresh) {
            val bestMode = display.supportedModes.maxByOrNull { it.refreshRate }
            if (bestMode != null) {
                attrs.preferredDisplayModeId = bestMode.modeId
                window.attributes = attrs
            }
        } else {
            attrs.preferredDisplayModeId = 0
            window.attributes = attrs
        }
    }
}

package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.firebase.configureAppCheck
import com.example.ui.SolarCalculatorScreen
import com.example.ui.SolarCalculatorViewModel
import com.example.ui.ThemePreference
import com.example.ui.theme.SolarPakistanTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    // Configure Firebase App Check with launch intent before any UI or Firebase calls
    configureAppCheck(this, intent)

    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
    )
    setContent {
      val viewModel: SolarCalculatorViewModel = viewModel()
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()
      val systemDark = isSystemInDarkTheme()
      val isDark =
        when (uiState.themePreference) {
          ThemePreference.SYSTEM -> systemDark
          ThemePreference.LIGHT -> false
          ThemePreference.DARK -> true
        }

      LaunchedEffect(isDark) {
        enableEdgeToEdge(
          statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
          navigationBarStyle =
            if (isDark) {
              SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            } else {
              SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
              )
            },
        )
      }

      SolarPakistanTheme(darkTheme = isDark) {
        SolarCalculatorScreen(
          viewModel = viewModel,
          isDarkTheme = isDark,
        )
      }
    }
  }
}

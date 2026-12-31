package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.navigation.QuickPayAppScaffold
import com.example.ui.theme.QuickPayTheme
import com.example.utils.LocalAppStrings
import com.example.utils.stringsForLanguage
import com.example.viewmodel.QuickPayViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: QuickPayViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val appStrings = remember(uiState.preferences.language) {
                stringsForLanguage(uiState.preferences.language)
            }

            QuickPayTheme(themeMode = uiState.preferences.themeMode) {
                CompositionLocalProvider(LocalAppStrings provides appStrings) {
                    QuickPayAppScaffold(
                        uiState = uiState,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

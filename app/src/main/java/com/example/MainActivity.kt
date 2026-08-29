package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.BookApp
import com.example.ui.theme.BookTrackerThemeProvider
import com.example.ui.viewmodel.BookViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: BookViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            BookTrackerThemeProvider(
                themeMode = uiState.themeMode,
                dynamicColor = uiState.useDynamicColor,
                onThemeChange = { viewModel.setThemeMode(it) }
            ) {
                BookApp(viewModel = viewModel)
            }
        }
    }
}

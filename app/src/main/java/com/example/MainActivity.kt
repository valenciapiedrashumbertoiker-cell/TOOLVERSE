package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.i18n.LocalAppLanguage
import com.example.data.local.PreferencesRepository
import com.example.data.local.ToolverseDatabase
import com.example.data.local.ToolverseRepository
import com.example.ui.navigation.ToolverseApp
import com.example.ui.theme.ToolverseTheme
import com.example.ui.viewmodel.ToolverseViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = ToolverseDatabase.getInstance(applicationContext)
        val prefsRepository = PreferencesRepository(applicationContext)
        val repository = ToolverseRepository(database, prefsRepository)

        setContent {
            val toolverseViewModel: ToolverseViewModel = viewModel(
                factory = ToolverseViewModel.Factory(repository)
            )
            val prefs by toolverseViewModel.preferences.collectAsStateWithLifecycle()

            CompositionLocalProvider(LocalAppLanguage provides prefs.language) {
                ToolverseTheme(darkTheme = prefs.darkTheme) {
                    ToolverseApp(viewModel = toolverseViewModel)
                }
            }
        }
    }
}

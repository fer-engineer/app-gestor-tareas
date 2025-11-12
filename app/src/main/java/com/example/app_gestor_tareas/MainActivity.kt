package com.example.app_gestor_tareas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.app_gestor_tareas.ui.theme.AppgestortareasTheme
import com.example.app_gestor_tareas.ui.view.AppNavigation
import com.example.app_gestor_tareas.ui.viewmodel.SettingsViewModel
import com.google.firebase.FirebaseApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicializar Firebase
        FirebaseApp.initializeApp(this)

        // Habilitar diseño edge-to-edge
        enableEdgeToEdge()

        setContent {
            val settingsViewModel: SettingsViewModel = viewModel()
            val darkTheme by settingsViewModel.darkModeEnabled.collectAsState()

            // Cargar preferencias al iniciar
            settingsViewModel.loadPreferences(this@MainActivity)

            AppgestortareasTheme(darkTheme = darkTheme) {
                AppNavigation(settingsViewModel = settingsViewModel)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    AppgestortareasTheme {
        AppNavigation()
    }
}
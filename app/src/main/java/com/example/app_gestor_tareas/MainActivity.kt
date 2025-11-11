package com.example.app_gestor_tareas

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
            // Obtener instancia del SettingsViewModel
            val settingsViewModel: SettingsViewModel = viewModel()

            // Observar el estado del modo oscuro desde el StateFlow
            val darkTheme = settingsViewModel.darkModeEnabled.collectAsState().value

            // Aplicar tema con el estado del modo oscuro
            AppgestortareasTheme(
                darkTheme = darkTheme,
                content = {
                    // Navegar por la app
                    AppNavigation()
                }
            )
        }
    }
}

// ===== Preview para visualizar en Android Studio =====
@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    AppgestortareasTheme(darkTheme = false, content = {
        AppNavigation()
    })
}
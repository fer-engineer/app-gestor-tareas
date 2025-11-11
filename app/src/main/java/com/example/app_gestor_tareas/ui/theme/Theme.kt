package com.example.app_gestor_tareas.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

// ===== Esquema de colores para modo oscuro =====
private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

// ===== Esquema de colores para modo claro =====
private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40
)

// ===== Tema principal de la app =====
@Composable
fun AppgestortareasTheme(
    darkTheme: Boolean = isSystemInDarkTheme(), // Usa el tema del sistema por defecto
    dynamicColor: Boolean = true, // Colores dinámicos en Android 12+
    content: @Composable () -> Unit
) {
    // Seleccionar esquema de colores
    val colorScheme = when {
        // Si hay colores dinámicos disponibles (Android 12+)
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        // Modo oscuro
        darkTheme -> DarkColorScheme
        // Modo claro
        else -> LightColorScheme
    }

    // Aplicar tema Material3
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
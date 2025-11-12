package com.example.app_gestor_tareas.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.app_gestor_tareas.ui.theme.AppgestortareasTheme
import com.example.app_gestor_tareas.ui.theme.Primary
import com.example.app_gestor_tareas.ui.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController,
    settingsViewModel: SettingsViewModel
) {
    val context = LocalContext.current

    // Observar los StateFlows
    val isDarkTheme by settingsViewModel.darkModeEnabled.collectAsState()
    val isSyncing by settingsViewModel.isSyncing.collectAsState()
    val lastSyncDate by settingsViewModel.lastSyncDate.collectAsState()
    val syncMessage by settingsViewModel.syncMessage.collectAsState()
    val errorMessage by settingsViewModel.errorMessage.collectAsState() // Observe error messages

    val snackbarHostState = remember { SnackbarHostState() }

    // Mostrar mensaje de sincronización
    LaunchedEffect(syncMessage) {
        syncMessage?.let { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
            settingsViewModel.clearSyncMessage()
        }
    }

    // Mostrar mensaje de error
    LaunchedEffect(errorMessage) {
        errorMessage?.let { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Long, // Use a longer duration for errors
                actionLabel = "Cerrar"
            )
            settingsViewModel.clearErrorMessage() // Clear the error after showing
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Opciones", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            // Sección: Apariencia
            SectionHeader("Apariencia")
            Spacer(modifier = Modifier.height(8.dp))

            // Cambio de tema
            SettingsRowTheme(
                icon = Icons.Default.Brightness6,
                iconBackgroundColor = Color(0xFFFFF9C4),
                iconColor = Color(0xFFF57F17),
                text = "Tema",
                selectedTheme = if (isDarkTheme) "Oscuro" else "Claro",
                onThemeChange = { settingsViewModel.toggleDarkMode(context) }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Sección: Datos y sincronización
            SectionHeader("Datos y Sincronización")
            Spacer(modifier = Modifier.height(8.dp))

            SettingsRowButton(
                icon = Icons.Default.CloudUpload,
                iconBackgroundColor = Color(0xFFE0F7FA),
                iconColor = Primary,
                text = "Sincronizar con la nube",
                subtitle = lastSyncDate?.let { "Última sincronización: $it" } ?: "Nunca sincronizado",
                buttonText = if (isSyncing) "Sincronizando..." else "Sincronizar",
                isLoading = isSyncing,
                onButtonClick = { settingsViewModel.syncWithCloud(context) }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Sección: Información
            SectionHeader("Información")
            Spacer(modifier = Modifier.height(8.dp))

            SettingsRowInfo(
                icon = Icons.Default.Info,
                iconBackgroundColor = Color(0xFFE8EAF6),
                iconColor = Color(0xFF3F51B5),
                text = "Acerca de",
                subtitle = "Versión 1.0.0"
            )
        }
    }
}

@Composable
fun SectionHeader(text: String) {
    Text(
        text = text,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
        modifier = Modifier.padding(start = 4.dp)
    )
}

@Composable
fun SettingsRowButton(
    icon: ImageVector,
    iconBackgroundColor: Color,
    iconColor: Color,
    text: String,
    subtitle: String? = null,
    buttonText: String,
    isLoading: Boolean = false,
    onButtonClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(iconBackgroundColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            ) {
                Text(text, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                subtitle?.let {
                    Text(
                        it,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            Button(
                onClick = onButtonClick,
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary,
                    contentColor = Color.White,
                    disabledContainerColor = Primary.copy(alpha = 0.6f),
                    disabledContentColor = Color.White
                ),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(buttonText, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
fun SettingsRowTheme(
    icon: ImageVector,
    iconBackgroundColor: Color,
    iconColor: Color,
    text: String,
    selectedTheme: String,
    onThemeChange: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(iconBackgroundColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Text(
                text,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            )

            ThemeToggleButton(selectedTheme, onThemeChange)
        }
    }
}

@Composable
fun SettingsRowInfo(
    icon: ImageVector,
    iconBackgroundColor: Color,
    iconColor: Color,
    text: String,
    subtitle: String
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(iconBackgroundColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            ) {
                Text(text, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    subtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}

@Composable
fun ThemeToggleButton(selectedTheme: String, onThemeChange: () -> Unit) {
    val backgroundColor = MaterialTheme.colorScheme.surfaceVariant
    val selectedColor = MaterialTheme.colorScheme.surface
    val textColorSelected = MaterialTheme.colorScheme.onSurface
    val textColorUnselected = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Botón "Claro"
        Button(
            onClick = {
                if (selectedTheme != "Claro") {
                    onThemeChange()
                }
            },
            shape = RoundedCornerShape(6.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (selectedTheme == "Claro") selectedColor else Color.Transparent,
                contentColor = if (selectedTheme == "Claro") textColorSelected else textColorUnselected
            ),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = if (selectedTheme == "Claro") 2.dp else 0.dp,
                pressedElevation = 0.dp
            )
        ) {
            Text("Claro", fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }

        // Botón "Oscuro"
        Button(
            onClick = {
                if (selectedTheme != "Oscuro") {
                    onThemeChange()
                }
            },
            shape = RoundedCornerShape(6.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (selectedTheme == "Oscuro") selectedColor else Color.Transparent,
                contentColor = if (selectedTheme == "Oscuro") textColorSelected else textColorUnselected
            ),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = if (selectedTheme == "Oscuro") 2.dp else 0.dp,
                pressedElevation = 0.dp
            )
        ) {
            Text("Oscuro", fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
fun PreviewSettingsScreen() {
    AppgestortareasTheme {
        SettingsScreen(
            navController = rememberNavController(),
            settingsViewModel = viewModel()
        )
    }
}
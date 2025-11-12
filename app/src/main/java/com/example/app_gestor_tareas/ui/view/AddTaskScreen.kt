package com.example.app_gestor_tareas.ui.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.app_gestor_tareas.ui.theme.*
import com.example.app_gestor_tareas.ui.viewmodel.AddTaskViewModel
import com.example.app_gestor_tareas.ui.components.PrioritySelector // Import shared PrioritySelector
import java.text.SimpleDateFormat
import java.util.*

// ===== Pantalla principal para agregar/editar tareas =====
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskScreen(
    onBack: () -> Unit,
    taskId: String? = null // Si viene un taskId, estamos en modo edición
) {
    // Obtener instancia del ViewModel
    val viewModel: AddTaskViewModel = viewModel()
    val snackbarHostState = remember { SnackbarHostState() }

    // Cargar tarea si estamos en modo edición
    LaunchedEffect(taskId) {
        if (taskId != null) {
            viewModel.loadTask(taskId)
        }
    }

    // Observar cambios en errorMessage y mostrar Snackbar
    LaunchedEffect(viewModel.errorMessage) {
        viewModel.errorMessage?.let { error ->
            snackbarHostState.showSnackbar(error, duration = SnackbarDuration.Short)
            viewModel.clearError()
        }
    }

    Scaffold(
        topBar = {
            AddTaskAppBar(
                onBack = onBack,
                isEditMode = viewModel.isEditMode
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->

        // Mostrar loading mientras carga la tarea para editar
        if (viewModel.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Primary)
                    Spacer(Modifier.height(16.dp))
                    Text("Cargando tarea...", color = androidx.compose.ui.graphics.Color.Gray)
                }
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // ===== Campo: Título de la tarea =====
            Text("Título", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = viewModel.title,
                onValueChange = { viewModel.title = it },
                placeholder = { Text("Ej: Comprar leche") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !viewModel.isSaving
            )

            Spacer(Modifier.height(16.dp))

            // ===== Campo: Descripción de la tarea =====
            Text("Descripción", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = viewModel.description,
                onValueChange = { viewModel.description = it },
                placeholder = { Text("Ej: Ir al supermercado antes de las 6 p.m.") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                enabled = !viewModel.isSaving
            )

            Spacer(Modifier.height(16.dp))

            // ===== Campo: Fecha Límite =====
            val formattedDate = remember(viewModel.selectedDate) {
                SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    .format(viewModel.selectedDate.toDate())
            }

            Text("Fecha Límite", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = formattedDate,
                onValueChange = {},
                placeholder = { Text("Seleccionar fecha") },
                trailingIcon = {
                    Icon(Icons.Filled.CalendarToday, contentDescription = "Calendario")
                },
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                enabled = !viewModel.isSaving
            )

            Spacer(Modifier.height(16.dp))

            // ===== Selector de Prioridad =====
            Text("Prioridad", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            PrioritySelector(
                selectedPriority = viewModel.priority,
                onPrioritySelected = { viewModel.priority = it },
                enabled = !viewModel.isSaving
            )

            Spacer(Modifier.weight(1f))

            // ===== Botón Guardar/Actualizar Tarea =====
            Button(
                onClick = { viewModel.saveTask(onSuccess = onBack) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary,
                    contentColor = fondo_tertiary
                ),
                enabled = !viewModel.isSaving
            ) {
                if (viewModel.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = fondo_tertiary
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    if (viewModel.isSaving) {
                        if (viewModel.isEditMode) "Actualizando..." else "Guardando..."
                    } else {
                        if (viewModel.isEditMode) "Actualizar Tarea" else "Guardar Tarea"
                    }
                )
            }

            Spacer(Modifier.height(8.dp))

            // ===== Botón Cancelar =====
            TextButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.textButtonColors(contentColor = Primary),
                enabled = !viewModel.isSaving
            ) {
                Text("Cancelar")
            }
        }
    }
}

// ===== Barra superior con título y botón cerrar =====
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskAppBar(onBack: () -> Unit, isEditMode: Boolean = false) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                if (isEditMode) "Editar Tarea" else "Nueva Tarea",
                fontWeight = FontWeight.Bold
            )
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.Close, contentDescription = "Cerrar")
            }
        }
    )
}

// ===== Preview para visualizar en Android Studio =====
@Preview(showBackground = true)
@Composable
fun PreviewAddTaskScreen() {
    AddTaskScreen(onBack = {})
}
package com.example.app_gestor_tareas.ui.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.app_gestor_tareas.ui.theme.*
import com.example.app_gestor_tareas.ui.viewmodel.AddTaskViewModel
import java.text.SimpleDateFormat
import java.util.*

// ===== Pantalla principal para agregar tareas =====
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskScreen(onBack: () -> Unit) {

    // Obtener instancia del ViewModel
    val viewModel: AddTaskViewModel = viewModel()
    val snackbarHostState = remember { SnackbarHostState() }

    // Observar cambios en errorMessage y mostrar Snackbar
    LaunchedEffect(viewModel.errorMessage) {
        viewModel.errorMessage?.let { error ->
            snackbarHostState.showSnackbar(error, duration = SnackbarDuration.Short)
            viewModel.clearError() // Limpiar error después de mostrarlo
        }
    }

    Scaffold(
        topBar = { AddTaskAppBar(onBack) }, // Barra superior con botón cerrar
        snackbarHost = { SnackbarHost(snackbarHostState) } // Host para mensajes
    ) { paddingValues ->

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
                onValueChange = { viewModel.title = it }, // Actualizar estado en ViewModel
                placeholder = { Text("Ej: Comprar leche") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !viewModel.isSaving // Deshabilitar si está guardando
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
                    .height(120.dp), // Campo más alto para descripción
                enabled = !viewModel.isSaving
            )

            Spacer(Modifier.height(16.dp))

            // ===== Campo: Fecha Límite =====
            // Formatear la fecha del ViewModel para mostrarla
            val formattedDate = remember(viewModel.selectedDate) {
                SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    .format(viewModel.selectedDate.toDate())
            }

            Text("Fecha Límite", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = formattedDate,
                onValueChange = {}, // No permite escritura manual
                placeholder = { Text("Seleccionar fecha") },
                trailingIcon = {
                    Icon(Icons.Filled.CalendarToday, contentDescription = "Calendario")
                },
                modifier = Modifier.fillMaxWidth(),
                readOnly = true, // Solo lectura (se abrirá DatePicker al tocar)
                enabled = !viewModel.isSaving
            )

            Spacer(Modifier.height(16.dp))

            // ===== Selector de Prioridad =====
            Text("Prioridad", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            PrioritySelector(
                selectedPriority = viewModel.priority,
                onPrioritySelected = { viewModel.priority = it }, // Actualizar prioridad
                enabled = !viewModel.isSaving
            )

            Spacer(Modifier.weight(1f)) // Empuja los botones al fondo

            // ===== Botón Guardar Tarea =====
            Button(
                onClick = { viewModel.addTask(onSuccess = onBack) }, // Guardar y volver
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary,
                    contentColor = fondo_tertiary
                ),
                enabled = !viewModel.isSaving // Deshabilitar mientras guarda
            ) {
                // Mostrar loading mientras guarda
                if (viewModel.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = fondo_tertiary
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(if (viewModel.isSaving) "Guardando..." else "Guardar Tarea")
            }

            Spacer(Modifier.height(8.dp))

            // ===== Botón Cancelar =====
            TextButton(
                onClick = onBack, // Volver sin guardar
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
fun AddTaskAppBar(onBack: () -> Unit) {
    CenterAlignedTopAppBar(
        title = { Text("Nueva Tarea", fontWeight = FontWeight.Bold) },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.Close, contentDescription = "Cerrar")
            }
        }
    )
}

// ===== Componente selector de prioridad =====
@Composable
fun PrioritySelector(
    selectedPriority: String,
    onPrioritySelected: (String) -> Unit,
    enabled: Boolean = true
) {
    val priorities = listOf("Alta", "Media", "Baja")

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp) // Espacio entre botones
    ) {
        priorities.forEach { priority ->
            val isSelected = selectedPriority == priority

            // Definir colores según la prioridad
            val (bgColor, textColor, borderColor) = when (priority) {
                "Alta" -> Triple(fondo_priority_alta, texto_priority_alta, borde_priority_alta)
                "Media" -> Triple(fondo_priority_media, texto_priority_media, borde_priority_media)
                else -> Triple(fondo_priority_baja, texto_priority_baja, borde_priority_baja)
            }

            OutlinedButton(
                onClick = { onPrioritySelected(priority) }, // Actualizar prioridad
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp, // Borde más grueso si seleccionado
                    color = borderColor
                ),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = bgColor),
                modifier = Modifier.weight(1f), // Distribuir espacio uniformemente
                enabled = enabled
            ) {
                Text(priority, color = textColor)
            }
        }
    }
}

// ===== Preview para visualizar en Android Studio =====
@Preview(showBackground = true)
@Composable
fun PreviewAddTaskScreen() {
    AddTaskScreen(onBack = {})
}
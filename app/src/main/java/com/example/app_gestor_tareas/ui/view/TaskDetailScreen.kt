package com.example.app_gestor_tareas.ui.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.app_gestor_tareas.ui.theme.Primary
import com.example.app_gestor_tareas.ui.theme.borde_priority_alta
import com.example.app_gestor_tareas.ui.theme.borde_priority_baja
import com.example.app_gestor_tareas.ui.theme.borde_priority_media
import com.example.app_gestor_tareas.ui.theme.fondo_priority_alta
import com.example.app_gestor_tareas.ui.theme.fondo_priority_baja
import com.example.app_gestor_tareas.ui.theme.fondo_priority_media
import com.example.app_gestor_tareas.ui.theme.fondo_tertiary
import com.example.app_gestor_tareas.ui.theme.texto_priority_alta
import com.example.app_gestor_tareas.ui.theme.texto_priority_baja
import com.example.app_gestor_tareas.ui.theme.texto_priority_media
import com.example.app_gestor_tareas.ui.viewmodel.TaskDetailViewModel
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Helper function to get priority colors
@Composable
fun getPriorityColors(priority: String): Pair<Color, Color> {
    return when (priority) {
        "Baja" -> Pair(Color(0xFFE3F2FD), Color(0xFF1976D2)) // Light Blue, Blue
        "Media" -> Pair(Color(0xFFFFF3E0), Color(0xFFFB8C00)) // Light Orange, Orange
        "Alta" -> Pair(Color(0xFFFFEBEE), Color(0xFFE53935)) // Light Red, Red
        else -> Pair(Color(0xFFE0E0E0), Color(0xFF424242)) // Default Grey
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailScreen(
    taskId: String?,
    onBack: () -> Unit,
    taskViewModel: TaskDetailViewModel = viewModel(),
    navController: NavHostController
) {
    val task = taskViewModel.task
    var showDeleteDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    // State for date picker dialog
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    LaunchedEffect(taskId) {
        if (taskId != null) {
            taskViewModel.loadTask(taskId)
        }
    }

    // Observe error messages from ViewModel
    LaunchedEffect(taskViewModel.errorMessage) {
        taskViewModel.errorMessage?.let { error ->
            snackbarHostState.showSnackbar(error, duration = SnackbarDuration.Short)
            taskViewModel.clearMessages()
        }
    }

    // Observe success messages from ViewModel
    LaunchedEffect(taskViewModel.operationSuccess) {
        taskViewModel.operationSuccess?.let { message ->
            snackbarHostState.showSnackbar(message, duration = SnackbarDuration.Short)
            taskViewModel.clearMessages()
        }
    }

    if (taskViewModel.isLoading && task == null) {
        Column(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(color = Primary)
            Spacer(modifier = Modifier.height(16.dp))
            Text("Cargando tarea...", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
        }
        return
    }

    if (task == null && !taskViewModel.isLoading) {
        Column(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Tarea no encontrada.", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f), fontSize = 18.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onBack) {
                Text("Volver")
            }
        }
        return
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp)
                    .clickable { onBack() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Regresar",
                    modifier = Modifier.size(24.dp),
                    tint = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = if (taskViewModel.isEditing) "Editar Tarea" else "Detalles de la Tarea",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    ) { paddingValues ->
        task?.let { currentTask -> // Smart-cast task to non-nullable currentTask
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(24.dp)
                ) {
                    if (taskViewModel.isEditing) {
                        // Editable Title
                        Text("Título", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = taskViewModel.editableTitle,
                            onValueChange = { taskViewModel.editableTitle = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        // Editable Description
                        Text("Descripción", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = taskViewModel.editableDescription,
                            onValueChange = { taskViewModel.editableDescription = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        // Editable Due Date
                        val formattedDate = remember(taskViewModel.editableSelectedDate) {
                            SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                                .format(taskViewModel.editableSelectedDate.toDate())
                        }
                        Text("Fecha Límite", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = formattedDate,
                            onValueChange = {},
                            trailingIcon = {
                                IconButton(onClick = { showDatePicker = true }) {
                                    Icon(Icons.Filled.CalendarToday, contentDescription = "Seleccionar fecha")
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            readOnly = true
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        // Editable Priority
                        Text("Prioridad", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        PrioritySelector(
                            selectedPriority = taskViewModel.editablePriority,
                            onPrioritySelected = { taskViewModel.editablePriority = it }
                        )
                    } else {
                        // View Mode
                        Text(
                            text = currentTask.title,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 32.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        val (priorityBackgroundColor, priorityContentColor) = getPriorityColors(currentTask.priority)

                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(shape = RoundedCornerShape(6.dp), color = priorityBackgroundColor) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Flag,
                                        contentDescription = null,
                                        tint = priorityContentColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Prioridad: ${currentTask.priority}",
                                        color = priorityContentColor,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFE3F2FD)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CalendarToday,
                                        contentDescription = null,
                                        tint = Color(0xFF1976D2),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Fecha: ${currentTask.dueDate}",
                                        color = Color(0xFF1976D2),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            text = if (currentTask.description.isNotEmpty()) currentTask.description else "Sin descripción",
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            lineHeight = 22.sp
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (taskViewModel.isEditing) {
                        Button(
                            onClick = {
                                taskViewModel.saveEditedTask {
                                    // Optionally navigate back or show success message
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Primary),
                            shape = RoundedCornerShape(8.dp),
                            enabled = !taskViewModel.isLoading
                        ) {
                            if (taskViewModel.isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = fondo_tertiary
                                )
                                Spacer(Modifier.width(8.dp))
                            }
                            Text("Guardar Cambios", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color.White)
                        }
                        OutlinedButton(
                            onClick = { taskViewModel.cancelEditing() },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Primary),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            shape = RoundedCornerShape(8.dp),
                            enabled = !taskViewModel.isLoading
                        ) {
                            Text("Cancelar", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Primary)
                        }
                    } else {
                        Button(
                            onClick = {
                                taskViewModel.toggleTaskCompletion(currentTask.id, !currentTask.isDone) { onBack() }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Primary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (currentTask.isDone) "Marcar como pendiente" else "Marcar como completada",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White
                            )
                        }

                        OutlinedButton(
                            onClick = { taskViewModel.startEditing() }, // Start editing mode
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Primary),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(text = "Editar", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Primary)
                        }

                        TextButton(
                            onClick = { showDeleteDialog = true },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text(text = "Eliminar", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color(0xFFE53935))
                        }
                    }
                }
            }
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text(text = "Eliminar tarea", fontWeight = FontWeight.Bold) },
                text = { Text("¿Estás seguro de que deseas eliminar esta tarea? Esta acción no se puede deshacer.") },
                confirmButton = {
                    Button(
                        onClick = {
                            taskViewModel.deleteTask(task?.id) {
                                showDeleteDialog = false
                                onBack()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                    ) {
                        Text("Eliminar", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("Cancelar", color = Primary)
                    }
                }
            )
        }

        // Date Picker Dialog
        if (showDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            taskViewModel.editableSelectedDate = Timestamp(Date(millis))
                        }
                        showDatePicker = false
                    }) {
                        Text("Aceptar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) {
                        Text("Cancelar")
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
    }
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
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        priorities.forEach { priority ->
            val isSelected = selectedPriority == priority

            val (bgColor, textColor, borderColor) = when (priority) {
                "Alta" -> Triple(fondo_priority_alta, texto_priority_alta, borde_priority_alta)
                "Media" -> Triple(fondo_priority_media, texto_priority_media, borde_priority_media)
                else -> Triple(fondo_priority_baja, texto_priority_baja, borde_priority_baja)
            }

            OutlinedButton(
                onClick = { onPrioritySelected(priority) },
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = borderColor
                ),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = bgColor),
                modifier = Modifier.weight(1f),
                enabled = enabled
            ) {
                Text(priority, color = textColor)
            }
        }
    }
}
package com.example.app_gestor_tareas.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.app_gestor_tareas.data.model.Task
import com.example.app_gestor_tareas.ui.theme.*
import com.example.app_gestor_tareas.ui.viewmodel.FilterType
import com.example.app_gestor_tareas.ui.viewmodel.TaskViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskScreen(
    taskViewModel: TaskViewModel = viewModel(),
    onAddTask: () -> Unit,
    onTaskClick: (taskId: String?) -> Unit,
    onFilterClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val tasks by taskViewModel.tasks.collectAsState()
    val selectedFilterType by taskViewModel.filterType.collectAsState()
    val isLoading by taskViewModel.isLoading.collectAsState()
    val errorMessage by taskViewModel.errorMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Mostrar mensajes de error
    LaunchedEffect(errorMessage) {
        errorMessage?.let { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
            taskViewModel.clearError()
        }
    }

    Scaffold(
        topBar = { TaskAppBar(onFilterClick, onSettingsClick) },
        floatingActionButton = { TaskFab(onAddTask) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            // Tabs de filtro
            TaskTabs(
                selectedFilterType = selectedFilterType,
                onTabSelected = { filterType ->
                    taskViewModel.setFilterType(filterType)
                },
                taskViewModel = taskViewModel
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Contenido principal
            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    isLoading && tasks.isEmpty() -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = Primary)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Cargando tareas...", color = Color.Gray)
                        }
                    }
                    tasks.isEmpty() -> {
                        EmptyTasksMessage(selectedFilterType)
                    }
                    else -> {
                        TaskList(
                            tasks = tasks,
                            onTaskClick = onTaskClick,
                            onToggleCompletion = taskViewModel::toggleTaskCompletion
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskAppBar(
    onFilterClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                "Mis Tareas",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        },
        navigationIcon = {
            IconButton(onClick = onSettingsClick) {
                Icon(
                    Icons.Default.Settings,
                    contentDescription = "Ajustes",
                    tint = Color(0xFF111418)
                )
            }
        },
        actions = {
            IconButton(onClick = onFilterClick) {
                Icon(
                    Icons.Default.Search,
                    contentDescription = "Buscar",
                    tint = Color(0xFF111418)
                )
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = Color(0xFFF6F7F8),
            titleContentColor = Color(0xFF111418)
        )
    )
}

@Composable
fun TaskTabs(
    selectedFilterType: FilterType,
    onTabSelected: (FilterType) -> Unit,
    taskViewModel: TaskViewModel
) {
    val tabs = listOf(
        Triple("Todos", FilterType.ALL, taskViewModel.getTaskCount(FilterType.ALL)),
        Triple("Pendientes", FilterType.PENDING, taskViewModel.getTaskCount(FilterType.PENDING)),
        Triple("Completadas", FilterType.COMPLETED, taskViewModel.getTaskCount(FilterType.COMPLETED))
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        tabs.forEach { (tabName, filterType, count) ->
            val isSelected = selectedFilterType == filterType
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) Color.White else Color(0xFFE8E9EB))
                    .clickable { onTabSelected(filterType) },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = tabName,
                        color = if (isSelected) Color(0xFF111418) else Color(0xFF637588),
                        fontSize = 14.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                    )
                    if (count > 0) {
                        Text(
                            text = count.toString(),
                            color = if (isSelected) Primary else Color(0xFF637588),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyTasksMessage(filterType: FilterType) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = Color.Gray.copy(alpha = 0.3f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = when (filterType) {
                FilterType.ALL -> "No hay tareas"
                FilterType.PENDING -> "No hay tareas pendientes"
                FilterType.COMPLETED -> "No hay tareas completadas"
            },
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Gray
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = when (filterType) {
                FilterType.ALL -> "Presiona + para crear tu primera tarea"
                FilterType.PENDING -> "¡Todas las tareas están completadas!"
                FilterType.COMPLETED -> "Completa algunas tareas para verlas aquí"
            },
            fontSize = 14.sp,
            color = Color.Gray,
            modifier = Modifier.padding(horizontal = 32.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
fun TaskList(
    tasks: List<Task>,
    onTaskClick: (taskId: String?) -> Unit,
    onToggleCompletion: (taskId: String?, isCompleted: Boolean) -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 80.dp) // Espacio para el FAB
    ) {
        items(tasks, key = { it.id ?: "" }) { task ->
            TaskItem(
                task = task,
                onTaskClick = onTaskClick,
                onToggleCompletion = onToggleCompletion
            )
        }
    }
}

@Composable
fun TaskItem(
    task: Task,
    onTaskClick: (taskId: String?) -> Unit,
    onToggleCompletion: (taskId: String?, isCompleted: Boolean) -> Unit
) {
    val priorityColor = when (task.priority) {
        "Alta" -> Color(0xFFE94560)
        "Media" -> Color(0xFFF8A541)
        "Baja" -> Color(0xFF50C878)
        else -> Color.Gray
    }

    val textColor = if (task.isDone) Color(0xFF111418).copy(alpha = 0.6f) else Color(0xFF111418)
    val secondaryTextColor = if (task.isDone) Color(0xFF637588).copy(alpha = 0.6f) else Color(0xFF637588)
    val decoration = if (task.isDone) TextDecoration.LineThrough else null

    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onTaskClick(task.id) },
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp,
            pressedElevation = 4.dp
        ),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp)
        ) {
            Checkbox(
                checked = task.isDone,
                onCheckedChange = { isChecked ->
                    onToggleCompletion(task.id, isChecked)
                },
                colors = CheckboxDefaults.colors(
                    checkedColor = Primary,
                    uncheckedColor = Color.Gray
                )
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = textColor,
                    maxLines = 2,
                    textDecoration = decoration
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = task.dueDate,
                        fontSize = 13.sp,
                        color = secondaryTextColor,
                        textDecoration = decoration
                    )

                    // Separador
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .background(secondaryTextColor, CircleShape)
                    )

                    Text(
                        text = task.priority,
                        fontSize = 13.sp,
                        color = if (task.isDone) priorityColor.copy(alpha = 0.6f) else priorityColor,
                        fontWeight = FontWeight.Medium,
                        textDecoration = decoration
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Indicador de prioridad
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(
                        if (task.isDone) priorityColor.copy(alpha = 0.4f) else priorityColor,
                        CircleShape
                    )
            )
        }
    }
}

@Composable
fun TaskFab(onAddTask: () -> Unit) {
    FloatingActionButton(
        onClick = onAddTask,
        containerColor = Primary,
        contentColor = text_button,
        shape = CircleShape
    ) {
        Icon(
            Icons.Default.Add,
            contentDescription = "Añadir tarea",
            modifier = Modifier.size(28.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TaskScreenSimplePreview() {
    AppgestortareasTheme {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            EmptyTasksMessage(filterType = FilterType.ALL)
        }
    }
}

package com.example.app_gestor_tareas.ui.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.app_gestor_tareas.ui.theme.*
import com.example.app_gestor_tareas.ui.viewmodel.FilterTaskViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterTaskScreen(
    navController: NavController,
    onApplyFilters: (searchText: String, status: String?, priority: String?) -> Unit = { _, _, _ -> }
) {
    val viewModel: FilterTaskViewModel = viewModel()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Filtrar Tareas", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    // Mostrar badge con número de filtros activos
                    if (viewModel.hasActiveFilters) {
                        BadgedBox(
                            badge = {
                                Badge(
                                    containerColor = Primary,
                                    contentColor = Color.White
                                ) {
                                    Text(viewModel.getActiveFiltersCount().toString())
                                }
                            },
                            modifier = Modifier.padding(end = 8.dp)
                        ) {}
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .fillMaxSize()
        ) {

            // Campo de búsqueda
            OutlinedTextField(
                value = viewModel.searchText,
                onValueChange = { viewModel.searchText = it },
                label = { Text("Buscar por título...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
                trailingIcon = {
                    if (viewModel.searchText.isNotEmpty()) {
                        IconButton(onClick = { viewModel.searchText = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Limpiar búsqueda")
                        }
                    }
                },
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Primary,
                    unfocusedBorderColor = Color.LightGray,
                    cursorColor = Primary
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Filtro por estado
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Estado", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                if (viewModel.selectedStatus != null) {
                    TextButton(onClick = { viewModel.selectedStatus = null }) {
                        Text("Limpiar", color = Primary, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Pendiente", "En Progreso", "Completada").forEach { estado ->
                    StatusFilterChip(
                        text = estado,
                        selected = viewModel.selectedStatus == estado,
                        onClick = { viewModel.toggleStatus(estado) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Filtro por prioridad
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Prioridad", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                if (viewModel.selectedPriority != null) {
                    TextButton(onClick = { viewModel.selectedPriority = null }) {
                        Text("Limpiar", color = Primary, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            PrioritySegmentedControl(
                selectedPriority = viewModel.selectedPriority,
                onPrioritySelected = { viewModel.togglePriority(it) }
            )

            Spacer(modifier = Modifier.weight(1f))

            // Botones de acción
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Botón Aplicar Filtros
                Button(
                    onClick = {
                        onApplyFilters(
                            viewModel.searchText,
                            viewModel.selectedStatus,
                            viewModel.selectedPriority
                        )
                        navController.popBackStack()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary,
                        contentColor = Color.White
                    ),
                    enabled = viewModel.hasActiveFilters
                ) {
                    Text("Aplicar Filtros", fontWeight = FontWeight.SemiBold)
                }

                // Botón limpiar todo
                if (viewModel.hasActiveFilters) {
                    OutlinedButton(
                        onClick = { viewModel.clearFilters() },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Primary),
                        border = BorderStroke(1.dp, Primary)
                    ) {
                        Text("Limpiar Todo", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun StatusFilterChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val containerColor = if (selected) Primary.copy(alpha = 0.15f) else Color(0xFFF0F0F0)
    val contentColor = if (selected) Primary else Color.DarkGray
    val borderColor = if (selected) Primary else Color.LightGray

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        onClick = onClick,
        modifier = Modifier.height(32.dp)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = contentColor,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
            )
        }
    }
}

@Composable
fun PrioritySegmentedControl(selectedPriority: String?, onPrioritySelected: (String) -> Unit) {
    val priorities = listOf("Baja", "Media", "Alta")

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        priorities.forEach { priority ->
            val isSelected = selectedPriority == priority

            val (bgColor, textColor, borderColor) = when (priority) {
                "Alta" -> Triple(
                    if (isSelected) fondo_priority_alta else Color(0xFFF0F0F0),
                    if (isSelected) texto_priority_alta else Color.DarkGray,
                    if (isSelected) borde_priority_alta else Color.LightGray
                )
                "Media" -> Triple(
                    if (isSelected) fondo_priority_media else Color(0xFFF0F0F0),
                    if (isSelected) texto_priority_media else Color.DarkGray,
                    if (isSelected) borde_priority_media else Color.LightGray
                )
                else -> Triple(
                    if (isSelected) fondo_priority_baja else Color(0xFFF0F0F0),
                    if (isSelected) texto_priority_baja else Color.DarkGray,
                    if (isSelected) borde_priority_baja else Color.LightGray
                )
            }

            OutlinedButton(
                onClick = { onPrioritySelected(priority) },
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = borderColor
                ),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = bgColor),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    priority,
                    color = textColor,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun PreviewFilterTaskScreen() {
    val navController = rememberNavController()
    FilterTaskScreen(navController)
}
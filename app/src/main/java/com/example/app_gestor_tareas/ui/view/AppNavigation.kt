package com.example.app_gestor_tareas.ui.view

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType // Add this import
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument // Add this import
import com.example.app_gestor_tareas.ui.viewmodel.SettingsViewModel
import com.example.app_gestor_tareas.ui.viewmodel.TaskScreenViewModel

@Composable
fun AppNavigation(settingsViewModel: SettingsViewModel = viewModel()) {
    val navController = rememberNavController()
    val taskScreenViewModel: TaskScreenViewModel = viewModel() // Instantiate TaskScreenViewModel here

    NavHost(navController = navController, startDestination = "home") {
        // Tus otras rutas aquí...
        composable("home") {
            TaskScreen(
                taskViewModel = taskScreenViewModel, // Pass the shared ViewModel
                onAddTask = { navController.navigate("addTask") },
                onTaskClick = { taskId -> navController.navigate("taskDetail/$taskId") },
                onFilterClick = { navController.navigate("filterTask") },
                onSettingsClick = { navController.navigate("settings") }
            )
        }

        composable(
            route = "addTask?taskId={taskId}",
            arguments = listOf(navArgument("taskId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId")
            AddTaskScreen(onBack = { navController.popBackStack() }, taskId = taskId)
        }

        composable("taskDetail/{taskId}") { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId")
            TaskDetailScreen(
                taskId = taskId,
                onBack = { navController.popBackStack() },
                navController = navController // Pass the navController here
            )
        }

        composable("filterTask") {
            FilterTaskScreen(
                navController = navController,
                onApplyFilters = { searchText, status, priority ->
                    taskScreenViewModel.applyFilters(searchText, status, priority)
                    navController.popBackStack()
                }
            )
        }

        composable("settings") {
            SettingsScreen(
                navController = navController,
                settingsViewModel = settingsViewModel
            )
        }
    }
}

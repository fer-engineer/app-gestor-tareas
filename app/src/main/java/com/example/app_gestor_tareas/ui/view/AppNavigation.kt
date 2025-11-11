package com.example.app_gestor_tareas.ui.view

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.app_gestor_tareas.ui.viewmodel.SettingsViewModel

// Definimos todas las rutas de la app
object Routes {
    const val TASK_SCREEN = "taskScreen"
    const val ADD_TASK_SCREEN = "addTask"
    const val TASK_DETAIL_SCREEN = "taskDetail/{taskId}"
    const val FILTER_TASK_SCREEN = "filterTask"
    const val SETTINGS_SCREEN = "settings"

    fun taskDetailRoute(taskId: String?) = "taskDetail/$taskId"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.TASK_SCREEN) {
        composable(Routes.ADD_TASK_SCREEN) {
            AddTaskScreen(onBack = { navController.popBackStack() })
        }


        composable(Routes.TASK_SCREEN) {
            TaskScreen(
                onAddTask = { navController.navigate(Routes.ADD_TASK_SCREEN) },
                onTaskClick = { taskId -> navController.navigate(Routes.taskDetailRoute(taskId)) },
                onFilterClick = { navController.navigate(Routes.FILTER_TASK_SCREEN) },
                onSettingsClick = { navController.navigate(Routes.SETTINGS_SCREEN) }
            )
        }

        composable(
            route = Routes.TASK_DETAIL_SCREEN,
            arguments = listOf(navArgument("taskId") { type = NavType.StringType; nullable = true })
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId")
            TaskDetailScreen(taskId = taskId, onBack = { navController.popBackStack() })
        }

        composable(Routes.FILTER_TASK_SCREEN) {
            FilterTaskScreen(navController = navController)
        }

        composable(Routes.SETTINGS_SCREEN) {
            val settingsViewModel: SettingsViewModel = viewModel()
            SettingsScreen(navController = navController, settingsViewModel = settingsViewModel)
        }


    }
}

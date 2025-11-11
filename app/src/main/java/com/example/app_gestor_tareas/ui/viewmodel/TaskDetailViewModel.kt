package com.example.app_gestor_tareas.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app_gestor_tareas.data.model.Task
import com.example.app_gestor_tareas.data.repository.TaskRepository
import kotlinx.coroutines.launch

class TaskDetailViewModel(private val taskRepository: TaskRepository = TaskRepository()) : ViewModel() {

    var task by mutableStateOf<Task?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var operationSuccess by mutableStateOf<String?>(null)
        private set

    /** Carga una tarea específica desde Firestore */
    fun loadTask(taskId: String?) {
        if (taskId == null) {
            errorMessage = "ID de tarea no válido."
            return
        }

        isLoading = true
        errorMessage = null

        viewModelScope.launch {
            try {
                val loadedTask = taskRepository.getTaskById(taskId)
                if (loadedTask != null) {
                    task = loadedTask
                } else {
                    errorMessage = "Tarea no encontrada."
                }
            } catch (e: Exception) {
                errorMessage = "Error al cargar la tarea: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    /** Cambia el estado de completado de una tarea */
    fun toggleTaskCompletion(taskId: String?, isDone: Boolean) {
        if (taskId == null) {
            errorMessage = "ID de tarea no válido."
            return
        }

        isLoading = true
        errorMessage = null

        viewModelScope.launch {
            try {
                taskRepository.toggleTaskCompletion(taskId, isDone)
                task = task?.copy(isDone = isDone)
                operationSuccess = if (isDone) "✅ Tarea completada" else "📝 Tarea marcada como pendiente"
            } catch (e: Exception) {
                errorMessage = "Error al actualizar la tarea: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    /** Elimina una tarea */
    fun deleteTask(taskId: String?, onSuccess: () -> Unit = {}) {
        if (taskId == null) {
            errorMessage = "ID de tarea no válido."
            return
        }

        isLoading = true
        errorMessage = null

        viewModelScope.launch {
            try {
                taskRepository.deleteTask(taskId)
                task = null
                operationSuccess = "🗑️ Tarea eliminada correctamente"
                onSuccess()
            } catch (e: Exception) {
                errorMessage = "Error al eliminar la tarea: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    /** Limpiar mensajes */
    fun clearMessages() {
        errorMessage = null
        operationSuccess = null
    }
}

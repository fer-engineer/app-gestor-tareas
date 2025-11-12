package com.example.app_gestor_tareas.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app_gestor_tareas.data.model.Task
import com.example.app_gestor_tareas.data.repository.TaskRepository
import com.google.firebase.Timestamp
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class TaskDetailViewModel(
    private val taskRepository: TaskRepository = TaskRepository()
) : ViewModel() {

    var task by mutableStateOf<Task?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var operationSuccess by mutableStateOf<String?>(null)
        private set

    // Editable states for in-place editing
    var isEditing by mutableStateOf(false)
    var editableTitle by mutableStateOf("")
    var editableDescription by mutableStateOf("")
    var editablePriority by mutableStateOf("Media")
    var editableSelectedDate by mutableStateOf(Timestamp.now())

    /** Cargar una tarea específica desde Firestore */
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
                    // Initialize editable fields when task is loaded
                    editableTitle = loadedTask.title
                    editableDescription = loadedTask.description
                    editablePriority = loadedTask.priority
                    try {
                        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        val date = dateFormat.parse(loadedTask.dueDate)
                        if (date != null) {
                            editableSelectedDate = Timestamp(date)
                        }
                    } catch (e: Exception) {
                        // Fallback if date parsing fails
                        editableSelectedDate = Timestamp.now()
                    }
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

    /** Start editing mode and initialize editable fields */
    fun startEditing() {
        task?.let {
            editableTitle = it.title
            editableDescription = it.description
            editablePriority = it.priority
            try {
                val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                val date = dateFormat.parse(it.dueDate)
                if (date != null) {
                    editableSelectedDate = Timestamp(date)
                }
            } catch (e: Exception) {
                editableSelectedDate = Timestamp.now()
            }
            isEditing = true
        }
    }

    /** Cancel editing and revert fields to original task values */
    fun cancelEditing() {
        task?.let {
            editableTitle = it.title
            editableDescription = it.description
            editablePriority = it.priority
            try {
                val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                val date = dateFormat.parse(it.dueDate)
                if (date != null) {
                    editableSelectedDate = Timestamp(date)
                }
            } catch (e: Exception) {
                editableSelectedDate = Timestamp.now()
            }
            isEditing = false
        }
    }

    /** Cambia el estado de completado de una tarea */
    fun toggleTaskCompletion(taskId: String?, isDone: Boolean, onComplete: (() -> Unit)? = null) {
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
                onComplete?.invoke() // ✅ ahora avisa cuando terminó correctamente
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

    /** Guardar los cambios de la tarea editada */
    fun saveEditedTask(onSuccess: () -> Unit = {}) {
        if (task?.id == null) {
            errorMessage = "No se puede guardar una tarea sin ID."
            return
        }
        if (editableTitle.isBlank() || editableDescription.isBlank()) {
            errorMessage = "El título y la descripción no pueden estar vacíos."
            return
        }

        isLoading = true
        errorMessage = null

        viewModelScope.launch {
            try {
                val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                val formattedDate = dateFormat.format(editableSelectedDate.toDate())

                val updatedTask = task!!.copy(
                    title = editableTitle,
                    description = editableDescription,
                    priority = editablePriority,
                    dueDate = formattedDate
                )
                taskRepository.updateTask(updatedTask)
                task = updatedTask // Update the main task state
                isEditing = false // Exit editing mode
                operationSuccess = "✅ Tarea actualizada correctamente"
                onSuccess()
            } catch (e: Exception) {
                errorMessage = "Error al guardar los cambios: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
}

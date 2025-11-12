package com.example.app_gestor_tareas.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app_gestor_tareas.data.model.Task
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.toObject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class TaskScreenViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val tasksCollection = db.collection("tasks")

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _filterType = MutableStateFlow(FilterType.ALL)
    val filterType: StateFlow<FilterType> = _filterType.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _selectedTask = MutableStateFlow<Task?>(null)
    val selectedTask: StateFlow<Task?> = _selectedTask.asStateFlow()

    // Filtros para la búsqueda
    private val _searchText = MutableStateFlow("")
    val searchText: StateFlow<String> = _searchText.asStateFlow()

    private val _statusFilter = MutableStateFlow<String?>(null) // "Pendiente", "En Progreso", "Completada"
    val statusFilter: StateFlow<String?> = _statusFilter.asStateFlow()

    private val _priorityFilter = MutableStateFlow<String?>(null) // "Alta", "Media", "Baja"
    val priorityFilter: StateFlow<String?> = _priorityFilter.asStateFlow()

    // Flujo de tareas directamente desde Firestore con filtros aplicados
    val tasks: StateFlow<List<Task>> = getTasksFlow()
        .combine(_filterType) { allTasks, filter ->
            when (filter) {
                FilterType.ALL -> allTasks
                FilterType.PENDING -> allTasks.filter { !it.isDone }
                FilterType.COMPLETED -> allTasks.filter { it.isDone }
            }
        }
        .combine(_searchText) { filteredTasks, searchText ->
            if (searchText.isBlank()) filteredTasks
            else filteredTasks.filter { it.title.contains(searchText, ignoreCase = true) }
        }
        .combine(_statusFilter) { filteredTasks, statusFilter ->
            if (statusFilter == null) filteredTasks
            else filteredTasks.filter { task ->
                when (statusFilter) {
                    "Pendiente" -> !task.isDone
                    "Completada" -> task.isDone
                    // "En Progreso" might need a specific field in Task model
                    else -> true
                }
            }
        }
        .combine(_priorityFilter) { filteredTasks, priorityFilter ->
            if (priorityFilter == null) filteredTasks
            else filteredTasks.filter { it.priority == priorityFilter }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /**
     * Escucha los cambios en la colección "tasks" de Firestore en tiempo real.
     */
    private fun getTasksFlow(): Flow<List<Task>> = callbackFlow {
        Log.d("TaskViewModel", "Iniciando getTasksFlow()")
        _isLoading.value = true

        val listener = tasksCollection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    _errorMessage.value = "Error al cargar tareas: ${e.message}"
                    _isLoading.value = false
                    Log.e("TaskViewModel", "Error en listener de Firestore: ${e.message}", e)
                    close(e)
                    return@addSnapshotListener
                }

                val tasks = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        val task = doc.toObject<Task>()
                        task?.copy(id = doc.id)
                    } catch (ex: Exception) {
                        Log.e("TaskViewModel", "Error al parsear tarea ${doc.id}: ${ex.message}", ex)
                        null
                    }
                } ?: emptyList()

                Log.d("TaskViewModel", "Tareas recibidas: ${tasks.size}")
                _isLoading.value = false
                trySend(tasks)
            }

        awaitClose {
            Log.d("TaskViewModel", "Cerrando listener de Firestore")
            listener.remove()
        }
    }

    /**
     * Obtiene una tarea específica por ID
     */
    fun getTaskById(taskId: String?) {
        if (taskId == null) {
            _errorMessage.value = "ID de tarea no válido"
            Log.e("TaskViewModel", "Intento de obtener tarea con ID nulo")
            return
        }

        viewModelScope.launch {
            try {
                val document = tasksCollection.document(taskId).get().await()
                val task = document.toObject<Task>()?.copy(id = document.id)
                _selectedTask.value = task
                Log.d("TaskViewModel", "Tarea obtenida: ${task?.title}")
            } catch (e: Exception) {
                _errorMessage.value = "Error al cargar tarea: ${e.message}"
                Log.e("TaskViewModel", "Error al obtener tarea $taskId: ${e.message}", e)
            }
        }
    }

    /**
     * Cambia el estado de completado de una tarea.
     */
    fun toggleTaskCompletion(taskId: String?, isCompleted: Boolean) {
        Log.d("TaskViewModel", "Toggle completion para taskId: $taskId, isCompleted: $isCompleted")
        if (taskId == null) {
            _errorMessage.value = "Error: ID de tarea no válido"
            Log.e("TaskViewModel", "Error: Intento de toggleTaskCompletion con taskId nulo.")
            return
        }

        viewModelScope.launch {
            try {
                tasksCollection
                    .document(taskId)
                    .update("isDone", isCompleted)
                    .addOnSuccessListener {
                        Log.d("TaskViewModel", "Tarea $taskId actualizada a isDone=$isCompleted exitosamente.")
                        // Actualizar también el estado local si es la tarea seleccionada
                        _selectedTask.value?.let { task ->
                            if (task.id == taskId) {
                                _selectedTask.value = task.copy(isDone = isCompleted)
                            }
                        }
                    }
                    .addOnFailureListener { e ->
                        _errorMessage.value = "Error al actualizar tarea: ${e.message}"
                        Log.e("TaskViewModel", "Error al actualizar tarea $taskId: ${e.message}", e)
                    }
            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.message}"
                Log.e("TaskViewModel", "Excepción en toggleTaskCompletion: ${e.message}", e)
            }
        }
    }

    /**
     * Elimina una tarea por ID
     */
    fun deleteTask(taskId: String?, onSuccess: () -> Unit) {
        if (taskId == null) {
            _errorMessage.value = "ID de tarea no válido"
            Log.e("TaskViewModel", "Intento de eliminar tarea con ID nulo")
            return
        }

        viewModelScope.launch {
            try {
                tasksCollection
                    .document(taskId)
                    .delete()
                    .addOnSuccessListener {
                        Log.d("TaskViewModel", "Tarea $taskId eliminada exitosamente")
                        _selectedTask.value = null
                        onSuccess()
                    }
                    .addOnFailureListener { e ->
                        _errorMessage.value = "Error al eliminar tarea: ${e.message}"
                        Log.e("TaskViewModel", "Error al eliminar tarea $taskId: ${e.message}", e)
                    }
            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.message}"
                Log.e("TaskViewModel", "Excepción en deleteTask: ${e.message}", e)
            }
        }
    }

    /**
     * Establece el tipo de filtro (Todos, Pendientes, Completadas).
     */
    fun setFilterType(type: FilterType) {
        _filterType.value = type
        Log.d("TaskViewModel", "Filtro establecido a: $type")
    }

    /**
     * Limpia el mensaje de error.
     */
    fun clearError() {
        _errorMessage.value = null
        Log.d("TaskViewModel", "Mensaje de error limpiado.")
    }

    /**
     * Limpia la tarea seleccionada
     */
    fun clearSelectedTask() {
        _selectedTask.value = null
    }

    /**
     * Obtiene el conteo de tareas por estado
     */
    fun getTaskCount(type: FilterType): Int {
        val count = when (type) {
            FilterType.ALL -> tasks.value.size
            FilterType.PENDING -> tasks.value.count { !it.isDone }
            FilterType.COMPLETED -> tasks.value.count { it.isDone }
        }
        Log.d("TaskViewModel", "Conteo de tareas para $type: $count")
        return count
    }

    /**
     * Aplica los filtros de búsqueda y estado/prioridad.
     */
    fun applyFilters(searchText: String, status: String?, priority: String?) {
        _searchText.value = searchText
        _statusFilter.value = status
        _priorityFilter.value = priority
        Log.d("TaskViewModel", "Filtros aplicados: searchText='$searchText', status='$status', priority='$priority'")
    }
}

enum class FilterType {
    ALL, PENDING, COMPLETED
}
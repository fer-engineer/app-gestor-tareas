package com.example.app_gestor_tareas.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app_gestor_tareas.data.model.Task
import com.google.firebase.firestore.FirebaseFirestore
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

class TaskViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val tasksCollection = db.collection("tasks")

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _filterType = MutableStateFlow(FilterType.ALL)
    val filterType: StateFlow<FilterType> = _filterType.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // Flujo de tareas directamente desde Firestore con filtros aplicados
    val tasks: StateFlow<List<Task>> = getTasksFlow()
        .combine(_filterType) { allTasks, filter ->
            when (filter) {
                FilterType.ALL -> allTasks
                FilterType.PENDING -> allTasks.filter { !it.isDone }
                FilterType.COMPLETED -> allTasks.filter { it.isDone }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /**
     * Escucha los cambios en la colección "tasks" de Firestore en tiempo real.
     */
    private fun getTasksFlow(): Flow<List<Task>> = callbackFlow {
        _isLoading.value = true

        val listener = tasksCollection
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    _errorMessage.value = "Error al cargar tareas: ${e.message}"
                    _isLoading.value = false
                    close(e)
                    return@addSnapshotListener
                }

                val tasks = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        val task = doc.toObject<Task>()
                        task?.copy(id = doc.id)
                    } catch (ex: Exception) {
                        println("Error al parsear tarea ${doc.id}: ${ex.message}")
                        null
                    }
                } ?: emptyList()

                _isLoading.value = false
                trySend(tasks)
            }

        awaitClose { listener.remove() }
    }

    /**
     * Cambia el estado de completado de una tarea.
     */
    fun toggleTaskCompletion(taskId: String?, isCompleted: Boolean) {
        if (taskId == null) {
            _errorMessage.value = "Error: ID de tarea no válido"
            return
        }

        viewModelScope.launch {
            try {
                tasksCollection
                    .document(taskId)
                    .update("isDone", isCompleted)
                    .addOnSuccessListener {
                        // Actualización exitosa (opcional: mostrar mensaje)
                    }
                    .addOnFailureListener { e ->
                        _errorMessage.value = "Error al actualizar tarea: ${e.message}"
                    }
            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.message}"
            }
        }
    }

    /**
     * Establece el tipo de filtro (Todos, Pendientes, Completadas).
     */
    fun setFilterType(type: FilterType) {
        _filterType.value = type
    }

    /**
     * Limpia el mensaje de error.
     */
    fun clearError() {
        _errorMessage.value = null
    }

    /**
     * Obtiene el conteo de tareas por estado
     */
    fun getTaskCount(type: FilterType): Int {
        return when (type) {
            FilterType.ALL -> tasks.value.size
            FilterType.PENDING -> tasks.value.count { !it.isDone }
            FilterType.COMPLETED -> tasks.value.count { it.isDone }
        }
    }
}

enum class FilterType {
    ALL, PENDING, COMPLETED
}
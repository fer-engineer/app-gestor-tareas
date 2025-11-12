package com.example.app_gestor_tareas.ui.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app_gestor_tareas.data.model.Task
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*

class AddTaskViewModel : ViewModel() {

    // ===== Estados de los campos del formulario =====
    var title by mutableStateOf("")
    var description by mutableStateOf("")
    var priority by mutableStateOf("Media")
    var selectedDate by mutableStateOf(Timestamp.now())

    // ===== Estados de control de la UI =====
    var isSaving by mutableStateOf(false)
    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var taskSavedSuccessfully by mutableStateOf(false)

    // ===== ID de la tarea si estamos editando =====
    var taskId by mutableStateOf<String?>(null)
    var isEditMode by mutableStateOf(false)

    // ===== Referencia a Firestore =====
    private val db = FirebaseFirestore.getInstance()

    // ===== Cargar una tarea existente para editar =====
    fun loadTask(id: String?) {
        if (id == null) {
            Log.e("AddTaskViewModel", "ID de tarea es nulo")
            return
        }

        taskId = id
        isEditMode = true
        isLoading = true

        viewModelScope.launch {
            try {
                val document = db.collection("tasks").document(id).get().await()
                val task = document.toObject(Task::class.java)

                if (task != null) {
                    title = task.title
                    description = task.description
                    priority = task.priority

                    // Convertir la fecha de String a Timestamp
                    try {
                        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        val date = dateFormat.parse(task.dueDate)
                        if (date != null) {
                            selectedDate = Timestamp(date)
                        }
                    } catch (e: Exception) {
                        Log.e("AddTaskViewModel", "Error al parsear fecha: ${e.message}")
                        selectedDate = Timestamp.now()
                    }

                    Log.d("AddTaskViewModel", "Tarea cargada para editar: ${task.title}")
                } else {
                    errorMessage = "No se encontró la tarea"
                    Log.e("AddTaskViewModel", "Tarea no encontrada con ID: $id")
                }
            } catch (e: Exception) {
                errorMessage = "Error al cargar tarea: ${e.message}"
                Log.e("AddTaskViewModel", "Error al cargar tarea: ${e.message}", e)
            } finally {
                isLoading = false
            }
        }
    }

    // ===== Función para agregar o actualizar tarea =====
    fun saveTask(onSuccess: () -> Unit = {}) {
        // Validar que título y descripción no estén vacíos
        if (title.isBlank() || description.isBlank()) {
            errorMessage = "Completa todos los campos."
            return
        }

        isSaving = true
        errorMessage = null

        // Convertir Timestamp a formato legible dd/MM/yyyy
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val formattedDate = dateFormat.format(selectedDate.toDate())

        if (isEditMode && taskId != null) {
            // MODO EDICIÓN: Actualizar tarea existente
            updateTask(taskId!!, formattedDate, onSuccess)
        } else {
            // MODO CREACIÓN: Agregar nueva tarea
            addNewTask(formattedDate, onSuccess)
        }
    }

    // ===== Agregar nueva tarea a Firestore =====
    private fun addNewTask(formattedDate: String, onSuccess: () -> Unit) {
        val newTask = Task(
            title = title,
            description = description,
            priority = priority,
            dueDate = formattedDate,
            isDone = false,
            createdAt = Timestamp.now()
        )

        db.collection("tasks")
            .add(newTask)
            .addOnSuccessListener {
                Log.d("AddTaskViewModel", "Tarea agregada exitosamente")
                isSaving = false
                taskSavedSuccessfully = true
                resetFields()
                onSuccess()
            }
            .addOnFailureListener { e ->
                errorMessage = e.message ?: "Error al guardar la tarea"
                isSaving = false
                Log.e("AddTaskViewModel", "Error al agregar tarea: ${e.message}", e)
            }
    }

    // ===== Actualizar tarea existente en Firestore =====
    private fun updateTask(id: String, formattedDate: String, onSuccess: () -> Unit) {
        val updatedData = hashMapOf<String, Any>(
            "title" to title,
            "description" to description,
            "priority" to priority,
            "dueDate" to formattedDate
        )

        db.collection("tasks")
            .document(id)
            .update(updatedData)
            .addOnSuccessListener {
                Log.d("AddTaskViewModel", "Tarea actualizada exitosamente")
                isSaving = false
                taskSavedSuccessfully = true
                resetFields()
                onSuccess()
            }
            .addOnFailureListener { e ->
                errorMessage = e.message ?: "Error al actualizar la tarea"
                isSaving = false
                Log.e("AddTaskViewModel", "Error al actualizar tarea: ${e.message}", e)
            }
    }

    // ===== Limpiar todos los campos del formulario =====
    private fun resetFields() {
        title = ""
        description = ""
        priority = "Media"
        selectedDate = Timestamp.now()
        taskId = null
        isEditMode = false
    }

    // ===== Limpiar mensaje de error después de mostrarlo =====
    fun clearError() {
        errorMessage = null
    }
}
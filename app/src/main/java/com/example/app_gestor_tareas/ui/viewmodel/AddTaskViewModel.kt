package com.example.app_gestor_tareas.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.app_gestor_tareas.data.model.Task
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class AddTaskViewModel : ViewModel() {

    // ===== Estados de los campos del formulario =====
    var title by mutableStateOf("") // Título de la tarea
    var description by mutableStateOf("") // Descripción de la tarea
    var priority by mutableStateOf("Media") // Prioridad seleccionada (por defecto Media)
    var selectedDate by mutableStateOf(Timestamp.now()) // Fecha límite (por defecto hoy)

    // ===== Estados de control de la UI =====
    var isSaving by mutableStateOf(false) // Indica si está guardando en Firestore
    var errorMessage by mutableStateOf<String?>(null) // Mensaje de error si falla
    var taskSavedSuccessfully by mutableStateOf(false) // Indica si se guardó correctamente

    // ===== Referencia a Firestore =====
    private val db = FirebaseFirestore.getInstance()

    // ===== Función para agregar tarea a Firestore =====
    fun addTask(onSuccess: () -> Unit = {}) {
        // Validar que título y descripción no estén vacíos
        if (title.isBlank() || description.isBlank()) {
            errorMessage = "Completa todos los campos."
            return
        }

        // Activar estado de guardado (deshabilita botones y muestra loading)
        isSaving = true
        errorMessage = null

        // Convertir Timestamp a formato legible dd/MM/yyyy
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val formattedDate = dateFormat.format(selectedDate.toDate())

        // Crear objeto Task con los datos del formulario
        val newTask = Task(
            title = title,
            description = description,
            priority = priority,
            dueDate = formattedDate,
            isDone = false // Nueva tarea siempre inicia como no completada
        )

        // Guardar en la colección "tasks" de Firestore
        db.collection("tasks")
            .add(newTask)
            .addOnSuccessListener {
                // Guardado exitoso
                isSaving = false
                taskSavedSuccessfully = true
                resetFields() // Limpiar formulario
                onSuccess() // Ejecutar callback (navegar hacia atrás)
            }
            .addOnFailureListener { e ->
                // Error al guardar
                errorMessage = e.message ?: "Error al guardar la tarea"
                isSaving = false
            }
    }

    // ===== Limpiar todos los campos del formulario =====
    private fun resetFields() {
        title = ""
        description = ""
        priority = "Media"
        selectedDate = Timestamp.now()
    }

    // ===== Limpiar mensaje de error después de mostrarlo =====
    fun clearError() {
        errorMessage = null
    }
}
package com.example.app_gestortareas.data.repository

import com.example.app_gestor_tareas.data.model.Task
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

class TaskRepository {

    private val db = FirebaseFirestore.getInstance()
    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()

    init {
        loadTasks()
    }

    private fun loadTasks() {
        db.collection("tasks").addSnapshotListener { snapshot, e ->
            if (e != null) {
                // Handle error
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val taskList = snapshot.documents.mapNotNull { document ->
                    document.toObject(Task::class.java)?.copy(id = document.id)
                }
                _tasks.value = taskList
            }
        }
    }

    suspend fun addTask(task: Task) {
        try {
            db.collection("tasks").add(task).await()
        } catch (e: Exception) {
            // Handle error
        }
    }

    suspend fun deleteTask(taskId: String?) {
        if (taskId == null) return
        try {
            db.collection("tasks").document(taskId).delete().await()
        } catch (e: Exception) {
            // Handle error
        }
    }

    suspend fun updateTask(task: Task) {
        if (task.id == null) return
        try {
            db.collection("tasks").document(task.id).set(task).await()
        } catch (e: Exception) {
            // Handle error
        }
    }

    suspend fun toggleTaskCompletion(taskId: String?, isCompleted: Boolean) {
        if (taskId == null) return
        try {
            db.collection("tasks").document(taskId).update("done", isCompleted).await()
        } catch (e: Exception) {
            // Handle error
        }
    }

    suspend fun getTaskById(taskId: String?): Task? {
        if (taskId == null) return null
        return try {
            val document = db.collection("tasks").document(taskId).get().await()
            document.toObject(Task::class.java)?.copy(id = document.id)
        } catch (e: Exception) {
            // Handle error
            null
        }
    }
}

package com.example.app_gestor_tareas.data.repository

import com.example.app_gestor_tareas.data.model.Task
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class TaskRepository {

    private val db = FirebaseFirestore.getInstance()
    private val tasksCollection = db.collection("tasks")

    suspend fun getTasks(): List<Task> {
        return try {
            tasksCollection.get().await().map { document ->
                document.toObject(Task::class.java).copy(id = document.id)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getTaskById(taskId: String): Task? {
        return try {
            val document = tasksCollection.document(taskId).get().await()
            document?.toObject(Task::class.java)?.copy(id = document.id)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun addTask(task: Task) {
        tasksCollection.add(task).await()
    }

    suspend fun updateTask(task: Task) {
        tasksCollection.document(task.id).set(task).await()
    }

    suspend fun deleteTask(taskId: String) {
        tasksCollection.document(taskId).delete().await()
    }

    suspend fun toggleTaskCompletion(taskId: String, isDone: Boolean) {
        tasksCollection.document(taskId).update("isDone", isDone).await()
    }
}
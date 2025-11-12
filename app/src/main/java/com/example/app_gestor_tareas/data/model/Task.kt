package com.example.app_gestor_tareas.data.model

import android.os.Parcelable
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import kotlinx.parcelize.Parcelize

@Parcelize
data class Task(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val isDone: Boolean = false,
    val priority: String = "",
    val dueDate: String = "",
    val createdAt: Timestamp = Timestamp.now()
) : Parcelable
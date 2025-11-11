package com.example.app_gestor_tareas.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class SettingsViewModel : ViewModel() {

    // === Estados reactivos ===
    private val _darkModeEnabled = MutableStateFlow(false)
    val darkModeEnabled = _darkModeEnabled.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing = _isSyncing.asStateFlow()

    private val _syncMessage = MutableStateFlow<String?>(null)
    val syncMessage = _syncMessage.asStateFlow()

    private val _lastSyncDate = MutableStateFlow<String?>(null)
    val lastSyncDate = _lastSyncDate.asStateFlow()

    private val db = FirebaseFirestore.getInstance()

    // === Cargar preferencias guardadas ===
    fun loadPreferences(context: Context) {
        viewModelScope.launch {
            val prefs = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
            _darkModeEnabled.value = prefs.getBoolean("dark_mode", false)
            _lastSyncDate.value = prefs.getString("last_sync_date", null)
        }
    }

    // === Cambiar tema oscuro ===
    fun toggleDarkMode(context: Context) {
        viewModelScope.launch {
            _darkModeEnabled.value = !_darkModeEnabled.value
            val prefs = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
            prefs.edit().putBoolean("dark_mode", _darkModeEnabled.value).apply()
        }
    }

    // === Sincronizar datos con Firestore ===
    fun syncWithCloud(context: Context) {
        if (_isSyncing.value) return

        _isSyncing.value = true
        _syncMessage.value = null

        db.collection("tasks")
            .get()
            .addOnSuccessListener { querySnapshot ->
                val taskCount = querySnapshot.size()
                val currentDate = System.currentTimeMillis()
                val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                val formattedDate = dateFormat.format(Date(currentDate))

                val backupData = hashMapOf(
                    "taskCount" to taskCount,
                    "timestamp" to currentDate,
                    "formattedDate" to formattedDate,
                    "tasksBackup" to querySnapshot.documents.map { it.data }
                )

                db.collection("backup")
                    .add(backupData)
                    .addOnSuccessListener {
                        _syncMessage.value = "✅ $taskCount tareas sincronizadas correctamente"
                        _lastSyncDate.value = formattedDate
                        _isSyncing.value = false

                        val prefs = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
                        prefs.edit().putString("last_sync_date", formattedDate).apply()
                    }
                    .addOnFailureListener { e ->
                        _syncMessage.value = "❌ Error al sincronizar: ${e.message}"
                        _isSyncing.value = false
                    }
            }
            .addOnFailureListener { e ->
                _syncMessage.value = "❌ Error al leer tareas: ${e.message}"
                _isSyncing.value = false
            }
    }

    fun clearSyncMessage() {
        _syncMessage.value = null
    }
}

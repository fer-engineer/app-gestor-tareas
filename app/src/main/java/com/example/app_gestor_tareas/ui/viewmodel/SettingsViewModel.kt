package com.example.app_gestor_tareas.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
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

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    init {
        Log.d("SettingsViewModel", "ViewModel inicializado")
    }

    // === Cargar preferencias guardadas ===
    fun loadPreferences(context: Context) {
        try {
            val prefs = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
            val savedDarkMode = prefs.getBoolean("dark_mode", false)
            _darkModeEnabled.value = savedDarkMode
            _lastSyncDate.value = prefs.getString("last_sync_date", null)
            Log.d("SettingsViewModel", "Preferencias cargadas: darkMode=$savedDarkMode")
        } catch (e: Exception) {
            Log.e("SettingsViewModel", "Error al cargar preferencias", e)
            _errorMessage.value = "❌ Error al cargar preferencias: ${e.message}"
        }
    }

    // === Cambiar tema oscuro ===
    fun toggleDarkMode(context: Context) {
        try {
            val newValue = !_darkModeEnabled.value
            _darkModeEnabled.value = newValue

            // Guardar en SharedPreferences
            val prefs = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
            prefs.edit().putBoolean("dark_mode", newValue).apply()

            Log.d("SettingsViewModel", "Tema cambiado a: ${if (newValue) "Oscuro" else "Claro"}")

            // Mensaje de confirmación
            _syncMessage.value = if (newValue) {
                "🌙 Tema oscuro activado"
            } else {
                "☀️ Tema claro activado"
            }
        } catch (e: Exception) {
            Log.e("SettingsViewModel", "Error al cambiar tema", e)
            _syncMessage.value = "❌ Error al cambiar tema"
            _errorMessage.value = "❌ Error al cambiar tema: ${e.message}"
        }
    }

    // === Sincronizar datos con Firestore ===
    fun syncWithCloud(context: Context) {
        if (_isSyncing.value) {
            Log.d("SettingsViewModel", "Ya hay una sincronización en curso")
            return
        }

        viewModelScope.launch {
            _isSyncing.value = true
            _syncMessage.value = null
            _errorMessage.value = null // Clear previous error message
            Log.d("SettingsViewModel", "Iniciando sincronización...")

            try {
                // Verificar si hay usuario autenticado
                val currentUser = auth.currentUser
                if (currentUser == null) {
                    Log.w("SettingsViewModel", "No hay usuario autenticado")
                    _syncMessage.value = "⚠️ Debes iniciar sesión para sincronizar"
                    _errorMessage.value = "⚠️ Debes iniciar sesión para sincronizar"
                    _isSyncing.value = false
                    return@launch
                }

                Log.d("SettingsViewModel", "Usuario autenticado: ${currentUser.uid}")

                // Leer tareas de Firestore
                db.collection("tasks")
                    .whereEqualTo("userId", currentUser.uid)
                    .get()
                    .addOnSuccessListener { querySnapshot ->
                        viewModelScope.launch {
                            try {
                                val taskCount = querySnapshot.size()
                                val currentDate = System.currentTimeMillis()
                                val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                                val formattedDate = dateFormat.format(Date(currentDate))

                                Log.d("SettingsViewModel", "Tareas encontradas: $taskCount")

                                val backupData = hashMapOf(
                                    "userId" to currentUser.uid,
                                    "taskCount" to taskCount,
                                    "timestamp" to currentDate,
                                    "formattedDate" to formattedDate,
                                    "tasksBackup" to querySnapshot.documents.map { it.data }
                                )

                                db.collection("backup")
                                    .add(backupData)
                                    .addOnSuccessListener {
                                        viewModelScope.launch {
                                            Log.d("SettingsViewModel", "Backup guardado exitosamente")
                                            _syncMessage.value = "✅ $taskCount tareas sincronizadas"
                                            _lastSyncDate.value = formattedDate
                                            _isSyncing.value = false

                                            // Guardar fecha de sincronización
                                            val prefs = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
                                            prefs.edit().putString("last_sync_date", formattedDate).apply()
                                        }
                                    }
                                    .addOnFailureListener { e ->
                                        viewModelScope.launch {
                                            Log.e("SettingsViewModel", "Error al guardar backup", e)
                                            _syncMessage.value = "❌ Error al sincronizar: ${e.message}"
                                            _errorMessage.value = "❌ Error al sincronizar: ${e.message}"
                                            _isSyncing.value = false
                                        }
                                    }
                            } catch (e: Exception) {
                                Log.e("SettingsViewModel", "Error al procesar datos", e)
                                _syncMessage.value = "❌ Error al procesar datos: ${e.message}"
                                _errorMessage.value = "❌ Error al procesar datos: ${e.message}"
                                _isSyncing.value = false
                            }
                        }
                    }
                    .addOnFailureListener { e ->
                        viewModelScope.launch {
                            Log.e("SettingsViewModel", "Error al leer tareas", e)
                            _syncMessage.value = "❌ Error al leer tareas: ${e.message}"
                            _errorMessage.value = "❌ Error al leer tareas: ${e.message}"
                            _isSyncing.value = false
                        }
                    }
            } catch (e: Exception) {
                Log.e("SettingsViewModel", "Error inesperado", e)
                _syncMessage.value = "❌ Error inesperado: ${e.message}"
                _errorMessage.value = "❌ Error inesperado: ${e.message}"
                _isSyncing.value = false
            }
        }
    }

    fun clearSyncMessage() {
        _syncMessage.value = null
    }

    fun clearErrorMessage() {
        _errorMessage.value = null
    }
}
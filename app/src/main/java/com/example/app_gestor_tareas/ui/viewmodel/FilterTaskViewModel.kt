package com.example.app_gestor_tareas.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class FilterTaskViewModel : ViewModel() {

    // Estados de los filtros (null significa "sin filtro")
    var searchText by mutableStateOf("")
    var selectedStatus by mutableStateOf<String?>(null)
    var selectedPriority by mutableStateOf<String?>(null)

    // Estado para saber si hay filtros activos
    val hasActiveFilters: Boolean
        get() = searchText.isNotBlank() || selectedStatus != null || selectedPriority != null

    // Función para limpiar todos los filtros
    fun clearFilters() {
        searchText = ""
        selectedStatus = null
        selectedPriority = null
    }

    // Función para toggle de status (si ya está seleccionado, lo deselecciona)
    fun toggleStatus(status: String) {
        selectedStatus = if (selectedStatus == status) null else status
    }

    // Función para toggle de prioridad (si ya está seleccionado, lo deselecciona)
    fun togglePriority(priority: String) {
        selectedPriority = if (selectedPriority == priority) null else priority
    }

    // Función para obtener el conteo de filtros activos
    fun getActiveFiltersCount(): Int {
        var count = 0
        if (searchText.isNotBlank()) count++
        if (selectedStatus != null) count++
        if (selectedPriority != null) count++
        return count
    }
}
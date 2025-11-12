package com.example.app_gestor_tareas.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.app_gestor_tareas.ui.theme.*

// ===== Componente selector de prioridad =====
@Composable
fun PrioritySelector(
    selectedPriority: String,
    onPrioritySelected: (String) -> Unit,
    enabled: Boolean = true
) {
    val priorities = listOf("Alta", "Media", "Baja")

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        priorities.forEach { priority ->
            val isSelected = selectedPriority == priority

            val (bgColor, textColor, borderColor) = when (priority) {
                "Alta" -> Triple(fondo_priority_alta, texto_priority_alta, borde_priority_alta)
                "Media" -> Triple(fondo_priority_media, texto_priority_media, borde_priority_media)
                else -> Triple(fondo_priority_baja, texto_priority_baja, borde_priority_baja)
            }

            OutlinedButton(
                onClick = { onPrioritySelected(priority) },
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = borderColor
                ),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = bgColor),
                modifier = Modifier.weight(1f),
                enabled = enabled
            ) {
                Text(priority, color = textColor)
            }
        }
    }
}

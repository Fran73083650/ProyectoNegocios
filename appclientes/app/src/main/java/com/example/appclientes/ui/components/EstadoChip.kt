package com.example.appclientes.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun EstadoChip(estadoRegistro: String) {
    val (texto, color) = when (estadoRegistro) {
        "A" -> "Activo" to Color(0xFF4CAF50)
        "I" -> "Inactivo" to Color(0xFFFFA726)
        "*" -> "Eliminado" to Color(0xFFEF5350)
        else -> "Desconocido" to Color.Gray
    }

    Surface(
        color = color.copy(alpha = 0.2f),
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.padding(4.dp)
    ) {
        Text(
            text = texto,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
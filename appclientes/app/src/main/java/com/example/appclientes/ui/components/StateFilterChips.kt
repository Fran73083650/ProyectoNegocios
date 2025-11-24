package com.example.appclientes.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class EstadoFiltro(
    val codigo: String,
    val nombre: String,
    val color: Color
)

@Composable
fun StateFilterChips(
    selectedEstados: Set<String>,
    onEstadoToggle: (String) -> Unit,
    estadisticas: Map<String, Int>
) {
    val estados = listOf(
        EstadoFiltro("A", "Activos", Color(0xFF4CAF50)),
        EstadoFiltro("I", "Inactivos", Color(0xFFFFA726)),
        EstadoFiltro("*", "Eliminados", Color(0xFFEF5350))
    )

    Column {
        Text(
            text = "Filtrar por estado:",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            items(estados) { estado ->
                val isSelected = selectedEstados.contains(estado.codigo)
                val count = estadisticas[estado.codigo] ?: 0

                FilterChip(
                    selected = isSelected,
                    onClick = { onEstadoToggle(estado.codigo) },
                    label = {
                        Text(
                            "${estado.nombre} ($count)",
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    leadingIcon = if (isSelected) {
                        {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = estado.color.copy(alpha = 0.3f),
                        selectedLabelColor = estado.color,
                        selectedLeadingIconColor = estado.color
                    )
                )
            }
        }
    }
}
package com.example.appclientes.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

enum class SortOrder {
    ASCENDING,
    DESCENDING
}

enum class SortField {
    CODIGO,
    NOMBRE
}

@Composable
fun SortMenu(
    currentField: SortField,
    currentOrder: SortOrder,
    onSortChange: (SortField, SortOrder) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Ordenar por:",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Botón de campo
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = Icons.Default.Sort,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = when (currentField) {
                    SortField.CODIGO -> "Código"
                    SortField.NOMBRE -> "Nombre"
                }
            )
        }

        // Botón de orden
        OutlinedButton(
            onClick = {
                val newOrder = if (currentOrder == SortOrder.ASCENDING) {
                    SortOrder.DESCENDING
                } else {
                    SortOrder.ASCENDING
                }
                onSortChange(currentField, newOrder)
            }
        ) {
            Icon(
                imageVector = if (currentOrder == SortOrder.ASCENDING) {
                    Icons.Default.ArrowUpward
                } else {
                    Icons.Default.ArrowDownward
                },
                contentDescription = "Orden",
                modifier = Modifier.size(18.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("Código") },
                onClick = {
                    onSortChange(SortField.CODIGO, currentOrder)
                    expanded = false
                },
                leadingIcon = {
                    if (currentField == SortField.CODIGO) {
                        Icon(Icons.Default.Sort, contentDescription = null)
                    }
                }
            )
            DropdownMenuItem(
                text = { Text("Nombre") },
                onClick = {
                    onSortChange(SortField.NOMBRE, currentOrder)
                    expanded = false
                },
                leadingIcon = {
                    if (currentField == SortField.NOMBRE) {
                        Icon(Icons.Default.Sort, contentDescription = null)
                    }
                }
            )
        }
    }
}
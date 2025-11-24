package com.example.appclientes.ui.screens.zona

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appclientes.data.entity.Zona
import com.example.appclientes.ui.components.*
import com.example.appclientes.ui.viewmodel.ZonaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZonaListScreen(
    viewModel: ZonaViewModel,
    onNavigateToForm: (Int?) -> Unit,
    onNavigateBack: () -> Unit
) {
    val zonas by viewModel.zonas.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }
    var zonaToDelete by remember { mutableStateOf<Zona?>(null) }

    // Estados para búsqueda, ordenamiento y filtros
    var searchQuery by remember { mutableStateOf("") }
    var sortField by remember { mutableStateOf(SortField.NOMBRE) }
    var sortOrder by remember { mutableStateOf(SortOrder.ASCENDING) }
    var estadosSeleccionados by remember { mutableStateOf(setOf("A", "I")) } // Por defecto: Activos e Inactivos
    var showEstadisticas by remember { mutableStateOf(false) }

    // Calcular estadísticas
    val estadisticas = remember(zonas) {
        Estadisticas(
            total = zonas.size,
            activos = zonas.count { it.estadoRegistro == "A" },
            inactivos = zonas.count { it.estadoRegistro == "I" },
            eliminados = zonas.count { it.estadoRegistro == "*" }
        )
    }

    val estadisticasPorEstado = remember(zonas) {
        mapOf(
            "A" to zonas.count { it.estadoRegistro == "A" },
            "I" to zonas.count { it.estadoRegistro == "I" },
            "*" to zonas.count { it.estadoRegistro == "*" }
        )
    }

    // Filtrar, buscar y ordenar
    val filteredAndSortedZonas = remember(zonas, searchQuery, sortField, sortOrder, estadosSeleccionados) {
        zonas
            .filter { zona ->
                // Filtro por estado
                estadosSeleccionados.contains(zona.estadoRegistro)
            }
            .filter { zona ->
                // Filtro por búsqueda
                searchQuery.isEmpty() ||
                        zona.nombre.contains(searchQuery, ignoreCase = true) ||
                        zona.codigo.toString().contains(searchQuery)
            }
            .sortedWith(
                when (sortField) {
                    SortField.CODIGO -> compareBy { it.codigo }
                    SortField.NOMBRE -> compareBy { it.nombre }
                }
            ).let { list ->
                if (sortOrder == SortOrder.DESCENDING) list.reversed() else list
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Zonas") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onNavigateToForm(null) }) {
                Icon(Icons.Default.Add, "Agregar Zona")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Estadísticas
            EstadisticasCard(
                estadisticas = estadisticas,
                expanded = showEstadisticas,
                onToggleExpanded = { showEstadisticas = !showEstadisticas }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Filtros por estado
            StateFilterChips(
                selectedEstados = estadosSeleccionados,
                onEstadoToggle = { estado ->
                    estadosSeleccionados = if (estadosSeleccionados.contains(estado)) {
                        estadosSeleccionados - estado
                    } else {
                        estadosSeleccionados + estado
                    }
                },
                estadisticas = estadisticasPorEstado
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Barra de búsqueda
            SearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Buscar zona..."
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Menú de ordenamiento
            SortMenu(
                currentField = sortField,
                currentOrder = sortOrder,
                onSortChange = { field, order ->
                    sortField = field
                    sortOrder = order
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Contador de resultados
            Text(
                text = "${filteredAndSortedZonas.size} resultado(s)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Lista
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredAndSortedZonas) { zona ->
                    ZonaItem(
                        zona = zona,
                        onEdit = { onNavigateToForm(zona.codigo) },
                        onDelete = {
                            zonaToDelete = zona
                            showDeleteDialog = true
                        },
                        onInactivar = { viewModel.inactivarZona(zona.codigo) },
                        onReactivar = { viewModel.reactivarZona(zona.codigo) }
                    )
                }

                // Espacio al final para el FAB
                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
    }

    if (showDeleteDialog && zonaToDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Confirmar eliminación") },
            text = {
                Column {
                    Text("¿Está seguro de eliminar la zona '${zonaToDelete?.nombre}'?")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Nota: El registro se marcará como eliminado pero permanecerá en la base de datos.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        zonaToDelete?.let { viewModel.eliminarZona(it.codigo) }
                        showDeleteDialog = false
                    }
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun ZonaItem(
    zona: Zona,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onInactivar: () -> Unit,
    onReactivar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = zona.nombre,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Código: ${zona.codigo}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                EstadoChip(estadoRegistro = zona.estadoRegistro)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onEdit,
                    enabled = zona.estadoRegistro != "*"
                ) {
                    Icon(Icons.Default.Edit, "Editar", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Editar")
                }

                if (zona.estadoRegistro == "A") {
                    OutlinedButton(onClick = onInactivar) {
                        Text("Inactivar")
                    }
                } else if (zona.estadoRegistro == "I") {
                    OutlinedButton(onClick = onReactivar) {
                        Text("Reactivar")
                    }
                }

                if (zona.estadoRegistro != "*") {
                    OutlinedButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Icon(Icons.Default.Delete, "Eliminar", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
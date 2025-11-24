package com.example.appclientes.ui.screens.tipocliente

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
import com.example.appclientes.data.entity.TipoCliente
import com.example.appclientes.ui.components.*
import com.example.appclientes.ui.viewmodel.TipoClienteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TipoClienteListScreen(
    viewModel: TipoClienteViewModel,
    onNavigateToForm: (Int?) -> Unit,
    onNavigateBack: () -> Unit
) {
    val tiposCliente by viewModel.tiposCliente.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }
    var tipoToDelete by remember { mutableStateOf<TipoCliente?>(null) }

    var searchQuery by remember { mutableStateOf("") }
    var sortField by remember { mutableStateOf(SortField.NOMBRE) }
    var sortOrder by remember { mutableStateOf(SortOrder.ASCENDING) }
    var estadosSeleccionados by remember { mutableStateOf(setOf("A", "I")) }
    var showEstadisticas by remember { mutableStateOf(false) }

    val estadisticas = remember(tiposCliente) {
        Estadisticas(
            total = tiposCliente.size,
            activos = tiposCliente.count { it.estadoRegistro == "A" },
            inactivos = tiposCliente.count { it.estadoRegistro == "I" },
            eliminados = tiposCliente.count { it.estadoRegistro == "*" }
        )
    }

    val estadisticasPorEstado = remember(tiposCliente) {
        mapOf(
            "A" to tiposCliente.count { it.estadoRegistro == "A" },
            "I" to tiposCliente.count { it.estadoRegistro == "I" },
            "*" to tiposCliente.count { it.estadoRegistro == "*" }
        )
    }

    val filteredAndSortedTipos = remember(tiposCliente, searchQuery, sortField, sortOrder, estadosSeleccionados) {
        tiposCliente
            .filter { tipo -> estadosSeleccionados.contains(tipo.estadoRegistro) }
            .filter { tipo ->
                searchQuery.isEmpty() ||
                        tipo.nombre.contains(searchQuery, ignoreCase = true) ||
                        tipo.codigo.toString().contains(searchQuery)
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
                title = { Text("Tipos de Cliente") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onNavigateToForm(null) }) {
                Icon(Icons.Default.Add, "Agregar Tipo")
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

            EstadisticasCard(
                estadisticas = estadisticas,
                expanded = showEstadisticas,
                onToggleExpanded = { showEstadisticas = !showEstadisticas }
            )

            Spacer(modifier = Modifier.height(12.dp))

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

            SearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Buscar tipo de cliente..."
            )

            Spacer(modifier = Modifier.height(8.dp))

            SortMenu(
                currentField = sortField,
                currentOrder = sortOrder,
                onSortChange = { field, order ->
                    sortField = field
                    sortOrder = order
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${filteredAndSortedTipos.size} resultado(s)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredAndSortedTipos) { tipo ->
                    TipoClienteItem(
                        tipoCliente = tipo,
                        onEdit = { onNavigateToForm(tipo.codigo) },
                        onDelete = {
                            tipoToDelete = tipo
                            showDeleteDialog = true
                        },
                        onInactivar = { viewModel.inactivarTipo(tipo.codigo) },
                        onReactivar = { viewModel.reactivarTipo(tipo.codigo) }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
    }

    if (showDeleteDialog && tipoToDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Confirmar eliminación") },
            text = {
                Column {
                    Text("¿Está seguro de eliminar el tipo '${tipoToDelete?.nombre}'?")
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
                        tipoToDelete?.let { viewModel.eliminarTipo(it.codigo) }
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
fun TipoClienteItem(
    tipoCliente: TipoCliente,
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
                        text = tipoCliente.nombre,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Código: ${tipoCliente.codigo}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                EstadoChip(estadoRegistro = tipoCliente.estadoRegistro)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onEdit,
                    enabled = tipoCliente.estadoRegistro != "*"
                ) {
                    Icon(Icons.Default.Edit, "Editar", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Editar")
                }

                if (tipoCliente.estadoRegistro == "A") {
                    OutlinedButton(onClick = onInactivar) {
                        Text("Inactivar")
                    }
                } else if (tipoCliente.estadoRegistro == "I") {
                    OutlinedButton(onClick = onReactivar) {
                        Text("Reactivar")
                    }
                }

                if (tipoCliente.estadoRegistro != "*") {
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
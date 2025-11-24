package com.example.appclientes.ui.screens.cliente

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
import com.example.appclientes.data.entity.Cliente
import com.example.appclientes.ui.components.*
import com.example.appclientes.ui.viewmodel.ClienteViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClienteListScreen(
    viewModel: ClienteViewModel,
    onNavigateToForm: (Int?) -> Unit,
    onNavigateToZonas: () -> Unit,
    onNavigateToTipos: () -> Unit,
    onNavigateToDepartamentos: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val clientes by viewModel.clientes.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }
    var clienteToDelete by remember { mutableStateOf<Cliente?>(null) }

    var searchQuery by remember { mutableStateOf("") }
    var sortField by remember { mutableStateOf(SortField.NOMBRE) }
    var sortOrder by remember { mutableStateOf(SortOrder.ASCENDING) }
    var estadosSeleccionados by remember { mutableStateOf(setOf("A", "I")) }
    var showEstadisticas by remember { mutableStateOf(false) }

    val estadisticas = remember(clientes) {
        Estadisticas(
            total = clientes.size,
            activos = clientes.count { it.estadoRegistro == "A" },
            inactivos = clientes.count { it.estadoRegistro == "I" },
            eliminados = clientes.count { it.estadoRegistro == "*" }
        )
    }

    val estadisticasPorEstado = remember(clientes) {
        mapOf(
            "A" to clientes.count { it.estadoRegistro == "A" },
            "I" to clientes.count { it.estadoRegistro == "I" },
            "*" to clientes.count { it.estadoRegistro == "*" }
        )
    }

    val filteredAndSortedClientes = remember(clientes, searchQuery, sortField, sortOrder, estadosSeleccionados) {
        clientes
            .filter { cliente -> estadosSeleccionados.contains(cliente.estadoRegistro) }
            .filter { cliente ->
                searchQuery.isEmpty() ||
                        cliente.nombre.contains(searchQuery, ignoreCase = true) ||
                        cliente.ruc.contains(searchQuery, ignoreCase = true) ||
                        cliente.codigo.toString().contains(searchQuery)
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
                title = { Text("Clientes") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onNavigateToForm(null) }) {
                Icon(Icons.Default.Add, "Agregar Cliente")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Botones de navegación a tablas maestras
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onNavigateToZonas,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Zonas", style = MaterialTheme.typography.labelSmall)
                }
                OutlinedButton(
                    onClick = onNavigateToTipos,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Tipos", style = MaterialTheme.typography.labelSmall)
                }
                OutlinedButton(
                    onClick = onNavigateToDepartamentos,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Depts", style = MaterialTheme.typography.labelSmall)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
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

                // Búsqueda
                SearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = "Buscar por nombre, RUC o código..."
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Ordenamiento
                SortMenu(
                    currentField = sortField,
                    currentOrder = sortOrder,
                    onSortChange = { field, order ->
                        sortField = field
                        sortOrder = order
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Contador
                Text(
                    text = "${filteredAndSortedClientes.size} resultado(s)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Lista
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredAndSortedClientes) { cliente ->
                        ClienteItem(
                            cliente = cliente,
                            viewModel = viewModel,
                            onEdit = { onNavigateToForm(cliente.codigo) },
                            onDelete = {
                                clienteToDelete = cliente
                                showDeleteDialog = true
                            },
                            onInactivar = { viewModel.inactivarCliente(cliente.codigo) },
                            onReactivar = { viewModel.reactivarCliente(cliente.codigo) }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }
        }
    }

    if (showDeleteDialog && clienteToDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Confirmar eliminación") },
            text = {
                Column {
                    Text("¿Está seguro de eliminar el cliente '${clienteToDelete?.nombre}'?")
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
                        clienteToDelete?.let { viewModel.eliminarCliente(it.codigo) }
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
fun ClienteItem(
    cliente: Cliente,
    viewModel: ClienteViewModel,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onInactivar: () -> Unit,
    onReactivar: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var nombreZona by remember { mutableStateOf("Cargando...") }
    var nombreTipo by remember { mutableStateOf("Cargando...") }
    var nombreDepartamento by remember { mutableStateOf("Cargando...") }

    LaunchedEffect(cliente) {
        scope.launch {
            nombreZona = viewModel.obtenerNombreZona(cliente.codigoZona)
            nombreTipo = viewModel.obtenerNombreTipoCliente(cliente.codigoTipoCliente)
            nombreDepartamento = viewModel.obtenerNombreDepartamento(cliente.codigoDepartamento)
        }
    }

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
                        text = cliente.nombre,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "RUC: ${cliente.ruc}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Tipo: $nombreTipo",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Zona: $nombreZona | Dpto: $nombreDepartamento",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                EstadoChip(estadoRegistro = cliente.estadoRegistro)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onEdit,
                    enabled = cliente.estadoRegistro != "*"
                ) {
                    Icon(Icons.Default.Edit, "Editar", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Editar")
                }

                if (cliente.estadoRegistro == "A") {
                    OutlinedButton(onClick = onInactivar) {
                        Text("Inactivar")
                    }
                } else if (cliente.estadoRegistro == "I") {
                    OutlinedButton(onClick = onReactivar) {
                        Text("Reactivar")
                    }
                }

                if (cliente.estadoRegistro != "*") {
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

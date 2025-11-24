package com.example.appclientes.ui.screens.departamento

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
import com.example.appclientes.data.entity.Departamento
import com.example.appclientes.ui.components.*
import com.example.appclientes.ui.viewmodel.DepartamentoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DepartamentoListScreen(
    viewModel: DepartamentoViewModel,
    onNavigateToForm: (Int?) -> Unit,
    onNavigateBack: () -> Unit
) {
    val departamentos by viewModel.departamentos.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }
    var departamentoToDelete by remember { mutableStateOf<Departamento?>(null) }

    var searchQuery by remember { mutableStateOf("") }
    var sortField by remember { mutableStateOf(SortField.NOMBRE) }
    var sortOrder by remember { mutableStateOf(SortOrder.ASCENDING) }
    var estadosSeleccionados by remember { mutableStateOf(setOf("A", "I")) }
    var showEstadisticas by remember { mutableStateOf(false) }

    val estadisticas = remember(departamentos) {
        Estadisticas(
            total = departamentos.size,
            activos = departamentos.count { it.estadoRegistro == "A" },
            inactivos = departamentos.count { it.estadoRegistro == "I" },
            eliminados = departamentos.count { it.estadoRegistro == "*" }
        )
    }

    val estadisticasPorEstado = remember(departamentos) {
        mapOf(
            "A" to departamentos.count { it.estadoRegistro == "A" },
            "I" to departamentos.count { it.estadoRegistro == "I" },
            "*" to departamentos.count { it.estadoRegistro == "*" }
        )
    }

    val filteredAndSortedDepartamentos = remember(departamentos, searchQuery, sortField, sortOrder, estadosSeleccionados) {
        departamentos
            .filter { departamento -> estadosSeleccionados.contains(departamento.estadoRegistro) }
            .filter { departamento ->
                searchQuery.isEmpty() ||
                        departamento.nombre.contains(searchQuery, ignoreCase = true) ||
                        departamento.codigo.toString().contains(searchQuery)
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
                title = { Text("Departamentos") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onNavigateToForm(null) }) {
                Icon(Icons.Default.Add, "Agregar Departamento")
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
                placeholder = "Buscar departamento..."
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
                text = "${filteredAndSortedDepartamentos.size} resultado(s)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredAndSortedDepartamentos) { departamento ->
                    DepartamentoItem(
                        departamento = departamento,
                        onEdit = { onNavigateToForm(departamento.codigo) },
                        onDelete = {
                            departamentoToDelete = departamento
                            showDeleteDialog = true
                        },
                        onInactivar = { viewModel.inactivarDepartamento(departamento.codigo) },
                        onReactivar = { viewModel.reactivarDepartamento(departamento.codigo) }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
    }

    if (showDeleteDialog && departamentoToDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Confirmar eliminación") },
            text = {
                Column {
                    Text("¿Está seguro de eliminar el departamento '${departamentoToDelete?.nombre}'?")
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
                        departamentoToDelete?.let { viewModel.eliminarDepartamento(it.codigo) }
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
fun DepartamentoItem(
    departamento: Departamento,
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
                        text = departamento.nombre,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Código: ${departamento.codigo}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                EstadoChip(estadoRegistro = departamento.estadoRegistro)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onEdit,
                    enabled = departamento.estadoRegistro != "*"
                ) {
                    Icon(Icons.Default.Edit, "Editar", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Editar")
                }

                if (departamento.estadoRegistro == "A") {
                    OutlinedButton(onClick = onInactivar) {
                        Text("Inactivar")
                    }
                } else if (departamento.estadoRegistro == "I") {
                    OutlinedButton(onClick = onReactivar) {
                        Text("Reactivar")
                    }
                }

                if (departamento.estadoRegistro != "*") {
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
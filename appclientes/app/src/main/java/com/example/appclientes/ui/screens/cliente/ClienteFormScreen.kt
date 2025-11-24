package com.example.appclientes.ui.screens.cliente

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appclientes.data.entity.Cliente
import com.example.appclientes.data.entity.Departamento
import com.example.appclientes.data.entity.TipoCliente
import com.example.appclientes.data.entity.Zona
import com.example.appclientes.ui.components.DialogoSeleccion
import com.example.appclientes.ui.viewmodel.ClienteViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClienteFormScreen(
    viewModel: ClienteViewModel,
    clienteId: Int?,
    onNavigateBack: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var ruc by remember { mutableStateOf("") }
    var zonaSeleccionada by remember { mutableStateOf<Zona?>(null) }
    var tipoSeleccionado by remember { mutableStateOf<TipoCliente?>(null) }
    var departamentoSeleccionado by remember { mutableStateOf<Departamento?>(null) }
    var isEdit by remember { mutableStateOf(false) }

    var showZonaDialog by remember { mutableStateOf(false) }
    var showTipoDialog by remember { mutableStateOf(false) }
    var showDepartamentoDialog by remember { mutableStateOf(false) }

    val zonasActivas by viewModel.zonasActivas.collectAsState()
    val tiposActivos by viewModel.tiposActivos.collectAsState()
    val departamentosActivos by viewModel.departamentosActivos.collectAsState()

    val scope = rememberCoroutineScope()

    LaunchedEffect(clienteId) {
        if (clienteId != null && clienteId > 0) {
            viewModel.cargarCliente(clienteId)
            isEdit = true
        } else {
            viewModel.limpiarClienteActual()
            isEdit = false
        }
    }

    val clienteActual by viewModel.clienteActual.collectAsState()

    LaunchedEffect(clienteActual) {
        clienteActual?.let { cliente ->
            nombre = cliente.nombre
            ruc = cliente.ruc
            scope.launch {
                zonaSeleccionada = zonasActivas.find { it.codigo == cliente.codigoZona }
                tipoSeleccionado = tiposActivos.find { it.codigo == cliente.codigoTipoCliente }
                departamentoSeleccionado = departamentosActivos.find { it.codigo == cliente.codigoDepartamento }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Editar Cliente" else "Nuevo Cliente") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre del Cliente") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = ruc,
                onValueChange = { ruc = it },
                label = { Text("RUC") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Selector de Zona
            OutlinedButton(
                onClick = { showZonaDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(zonaSeleccionada?.nombre ?: "Seleccionar Zona")
            }

            // Selector de Tipo de Cliente
            OutlinedButton(
                onClick = { showTipoDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(tipoSeleccionado?.nombre ?: "Seleccionar Tipo de Cliente")
            }

            // Selector de Departamento
            OutlinedButton(
                onClick = { showDepartamentoDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(departamentoSeleccionado?.nombre ?: "Seleccionar Departamento")
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onNavigateBack,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancelar")
                }

                Button(
                    onClick = {
                        if (zonaSeleccionada != null &&
                            tipoSeleccionado != null &&
                            departamentoSeleccionado != null) {
                            val cliente = if (isEdit && clienteActual != null) {
                                clienteActual!!.copy(
                                    nombre = nombre,
                                    ruc = ruc,
                                    codigoZona = zonaSeleccionada!!.codigo,
                                    codigoTipoCliente = tipoSeleccionado!!.codigo,
                                    codigoDepartamento = departamentoSeleccionado!!.codigo
                                )
                            } else {
                                Cliente(
                                    nombre = nombre,
                                    ruc = ruc,
                                    codigoZona = zonaSeleccionada!!.codigo,
                                    codigoTipoCliente = tipoSeleccionado!!.codigo,
                                    codigoDepartamento = departamentoSeleccionado!!.codigo
                                )
                            }
                            viewModel.guardarCliente(cliente)
                            onNavigateBack()
                        }
                    },
                    modifier = Modifier.weight(1f),
                    enabled = nombre.isNotBlank() &&
                            ruc.isNotBlank() &&
                            zonaSeleccionada != null &&
                            tipoSeleccionado != null &&
                            departamentoSeleccionado != null
                ) {
                    Text("Guardar")
                }
            }
        }
    }

    // Diálogos de selección
    DialogoSeleccion(
        titulo = "Seleccionar Zona",
        items = zonasActivas,
        mostrarDialog = showZonaDialog,
        onDismiss = { showZonaDialog = false },
        onSeleccionar = { zona ->
            zonaSeleccionada = zona
        },
        obtenerTexto = { it.nombre }
    )

    DialogoSeleccion(
        titulo = "Seleccionar Tipo de Cliente",
        items = tiposActivos,
        mostrarDialog = showTipoDialog,
        onDismiss = { showTipoDialog = false },
        onSeleccionar = { tipo ->
            tipoSeleccionado = tipo
        },
        obtenerTexto = { it.nombre }
    )

    DialogoSeleccion(
        titulo = "Seleccionar Departamento",
        items = departamentosActivos,
        mostrarDialog = showDepartamentoDialog,
        onDismiss = { showDepartamentoDialog = false },
        onSeleccionar = { departamento ->
            departamentoSeleccionado = departamento
        },
        obtenerTexto = { it.nombre }
    )
}
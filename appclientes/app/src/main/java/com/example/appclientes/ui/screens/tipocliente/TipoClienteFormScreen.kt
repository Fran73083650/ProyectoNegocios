package com.example.appclientes.ui.screens.tipocliente

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appclientes.data.entity.TipoCliente
import com.example.appclientes.ui.viewmodel.TipoClienteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TipoClienteFormScreen(
    viewModel: TipoClienteViewModel,
    tipoId: Int?,
    onNavigateBack: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var isEdit by remember { mutableStateOf(false) }

    LaunchedEffect(tipoId) {
        if (tipoId != null && tipoId > 0) {
            viewModel.cargarTipo(tipoId)
            isEdit = true
        } else {
            viewModel.limpiarTipoActual()
            isEdit = false
        }
    }

    val tipoActual by viewModel.tipoActual.collectAsState()

    LaunchedEffect(tipoActual) {
        tipoActual?.let { tipo ->
            nombre = tipo.nombre
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Editar Tipo de Cliente" else "Nuevo Tipo de Cliente") }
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
                label = { Text("Nombre del Tipo") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("Ej: Persona Jurídica") }
            )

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
                        val tipo = if (isEdit && tipoActual != null) {
                            tipoActual!!.copy(nombre = nombre)
                        } else {
                            TipoCliente(nombre = nombre)
                        }
                        viewModel.guardarTipo(tipo)
                        onNavigateBack()
                    },
                    modifier = Modifier.weight(1f),
                    enabled = nombre.isNotBlank()
                ) {
                    Text("Guardar")
                }
            }
        }
    }
}
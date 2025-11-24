package com.example.appclientes.ui.screens.departamento

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appclientes.data.entity.Departamento
import com.example.appclientes.ui.viewmodel.DepartamentoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DepartamentoFormScreen(
    viewModel: DepartamentoViewModel,
    departamentoId: Int?,
    onNavigateBack: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var isEdit by remember { mutableStateOf(false) }

    LaunchedEffect(departamentoId) {
        if (departamentoId != null && departamentoId > 0) {
            viewModel.cargarDepartamento(departamentoId)
            isEdit = true
        } else {
            viewModel.limpiarDepartamentoActual()
            isEdit = false
        }
    }

    val departamentoActual by viewModel.departamentoActual.collectAsState()

    LaunchedEffect(departamentoActual) {
        departamentoActual?.let { departamento ->
            nombre = departamento.nombre
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Editar Departamento" else "Nuevo Departamento") }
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
                label = { Text("Nombre del Departamento") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("Ej: Arequipa") }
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
                        val departamento = if (isEdit && departamentoActual != null) {
                            departamentoActual!!.copy(nombre = nombre)
                        } else {
                            Departamento(nombre = nombre)
                        }
                        viewModel.guardarDepartamento(departamento)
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
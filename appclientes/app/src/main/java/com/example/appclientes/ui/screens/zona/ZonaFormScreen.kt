package com.example.appclientes.ui.screens.zona

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appclientes.data.entity.Zona
import com.example.appclientes.ui.viewmodel.ZonaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZonaFormScreen(
    viewModel: ZonaViewModel,
    zonaId: Int?,
    onNavigateBack: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var isEdit by remember { mutableStateOf(false) }

    LaunchedEffect(zonaId) {
        if (zonaId != null && zonaId > 0) {
            viewModel.cargarZona(zonaId)
            isEdit = true
        } else {
            viewModel.limpiarZonaActual()
            isEdit = false
        }
    }

    val zonaActual by viewModel.zonaActual.collectAsState()

    LaunchedEffect(zonaActual) {
        zonaActual?.let { zona ->
            nombre = zona.nombre
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Editar Zona" else "Nueva Zona") }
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
                label = { Text("Nombre de Zona") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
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
                        val zona = if (isEdit && zonaActual != null) {
                            zonaActual!!.copy(nombre = nombre)
                        } else {
                            Zona(nombre = nombre)
                        }
                        viewModel.guardarZona(zona)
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
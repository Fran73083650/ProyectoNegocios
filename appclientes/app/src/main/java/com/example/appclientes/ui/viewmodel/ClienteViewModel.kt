package com.example.appclientes.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appclientes.data.entity.Cliente
import com.example.appclientes.data.entity.Departamento
import com.example.appclientes.data.entity.TipoCliente
import com.example.appclientes.data.entity.Zona
import com.example.appclientes.data.repository.ClienteRepository
import com.example.appclientes.data.repository.DepartamentoRepository
import com.example.appclientes.data.repository.TipoClienteRepository
import com.example.appclientes.data.repository.ZonaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ClienteViewModel(
    private val clienteRepository: ClienteRepository,
    private val zonaRepository: ZonaRepository,
    private val tipoClienteRepository: TipoClienteRepository,
    private val departamentoRepository: DepartamentoRepository
) : ViewModel() {

    val clientes: StateFlow<List<Cliente>> = clienteRepository.todosLosClientes.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val zonasActivas: StateFlow<List<Zona>> = zonaRepository.zonasActivas.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val tiposActivos: StateFlow<List<TipoCliente>> = tipoClienteRepository.tiposActivos.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val departamentosActivos: StateFlow<List<Departamento>> = departamentoRepository.departamentosActivos.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    private val _clienteActual = MutableStateFlow<Cliente?>(null)
    val clienteActual: StateFlow<Cliente?> = _clienteActual.asStateFlow()

    fun cargarCliente(id: Int) {
        viewModelScope.launch {
            _clienteActual.value = clienteRepository.obtenerPorId(id)
        }
    }

    fun guardarCliente(cliente: Cliente) {
        viewModelScope.launch {
            if (cliente.codigo == 0) {
                clienteRepository.insertar(cliente)
            } else {
                clienteRepository.actualizar(cliente)
            }
        }
    }

    fun inactivarCliente(id: Int) {
        viewModelScope.launch {
            clienteRepository.inactivar(id)
        }
    }

    fun reactivarCliente(id: Int) {
        viewModelScope.launch {
            clienteRepository.reactivar(id)
        }
    }

    fun eliminarCliente(id: Int) {
        viewModelScope.launch {
            clienteRepository.eliminar(id)
        }
    }

    fun limpiarClienteActual() {
        _clienteActual.value = null
    }

    // Métodos auxiliares para obtener nombres
    suspend fun obtenerNombreZona(id: Int): String {
        return zonaRepository.obtenerPorId(id)?.nombre ?: "Desconocido"
    }

    suspend fun obtenerNombreTipoCliente(id: Int): String {
        return tipoClienteRepository.obtenerPorId(id)?.nombre ?: "Desconocido"
    }

    suspend fun obtenerNombreDepartamento(id: Int): String {
        return departamentoRepository.obtenerPorId(id)?.nombre ?: "Desconocido"
    }
}
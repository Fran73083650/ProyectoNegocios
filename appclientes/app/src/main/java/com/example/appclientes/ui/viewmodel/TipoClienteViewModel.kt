package com.example.appclientes.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appclientes.data.entity.TipoCliente
import com.example.appclientes.data.repository.TipoClienteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TipoClienteViewModel(private val repository: TipoClienteRepository) : ViewModel() {

    val tiposCliente: StateFlow<List<TipoCliente>> = repository.todosLosTipos.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val tiposActivos: StateFlow<List<TipoCliente>> = repository.tiposActivos.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    private val _tipoActual = MutableStateFlow<TipoCliente?>(null)
    val tipoActual: StateFlow<TipoCliente?> = _tipoActual.asStateFlow()

    fun cargarTipo(id: Int) {
        viewModelScope.launch {
            _tipoActual.value = repository.obtenerPorId(id)
        }
    }

    fun guardarTipo(tipo: TipoCliente) {
        viewModelScope.launch {
            if (tipo.codigo == 0) {
                repository.insertar(tipo)
            } else {
                repository.actualizar(tipo)
            }
        }
    }

    fun inactivarTipo(id: Int) {
        viewModelScope.launch {
            repository.inactivar(id)
        }
    }

    fun reactivarTipo(id: Int) {
        viewModelScope.launch {
            repository.reactivar(id)
        }
    }

    fun eliminarTipo(id: Int) {
        viewModelScope.launch {
            repository.eliminar(id)
        }
    }

    fun limpiarTipoActual() {
        _tipoActual.value = null
    }
}
package com.example.appclientes.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appclientes.data.entity.Zona
import com.example.appclientes.data.repository.ZonaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ZonaViewModel(private val repository: ZonaRepository) : ViewModel() {

    val zonas: StateFlow<List<Zona>> = repository.todasLasZonas.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val zonasActivas: StateFlow<List<Zona>> = repository.zonasActivas.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    private val _zonaActual = MutableStateFlow<Zona?>(null)
    val zonaActual: StateFlow<Zona?> = _zonaActual.asStateFlow()

    fun cargarZona(id: Int) {
        viewModelScope.launch {
            _zonaActual.value = repository.obtenerPorId(id)
        }
    }

    fun guardarZona(zona: Zona) {
        viewModelScope.launch {
            if (zona.codigo == 0) {
                repository.insertar(zona)
            } else {
                repository.actualizar(zona)
            }
        }
    }

    fun inactivarZona(id: Int) {
        viewModelScope.launch {
            repository.inactivar(id)
        }
    }

    fun reactivarZona(id: Int) {
        viewModelScope.launch {
            repository.reactivar(id)
        }
    }

    fun eliminarZona(id: Int) {
        viewModelScope.launch {
            repository.eliminar(id)
        }
    }

    fun limpiarZonaActual() {
        _zonaActual.value = null
    }
}
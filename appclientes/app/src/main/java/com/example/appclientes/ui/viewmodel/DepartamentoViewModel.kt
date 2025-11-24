package com.example.appclientes.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appclientes.data.entity.Departamento
import com.example.appclientes.data.repository.DepartamentoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DepartamentoViewModel(private val repository: DepartamentoRepository) : ViewModel() {

    val departamentos: StateFlow<List<Departamento>> = repository.todosLosDepartamentos.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val departamentosActivos: StateFlow<List<Departamento>> = repository.departamentosActivos.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    private val _departamentoActual = MutableStateFlow<Departamento?>(null)
    val departamentoActual: StateFlow<Departamento?> = _departamentoActual.asStateFlow()

    fun cargarDepartamento(id: Int) {
        viewModelScope.launch {
            _departamentoActual.value = repository.obtenerPorId(id)
        }
    }

    fun guardarDepartamento(departamento: Departamento) {
        viewModelScope.launch {
            if (departamento.codigo == 0) {
                repository.insertar(departamento)
            } else {
                repository.actualizar(departamento)
            }
        }
    }

    fun inactivarDepartamento(id: Int) {
        viewModelScope.launch {
            repository.inactivar(id)
        }
    }

    fun reactivarDepartamento(id: Int) {
        viewModelScope.launch {
            repository.reactivar(id)
        }
    }

    fun eliminarDepartamento(id: Int) {
        viewModelScope.launch {
            repository.eliminar(id)
        }
    }

    fun limpiarDepartamentoActual() {
        _departamentoActual.value = null
    }
}
package com.example.appclientes.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.appclientes.data.repository.ClienteRepository
import com.example.appclientes.data.repository.DepartamentoRepository
import com.example.appclientes.data.repository.TipoClienteRepository
import com.example.appclientes.data.repository.ZonaRepository

class ZonaViewModelFactory(
    private val repository: ZonaRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ZonaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ZonaViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class TipoClienteViewModelFactory(
    private val repository: TipoClienteRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TipoClienteViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TipoClienteViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class DepartamentoViewModelFactory(
    private val repository: DepartamentoRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DepartamentoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DepartamentoViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class ClienteViewModelFactory(
    private val clienteRepository: ClienteRepository,
    private val zonaRepository: ZonaRepository,
    private val tipoClienteRepository: TipoClienteRepository,
    private val departamentoRepository: DepartamentoRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ClienteViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ClienteViewModel(
                clienteRepository,
                zonaRepository,
                tipoClienteRepository,
                departamentoRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
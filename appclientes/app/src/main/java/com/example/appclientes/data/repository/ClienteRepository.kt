package com.example.appclientes.data.repository

import com.example.appclientes.data.dao.ClienteDao
import com.example.appclientes.data.entity.Cliente
import kotlinx.coroutines.flow.Flow

class ClienteRepository(private val clienteDao: ClienteDao) {

    val todosLosClientes: Flow<List<Cliente>> = clienteDao.getAll()
    val clientesActivos: Flow<List<Cliente>> = clienteDao.getSoloActivos()

    suspend fun insertar(cliente: Cliente) {
        clienteDao.insert(cliente.copy(estadoRegistro = "A"))
    }

    suspend fun actualizar(cliente: Cliente) {
        clienteDao.update(cliente)
    }

    suspend fun inactivar(id: Int) {
        clienteDao.updateEstado(id, "I")
    }

    suspend fun reactivar(id: Int) {
        clienteDao.updateEstado(id, "A")
    }

    suspend fun eliminar(id: Int) {
        clienteDao.updateEstado(id, "*")
    }

    suspend fun obtenerPorId(id: Int): Cliente? {
        return clienteDao.getById(id)
    }

    fun buscar(query: String): Flow<List<Cliente>> {
        return clienteDao.buscar(query)
    }
}
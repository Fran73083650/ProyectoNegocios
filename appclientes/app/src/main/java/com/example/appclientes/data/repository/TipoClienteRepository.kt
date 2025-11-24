package com.example.appclientes.data.repository

import com.example.appclientes.data.dao.TipoClienteDao
import com.example.appclientes.data.entity.TipoCliente
import kotlinx.coroutines.flow.Flow

class TipoClienteRepository(private val tipoClienteDao: TipoClienteDao) {

    val todosLosTipos: Flow<List<TipoCliente>> = tipoClienteDao.getAll()
    val tiposActivos: Flow<List<TipoCliente>> = tipoClienteDao.getSoloActivos()

    suspend fun insertar(tipoCliente: TipoCliente) {
        tipoClienteDao.insert(tipoCliente.copy(estadoRegistro = "A"))
    }

    suspend fun actualizar(tipoCliente: TipoCliente) {
        tipoClienteDao.update(tipoCliente)
    }

    suspend fun inactivar(id: Int) {
        tipoClienteDao.updateEstado(id, "I")
    }

    suspend fun reactivar(id: Int) {
        tipoClienteDao.updateEstado(id, "A")
    }

    suspend fun eliminar(id: Int) {
        tipoClienteDao.updateEstado(id, "*")
    }

    suspend fun obtenerPorId(id: Int): TipoCliente? {
        return tipoClienteDao.getById(id)
    }

    fun buscar(query: String): Flow<List<TipoCliente>> {
        return tipoClienteDao.buscar(query)
    }
}
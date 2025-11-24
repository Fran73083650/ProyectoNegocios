package com.example.appclientes.data.repository

import com.example.appclientes.data.dao.ZonaDao
import com.example.appclientes.data.entity.Zona
import kotlinx.coroutines.flow.Flow

class ZonaRepository(private val zonaDao: ZonaDao) {

    val todasLasZonas: Flow<List<Zona>> = zonaDao.getAll()
    val zonasActivas: Flow<List<Zona>> = zonaDao.getSoloActivos()

    suspend fun insertar(zona: Zona) {
        zonaDao.insert(zona.copy(estadoRegistro = "A"))
    }

    suspend fun actualizar(zona: Zona) {
        zonaDao.update(zona)
    }

    suspend fun inactivar(id: Int) {
        zonaDao.updateEstado(id, "I")
    }

    suspend fun reactivar(id: Int) {
        zonaDao.updateEstado(id, "A")
    }

    suspend fun eliminar(id: Int) {
        zonaDao.updateEstado(id, "*")
    }

    suspend fun obtenerPorId(id: Int): Zona? {
        return zonaDao.getById(id)
    }

    fun buscar(query: String): Flow<List<Zona>> {
        return zonaDao.buscar(query)
    }
}
package com.example.appclientes.data.repository

import com.example.appclientes.data.dao.DepartamentoDao
import com.example.appclientes.data.entity.Departamento
import kotlinx.coroutines.flow.Flow

class DepartamentoRepository(private val departamentoDao: DepartamentoDao) {

    val todosLosDepartamentos: Flow<List<Departamento>> = departamentoDao.getAll()
    val departamentosActivos: Flow<List<Departamento>> = departamentoDao.getSoloActivos()

    suspend fun insertar(departamento: Departamento) {
        departamentoDao.insert(departamento.copy(estadoRegistro = "A"))
    }

    suspend fun actualizar(departamento: Departamento) {
        departamentoDao.update(departamento)
    }

    suspend fun inactivar(id: Int) {
        departamentoDao.updateEstado(id, "I")
    }

    suspend fun reactivar(id: Int) {
        departamentoDao.updateEstado(id, "A")
    }

    suspend fun eliminar(id: Int) {
        departamentoDao.updateEstado(id, "*")
    }

    suspend fun obtenerPorId(id: Int): Departamento? {
        return departamentoDao.getById(id)
    }

    fun buscar(query: String): Flow<List<Departamento>> {
        return departamentoDao.buscar(query)
    }
}
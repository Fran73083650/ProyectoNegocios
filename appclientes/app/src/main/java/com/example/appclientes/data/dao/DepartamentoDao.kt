package com.example.appclientes.data.dao

import androidx.room.*
import com.example.appclientes.data.entity.Departamento
import kotlinx.coroutines.flow.Flow

@Dao
interface DepartamentoDao {
    @Query("SELECT * FROM departamentos WHERE estadoRegistro != '*' ORDER BY nombre ASC")
    fun getAll(): Flow<List<Departamento>>

    @Query("SELECT * FROM departamentos WHERE estadoRegistro = 'A' ORDER BY nombre ASC")
    fun getSoloActivos(): Flow<List<Departamento>>

    @Query("SELECT * FROM departamentos WHERE codigo = :id")
    suspend fun getById(id: Int): Departamento?

    @Insert
    suspend fun insert(departamento: Departamento)

    @Update
    suspend fun update(departamento: Departamento)

    @Query("UPDATE departamentos SET estadoRegistro = :estado WHERE codigo = :id")
    suspend fun updateEstado(id: Int, estado: String)

    @Query("SELECT * FROM departamentos WHERE nombre LIKE '%' || :query || '%' AND estadoRegistro != '*'")
    fun buscar(query: String): Flow<List<Departamento>>
}
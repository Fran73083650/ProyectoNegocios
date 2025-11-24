package com.example.appclientes.data.dao

import androidx.room.*
import com.example.appclientes.data.entity.Cliente
import kotlinx.coroutines.flow.Flow

@Dao
interface ClienteDao {
    @Query("SELECT * FROM clientes WHERE estadoRegistro != '*' ORDER BY nombre ASC")
    fun getAll(): Flow<List<Cliente>>

    @Query("SELECT * FROM clientes WHERE estadoRegistro = 'A' ORDER BY nombre ASC")
    fun getSoloActivos(): Flow<List<Cliente>>

    @Query("SELECT * FROM clientes WHERE codigo = :id")
    suspend fun getById(id: Int): Cliente?

    @Insert
    suspend fun insert(cliente: Cliente)

    @Update
    suspend fun update(cliente: Cliente)

    @Query("UPDATE clientes SET estadoRegistro = :estado WHERE codigo = :id")
    suspend fun updateEstado(id: Int, estado: String)

    @Query("SELECT * FROM clientes WHERE nombre LIKE '%' || :query || '%' AND estadoRegistro != '*'")
    fun buscar(query: String): Flow<List<Cliente>>
}
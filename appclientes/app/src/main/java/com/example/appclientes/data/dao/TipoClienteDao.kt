package com.example.appclientes.data.dao

import androidx.room.*
import com.example.appclientes.data.entity.TipoCliente
import kotlinx.coroutines.flow.Flow

@Dao
interface TipoClienteDao {
    @Query("SELECT * FROM tipos_cliente WHERE estadoRegistro != '*' ORDER BY nombre ASC")
    fun getAll(): Flow<List<TipoCliente>>

    @Query("SELECT * FROM tipos_cliente WHERE estadoRegistro = 'A' ORDER BY nombre ASC")
    fun getSoloActivos(): Flow<List<TipoCliente>>

    @Query("SELECT * FROM tipos_cliente WHERE codigo = :id")
    suspend fun getById(id: Int): TipoCliente?

    @Insert
    suspend fun insert(tipoCliente: TipoCliente)

    @Update
    suspend fun update(tipoCliente: TipoCliente)

    @Query("UPDATE tipos_cliente SET estadoRegistro = :estado WHERE codigo = :id")
    suspend fun updateEstado(id: Int, estado: String)

    @Query("SELECT * FROM tipos_cliente WHERE nombre LIKE '%' || :query || '%' AND estadoRegistro != '*'")
    fun buscar(query: String): Flow<List<TipoCliente>>
}
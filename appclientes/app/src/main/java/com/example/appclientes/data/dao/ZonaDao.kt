package com.example.appclientes.data.dao

import androidx.room.*
import com.example.appclientes.data.entity.Zona
import kotlinx.coroutines.flow.Flow

@Dao
interface ZonaDao {
    @Query("SELECT * FROM zonas WHERE estadoRegistro != '*' ORDER BY nombre ASC")
    fun getAll(): Flow<List<Zona>>

    @Query("SELECT * FROM zonas WHERE estadoRegistro = 'A' ORDER BY nombre ASC")
    fun getSoloActivos(): Flow<List<Zona>>

    @Query("SELECT * FROM zonas WHERE codigo = :id")
    suspend fun getById(id: Int): Zona?

    @Insert
    suspend fun insert(zona: Zona)

    @Update
    suspend fun update(zona: Zona)

    @Query("UPDATE zonas SET estadoRegistro = :estado WHERE codigo = :id")
    suspend fun updateEstado(id: Int, estado: String)

    @Query("SELECT * FROM zonas WHERE nombre LIKE '%' || :query || '%' AND estadoRegistro != '*'")
    fun buscar(query: String): Flow<List<Zona>>
}
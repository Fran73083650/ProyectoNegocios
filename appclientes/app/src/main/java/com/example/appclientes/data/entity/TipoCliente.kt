package com.example.appclientes.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tipos_cliente")
data class TipoCliente(
    @PrimaryKey(autoGenerate = true)
    val codigo: Int = 0,
    val nombre: String,
    val estadoRegistro: String = "A"
)
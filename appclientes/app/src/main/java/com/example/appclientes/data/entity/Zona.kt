package com.example.appclientes.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "zonas")
data class Zona(
    @PrimaryKey(autoGenerate = true)
    val codigo: Int = 0,
    val nombre: String,
    val estadoRegistro: String = "A" // A=Activo, I=Inactivo, *=Eliminado
)
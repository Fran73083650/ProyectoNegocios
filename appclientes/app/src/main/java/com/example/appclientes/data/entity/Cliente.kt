package com.example.appclientes.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "clientes",
    foreignKeys = [
        ForeignKey(
            entity = Zona::class,
            parentColumns = ["codigo"],
            childColumns = ["codigoZona"]
        ),
        ForeignKey(
            entity = TipoCliente::class,
            parentColumns = ["codigo"],
            childColumns = ["codigoTipoCliente"]
        ),
        ForeignKey(
            entity = Departamento::class,
            parentColumns = ["codigo"],
            childColumns = ["codigoDepartamento"]
        )
    ]
)
data class Cliente(
    @PrimaryKey(autoGenerate = true)
    val codigo: Int = 0,
    val nombre: String,
    val ruc: String,
    val codigoZona: Int,
    val codigoTipoCliente: Int,
    val codigoDepartamento: Int,
    val estadoRegistro: String = "A"
)
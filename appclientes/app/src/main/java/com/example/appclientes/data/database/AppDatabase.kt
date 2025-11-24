package com.example.appclientes.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.appclientes.data.dao.*
import com.example.appclientes.data.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        Cliente::class,
        TipoCliente::class,
        Departamento::class,
        Zona::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun clienteDao(): ClienteDao
    abstract fun tipoClienteDao(): TipoClienteDao
    abstract fun departamentoDao(): DepartamentoDao
    abstract fun zonaDao(): ZonaDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "clientes_database"
                )
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateDatabase(database)
                    }
                }
            }
        }

        private suspend fun populateDatabase(database: AppDatabase) {
            // Datos iniciales para Zonas
            val zonaDao = database.zonaDao()
            zonaDao.insert(Zona(nombre = "Norte", estadoRegistro = "A"))
            zonaDao.insert(Zona(nombre = "NorOriente", estadoRegistro = "A"))
            zonaDao.insert(Zona(nombre = "Centro", estadoRegistro = "A"))
            zonaDao.insert(Zona(nombre = "Sur", estadoRegistro = "A"))

            // Datos iniciales para Tipos de Cliente
            val tipoClienteDao = database.tipoClienteDao()
            tipoClienteDao.insert(TipoCliente(nombre = "Persona Jurídica", estadoRegistro = "A"))
            tipoClienteDao.insert(TipoCliente(nombre = "Persona Natural", estadoRegistro = "A"))
            tipoClienteDao.insert(TipoCliente(nombre = "Empleados", estadoRegistro = "A"))

            // Datos iniciales para Departamentos
            val departamentoDao = database.departamentoDao()
            departamentoDao.insert(Departamento(nombre = "Tacna", estadoRegistro = "A"))
            departamentoDao.insert(Departamento(nombre = "Arequipa", estadoRegistro = "A"))
            departamentoDao.insert(Departamento(nombre = "Lima", estadoRegistro = "A"))
            departamentoDao.insert(Departamento(nombre = "Cusco", estadoRegistro = "A"))
        }
    }
}
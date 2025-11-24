package com.example.appclientes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.appclientes.data.database.AppDatabase
import com.example.appclientes.data.repository.ClienteRepository
import com.example.appclientes.data.repository.DepartamentoRepository
import com.example.appclientes.data.repository.TipoClienteRepository
import com.example.appclientes.data.repository.ZonaRepository
import com.example.appclientes.navigation.NavGraph
import com.example.appclientes.ui.theme.AppclientesTheme
import com.example.appclientes.ui.viewmodel.ClienteViewModel
import com.example.appclientes.ui.viewmodel.ClienteViewModelFactory
import com.example.appclientes.ui.viewmodel.DepartamentoViewModel
import com.example.appclientes.ui.viewmodel.DepartamentoViewModelFactory
import com.example.appclientes.ui.viewmodel.TipoClienteViewModel
import com.example.appclientes.ui.viewmodel.TipoClienteViewModelFactory
import com.example.appclientes.ui.viewmodel.ZonaViewModel
import com.example.appclientes.ui.viewmodel.ZonaViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Inicializar base de datos
        val database = AppDatabase.getDatabase(applicationContext)

        // Inicializar repositorios
        val zonaRepository = ZonaRepository(database.zonaDao())
        val tipoClienteRepository = TipoClienteRepository(database.tipoClienteDao())
        val departamentoRepository = DepartamentoRepository(database.departamentoDao())
        val clienteRepository = ClienteRepository(database.clienteDao())

        setContent {
            AppclientesTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    // Crear ViewModels
                    val zonaViewModel: ZonaViewModel = viewModel(
                        factory = ZonaViewModelFactory(zonaRepository)
                    )

                    val tipoClienteViewModel: TipoClienteViewModel = viewModel(
                        factory = TipoClienteViewModelFactory(tipoClienteRepository)
                    )

                    val departamentoViewModel: DepartamentoViewModel = viewModel(
                        factory = DepartamentoViewModelFactory(departamentoRepository)
                    )

                    val clienteViewModel: ClienteViewModel = viewModel(
                        factory = ClienteViewModelFactory(
                            clienteRepository,
                            zonaRepository,
                            tipoClienteRepository,
                            departamentoRepository
                        )
                    )

                    NavGraph(
                        navController = navController,
                        clienteViewModel = clienteViewModel,
                        zonaViewModel = zonaViewModel,
                        tipoClienteViewModel = tipoClienteViewModel,
                        departamentoViewModel = departamentoViewModel
                    )
                }
            }
        }
    }
}
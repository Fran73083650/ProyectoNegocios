package com.example.appclientes.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.appclientes.ui.screens.cliente.ClienteFormScreen
import com.example.appclientes.ui.screens.cliente.ClienteListScreen
import com.example.appclientes.ui.screens.departamento.DepartamentoFormScreen
import com.example.appclientes.ui.screens.departamento.DepartamentoListScreen
import com.example.appclientes.ui.screens.home.HomeScreen
import com.example.appclientes.ui.screens.splash.SplashScreen
import com.example.appclientes.ui.screens.tipocliente.TipoClienteFormScreen
import com.example.appclientes.ui.screens.tipocliente.TipoClienteListScreen
import com.example.appclientes.ui.screens.zona.ZonaFormScreen
import com.example.appclientes.ui.screens.zona.ZonaListScreen
import com.example.appclientes.ui.viewmodel.ClienteViewModel
import com.example.appclientes.ui.viewmodel.DepartamentoViewModel
import com.example.appclientes.ui.viewmodel.TipoClienteViewModel
import com.example.appclientes.ui.viewmodel.ZonaViewModel

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Home : Screen("home")
    object ClienteList : Screen("clientes")
    object ClienteForm : Screen("cliente_form/{clienteId}") {
        fun createRoute(clienteId: Int?) = "cliente_form/${clienteId ?: "nuevo"}"
    }
    object ZonaList : Screen("zonas")
    object ZonaForm : Screen("zona_form/{zonaId}") {
        fun createRoute(zonaId: Int?) = "zona_form/${zonaId ?: "nuevo"}"
    }
    object TipoClienteList : Screen("tipos_cliente")
    object TipoClienteForm : Screen("tipo_cliente_form/{tipoId}") {
        fun createRoute(tipoId: Int?) = "tipo_cliente_form/${tipoId ?: "nuevo"}"
    }
    object DepartamentoList : Screen("departamentos")
    object DepartamentoForm : Screen("departamento_form/{departamentoId}") {
        fun createRoute(departamentoId: Int?) = "departamento_form/${departamentoId ?: "nuevo"}"
    }
}

@Composable
fun NavGraph(
    navController: NavHostController,
    clienteViewModel: ClienteViewModel,
    zonaViewModel: ZonaViewModel,
    tipoClienteViewModel: TipoClienteViewModel,
    departamentoViewModel: DepartamentoViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        // Splash Screen
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // Home Screen
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToClientes = {
                    navController.navigate(Screen.ClienteList.route)
                },
                onNavigateToZonas = {
                    navController.navigate(Screen.ZonaList.route)
                },
                onNavigateToTipos = {
                    navController.navigate(Screen.TipoClienteList.route)
                },
                onNavigateToDepartamentos = {
                    navController.navigate(Screen.DepartamentoList.route)
                }
            )
        }

        // Rutas de Clientes
        composable(Screen.ClienteList.route) {
            ClienteListScreen(
                viewModel = clienteViewModel,
                onNavigateToForm = { clienteId ->
                    navController.navigate(Screen.ClienteForm.createRoute(clienteId))
                },
                onNavigateToZonas = {
                    navController.navigate(Screen.ZonaList.route)
                },
                onNavigateToTipos = {
                    navController.navigate(Screen.TipoClienteList.route)
                },
                onNavigateToDepartamentos = {
                    navController.navigate(Screen.DepartamentoList.route)
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.ClienteForm.route,
            arguments = listOf(
                navArgument("clienteId") {
                    type = NavType.StringType
                    nullable = true
                }
            )
        ) { backStackEntry ->
            val clienteIdString = backStackEntry.arguments?.getString("clienteId")
            val clienteId = if (clienteIdString == "nuevo") null else clienteIdString?.toIntOrNull()

            ClienteFormScreen(
                viewModel = clienteViewModel,
                clienteId = clienteId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Rutas de Zonas
        composable(Screen.ZonaList.route) {
            ZonaListScreen(
                viewModel = zonaViewModel,
                onNavigateToForm = { zonaId ->
                    navController.navigate(Screen.ZonaForm.createRoute(zonaId))
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.ZonaForm.route,
            arguments = listOf(
                navArgument("zonaId") {
                    type = NavType.StringType
                    nullable = true
                }
            )
        ) { backStackEntry ->
            val zonaIdString = backStackEntry.arguments?.getString("zonaId")
            val zonaId = if (zonaIdString == "nuevo") null else zonaIdString?.toIntOrNull()

            ZonaFormScreen(
                viewModel = zonaViewModel,
                zonaId = zonaId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Rutas de Tipos de Cliente
        composable(Screen.TipoClienteList.route) {
            TipoClienteListScreen(
                viewModel = tipoClienteViewModel,
                onNavigateToForm = { tipoId ->
                    navController.navigate(Screen.TipoClienteForm.createRoute(tipoId))
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.TipoClienteForm.route,
            arguments = listOf(
                navArgument("tipoId") {
                    type = NavType.StringType
                    nullable = true
                }
            )
        ) { backStackEntry ->
            val tipoIdString = backStackEntry.arguments?.getString("tipoId")
            val tipoId = if (tipoIdString == "nuevo") null else tipoIdString?.toIntOrNull()

            TipoClienteFormScreen(
                viewModel = tipoClienteViewModel,
                tipoId = tipoId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Rutas de Departamentos
        composable(Screen.DepartamentoList.route) {
            DepartamentoListScreen(
                viewModel = departamentoViewModel,
                onNavigateToForm = { departamentoId ->
                    navController.navigate(Screen.DepartamentoForm.createRoute(departamentoId))
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.DepartamentoForm.route,
            arguments = listOf(
                navArgument("departamentoId") {
                    type = NavType.StringType
                    nullable = true
                }
            )
        ) { backStackEntry ->
            val departamentoIdString = backStackEntry.arguments?.getString("departamentoId")
            val departamentoId = if (departamentoIdString == "nuevo") null else departamentoIdString?.toIntOrNull()

            DepartamentoFormScreen(
                viewModel = departamentoViewModel,
                departamentoId = departamentoId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
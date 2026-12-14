package com.latiendita.ui.screen

// Une el catálogo y el pedido con rutas

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.latiendita.ui.viewmodel.TiendaViewModel

@Composable
fun Navegacion(irARegistro: () -> Unit) {
    val navController = rememberNavController()
    val viewModel: TiendaViewModel = viewModel() // la misma instancia de MainActivity
    val rutaActual = navController.currentBackStackEntryAsState().value?.destination?.route

    fun ir(ruta: String) {
        viewModel.limpiarMensaje()
        navController.navigate(ruta) { launchSingleTop = true }
    }

    fun volver() {
        viewModel.limpiarMensaje()
        navController.popBackStack()
    }

    Scaffold(
        topBar = {
            BarraSuperior(
                rutaActual = rutaActual,
                clienteRegistrado = viewModel.cliente != null,
                irARegistro = {
                    viewModel.limpiarMensaje()
                    irARegistro()
                },
                irACatalogo = { ir("catalogo") },
                irAPedido = { ir("pedido") }
            )
        }
    ) { padding ->
        NavHost(
            navController,
            startDestination = "catalogo",
            modifier = Modifier.padding(padding),
            enterTransition = { fadeIn(animationSpec = tween(500)) },
            exitTransition = { fadeOut(animationSpec = tween(800)) },
            popEnterTransition = { fadeIn(animationSpec = tween(500)) },
            popExitTransition = { fadeOut(animationSpec = tween(800)) }
        ) {
            composable("catalogo") {
                CatalogoScreen(viewModel, irAPedido = { ir("pedido") })
            }
            composable("pedido") {
                PedidoScreen(viewModel, volver = { volver() })
            }
        }
    }
}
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

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

@Composable
fun Navegacion(
    irARegistro: () -> Unit,
    notificarCompra: () -> Unit,
    notificarCambioDatos: () -> Unit
){
    val navController = rememberNavController()
    val viewModel: TiendaViewModel = viewModel() // la misma instancia de MainActivity
    val rutaActual = navController.currentBackStackEntryAsState().value?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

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
                irALogin = { ir("login") },
                irARegistro = {
                    viewModel.limpiarMensaje()
                    irARegistro()
                },
                irARecuperar = { ir("recuperar") },
                irACatalogo = { ir("catalogo") },
                irAPedido = { ir("pedido") },
                irAUsuario = { ir("usuario") }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        NavHost(
            navController,
            startDestination = "login",
            modifier = Modifier.padding(padding),
            enterTransition = { fadeIn(animationSpec = tween(500)) },
            exitTransition = { fadeOut(animationSpec = tween(800)) },
            popEnterTransition = { fadeIn(animationSpec = tween(500)) },
            popExitTransition = { fadeOut(animationSpec = tween(800)) }
        ) {
            composable("login") {
                LoginScreen(
                    viewModel = viewModel,
                    irACatalogo = {
                        viewModel.limpiarMensaje()
                        navController.navigate("catalogo") {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    irARegistro = {
                        viewModel.limpiarMensaje()
                        irARegistro()
                    },
                    irARecuperar = { ir("recuperar") }
                )
            }
            composable("catalogo") {
                CatalogoScreen(viewModel, irAPedido = { ir("pedido") })
            }
            composable("pedido") {
                PedidoScreen(
                    viewModel,
                    volver = { volver() },
                    pedidoConfirmado = notificarCompra
                )
            }
            composable("recuperar") {
                RecuperarClaveScreen(viewModel, volver = { volver() })
            }
            composable("usuario") {
                UsuarioScreen(
                    viewModel = viewModel,
                    mostrarMensaje = { texto ->
                        scope.launch {
                            snackbarHostState.showSnackbar(texto, duration = SnackbarDuration.Short)
                        }
                    },
                    irACatalogo = {
                        viewModel.limpiarMensaje()
                        navController.navigate("catalogo") {
                            popUpTo("catalogo") { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                    datosModificados = notificarCambioDatos
                )
            }
        }
    }
}
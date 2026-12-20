package com.latiendita.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraSuperior(
    rutaActual: String?,
    clienteRegistrado: Boolean,
    irALogin: () -> Unit,
    irARegistro: () -> Unit,
    irARecuperar: () -> Unit,
    irACatalogo: () -> Unit,
    irAPedido: () -> Unit,
    irAUsuario: () -> Unit
) {
    // Estado del menú: true = abierto, false = cerrado
    var expandido by remember { mutableStateOf(false) }

    TopAppBar(
        title = { Text("La Tiendita") },
        actions = {

            // El Box agrupa el botón y el menú: así el menú se ancla al botón
            Box {
                IconButton(onClick = { expandido = true }) {
                    Icon(Icons.Default.Menu, contentDescription = "Abrir menú")
                }

                DropdownMenu(
                    expanded = expandido,
                    onDismissRequest = { expandido = false } // al tocar fuera se cierra
                ) {
                    DropdownMenuItem(
                        text = { Text("Login") },
                        enabled = !clienteRegistrado && rutaActual != "login",
                        onClick = { expandido = false; irALogin() }
                    )
                    DropdownMenuItem(
                        text = { Text("Registro") },
                        onClick = { expandido = false; irARegistro() }
                    )
                    DropdownMenuItem(
                        text = { Text("Recuperar contraseña") },
                        enabled = rutaActual != "recuperar",
                        onClick = { expandido = false; irARecuperar() }
                    )
                    DropdownMenuItem(
                        text = { Text("Productos") },
                        enabled = clienteRegistrado && rutaActual != "catalogo",
                        onClick = { expandido = false; irACatalogo() }
                    )
                    DropdownMenuItem(
                        text = { Text("Pedido") },
                        enabled = clienteRegistrado && rutaActual != "pedido",
                        onClick = { expandido = false; irAPedido() }
                    )
                    DropdownMenuItem(
                        text = { Text("Datos usuario") },
                        enabled = clienteRegistrado && rutaActual != "usuario",
                        onClick = { expandido = false; irAUsuario() }
                    )
                }
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun BarraSuperiorPreview() {
    BarraSuperior("catalogo", true, {}, {}, {}, {}, {}, {})
}
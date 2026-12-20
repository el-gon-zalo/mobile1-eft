package com.latiendita.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.latiendita.ui.viewmodel.TiendaViewModel
import com.latiendita.utils.comoPesos

// PANTALLA 3: datos del cliente y detalle del pedido
@Composable
fun PedidoScreen(
    viewModel: TiendaViewModel,
    volver: () -> Unit, // función que regresa al catálogo
    pedidoConfirmado: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Sus datos", fontSize = 26.sp)
        // La clave no se muestra
        viewModel.cliente?.let {
            Text("Nombre completo: ${it.nombre} ${it.apellido}")
            Text("RUT: ${it.rut}")
            Text("Correo: ${it.correo}")
            Text("Teléfono: ${it.telefono}")
        }

        Text("Detalle de su compra", fontSize = 22.sp)
        if (viewModel.itemsPedido.isEmpty()) {
            Text("Ningún pedido registrado.")
        } else {
            viewModel.itemsPedido.forEachIndexed { i, p ->
                Text("${i + 1}. ${p.nombre} - ${p.precio.comoPesos()}" + if (p.promocion != null) " (promo)" else "")
            }
            // Descuentos aplicados
            viewModel.detalle.descuentos.forEach { Text(it) }
            Text("Total a pagar: ${viewModel.detalle.total.comoPesos()}", fontSize = 18.sp)
        }

        Button(
            onClick = { if (viewModel.finalizarPedido()) pedidoConfirmado() },
            enabled = viewModel.itemsPedido.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Finalizar compra") }

        // Muestra el mensaje del ViewModel
        Text(viewModel.mensaje)

        TextButton(onClick = volver) { Text("Volver al catálogo") }
    }
}

@Preview(showBackground = true)
@Composable
fun PedidoScreenPreview() {
    PedidoScreen(TiendaViewModel(), {}, {})
}
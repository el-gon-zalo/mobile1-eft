package com.latiendita.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField // NUEVO
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key // NUEVO
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.latiendita.ui.viewmodel.TiendaViewModel
import com.latiendita.utils.comoPesos
import kotlinx.coroutines.delay

// PANTALLA 2: catálogo de productos
@Composable
fun CatalogoScreen(
    viewModel: TiendaViewModel,
    irAPedido: () -> Unit // función que lleva al detalle del pedido
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Catálogo",
            modifier = Modifier.fillMaxWidth(),
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        viewModel.cliente?.let { Text("Bienvenido/a, ${it.nombre} ${it.apellido}") }
        Text("15% de descuento durante todo Noviembre. 10% extra si lleva 3 o más productos.")

        // NUEVO: buscador por nombre o categoría
        OutlinedTextField(
            value = viewModel.busqueda,
            onValueChange = viewModel::onBusquedaChange,
            label = { Text("Buscar producto o categoría") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // NUEVO: aviso cuando el filtro no encuentra nada
        if (viewModel.productos.isEmpty()) {
            Text("No hay productos que coincidan con \"${viewModel.busqueda}\"")
        }

        // Tarjetas
        viewModel.productos.forEachIndexed { posicion, producto ->

            // CAMBIO: key hace que cada producto conserve su propio estado al filtrar
            key(producto.indice) {

                var visible by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    delay(500L * posicion) // la 1ª sale de inmediato, la 2ª a los 0,5 s...
                    visible = true
                }

                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(animationSpec = tween(500))
                ) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(producto.nombre, fontSize = 18.sp)
                            Text("Precio: ${producto.precio.comoPesos()} · ${producto.categoria}")
                            Text("Stock: ${producto.stock} · ${producto.estado}")
                            producto.promocion?.let { Text("¡PROMO! $it") }
                            Button(
                                // CAMBIO: índice real del catálogo, no la posición en la lista filtrada
                                onClick = { viewModel.agregarProducto(producto.indice) },
                                // se desactiva mientras espera o si no queda stock
                                enabled = !viewModel.cargando && producto.stock > 0
                            ) { Text("Agregar") }
                        }
                    }
                }
            }
        }

        if (viewModel.cargando) {
            CircularProgressIndicator()
        } else {
            Text(viewModel.mensaje)
        }

        Button(onClick = irAPedido, modifier = Modifier.fillMaxWidth()) {
            Text("Ver pedido (${viewModel.itemsPedido.size})")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CatalogoScreenPreview() {
    CatalogoScreen(TiendaViewModel(), {})
}
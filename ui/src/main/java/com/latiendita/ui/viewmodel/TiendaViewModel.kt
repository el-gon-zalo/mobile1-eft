// Paquete "viewmodel": lógica que conecta las pantallas con los datos
package com.latiendita.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.latiendita.data.Cliente
import com.latiendita.data.DetalleCosto
import com.latiendita.data.Pedido
import com.latiendita.data.Producto
import com.latiendita.data.RepositorioTienda
import com.latiendita.data.obtenerPromocion
import com.latiendita.utils.Resultado
import com.latiendita.utils.Validadores
import com.latiendita.utils.ejecutarSeguro
import com.latiendita.data.SesionCliente
import com.latiendita.data.RepositorioPedidos

import kotlinx.coroutines.launch

data class ProductoUi(
    val nombre: String,
    val precio: Int,
    val estado: String,
    val categoria: String,
    val stock: Int,
    val promocion: String?
)

fun Producto.aUi() = ProductoUi(
    nombre, precio, estado, categoria.name, stock, obtenerPromocion(this)?.descripcion
)

class TiendaViewModel(
    private val repositorio: RepositorioTienda = RepositorioTienda()
) : ViewModel() {

    private val catalogo: List<Producto> = repositorio.obtenerCatalogo()
    private var pedido: Pedido? = null

    // Texto que ven las pantallas (error o éxito)
    var mensaje by mutableStateOf("")
        private set

    // true mientras se agrega un producto (la pantalla muestra el progreso)
    var cargando by mutableStateOf(false)
        private set

    // Cliente registrado
    var cliente by mutableStateOf<Cliente?>(null)
        private set

    // Lista de productos del catálogo, lista para dibujar
    var productos by mutableStateOf(catalogo.map { it.aUi() })
        private set

    // Productos del pedido actual y su costo (con descuentos)
    var itemsPedido by mutableStateOf<List<ProductoUi>>(emptyList())
        private set
    var detalle by mutableStateOf(DetalleCosto(0, emptyList()))
        private set

    fun limpiarMensaje() {
        mensaje = ""
    }

    // REGISTRO: valida los 6 datos (con las validaciones del módulo utils).
    // Devuelve true si quedó registrado, para que la pantalla pueda avanzar.
    fun registrar(nuevo: Cliente): Boolean {
        val error = Validadores.validarNombre(nuevo.nombre)?.let { "Nombre: $it" }
            ?: Validadores.validarApellido(nuevo.apellido)?.let { "Apellido: $it" }
            ?: Validadores.validarRut(nuevo.rut)?.let { "RUT: $it" }
            ?: Validadores.validarCorreo(nuevo.correo)?.let { "Correo: $it" }
            ?: Validadores.validarTelefono(nuevo.telefono)?.let { "Teléfono: $it" }
            ?: Validadores.validarClave(nuevo.clave)?.let { "Clave: $it" }

        if (error != null) {
            mensaje = error
            return false
        }
        cliente = nuevo
        SesionCliente.cliente = nuevo
        pedido = Pedido(nuevo)
        mensaje = "Registro exitoso"
        return true
    }


    fun cargarCliente() {
        val registrado = SesionCliente.cliente ?: return
        if (cliente !== registrado) {
            cliente = registrado
            pedido = Pedido(registrado)
            refrescar()
        }
    }

    // AGREGAR PRODUCTO: revisa el stock en segundo plano y lo suma al pedido
    fun agregarProducto(indice: Int) {
        val producto = catalogo.getOrNull(indice) ?: return

        val actual = pedido ?: run {
            mensaje = "Primero debes registrarte"
            return
        }

        if (actual.estaLleno()) {
            mensaje = "Su pedido es demasiado grande (máx. ${Pedido.MAX_PRODUCTOS})."
            return
        }

        viewModelScope.launch {
            cargando = true
            mensaje = ""
            when (val r = ejecutarSeguro { repositorio.reservarStock(producto) }) {
                is Resultado.Exito -> {
                    if (r.valor) {
                        actual.productos.add(producto)
                        mensaje = "Producto agregado: ${producto.nombre}"
                    } else {
                        mensaje = "Sin stock: ${producto.nombre}"
                    }
                }
                is Resultado.Error -> mensaje = r.mensaje
            }
            refrescar()
            cargando = false
        }
    }

    // FINALIZAR
    fun finalizarPedido() {
        val c = cliente ?: return
        if (itemsPedido.isEmpty()) {
            mensaje = "Tu pedido está vacío"
            return
        }
        RepositorioPedidos.guardar(
            cliente = "${c.nombre} ${c.apellido}",
            productos = itemsPedido.joinToString { it.nombre },
            total = detalle.total
        )
        pedido = Pedido(c)
        refrescar()
        mensaje = "Gracias por comprar en nuestra tienda."
    }

    // Vuelve a copiar los datos al estado que lee la pantalla
    private fun refrescar() {
        productos = catalogo.map { it.aUi() }
        itemsPedido = pedido?.productos.orEmpty().map { it.aUi() }
        detalle = pedido?.detalle() ?: DetalleCosto(0, emptyList())
    }
}
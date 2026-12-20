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
    val promocion: String?,
    val indice: Int = -1 // posición real en el catálogo completo
)

fun Producto.aUi(indice: Int = -1) = ProductoUi(
    nombre, precio, estado, categoria.name, stock, obtenerPromocion(this)?.descripcion, indice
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

    // Texto del buscador
    var busqueda by mutableStateOf("")
        private set

    // Lista de productos del catálogo, filtrada por la búsqueda
    var productos by mutableStateOf(filtrarProductos())
        private set

    // Productos del pedido actual y su costo (con descuentos)
    var itemsPedido by mutableStateOf<List<ProductoUi>>(emptyList())
        private set
    var detalle by mutableStateOf(DetalleCosto(0, emptyList()))
        private set

    fun limpiarMensaje() {
        mensaje = ""
    }

    fun onBusquedaChange(texto: String) {
        busqueda = texto
        productos = filtrarProductos()
    }

    // Filtra por nombre o categoría, sin distinguir mayúsculas
    private fun filtrarProductos(): List<ProductoUi> {
        val consulta = busqueda.trim()
        val todos = catalogo.mapIndexed { i, p -> p.aUi(i) }
        if (consulta.isEmpty()) return todos
        return todos.filter {
            it.nombre.contains(consulta, ignoreCase = true) ||
                    it.categoria.contains(consulta, ignoreCase = true)
        }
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
        mensaje = ""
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

    // LOGIN: compara correo y clave con el cliente registrado.
    // Devuelve true si son correctos, para que la pantalla pueda avanzar.
    fun iniciarSesion(correo: String, clave: String): Boolean {
        val registrado = SesionCliente.cliente
        if (registrado == null) {
            mensaje = "No hay ningún usuario registrado. Regístrate primero."
            return false
        }
        if (registrado.correo != correo.trim() || registrado.clave != clave.trim()) {
            mensaje = "Correo o clave incorrectos."
            return false
        }
        cargarCliente() // deja el cliente y su pedido listos en este ViewModel
        mensaje = ""
        return true
    }

    // RECUPERAR CLAVE: verifica correo y clave actual y cambia la clave.
    // Devuelve true si se modificó, para que la pantalla pueda avisar y volver.
    fun cambiarClave(correo: String, actual: String, nueva: String, repetida: String): Boolean {
        val registrado = SesionCliente.cliente
        if (registrado == null) {
            mensaje = "No hay ningún usuario registrado. Regístrate primero."
            return false
        }
        if (registrado.correo != correo.trim() || registrado.clave != actual.trim()) {
            mensaje = "Correo o contraseña actual incorrectos."
            return false
        }
        val errorClave = Validadores.validarClave(nueva)
        if (errorClave != null) {
            mensaje = "Contraseña nueva: $errorClave"
            return false
        }
        if (nueva.trim() == actual.trim()) {
            mensaje = "La contraseña nueva no puede ser igual a la anterior."
            return false
        }
        if (nueva.trim() != repetida.trim()) {
            mensaje = "Las contraseñas nuevas no coinciden."
            return false
        }
        registrado.clave = nueva.trim() // posible gracias al var en Cliente
        mensaje = "Contraseña modificada correctamente"
        return true
    }

    // MODIFICAR DATOS: valida los 6 datos y los guarda en el cliente actual.
    // Devuelve true si quedaron guardados, para que la pantalla muestre el aviso.
    fun modificarCliente(
        nombre: String, apellido: String, rut: String,
        correo: String, telefono: String, clave: String
    ): Boolean {
        val actual = cliente ?: run {
            mensaje = "Debes iniciar sesión primero"
            return false
        }

        val error = Validadores.validarNombre(nombre)?.let { "Nombre: $it" }
            ?: Validadores.validarApellido(apellido)?.let { "Apellido: $it" }
            ?: Validadores.validarRut(rut)?.let { "RUT: $it" }
            ?: Validadores.validarCorreo(correo)?.let { "Correo: $it" }
            ?: Validadores.validarTelefono(telefono)?.let { "Teléfono: $it" }
            ?: Validadores.validarClave(clave)?.let { "Clave: $it" }

        if (error != null) {
            mensaje = error
            return false
        }

        actual.nombre = nombre.trim()
        actual.apellido = apellido.trim()
        actual.rut = rut.trim()
        actual.correo = correo.trim()
        actual.telefono = telefono.trim()
        actual.clave = clave.trim()
        mensaje = "" // el aviso de éxito lo da el Snackbar
        return true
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
    fun finalizarPedido(): Boolean {
        val c = cliente ?: return false
        if (itemsPedido.isEmpty()) {
            mensaje = "Tu pedido está vacío"
            return false
        }
        RepositorioPedidos.guardar(
            cliente = "${c.nombre} ${c.apellido}",
            productos = itemsPedido.joinToString { it.nombre },
            total = detalle.total
        )
        pedido = Pedido(c)
        refrescar()
        mensaje = "Gracias por comprar en nuestra tienda."
        return true
    }

    // Vuelve a copiar los datos al estado que lee la pantalla
    private fun refrescar() {
        productos = filtrarProductos() // antes: catalogo.map { it.aUi() }
        itemsPedido = pedido?.productos.orEmpty().map { it.aUi() }
        detalle = pedido?.detalle() ?: DetalleCosto(0, emptyList())
    }
}
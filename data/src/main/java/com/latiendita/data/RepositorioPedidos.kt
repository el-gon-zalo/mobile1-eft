package com.latiendita.data

data class PedidoGuardado(
    val id: Int,
    val cliente: String,
    val productos: String,
    val total: Int
)

// object: una sola instancia para toda la app (solo en memoria)
object RepositorioPedidos {
    private val pedidos = mutableListOf<PedidoGuardado>()

    @Synchronized
    fun guardar(cliente: String, productos: String, total: Int) {
        pedidos.add(PedidoGuardado(pedidos.size + 1, cliente, productos, total))
    }

    @Synchronized
    fun obtenerTodos(): List<PedidoGuardado> = pedidos.toList()
}
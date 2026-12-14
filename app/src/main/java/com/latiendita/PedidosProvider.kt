package com.latiendita

import android.content.ContentProvider
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import com.latiendita.data.RepositorioPedidos

class PedidosProvider : ContentProvider() {

    private val matcher = UriMatcher(UriMatcher.NO_MATCH).apply {
        addURI("com.latiendita.provider", "pedidos", 1)
    }

    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri, projection: Array<out String>?, selection: String?,
        selectionArgs: Array<out String>?, sortOrder: String?
    ): Cursor {
        require(matcher.match(uri) == 1) { "URI no válida: $uri" }


        val cursor = MatrixCursor(arrayOf("_id", "cliente", "productos", "total"))
        RepositorioPedidos.obtenerTodos().forEach {
            cursor.addRow(arrayOf<Any>(it.id, it.cliente, it.productos, it.total))
        }
        return cursor
    }

    override fun getType(uri: Uri): String? =
        if (matcher.match(uri) == 1) "vnd.android.cursor.dir/vnd.com.latiendita.pedido" else null

    // Solo lectura: no se permite modificar
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun update(
        uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?
    ): Int = 0
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0
}
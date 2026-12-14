package com.latiendita

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import android.widget.Toast
import com.latiendita.data.RepositorioPedidos

class WifiReceiver : BroadcastReceiver() {

    // Recuerda el estado anterior para no repetir la alerta
    companion object {
        private var habiaWifi = false
    }

    @Suppress("DEPRECATION")
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ConnectivityManager.CONNECTIVITY_ACTION) return

        val manager = context.getSystemService(ConnectivityManager::class.java)
        val hayWifi = manager.getNetworkCapabilities(manager.activeNetwork)
            ?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true

        if (hayWifi && !habiaWifi) {
            val cantidad = RepositorioPedidos.obtenerTodos().size
            val mensaje = "Wi-Fi conectado: sincronizando $cantidad pedido(s)"
            Toast.makeText(context, mensaje, Toast.LENGTH_LONG).show()
            Log.d("WifiReceiver", mensaje)
        }
        habiaWifi = hayWifi
    }
}
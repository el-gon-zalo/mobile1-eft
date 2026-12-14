package com.latiendita

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.latiendita.data.SesionCliente
import com.latiendita.ui.screen.Navegacion
import com.latiendita.ui.viewmodel.TiendaViewModel
import android.content.IntentFilter
import android.net.ConnectivityManager

class MainActivity : ComponentActivity() {

    private val viewModel: TiendaViewModel by viewModels()
    private val wifiReceiver = WifiReceiver()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { Navegacion(irARegistro = { abrirRegistro() }) }

        // Al iniciar la app, pide el registro primero
        if (savedInstanceState == null && SesionCliente.cliente == null) abrirRegistro()

        @Suppress("DEPRECATION")
        val filtro = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
        registerReceiver(wifiReceiver, filtro)
    }

    override fun onResume() {
        super.onResume()
        viewModel.cargarCliente() // recoge el cliente al volver del registro
    }

    override fun onDestroy() {
        unregisterReceiver(wifiReceiver)
        super.onDestroy()
    }

    private fun abrirRegistro() {
        startActivity(Intent(this, RegistroActivity::class.java))
    }
}
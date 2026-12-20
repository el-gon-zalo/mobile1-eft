package com.latiendita

import android.Manifest
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import com.latiendita.ui.screen.Navegacion

class MainActivity : ComponentActivity() {

    private val wifiReceiver = WifiReceiver()

    // Lanzador para pedir el permiso de notificaciones
    private val pedirPermiso =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            Navegacion(
                irARegistro = { abrirRegistro() },
                notificarCompra = {
                    Notificador.mostrar(
                        this@MainActivity, Notificador.ID_COMPRA,
                        "Compra realizada", "Tu pedido fue comprado correctamente."
                    )
                },
                notificarCambioDatos = {
                    Notificador.mostrar(
                        this@MainActivity, Notificador.ID_DATOS,
                        "Datos actualizados", "Tus datos de usuario fueron modificados."
                    )
                }
            )
        }

        @Suppress("DEPRECATION")
        val filtro = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
        registerReceiver(wifiReceiver, filtro)
    }

    private fun abrirRegistro() {
        startActivity(Intent(this, RegistroActivity::class.java))
    }

    override fun onDestroy() {
        unregisterReceiver(wifiReceiver)
        super.onDestroy()
    }
}
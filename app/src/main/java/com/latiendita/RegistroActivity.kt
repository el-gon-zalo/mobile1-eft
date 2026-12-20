package com.latiendita

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.ui.Modifier
import com.latiendita.ui.screen.RegistroScreen
import com.latiendita.ui.viewmodel.TiendaViewModel
import android.widget.Toast

class RegistroActivity : ComponentActivity() {

    private val viewModel: TiendaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Evita que el contenido quede bajo las barras del sistema
            Box(modifier = Modifier.safeDrawingPadding()) {
                RegistroScreen(
                    viewModel = viewModel,
                    irACatalogo = {
                        Toast.makeText(this@RegistroActivity, "Registro exitoso", Toast.LENGTH_SHORT).show()
                        finish()
                    },
                    volverALogin = { finish() }
                )
            }
        }
    }
}
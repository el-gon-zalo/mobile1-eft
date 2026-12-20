
package com.latiendita.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.latiendita.data.Cliente
import com.latiendita.ui.viewmodel.TiendaViewModel

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton

// PANTALLA 1: registro (pide los 6 datos del Cliente)
@Composable
fun RegistroScreen(
    viewModel: TiendaViewModel,
    irACatalogo: () -> Unit,
    volverALogin: () -> Unit
) {
    // Un estado por cada dato; guardan lo que el usuario escribe
    var nombre by remember { mutableStateOf("") }
    var apellido by remember { mutableStateOf("") }
    var rut by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }

    val visible = remember {
        MutableTransitionState(false).apply { targetState = true }
    }

    AnimatedVisibility(
        visibleState = visible,
        enter = fadeIn(animationSpec = tween(durationMillis = 1000))
    ) {

        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            Text(
                text = "Bienvenido/a a LA TIENDITA",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Todo para tus mascotas!",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                fontSize = 20.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Registro")

            OutlinedTextField(
                nombre,
                { nombre = it },
                label = { Text("Nombre") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                apellido,
                { apellido = it },
                label = { Text("Apellido") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                rut,
                { rut = it },
                label = { Text("RUT (12.345.678-9)") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                correo,
                { correo = it },
                label = { Text("Correo") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                telefono,
                { telefono = it },
                label = { Text("Teléfono (+569xxxxxxxx)") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                clave,
                { clave = it },
                label = { Text("Clave") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val nuevo = Cliente(
                        nombre.trim(),
                        apellido.trim(),
                        rut.trim(),
                        correo.trim(),
                        telefono.trim(),
                        clave.trim()
                    )
                    // Si el ViewModel lo registra bien, pasamos al catálogo
                    if (viewModel.registrar(nuevo)) irACatalogo()
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Registrarme") }

            // Muestra el mensaje del ViewModel (éxito o error)
            Text(viewModel.mensaje)

            TextButton(
                onClick = volverALogin,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Volver a Login") }
        }
    }
}



@Preview(showBackground = true)
@Composable
fun RegistroScreenPreview() {
    RegistroScreen(TiendaViewModel(), {}, {})
}
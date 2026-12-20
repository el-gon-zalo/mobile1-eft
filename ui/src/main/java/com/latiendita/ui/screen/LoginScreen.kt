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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.latiendita.ui.viewmodel.TiendaViewModel

// PANTALLA DE LOGIN: correo y clave, con acceso a registro y recuperación
@Composable
fun LoginScreen(
    viewModel: TiendaViewModel,
    irACatalogo: () -> Unit,
    irARegistro: () -> Unit,
    irARecuperar: () -> Unit = {}
) {
    var correo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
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

        Text("Iniciar sesión")

        OutlinedTextField(
            correo,
            { correo = it },
            label = { Text("Correo") },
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
            onClick = { if (viewModel.iniciarSesion(correo, clave)) irACatalogo() },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Ingresar") }

        OutlinedButton(
            onClick = irARegistro,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Registrarse") }

        TextButton(
            onClick = irARecuperar,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Recuperar contraseña") }

        // Mensaje del ViewModel (error de login)
        Text(viewModel.mensaje)
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    LoginScreen(TiendaViewModel(), {}, {}, {})
}
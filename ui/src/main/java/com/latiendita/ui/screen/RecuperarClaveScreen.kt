package com.latiendita.ui.screen

import android.widget.Toast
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.latiendita.ui.viewmodel.TiendaViewModel

// PANTALLA DE RECUPERACIÓN: cambia la clave verificando correo y clave actual
@Composable
fun RecuperarClaveScreen(
    viewModel: TiendaViewModel,
    volver: () -> Unit // regresa al login
) {
    val context = LocalContext.current

    var correo by remember { mutableStateOf("") }
    var claveActual by remember { mutableStateOf("") }
    var claveNueva by remember { mutableStateOf("") }
    var repetir by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Recuperar contraseña",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            correo,
            { correo = it },
            label = { Text("Correo") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            claveActual,
            { claveActual = it },
            label = { Text("Contraseña actual") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            claveNueva,
            { claveNueva = it },
            label = { Text("Contraseña nueva") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            repetir,
            { repetir = it },
            label = { Text("Repetir contraseña nueva") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                if (viewModel.cambiarClave(correo, claveActual, claveNueva, repetir)) {
                    Toast.makeText(
                        context,
                        "Contraseña modificada correctamente",
                        Toast.LENGTH_LONG
                    ).show()
                    volver() // vuelve al login para ingresar con la clave nueva
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Cambiar contraseña") }

        OutlinedButton(
            onClick = volver,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Volver a Login") }

        // Mensaje del ViewModel (errores de validación)
        Text(viewModel.mensaje)
    }
}

@Preview(showBackground = true)
@Composable
fun RecuperarClaveScreenPreview() {
    RecuperarClaveScreen(TiendaViewModel(), {})
}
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
import com.latiendita.ui.viewmodel.TiendaViewModel

// PANTALLA DE USUARIO: permite modificar los 6 datos del cliente
@Composable
fun UsuarioScreen(
    viewModel: TiendaViewModel,
    mostrarMensaje: (String) -> Unit, // muestra el Snackbar (lo define Navegacion)
    irACatalogo: () -> Unit,
    datosModificados: () -> Unit
) {
    val c = viewModel.cliente

    // Cada campo parte con el dato actual del cliente
    var nombre by remember { mutableStateOf(c?.nombre ?: "") }
    var apellido by remember { mutableStateOf(c?.apellido ?: "") }
    var rut by remember { mutableStateOf(c?.rut ?: "") }
    var correo by remember { mutableStateOf(c?.correo ?: "") }
    var telefono by remember { mutableStateOf(c?.telefono ?: "") }
    var clave by remember { mutableStateOf(c?.clave ?: "") }



    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Mis datos",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Text("Modifique sus datos de usuario que desee.")

        Spacer(modifier = Modifier.height(16.dp))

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
                if (viewModel.modificarCliente(nombre, apellido, rut, correo, telefono, clave)) {
                    mostrarMensaje("Datos modificados correctamente")
                    datosModificados() // NUEVO: dispara la notificación
                    irACatalogo()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Registrar cambios") }

        // Errores de validación
        Text(viewModel.mensaje)
    }
}

@Preview(showBackground = true)
@Composable
fun UsuarioScreenPreview() {
    UsuarioScreen(TiendaViewModel(), {}, {}, {})
}
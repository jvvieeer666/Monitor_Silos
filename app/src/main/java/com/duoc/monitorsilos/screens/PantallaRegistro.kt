package com.duoc.monitorsilos.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.monitorsilos.components.CampoValidado
import com.duoc.monitorsilos.viewmodel.RegistroViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaRegistro(
    onVolver: () -> Unit = {},
    onRegistrado: () -> Unit = {},
    viewModel: RegistroViewModel = viewModel()
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("📝 Crear cuenta", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(20.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                "Las cuentas nuevas se crean con rol Operario; un administrador puede cambiarlo.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            CampoValidado(viewModel.nombre, { viewModel.nombre = it }, "Nombre de usuario", viewModel.errorNombre, Icons.Default.Person)
            CampoValidado(viewModel.password, { viewModel.password = it }, "Contraseña (mín. 6)", viewModel.errorPassword, Icons.Default.Lock, esPassword = true)
            CampoValidado(viewModel.confirmar, { viewModel.confirmar = it }, "Repetir contraseña", viewModel.errorConfirmar, Icons.Default.Lock, esPassword = true)
            CampoValidado(viewModel.pregunta, { viewModel.pregunta = it }, "Pregunta secreta", viewModel.errorPregunta, Icons.Default.QuestionAnswer)
            CampoValidado(viewModel.respuesta, { viewModel.respuesta = it }, "Respuesta secreta", viewModel.errorRespuesta, Icons.Default.QuestionAnswer)

            viewModel.errorGeneral?.let {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("⚠️ $it", color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(12.dp))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { viewModel.registrar(onRegistrado) },
                enabled = !viewModel.cargando,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(if (viewModel.cargando) "Registrando..." else "Registrarme", fontWeight = FontWeight.Bold)
            }
        }
    }
}

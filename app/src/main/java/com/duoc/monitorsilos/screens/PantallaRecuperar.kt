package com.duoc.monitorsilos.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.monitorsilos.components.CampoValidado
import com.duoc.monitorsilos.viewmodel.RecuperarViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaRecuperar(
    onVolver: () -> Unit = {},
    onRecuperada: () -> Unit = {},
    viewModel: RecuperarViewModel = viewModel()
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("🔑 Recuperar contraseña", fontWeight = FontWeight.Bold) },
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
            CampoValidado(viewModel.nombre, { viewModel.nombre = it }, "Nombre de usuario", viewModel.errorNombre, Icons.Default.Person)

            if (viewModel.pregunta == null) {
                Button(
                    onClick = { viewModel.buscarPregunta() },
                    enabled = !viewModel.cargando,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) { Text("Buscar mi pregunta secreta") }
            }

            AnimatedVisibility(visible = viewModel.pregunta != null) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Pregunta: ${viewModel.pregunta}",
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                    CampoValidado(viewModel.respuesta, { viewModel.respuesta = it }, "Tu respuesta", viewModel.errorRespuesta, Icons.Default.QuestionAnswer)
                    CampoValidado(viewModel.nuevaPassword, { viewModel.nuevaPassword = it }, "Nueva contraseña (mín. 6)", viewModel.errorPassword, Icons.Default.Lock, esPassword = true)
                    Button(
                        onClick = { viewModel.recuperar(onRecuperada) },
                        enabled = !viewModel.cargando,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text("Cambiar contraseña", fontWeight = FontWeight.Bold) }
                }
            }

            viewModel.errorGeneral?.let {
                Text("⚠️ $it", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

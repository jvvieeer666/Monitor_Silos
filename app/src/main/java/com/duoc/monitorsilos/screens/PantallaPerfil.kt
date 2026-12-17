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
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.monitorsilos.components.CampoValidado
import com.duoc.monitorsilos.data.PreferencesManager
import com.duoc.monitorsilos.viewmodel.PerfilViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPerfil(
    onVolver: () -> Unit = {},
    viewModel: PerfilViewModel = viewModel()
) {
    val context = LocalContext.current
    val usuario = remember { PreferencesManager(context).obtenerSesion() }

    LaunchedEffect(usuario) { usuario?.let { viewModel.iniciar(it) } }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("👤 Mi perfil", fontWeight = FontWeight.Bold) },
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
            if (usuario == null) {
                Text("No hay una sesión activa.", color = MaterialTheme.colorScheme.error)
                return@Column
            }
            Text("Rol: ${usuario.rol.name}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
            CampoValidado(viewModel.nombre, { viewModel.nombre = it }, "Nombre de usuario", viewModel.errorNombre, Icons.Default.Person)
            CampoValidado(viewModel.password, { viewModel.password = it }, "Nueva contraseña (opcional)", viewModel.errorPassword, Icons.Default.Lock, esPassword = true)

            AnimatedVisibility(visible = viewModel.mensajeExito != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("✅ ${viewModel.mensajeExito}", fontWeight = FontWeight.Bold, modifier = Modifier.padding(14.dp))
                }
            }
            viewModel.errorGeneral?.let { Text("⚠️ $it", color = MaterialTheme.colorScheme.error) }

            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { viewModel.guardar(context, usuario) },
                enabled = !viewModel.cargando,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) { Text(if (viewModel.cargando) "Guardando..." else "Guardar cambios", fontWeight = FontWeight.Bold) }
        }
    }
}

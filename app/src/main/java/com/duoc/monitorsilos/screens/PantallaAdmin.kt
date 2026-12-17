package com.duoc.monitorsilos.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.monitorsilos.components.ContenidoConEstado
import com.duoc.monitorsilos.components.EstadoConexionBadge
import com.duoc.monitorsilos.data.PreferencesManager
import com.duoc.monitorsilos.model.Rol
import com.duoc.monitorsilos.model.Usuario
import com.duoc.monitorsilos.viewmodel.AdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaAdmin(
    onVerGranjas: () -> Unit = {},
    onVerAlertas: () -> Unit = {},
    onCerrarSesion: () -> Unit = {},
    onPerfil: () -> Unit = {},
    viewModel: AdminViewModel = viewModel()
) {
    val context = LocalContext.current
    val estado by viewModel.usuarios.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()
    val miId = remember { PreferencesManager(context).obtenerSesion()?.id }
    var porEliminar by remember { mutableStateOf<Usuario?>(null) }

    porEliminar?.let { u ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("Eliminar usuario") },
            text = { Text("¿Eliminar a ${u.nombre}? Esta acción no se puede deshacer.") },
            confirmButton = {
                Button(onClick = {
                    viewModel.eliminar(u)
                    porEliminar = null
                }) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { porEliminar = null }) { Text("Cancelar") } }
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("🛠️ Panel Administrador", fontWeight = FontWeight.Bold) },
                actions = {
                    EstadoConexionBadge()
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(onClick = onPerfil) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Mi perfil")
                    }
                    IconButton(onClick = onCerrarSesion) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar Sesión")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = onVerGranjas, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                    Text("🏡 Ver Granjas")
                }
                OutlinedButton(onClick = onVerAlertas, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                    Text("🚨 Ver Alertas")
                }
            }

            mensaje?.let { texto ->
                Text(texto, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                LaunchedEffect(texto) {
                    kotlinx.coroutines.delay(2500)
                    viewModel.limpiarMensaje()
                }
            }

            Text(
                "Usuarios y roles:",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(8.dp))

            ContenidoConEstado(estado = estado, onReintentar = { viewModel.cargar() }) { usuarios ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(usuarios) { u ->
                        Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        u.nombre,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (u.id != miId) {
                                        IconButton(onClick = { porEliminar = u }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Rol.entries.forEach { rol ->
                                        FilterChip(
                                            selected = u.rol == rol,
                                            onClick = { viewModel.cambiarRol(u, rol) },
                                            label = { Text(rol.name.take(4), style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

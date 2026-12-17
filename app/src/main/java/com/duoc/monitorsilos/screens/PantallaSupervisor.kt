package com.duoc.monitorsilos.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.monitorsilos.components.ContenidoConEstado
import com.duoc.monitorsilos.components.EstadoConexionBadge
import com.duoc.monitorsilos.model.Alerta
import com.duoc.monitorsilos.model.EstadoSilo
import com.duoc.monitorsilos.utils.NotificationHelper
import com.duoc.monitorsilos.viewmodel.AlertasViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaSupervisor(
    onVerGranjas: () -> Unit = {},
    onCerrarSesion: () -> Unit = {},
    onPerfil: () -> Unit = {},
    viewModel: AlertasViewModel = viewModel()
) {
    val context = LocalContext.current
    val estado by viewModel.alertas.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("👮 Panel Supervisor", fontWeight = FontWeight.Bold) },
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
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onVerGranjas,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("🏡 Ver Granjas")
                }
                OutlinedButton(
                    onClick = { viewModel.cargar() },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Actualizar")
                }
            }

            ElevatedButton(
                onClick = {
                    NotificationHelper.enviarNotificacionAlerta(
                        context,
                        "🚨 Alerta de Reposición",
                        "Hay silos que requieren reposición urgente de alimento."
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.elevatedButtonColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Probar Notificación Nativa 🔔", fontWeight = FontWeight.Bold)
            }

            mensaje?.let { texto ->
                Text(
                    text = texto,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                LaunchedEffect(texto) {
                    kotlinx.coroutines.delay(2500)
                    viewModel.limpiarMensaje()
                }
            }

            Text(
                text = "Alertas y Coordinación de Reposición:",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            Spacer(modifier = Modifier.height(8.dp))

            ContenidoConEstado(
                estado = estado,
                onReintentar = { viewModel.cargar() }
            ) { alertas ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(alertas) { alerta ->
                        TarjetaAlertaSupervisor(
                            alerta = alerta,
                            onAtender = { viewModel.atender(it.id) },
                            onEliminar = { viewModel.eliminar(it.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TarjetaAlertaSupervisor(
    alerta: Alerta,
    onAtender: (Alerta) -> Unit,
    onEliminar: (Alerta) -> Unit = {}
) {
    val (color, containerColor) = when (alerta.nivelCritico) {
        EstadoSilo.CRITICO -> Color(0xFFDC2626) to Color(0xFFFEE2E2)
        EstadoSilo.ADVERTENCIA -> Color(0xFFD97706) to Color(0xFFFEF3C7)
        EstadoSilo.NORMAL -> Color(0xFF16A34A) to Color(0xFFDCFCE7)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = containerColor.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = alerta.mensaje,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = color
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Fecha: ${alerta.fecha}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            AnimatedVisibility(
                visible = alerta.atendida,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF15803D),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Reposición Coordinada por Supervisor",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF15803D)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!alerta.atendida) {
                    Button(
                        onClick = { onAtender(alerta) },
                        colors = ButtonDefaults.buttonColors(containerColor = color),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Coordinar Reposición", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                IconButton(onClick = { onEliminar(alerta) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

package com.duoc.monitorsilos.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
fun PantallaAlertas(
    onVolver: () -> Unit = {},
    viewModel: AlertasViewModel = viewModel()
) {
    val context = LocalContext.current
    val estado by viewModel.alertas.collectAsState()

    LaunchedEffect(Unit) {
        NotificationHelper.enviarNotificacionAlerta(
            context,
            "🚨 Silos Críticos",
            "Atención: Hay silos en nivel crítico que requieren reposición."
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("🚨 Alertas Activas", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    EstadoConexionBadge()
                    Spacer(modifier = Modifier.width(8.dp))
                }
            )
        }
    ) { innerPadding ->
        ContenidoConEstado(
            estado = estado,
            onReintentar = { viewModel.cargar() },
            modifier = Modifier.padding(innerPadding)
        ) { alertas ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(alertas) { alerta ->
                    TarjetaAlerta(alerta)
                }
            }
        }
    }
}

@Composable
fun TarjetaAlerta(alerta: Alerta) {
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
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = alerta.mensaje,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = color
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Nivel Crítico: ${alerta.nivelCritico.name}",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
            )
            Text(
                text = "Fecha: ${alerta.fecha}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (alerta.atendida) "✅ Atendida y Guardada" else "⏳ Pendiente de Reposición",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (alerta.atendida) Color(0xFF15803D) else color
            )
        }
    }
}

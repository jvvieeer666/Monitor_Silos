package com.duoc.monitorsilos.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.monitorsilos.components.CapturaFotoComponent
import com.duoc.monitorsilos.components.EstadoConexionBadge
import com.duoc.monitorsilos.model.TipoMovimiento
import com.duoc.monitorsilos.viewmodel.OperarioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaOperario(
    viewModel: OperarioViewModel = viewModel(),
    onVerGranjas: () -> Unit = {},
    onVerAlertas: () -> Unit = {},
    onCerrarSesion: () -> Unit = {},
    onPerfil: () -> Unit = {}
) {
    val scrollState = rememberScrollState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("👷 Panel Operario", fontWeight = FontWeight.Bold) },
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
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                    onClick = onVerAlertas,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("🚨 Ver Alertas")
                }
            }

            Text(
                text = "Registrar Movimiento de Alimento",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )

            // ID del Silo
            OutlinedTextField(
                value = viewModel.siloIdInput,
                onValueChange = { viewModel.siloIdInput = it },
                label = { Text("ID del Silo (ej: 1 al 6)") },
                isError = viewModel.errorSiloId != null,
                trailingIcon = {
                    if (viewModel.errorSiloId != null) {
                        Icon(Icons.Default.Warning, contentDescription = "Error", tint = MaterialTheme.colorScheme.error)
                    }
                },
                supportingText = { viewModel.errorSiloId?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // Cantidad Kg
            OutlinedTextField(
                value = viewModel.cantidadInput,
                onValueChange = { viewModel.cantidadInput = it },
                label = { Text("Cantidad en Kg") },
                isError = viewModel.errorCantidad != null,
                trailingIcon = {
                    if (viewModel.errorCantidad != null) {
                        Icon(Icons.Default.Warning, contentDescription = "Error", tint = MaterialTheme.colorScheme.error)
                    }
                },
                supportingText = { viewModel.errorCantidad?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // Nombre Operario
            OutlinedTextField(
                value = viewModel.operarioNombreInput,
                onValueChange = { viewModel.operarioNombreInput = it },
                label = { Text("Nombre del Operario") },
                isError = viewModel.errorOperario != null,
                supportingText = { viewModel.errorOperario?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // Tipo de Movimiento (Selector)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Tipo:", fontWeight = FontWeight.SemiBold)
                FilterChip(
                    selected = viewModel.tipoMovimientoSeleccionado == TipoMovimiento.CARGA,
                    onClick = { viewModel.tipoMovimientoSeleccionado = TipoMovimiento.CARGA },
                    label = { Text("🟢 Carga") }
                )
                FilterChip(
                    selected = viewModel.tipoMovimientoSeleccionado == TipoMovimiento.CONSUMO,
                    onClick = { viewModel.tipoMovimientoSeleccionado = TipoMovimiento.CONSUMO },
                    label = { Text("🔴 Consumo") }
                )
            }

            // Componente de Cámara (Evidencia Fotográfica)
            CapturaFotoComponent(
                fotoUri = viewModel.fotoUriCaptured,
                onFotoCapturada = { viewModel.fotoUriCaptured = it }
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = { viewModel.validarYRegistrar() },
                enabled = !viewModel.cargando,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    if (viewModel.cargando) "Guardando..." else "💾 Guardar Movimiento",
                    fontWeight = FontWeight.Bold
                )
            }

            viewModel.mensajeError?.let { error ->
                Text(
                    text = "⚠️ $error",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            AnimatedVisibility(
                visible = viewModel.mensajeExito != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                viewModel.mensajeExito?.let { mensaje ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = mensaje,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }
    }
}

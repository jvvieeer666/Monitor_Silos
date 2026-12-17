package com.duoc.monitorsilos.screens

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.duoc.monitorsilos.components.ContenidoConEstado
import com.duoc.monitorsilos.components.EstadoConexionBadge
import com.duoc.monitorsilos.model.Movimiento
import com.duoc.monitorsilos.model.TipoMovimiento
import com.duoc.monitorsilos.utils.Estado
import com.duoc.monitorsilos.viewmodel.JefaturaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaJefatura(
    onVerGranjas: () -> Unit = {},
    onVerAlertas: () -> Unit = {},
    onCerrarSesion: () -> Unit = {},
    onPerfil: () -> Unit = {},
    viewModel: JefaturaViewModel = viewModel()
) {
    val estado by viewModel.movimientos.collectAsState()
    val resumen by viewModel.resumen.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()

    var movEditando by remember { mutableStateOf<Movimiento?>(null) }
    var textoCantidad by remember { mutableStateOf("") }

    // Diálogo para editar la cantidad (UPDATE)
    movEditando?.let { mov ->
        AlertDialog(
            onDismissRequest = { movEditando = null },
            title = { Text("Editar Movimiento #${mov.id}", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = textoCantidad,
                    onValueChange = { textoCantidad = it },
                    label = { Text("Cantidad en Kg") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            },
            confirmButton = {
                Button(onClick = {
                    val cantidad = textoCantidad.toDoubleOrNull()
                    if (cantidad != null && cantidad > 0) {
                        viewModel.editarCantidad(mov, cantidad)
                        movEditando = null
                    }
                }) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { movEditando = null }) { Text("Cancelar") }
            }
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("📊 Panel Jefatura", fontWeight = FontWeight.Bold) },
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

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "📈 Resumen de Operaciones",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ResumenStatItem(titulo = "Granjas", valor = "${resumen?.totalGranjas ?: "-"}")
                        ResumenStatItem(titulo = "Silos", valor = "${resumen?.totalSilos ?: "-"}")
                        val actual = estado
                        val total = if (actual is Estado.Exito) actual.datos.size else null
                        ResumenStatItem(titulo = "Movimientos", valor = "${total ?: "-"}")
                    }
                }
            }

            mensaje?.let { texto ->
                Text(
                    text = texto,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                LaunchedEffect(texto) {
                    kotlinx.coroutines.delay(2500)
                    viewModel.limpiarMensaje()
                }
            }

            Text(
                text = "Historial de Cargas y Consumos:",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            Spacer(modifier = Modifier.height(8.dp))

            ContenidoConEstado(
                estado = estado,
                onReintentar = { viewModel.cargar() }
            ) { movimientos ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(movimientos) { mov ->
                        TarjetaMovimientoJefatura(
                            movimiento = mov,
                            onEditar = {
                                textoCantidad = mov.cantidadKg.toString()
                                movEditando = mov
                            },
                            onEliminar = { viewModel.eliminar(mov.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ResumenStatItem(titulo: String, valor: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = valor, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(text = titulo, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun TarjetaMovimientoJefatura(
    movimiento: Movimiento,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    val isCarga = movimiento.tipo == TipoMovimiento.CARGA
    val badgeColor = if (isCarga) Color(0xFF16A34A) else Color(0xFFDC2626)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = badgeColor.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = movimiento.tipo.name,
                                color = badgeColor,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Silo #${movimiento.siloId}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "${movimiento.cantidadKg.toInt()} Kg",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Registrado por: ${movimiento.operario} • ${movimiento.fecha}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row {
                    IconButton(onClick = onEditar) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onEliminar) {
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            // Muestra evidencia de foto capturada por cámara si existe
            if (!movimiento.fotoUri.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                    ) {
                        Image(
                            painter = rememberAsyncImagePainter(model = Uri.parse(movimiento.fotoUri)),
                            contentDescription = "Foto de evidencia",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "📸 Evidencia adjunta",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

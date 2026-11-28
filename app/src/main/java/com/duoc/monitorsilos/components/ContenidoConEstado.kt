package com.duoc.monitorsilos.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.duoc.monitorsilos.utils.Estado

/** Muestra cargando / error con reintento / contenido, según el estado. */
@Composable
fun <T> ContenidoConEstado(
    estado: Estado<T>,
    onReintentar: () -> Unit,
    modifier: Modifier = Modifier,
    contenido: @Composable (T) -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (estado) {
            is Estado.Cargando -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            is Estado.Error -> Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "⚠️ ${estado.mensaje}",
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
                Button(onClick = onReintentar) { Text("Reintentar") }
            }
            is Estado.Exito -> contenido(estado.datos)
        }
    }
}

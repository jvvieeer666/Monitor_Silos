package com.duoc.monitorsilos.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.monitorsilos.components.ContenidoConEstado
import com.duoc.monitorsilos.components.EstadoConexionBadge
import com.duoc.monitorsilos.components.TarjetaGranja
import com.duoc.monitorsilos.viewmodel.GranjasViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaGranjas(
    onVolver: () -> Unit = {},
    viewModel: GranjasViewModel = viewModel()
) {
    val estado by viewModel.granjas.collectAsState()
    val clima by viewModel.clima.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("🏡 Granjas & Silos", fontWeight = FontWeight.Bold) },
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
        ) { granjas ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(granjas) { granja ->
                    TarjetaGranja(granja, clima[granja.id])
                }
            }
        }
    }
}

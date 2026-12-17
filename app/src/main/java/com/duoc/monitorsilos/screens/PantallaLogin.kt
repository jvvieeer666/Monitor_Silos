package com.duoc.monitorsilos.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.monitorsilos.components.CampoValidado
import com.duoc.monitorsilos.components.EstadoConexionBadge
import com.duoc.monitorsilos.model.Usuario
import com.duoc.monitorsilos.viewmodel.LoginViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaLogin(
    loginViewModel: LoginViewModel = viewModel(),
    onLoginExitoso: (usuario: Usuario) -> Unit,
    onRegistro: () -> Unit = {},
    onRecuperar: () -> Unit = {}
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("🏢 Monitor de Silos", fontWeight = FontWeight.Bold) },
                actions = {
                    Box(modifier = Modifier.padding(end = 12.dp)) { EstadoConexionBadge() }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(20.dp)
                .fillMaxSize()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) { Text("🌾", fontSize = 32.sp) }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Sistema Monitor de Silos",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Gestión Agrícola & Control de Alimento",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Iniciar Sesión",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(16.dp))

            CampoValidado(
                value = loginViewModel.nombreInput,
                onValueChange = { loginViewModel.nombreInput = it },
                label = "Nombre de usuario",
                error = loginViewModel.errorNombre,
                icono = Icons.Default.Person
            )
            Spacer(modifier = Modifier.height(4.dp))
            CampoValidado(
                value = loginViewModel.passwordInput,
                onValueChange = { loginViewModel.passwordInput = it },
                label = "Contraseña",
                error = loginViewModel.errorPassword,
                icono = Icons.Default.Lock,
                esPassword = true
            )

            AnimatedVisibility(
                visible = loginViewModel.errorLoginGeneral != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                loginViewModel.errorLoginGeneral?.let { error ->
                    Column {
                        Spacer(modifier = Modifier.height(8.dp))
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = error,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { loginViewModel.autenticar(context) { usuario -> onLoginExitoso(usuario) } },
                enabled = !loginViewModel.cargando,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (loginViewModel.cargando) "Ingresando..." else "Ingresar al Sistema",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = onRegistro) { Text("Crear cuenta") }
                TextButton(onClick = onRecuperar) { Text("Olvidé mi contraseña") }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("💡 Usuarios de prueba (clave: silos123):", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("• Operario: Juan Pérez", style = MaterialTheme.typography.bodySmall)
                    Text("• Supervisor: Carlos Silva", style = MaterialTheme.typography.bodySmall)
                    Text("• Jefatura: Ana Morales", style = MaterialTheme.typography.bodySmall)
                    Text("• Administrador: Admin", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

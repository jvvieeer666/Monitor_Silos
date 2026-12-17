package com.duoc.monitorsilos.navegation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.duoc.monitorsilos.data.PreferencesManager
import com.duoc.monitorsilos.model.Rol
import com.duoc.monitorsilos.model.Usuario
import com.duoc.monitorsilos.screens.*

object Rutas {
    const val LOGIN = "login"
    const val OPERARIO = "operario/{usuario}"
    const val SUPERVISOR = "supervisor/{usuario}"
    const val JEFATURA = "jefatura/{usuario}"
    const val ADMIN = "admin/{usuario}"
    const val REGISTRO = "registro"
    const val RECUPERAR = "recuperar"
    const val PERFIL = "perfil"
    const val GRANJAS = "granjas"
    const val ALERTAS = "alertas"
}

/** Ruta de inicio según el rol del usuario. */
fun rutaPara(usuario: Usuario): String = when (usuario.rol) {
    Rol.OPERARIO -> "operario/${usuario.nombre}"
    Rol.SUPERVISOR -> "supervisor/${usuario.nombre}"
    Rol.JEFATURA -> "jefatura/${usuario.nombre}"
    Rol.ADMINISTRADOR -> "admin/${usuario.nombre}"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current

    // Sesión persistente: si hay un usuario guardado, desde el Login se salta directo a su pantalla.
    val sesionGuardada = remember { PreferencesManager(context).obtenerSesion() }

    val cerrarSesion = {
        PreferencesManager(context).cerrarSesion()
        navController.navigate(Rutas.LOGIN) {
            popUpTo(0) { inclusive = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Rutas.LOGIN,
        enterTransition = { slideInHorizontally(initialOffsetX = { it }) + fadeIn(tween(300)) },
        exitTransition = { slideOutHorizontally(targetOffsetX = { -it }) + fadeOut(tween(300)) },
        popEnterTransition = { slideInHorizontally(initialOffsetX = { -it }) + fadeIn(tween(300)) },
        popExitTransition = { slideOutHorizontally(targetOffsetX = { it }) + fadeOut(tween(300)) }
    ) {
        // Pantalla de Login
        composable(Rutas.LOGIN) {
            LaunchedEffect(Unit) {
                sesionGuardada?.let {
                    navController.navigate(rutaPara(it)) { popUpTo(Rutas.LOGIN) { inclusive = true } }
                }
            }
            PantallaLogin(
                onLoginExitoso = { usuario ->
                    navController.navigate(rutaPara(usuario)) {
                        popUpTo(Rutas.LOGIN) { inclusive = true }
                    }
                },
                onRegistro = { navController.navigate(Rutas.REGISTRO) },
                onRecuperar = { navController.navigate(Rutas.RECUPERAR) }
            )
        }

        composable(Rutas.REGISTRO) {
            PantallaRegistro(
                onVolver = { navController.popBackStack() },
                onRegistrado = { navController.popBackStack() }
            )
        }

        composable(Rutas.RECUPERAR) {
            PantallaRecuperar(
                onVolver = { navController.popBackStack() },
                onRecuperada = { navController.popBackStack() }
            )
        }

        composable(Rutas.PERFIL) {
            PantallaPerfil(onVolver = { navController.popBackStack() })
        }

        composable(
            route = Rutas.ADMIN,
            arguments = listOf(navArgument("usuario") { type = NavType.StringType })
        ) {
            PantallaAdmin(
                onVerGranjas = { navController.navigate(Rutas.GRANJAS) },
                onVerAlertas = { navController.navigate(Rutas.ALERTAS) },
                onCerrarSesion = cerrarSesion,
                onPerfil = { navController.navigate(Rutas.PERFIL) }
            )
        }

        // Pantalla Operario
        composable(
            route = Rutas.OPERARIO,
            arguments = listOf(navArgument("usuario") { type = NavType.StringType })
        ) {
            PantallaOperario(
                onVerGranjas = { navController.navigate(Rutas.GRANJAS) },
                onVerAlertas = { navController.navigate(Rutas.ALERTAS) },
                onCerrarSesion = cerrarSesion,
                onPerfil = { navController.navigate(Rutas.PERFIL) }
            )
        }

        // Pantalla Supervisor
        composable(
            route = Rutas.SUPERVISOR,
            arguments = listOf(navArgument("usuario") { type = NavType.StringType })
        ) {
            PantallaSupervisor(
                onVerGranjas = { navController.navigate(Rutas.GRANJAS) },
                onCerrarSesion = cerrarSesion,
                onPerfil = { navController.navigate(Rutas.PERFIL) }
            )
        }

        // Pantalla Jefatura
        composable(
            route = Rutas.JEFATURA,
            arguments = listOf(navArgument("usuario") { type = NavType.StringType })
        ) {
            PantallaJefatura(
                onVerGranjas = { navController.navigate(Rutas.GRANJAS) },
                onVerAlertas = { navController.navigate(Rutas.ALERTAS) },
                onCerrarSesion = cerrarSesion,
                onPerfil = { navController.navigate(Rutas.PERFIL) }
            )
        }

        // Pantalla Granjas
        composable(Rutas.GRANJAS) {
            PantallaGranjas(
                onVolver = { navController.popBackStack() }
            )
        }

        // Pantalla Alertas
        composable(Rutas.ALERTAS) {
            PantallaAlertas(
                onVolver = { navController.popBackStack() }
            )
        }
    }
}

package com.duoc.monitorsilos.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.monitorsilos.data.PreferencesManager
import com.duoc.monitorsilos.data.repository.UsuarioRepository
import com.duoc.monitorsilos.model.Usuario
import com.duoc.monitorsilos.utils.mensajeAmigable
import kotlinx.coroutines.launch
import retrofit2.HttpException

class LoginViewModel(
    private val repository: UsuarioRepository = UsuarioRepository()
) : ViewModel() {
    var nombreInput by mutableStateOf("")
    var passwordInput by mutableStateOf("")

    // Estados de error visual
    var errorNombre by mutableStateOf<String?>(null)
    var errorPassword by mutableStateOf<String?>(null)
    var errorLoginGeneral by mutableStateOf<String?>(null)
    var cargando by mutableStateOf(false)

    fun verificarSesionGuardada(context: Context): Usuario? = PreferencesManager(context).obtenerSesion()

    /** Valida los campos y, si son correctos, autentica contra el microservicio (POST /api/auth/login). */
    fun autenticar(context: Context, onExito: (Usuario) -> Unit) {
        errorNombre = null
        errorPassword = null
        errorLoginGeneral = null

        val nombre = nombreInput.trim()
        errorNombre = if (nombre.isEmpty()) "El nombre de usuario no puede estar vacío" else null
        errorPassword = if (passwordInput.isEmpty()) "La contraseña no puede estar vacía" else null
        if (errorNombre != null || errorPassword != null) return

        viewModelScope.launch {
            cargando = true
            repository.login(nombre, passwordInput)
                .onSuccess { usuario ->
                    PreferencesManager(context).guardarSesion(usuario)
                    onExito(usuario)
                }
                .onFailure {
                    errorLoginGeneral =
                        if (it is HttpException && it.code() == 401) "Usuario o contraseña incorrectos"
                        else it.mensajeAmigable()
                }
            cargando = false
        }
    }

    fun cerrarSesion(context: Context) {
        PreferencesManager(context).cerrarSesion()
    }
}

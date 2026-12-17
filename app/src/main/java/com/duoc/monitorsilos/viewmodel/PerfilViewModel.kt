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

/** Modificación de perfil: cambia nombre y, opcionalmente, la contraseña (PUT /api/usuarios/{id}). */
class PerfilViewModel(
    private val repository: UsuarioRepository = UsuarioRepository()
) : ViewModel() {
    var nombre by mutableStateOf("")
    var password by mutableStateOf("")

    var errorNombre by mutableStateOf<String?>(null)
    var errorPassword by mutableStateOf<String?>(null)
    var mensajeExito by mutableStateOf<String?>(null)
    var errorGeneral by mutableStateOf<String?>(null)
    var cargando by mutableStateOf(false)

    fun iniciar(usuario: Usuario) {
        if (nombre.isEmpty()) nombre = usuario.nombre
    }

    fun validar(): Boolean {
        errorNombre = if (nombre.trim().length < 3) "Mínimo 3 caracteres" else null
        errorPassword = if (password.isNotEmpty() && password.length < 6) "Mínimo 6 caracteres" else null
        return errorNombre == null && errorPassword == null
    }

    fun guardar(context: Context, usuario: Usuario) {
        mensajeExito = null
        errorGeneral = null
        if (!validar()) return
        viewModelScope.launch {
            cargando = true
            repository.actualizarPerfil(usuario.id, nombre.trim(), password)
                .onSuccess {
                    PreferencesManager(context).guardarSesion(usuario.copy(nombre = it.nombre))
                    password = ""
                    mensajeExito = "Perfil actualizado"
                }
                .onFailure {
                    if (it is HttpException && it.code() == 409) errorNombre = "Ese nombre ya está en uso"
                    else errorGeneral = it.mensajeAmigable()
                }
            cargando = false
        }
    }
}

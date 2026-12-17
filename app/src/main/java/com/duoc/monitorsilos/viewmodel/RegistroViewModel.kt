package com.duoc.monitorsilos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.monitorsilos.data.repository.UsuarioRepository
import com.duoc.monitorsilos.utils.mensajeAmigable
import kotlinx.coroutines.launch
import retrofit2.HttpException

class RegistroViewModel(
    private val repository: UsuarioRepository = UsuarioRepository()
) : ViewModel() {
    var nombre by mutableStateOf("")
    var password by mutableStateOf("")
    var confirmar by mutableStateOf("")
    var pregunta by mutableStateOf("")
    var respuesta by mutableStateOf("")

    var errorNombre by mutableStateOf<String?>(null)
    var errorPassword by mutableStateOf<String?>(null)
    var errorConfirmar by mutableStateOf<String?>(null)
    var errorPregunta by mutableStateOf<String?>(null)
    var errorRespuesta by mutableStateOf<String?>(null)
    var errorGeneral by mutableStateOf<String?>(null)
    var cargando by mutableStateOf(false)

    /** Reglas de validación por campo (lógica separada de la UI). */
    fun validar(): Boolean {
        errorNombre = if (nombre.trim().length < 3) "Mínimo 3 caracteres" else null
        errorPassword = if (password.length < 6) "Mínimo 6 caracteres" else null
        errorConfirmar = if (confirmar != password) "Las contraseñas no coinciden" else null
        errorPregunta = if (pregunta.isBlank()) "Escribe una pregunta secreta" else null
        errorRespuesta = if (respuesta.isBlank()) "Escribe la respuesta secreta" else null
        return listOf(errorNombre, errorPassword, errorConfirmar, errorPregunta, errorRespuesta).all { it == null }
    }

    fun registrar(onExito: () -> Unit) {
        errorGeneral = null
        if (!validar()) return
        viewModelScope.launch {
            cargando = true
            repository.registrar(nombre.trim(), password, pregunta.trim(), respuesta.trim())
                .onSuccess { onExito() }
                .onFailure {
                    errorGeneral =
                        if (it is HttpException && it.code() == 409) "Ese nombre de usuario ya está registrado"
                        else it.mensajeAmigable()
                }
            cargando = false
        }
    }
}

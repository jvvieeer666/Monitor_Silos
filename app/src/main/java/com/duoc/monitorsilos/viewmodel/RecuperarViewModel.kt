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

/** Recuperación de contraseña en dos pasos: 1) buscar la pregunta secreta, 2) responder y fijar la nueva clave. */
class RecuperarViewModel(
    private val repository: UsuarioRepository = UsuarioRepository()
) : ViewModel() {
    var nombre by mutableStateOf("")
    var respuesta by mutableStateOf("")
    var nuevaPassword by mutableStateOf("")
    var pregunta by mutableStateOf<String?>(null)

    var errorNombre by mutableStateOf<String?>(null)
    var errorRespuesta by mutableStateOf<String?>(null)
    var errorPassword by mutableStateOf<String?>(null)
    var errorGeneral by mutableStateOf<String?>(null)
    var cargando by mutableStateOf(false)

    fun buscarPregunta() {
        errorNombre = if (nombre.isBlank()) "Ingresa tu nombre de usuario" else null
        errorGeneral = null
        if (errorNombre != null) return
        viewModelScope.launch {
            cargando = true
            repository.obtenerPregunta(nombre.trim())
                .onSuccess { pregunta = it }
                .onFailure {
                    if (it is HttpException && it.code() == 404) errorNombre = "Usuario no encontrado"
                    else errorGeneral = it.mensajeAmigable()
                }
            cargando = false
        }
    }

    fun recuperar(onExito: () -> Unit) {
        errorRespuesta = if (respuesta.isBlank()) "Escribe tu respuesta secreta" else null
        errorPassword = if (nuevaPassword.length < 6) "Mínimo 6 caracteres" else null
        errorGeneral = null
        if (errorRespuesta != null || errorPassword != null) return
        viewModelScope.launch {
            cargando = true
            repository.recuperar(nombre.trim(), respuesta, nuevaPassword)
                .onSuccess { onExito() }
                .onFailure {
                    if (it is HttpException && it.code() == 401) errorRespuesta = "Respuesta incorrecta"
                    else errorGeneral = it.mensajeAmigable()
                }
            cargando = false
        }
    }
}

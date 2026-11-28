package com.duoc.monitorsilos.utils

import retrofit2.HttpException
import java.io.IOException

/** Estado de una pantalla que carga datos desde la red. */
sealed interface Estado<out T> {
    data object Cargando : Estado<Nothing>
    data class Exito<T>(val datos: T) : Estado<T>
    data class Error(val mensaje: String) : Estado<Nothing>
}

/** Convierte una excepción de red en un mensaje entendible para el usuario. */
fun Throwable.mensajeAmigable(): String = when (this) {
    is HttpException -> "Error del servidor (código ${code()})"
    is IOException -> "No se pudo conectar con el servidor. Verifica que los microservicios estén activos."
    else -> message ?: "Error desconocido"
}

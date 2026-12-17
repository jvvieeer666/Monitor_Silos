package com.duoc.monitorsilos.data.repository

import com.duoc.monitorsilos.data.remote.LoginRequest
import com.duoc.monitorsilos.data.remote.PerfilRequest
import com.duoc.monitorsilos.data.remote.RecuperarRequest
import com.duoc.monitorsilos.data.remote.RegistroRequest
import com.duoc.monitorsilos.data.remote.RetrofitClient
import com.duoc.monitorsilos.data.remote.SilosApi
import com.duoc.monitorsilos.model.Rol
import com.duoc.monitorsilos.model.Usuario
import retrofit2.HttpException

class UsuarioRepository(
    private val api: SilosApi = RetrofitClient.silosApi
) {
    suspend fun login(nombre: String, password: String): Result<Usuario> =
        runCatching { api.login(LoginRequest(nombre, password)) }

    suspend fun registrar(nombre: String, password: String, pregunta: String, respuesta: String): Result<Usuario> =
        runCatching { api.registrar(RegistroRequest(nombre, password, pregunta, respuesta)) }

    suspend fun obtenerPregunta(nombre: String): Result<String> =
        runCatching { api.obtenerPregunta(nombre).string() }

    suspend fun recuperar(nombre: String, respuesta: String, nuevaPassword: String): Result<Unit> = runCatching {
        val r = api.recuperar(RecuperarRequest(nombre, respuesta, nuevaPassword))
        if (!r.isSuccessful) throw HttpException(r)
    }

    suspend fun obtenerUsuarios(): Result<List<Usuario>> = runCatching { api.obtenerUsuarios() }

    suspend fun actualizarPerfil(id: Int, nombre: String, password: String?): Result<Usuario> =
        runCatching { api.actualizarPerfil(id, PerfilRequest(nombre, password?.ifBlank { null })) }

    suspend fun cambiarRol(id: Int, rol: Rol): Result<Usuario> = runCatching { api.cambiarRol(id, rol) }

    suspend fun eliminarUsuario(id: Int): Result<Unit> = runCatching {
        val r = api.eliminarUsuario(id)
        if (!r.isSuccessful) throw HttpException(r)
    }
}

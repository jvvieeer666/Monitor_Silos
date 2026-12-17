package com.duoc.monitorsilos.data.remote

import com.duoc.monitorsilos.model.Granja
import com.duoc.monitorsilos.model.Silo
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PATCH
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import com.duoc.monitorsilos.model.Rol
import com.duoc.monitorsilos.model.Usuario
import okhttp3.ResponseBody

/** Microservicio silos-service (puerto 9098) */
interface SilosApi {

    @GET("api/granjas")
    suspend fun obtenerGranjas(): List<Granja>

    @GET("api/silos")
    suspend fun obtenerSilos(): List<Silo>

    @GET("api/silos/{id}")
    suspend fun obtenerSilo(@Path("id") id: Int): Silo

    @POST("api/silos")
    suspend fun crearSilo(@Body silo: Silo): Silo

    @PUT("api/silos/{id}")
    suspend fun actualizarSilo(@Path("id") id: Int, @Body silo: Silo): Silo

    @DELETE("api/silos/{id}")
    suspend fun eliminarSilo(@Path("id") id: Int): Response<Unit>

    // ---- Usuarios y autenticación ----
    @POST("api/auth/login")
    suspend fun login(@Body datos: LoginRequest): Usuario

    @POST("api/auth/registro")
    suspend fun registrar(@Body datos: RegistroRequest): Usuario

    /** El backend devuelve la pregunta como texto plano, por eso ResponseBody. */
    @GET("api/auth/pregunta")
    suspend fun obtenerPregunta(@Query("nombre") nombre: String): ResponseBody

    @POST("api/auth/recuperar")
    suspend fun recuperar(@Body datos: RecuperarRequest): Response<Unit>

    @GET("api/usuarios")
    suspend fun obtenerUsuarios(): List<Usuario>

    @PUT("api/usuarios/{id}")
    suspend fun actualizarPerfil(@Path("id") id: Int, @Body datos: PerfilRequest): Usuario

    @PATCH("api/usuarios/{id}/rol")
    suspend fun cambiarRol(@Path("id") id: Int, @Query("rol") rol: Rol): Usuario

    @DELETE("api/usuarios/{id}")
    suspend fun eliminarUsuario(@Path("id") id: Int): Response<Unit>
}

data class LoginRequest(val nombre: String, val password: String)
data class RegistroRequest(val nombre: String, val password: String, val pregunta: String, val respuesta: String)
data class RecuperarRequest(val nombre: String, val respuesta: String, val nuevaPassword: String)
data class PerfilRequest(val nombre: String, val password: String?)

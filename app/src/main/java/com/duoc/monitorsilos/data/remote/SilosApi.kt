package com.duoc.monitorsilos.data.remote

import com.duoc.monitorsilos.model.Granja
import com.duoc.monitorsilos.model.Silo
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** Microservicio silos-service (puerto 8081) */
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
}

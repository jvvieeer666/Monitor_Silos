package com.duoc.monitorsilos.data.remote

import com.duoc.monitorsilos.model.Alerta
import com.duoc.monitorsilos.model.Movimiento
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** Microservicio movimientos-service (puerto 8082) */
interface MovimientosApi {

    // ---- Movimientos (CRUD completo) ----
    @GET("api/movimientos")
    suspend fun obtenerMovimientos(): List<Movimiento>

    @POST("api/movimientos")
    suspend fun crearMovimiento(@Body movimiento: Movimiento): Movimiento

    @PUT("api/movimientos/{id}")
    suspend fun actualizarMovimiento(@Path("id") id: Int, @Body movimiento: Movimiento): Movimiento

    @DELETE("api/movimientos/{id}")
    suspend fun eliminarMovimiento(@Path("id") id: Int): Response<Unit>

    // ---- Alertas ----
    @GET("api/alertas")
    suspend fun obtenerAlertas(): List<Alerta>

    @PATCH("api/alertas/{id}/atender")
    suspend fun atenderAlerta(@Path("id") id: Int): Alerta

    @DELETE("api/alertas/{id}")
    suspend fun eliminarAlerta(@Path("id") id: Int): Response<Unit>
}

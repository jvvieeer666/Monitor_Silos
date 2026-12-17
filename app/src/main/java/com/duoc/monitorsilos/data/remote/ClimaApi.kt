package com.duoc.monitorsilos.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * API externa: Open-Meteo (https://open-meteo.com)
 * Ejemplo: GET https://api.open-meteo.com/v1/forecast?latitude=-33.69&longitude=-71.21
 *          &current=temperature_2m,relative_humidity_2m,wind_speed_10m
 */
interface ClimaApi {
    @GET("v1/forecast")
    suspend fun obtenerClima(
        @Query("latitude") latitud: Double,
        @Query("longitude") longitud: Double,
        @Query("current") actual: String = "temperature_2m,relative_humidity_2m,wind_speed_10m"
    ): ClimaResponse
}

data class ClimaResponse(
    val current: ClimaActual
)

data class ClimaActual(
    @SerializedName("temperature_2m") val temperatura: Double,
    @SerializedName("relative_humidity_2m") val humedad: Double,
    @SerializedName("wind_speed_10m") val viento: Double
)

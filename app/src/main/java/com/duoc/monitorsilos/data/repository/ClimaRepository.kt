package com.duoc.monitorsilos.data.repository

import com.duoc.monitorsilos.data.remote.ClimaActual
import com.duoc.monitorsilos.data.remote.ClimaApi
import com.duoc.monitorsilos.data.remote.RetrofitClient

class ClimaRepository(
    private val api: ClimaApi = RetrofitClient.climaApi
) {
    suspend fun obtenerClima(latitud: Double, longitud: Double): Result<ClimaActual> =
        runCatching { api.obtenerClima(latitud, longitud).current }
}

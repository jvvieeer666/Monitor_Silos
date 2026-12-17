package com.duoc.monitorsilos.data.repository

import com.duoc.monitorsilos.data.remote.RetrofitClient
import com.duoc.monitorsilos.data.remote.SilosApi
import com.duoc.monitorsilos.model.Granja
import com.duoc.monitorsilos.model.Silo
import retrofit2.HttpException

class SiloRepository(
    private val api: SilosApi = RetrofitClient.silosApi
) {
    suspend fun obtenerGranjas(): Result<List<Granja>> = runCatching { api.obtenerGranjas() }

    suspend fun obtenerSilos(): Result<List<Silo>> = runCatching { api.obtenerSilos() }

    suspend fun obtenerSilo(id: Int): Result<Silo> = runCatching { api.obtenerSilo(id) }

    suspend fun crearSilo(silo: Silo): Result<Silo> = runCatching { api.crearSilo(silo) }

    suspend fun actualizarSilo(id: Int, silo: Silo): Result<Silo> = runCatching { api.actualizarSilo(id, silo) }

    suspend fun eliminarSilo(id: Int): Result<Unit> = runCatching {
        val respuesta = api.eliminarSilo(id)
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
    }
}

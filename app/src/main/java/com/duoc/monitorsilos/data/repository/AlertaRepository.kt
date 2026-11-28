package com.duoc.monitorsilos.data.repository

import com.duoc.monitorsilos.data.remote.MovimientosApi
import com.duoc.monitorsilos.data.remote.RetrofitClient
import com.duoc.monitorsilos.model.Alerta
import retrofit2.HttpException

class AlertaRepository(
    private val api: MovimientosApi = RetrofitClient.movimientosApi
) {
    suspend fun obtenerAlertas(): Result<List<Alerta>> = runCatching { api.obtenerAlertas() }

    suspend fun atenderAlerta(id: Int): Result<Alerta> = runCatching { api.atenderAlerta(id) }

    suspend fun eliminarAlerta(id: Int): Result<Unit> = runCatching {
        val respuesta = api.eliminarAlerta(id)
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
    }
}

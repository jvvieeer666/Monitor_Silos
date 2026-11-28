package com.duoc.monitorsilos.data.repository

import com.duoc.monitorsilos.data.remote.MovimientosApi
import com.duoc.monitorsilos.data.remote.RetrofitClient
import com.duoc.monitorsilos.model.Movimiento
import retrofit2.HttpException

class MovimientoRepository(
    private val api: MovimientosApi = RetrofitClient.movimientosApi
) {
    suspend fun obtenerMovimientos(): Result<List<Movimiento>> = runCatching { api.obtenerMovimientos() }

    suspend fun crearMovimiento(movimiento: Movimiento): Result<Movimiento> =
        runCatching { api.crearMovimiento(movimiento) }

    suspend fun actualizarMovimiento(id: Int, movimiento: Movimiento): Result<Movimiento> =
        runCatching { api.actualizarMovimiento(id, movimiento) }

    suspend fun eliminarMovimiento(id: Int): Result<Unit> = runCatching {
        val respuesta = api.eliminarMovimiento(id)
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
    }
}

package com.duoc.monitorsilos.model

data class Movimiento(
    val id: Int,
    val siloId: Int,
    val tipo: TipoMovimiento,
    val cantidadKg: Double,
    val fecha: String,
    val operario: String,
    val fotoUri: String? = null
)

enum class TipoMovimiento {
    CARGA,
    DESCARGA,
    CONSUMO
}


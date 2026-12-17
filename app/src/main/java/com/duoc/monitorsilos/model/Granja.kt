package com.duoc.monitorsilos.model

data class Granja(
    val id: Int,
    val nombre: String,
    val ubicacion: String,
    val silos: List<Silo> = emptyList(),
    val latitud: Double = 0.0,
    val longitud: Double = 0.0
)

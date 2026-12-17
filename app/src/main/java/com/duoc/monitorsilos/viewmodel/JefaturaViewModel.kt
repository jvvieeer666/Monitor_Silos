package com.duoc.monitorsilos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.monitorsilos.data.repository.MovimientoRepository
import com.duoc.monitorsilos.data.repository.SiloRepository
import com.duoc.monitorsilos.model.Movimiento
import com.duoc.monitorsilos.utils.Estado
import com.duoc.monitorsilos.utils.mensajeAmigable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ResumenGeneral(val totalGranjas: Int, val totalSilos: Int)

class JefaturaViewModel(
    private val movimientoRepository: MovimientoRepository = MovimientoRepository(),
    private val siloRepository: SiloRepository = SiloRepository()
) : ViewModel() {

    private val _movimientos = MutableStateFlow<Estado<List<Movimiento>>>(Estado.Cargando)
    val movimientos: StateFlow<Estado<List<Movimiento>>> = _movimientos.asStateFlow()

    private val _resumen = MutableStateFlow<ResumenGeneral?>(null)
    val resumen: StateFlow<ResumenGeneral?> = _resumen.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _movimientos.value = Estado.Cargando
            movimientoRepository.obtenerMovimientos()
                .onSuccess { _movimientos.value = Estado.Exito(it) }
                .onFailure { _movimientos.value = Estado.Error(it.mensajeAmigable()) }

            siloRepository.obtenerGranjas()
                .onSuccess { granjas ->
                    _resumen.value = ResumenGeneral(
                        totalGranjas = granjas.size,
                        totalSilos = granjas.sumOf { it.silos.size }
                    )
                }
        }
    }

    /** UPDATE: corrige la cantidad de un movimiento (PUT /api/movimientos/{id}). */
    fun editarCantidad(movimiento: Movimiento, nuevaCantidad: Double) {
        viewModelScope.launch {
            movimientoRepository.actualizarMovimiento(movimiento.id, movimiento.copy(cantidadKg = nuevaCantidad))
                .onSuccess {
                    _mensaje.value = "Movimiento actualizado"
                    cargar()
                }
                .onFailure { _mensaje.value = it.mensajeAmigable() }
        }
    }

    /** DELETE: elimina un movimiento (DELETE /api/movimientos/{id}). */
    fun eliminar(movimientoId: Int) {
        viewModelScope.launch {
            movimientoRepository.eliminarMovimiento(movimientoId)
                .onSuccess {
                    _mensaje.value = "Movimiento eliminado"
                    cargar()
                }
                .onFailure { _mensaje.value = it.mensajeAmigable() }
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }
}

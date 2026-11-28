package com.duoc.monitorsilos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.monitorsilos.data.repository.MovimientoRepository
import com.duoc.monitorsilos.data.repository.SiloRepository
import com.duoc.monitorsilos.model.Movimiento
import com.duoc.monitorsilos.model.TipoMovimiento
import com.duoc.monitorsilos.utils.mensajeAmigable
import kotlinx.coroutines.launch
import retrofit2.HttpException

class OperarioViewModel(
    private val siloRepository: SiloRepository = SiloRepository(),
    private val movimientoRepository: MovimientoRepository = MovimientoRepository()
) : ViewModel() {

    var siloIdInput by mutableStateOf("")
    var cantidadInput by mutableStateOf("")
    var tipoMovimientoSeleccionado by mutableStateOf(TipoMovimiento.CARGA)
    var operarioNombreInput by mutableStateOf("")
    var fotoUriCaptured by mutableStateOf<String?>(null)

    var errorSiloId by mutableStateOf<String?>(null)
    var errorCantidad by mutableStateOf<String?>(null)
    var errorOperario by mutableStateOf<String?>(null)
    var mensajeExito by mutableStateOf<String?>(null)
    var mensajeError by mutableStateOf<String?>(null)
    var cargando by mutableStateOf(false)

    /** Valida el formulario y, si es correcto, envía el movimiento al microservicio. */
    fun validarYRegistrar(): Boolean {
        mensajeExito = null
        mensajeError = null

        val siloId = siloIdInput.toIntOrNull()?.takeIf { it > 0 }
        val cantidad = cantidadInput.toDoubleOrNull()?.takeIf { it > 0 }
        val operario = operarioNombreInput.trim()

        errorSiloId = if (siloId == null) "Ingrese un ID de silo válido (Ej: 1 al 6)" else null
        errorCantidad = if (cantidad == null) "Ingrese una cantidad válida mayor a 0 kg" else null
        errorOperario = if (operario.isEmpty()) "El nombre del operario es requerido" else null

        if (siloId == null || cantidad == null || operario.isEmpty()) return false

        registrar(siloId, cantidad, operario)
        return true
    }

    private fun registrar(siloId: Int, cantidad: Double, operario: String) {
        viewModelScope.launch {
            cargando = true

            // 1. Verificar que el silo exista en el microservicio
            val silo = siloRepository.obtenerSilo(siloId)
            if (silo.isFailure) {
                val error = silo.exceptionOrNull()
                if (error is HttpException && error.code() == 404) {
                    errorSiloId = "Silo no encontrado"
                } else {
                    mensajeError = error?.mensajeAmigable()
                }
                cargando = false
                return@launch
            }

            // 2. Crear el movimiento (POST). El servidor asigna id y fecha.
            val nuevo = Movimiento(
                id = 0,
                siloId = siloId,
                tipo = tipoMovimientoSeleccionado,
                cantidadKg = cantidad,
                fecha = "",
                operario = operario,
                fotoUri = fotoUriCaptured
            )
            movimientoRepository.crearMovimiento(nuevo)
                .onSuccess {
                    siloIdInput = ""
                    cantidadInput = ""
                    operarioNombreInput = ""
                    fotoUriCaptured = null
                    mensajeExito = "¡Movimiento y foto registrados con éxito!"
                }
                .onFailure { mensajeError = it.mensajeAmigable() }

            cargando = false
        }
    }
}

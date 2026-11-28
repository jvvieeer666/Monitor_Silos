package com.duoc.monitorsilos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.monitorsilos.data.remote.ClimaActual
import com.duoc.monitorsilos.data.repository.ClimaRepository
import com.duoc.monitorsilos.data.repository.SiloRepository
import com.duoc.monitorsilos.model.Granja
import com.duoc.monitorsilos.utils.Estado
import com.duoc.monitorsilos.utils.mensajeAmigable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GranjasViewModel(
    private val siloRepository: SiloRepository = SiloRepository(),
    private val climaRepository: ClimaRepository = ClimaRepository()
) : ViewModel() {

    private val _granjas = MutableStateFlow<Estado<List<Granja>>>(Estado.Cargando)
    val granjas: StateFlow<Estado<List<Granja>>> = _granjas.asStateFlow()

    // Clima por id de granja (API externa). Si falla, simplemente no aparece.
    private val _clima = MutableStateFlow<Map<Int, ClimaActual>>(emptyMap())
    val clima: StateFlow<Map<Int, ClimaActual>> = _clima.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _granjas.value = Estado.Cargando
            siloRepository.obtenerGranjas()
                .onSuccess { lista ->
                    _granjas.value = Estado.Exito(lista)
                    cargarClima(lista)
                }
                .onFailure { _granjas.value = Estado.Error(it.mensajeAmigable()) }
        }
    }

    private fun cargarClima(granjas: List<Granja>) {
        granjas.forEach { granja ->
            viewModelScope.launch {
                climaRepository.obtenerClima(granja.latitud, granja.longitud)
                    .onSuccess { actual -> _clima.update { it + (granja.id to actual) } }
            }
        }
    }
}

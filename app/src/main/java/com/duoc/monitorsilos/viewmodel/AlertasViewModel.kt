package com.duoc.monitorsilos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.monitorsilos.data.repository.AlertaRepository
import com.duoc.monitorsilos.model.Alerta
import com.duoc.monitorsilos.utils.Estado
import com.duoc.monitorsilos.utils.mensajeAmigable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AlertasViewModel(
    private val repository: AlertaRepository = AlertaRepository()
) : ViewModel() {

    private val _alertas = MutableStateFlow<Estado<List<Alerta>>>(Estado.Cargando)
    val alertas: StateFlow<Estado<List<Alerta>>> = _alertas.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _alertas.value = Estado.Cargando
            repository.obtenerAlertas()
                .onSuccess { _alertas.value = Estado.Exito(it) }
                .onFailure { _alertas.value = Estado.Error(it.mensajeAmigable()) }
        }
    }

    /** UPDATE: el supervisor coordina la reposición (PATCH /api/alertas/{id}/atender). */
    fun atender(alertaId: Int) {
        viewModelScope.launch {
            repository.atenderAlerta(alertaId)
                .onSuccess {
                    _mensaje.value = "Reposición coordinada"
                    cargar()
                }
                .onFailure { _mensaje.value = it.mensajeAmigable() }
        }
    }

    /** DELETE: elimina una alerta (DELETE /api/alertas/{id}). */
    fun eliminar(alertaId: Int) {
        viewModelScope.launch {
            repository.eliminarAlerta(alertaId)
                .onSuccess {
                    _mensaje.value = "Alerta eliminada"
                    cargar()
                }
                .onFailure { _mensaje.value = it.mensajeAmigable() }
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }
}

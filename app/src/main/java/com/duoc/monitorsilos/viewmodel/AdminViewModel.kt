package com.duoc.monitorsilos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.monitorsilos.data.repository.UsuarioRepository
import com.duoc.monitorsilos.model.Rol
import com.duoc.monitorsilos.model.Usuario
import com.duoc.monitorsilos.utils.Estado
import com.duoc.monitorsilos.utils.mensajeAmigable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Panel del administrador: lista usuarios, cambia su rol y los elimina. */
class AdminViewModel(
    private val repository: UsuarioRepository = UsuarioRepository()
) : ViewModel() {

    private val _usuarios = MutableStateFlow<Estado<List<Usuario>>>(Estado.Cargando)
    val usuarios: StateFlow<Estado<List<Usuario>>> = _usuarios.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _usuarios.value = Estado.Cargando
            repository.obtenerUsuarios()
                .onSuccess { _usuarios.value = Estado.Exito(it) }
                .onFailure { _usuarios.value = Estado.Error(it.mensajeAmigable()) }
        }
    }

    fun cambiarRol(usuario: Usuario, rol: Rol) {
        if (usuario.rol == rol) return
        viewModelScope.launch {
            repository.cambiarRol(usuario.id, rol)
                .onSuccess {
                    _mensaje.value = "Rol de ${usuario.nombre} cambiado a ${rol.name}"
                    cargar()
                }
                .onFailure { _mensaje.value = it.mensajeAmigable() }
        }
    }

    fun eliminar(usuario: Usuario) {
        viewModelScope.launch {
            repository.eliminarUsuario(usuario.id)
                .onSuccess {
                    _mensaje.value = "Usuario eliminado"
                    cargar()
                }
                .onFailure { _mensaje.value = it.mensajeAmigable() }
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }
}

package com.duoc.monitorsilos.viewmodel

import android.content.Context
import com.duoc.monitorsilos.data.PreferencesManager
import com.duoc.monitorsilos.model.Rol
import com.duoc.monitorsilos.model.Usuario
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.unmockkAll
import io.mockk.verify
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class LoginViewModelTest {

    private val context = mockk<Context>(relaxed = true)
    private lateinit var vm: LoginViewModel

    @Before
    fun setUp() {
        mockkConstructor(PreferencesManager::class)
        every { anyConstructed<PreferencesManager>().guardarSesion(any()) } just Runs
        every { anyConstructed<PreferencesManager>().cerrarSesion() } just Runs
        vm = LoginViewModel()
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `nombre vacio muestra error`() {
        var exito = false
        vm.nombreInput = "   "

        vm.autenticar(context) { exito = true }

        assertNotNull(vm.errorNombre)
        assertFalse(exito)
    }

    @Test
    fun `usuario inexistente muestra error general`() {
        var exito = false
        vm.nombreInput = "Pedro Desconocido"

        vm.autenticar(context) { exito = true }

        assertNotNull(vm.errorLoginGeneral)
        assertFalse(exito)
    }

    @Test
    fun `usuario con rol incorrecto no puede ingresar`() {
        var exito = false
        vm.nombreInput = "Carlos Silva"
        vm.rolSeleccionado = Rol.OPERARIO

        vm.autenticar(context) { exito = true }

        assertNotNull(vm.errorLoginGeneral)
        assertFalse(exito)
    }

    @Test
    fun `credenciales validas guardan sesion y ejecutan onExito`() {
        var usuarioLogueado: Usuario? = null
        vm.nombreInput = "  carlos silva "
        vm.rolSeleccionado = Rol.SUPERVISOR

        vm.autenticar(context) { usuarioLogueado = it }

        assertEquals("Carlos Silva", usuarioLogueado?.nombre)
        assertEquals(Rol.SUPERVISOR, usuarioLogueado?.rol)
        assertNull(vm.errorNombre)
        assertNull(vm.errorLoginGeneral)
        verify { anyConstructed<PreferencesManager>().guardarSesion(any()) }
    }

    @Test
    fun `verificarSesionGuardada devuelve el usuario almacenado`() {
        val usuario = Usuario(1, "Juan Pérez", Rol.OPERARIO)
        every { anyConstructed<PreferencesManager>().obtenerSesion() } returns usuario

        assertEquals(usuario, vm.verificarSesionGuardada(context))
    }

    @Test
    fun `cerrarSesion limpia la sesion`() {
        vm.cerrarSesion(context)

        verify { anyConstructed<PreferencesManager>().cerrarSesion() }
    }
}

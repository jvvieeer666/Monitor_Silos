package com.duoc.monitorsilos.viewmodel

import android.content.Context
import com.duoc.monitorsilos.MainDispatcherRule
import com.duoc.monitorsilos.data.PreferencesManager
import com.duoc.monitorsilos.data.repository.UsuarioRepository
import com.duoc.monitorsilos.model.Rol
import com.duoc.monitorsilos.model.Usuario
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.unmockkAll
import io.mockk.verify
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class LoginViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val context = mockk<Context>(relaxed = true)
    private val repo = mockk<UsuarioRepository>()
    private lateinit var vm: LoginViewModel

    @Before
    fun setUp() {
        mockkConstructor(PreferencesManager::class)
        every { anyConstructed<PreferencesManager>().guardarSesion(any()) } just Runs
        every { anyConstructed<PreferencesManager>().cerrarSesion() } just Runs
        vm = LoginViewModel(repo)
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `nombre y contrasena vacios muestran errores`() {
        var exito = false
        vm.nombreInput = "   "
        vm.passwordInput = ""

        vm.autenticar(context) { exito = true }

        assertNotNull(vm.errorNombre)
        assertNotNull(vm.errorPassword)
        assertFalse(exito)
    }

    @Test
    fun `credenciales incorrectas (401) muestran error general`() {
        var exito = false
        vm.nombreInput = "Carlos Silva"
        vm.passwordInput = "mala"
        val http401 = HttpException(Response.error<Usuario>(401, "".toResponseBody(null)))
        coEvery { repo.login("Carlos Silva", "mala") } returns Result.failure(http401)

        vm.autenticar(context) { exito = true }

        assertEquals("Usuario o contraseña incorrectos", vm.errorLoginGeneral)
        assertFalse(exito)
        assertFalse(vm.cargando)
    }

    @Test
    fun `sin conexion muestra mensaje de red`() {
        vm.nombreInput = "Carlos Silva"
        vm.passwordInput = "silos123"
        coEvery { repo.login(any(), any()) } returns Result.failure(IOException("sin red"))

        vm.autenticar(context) { }

        assertTrue(vm.errorLoginGeneral!!.contains("No se pudo conectar"))
    }

    @Test
    fun `credenciales validas guardan sesion y ejecutan onExito`() {
        var usuarioLogueado: Usuario? = null
        vm.nombreInput = "  Carlos Silva "
        vm.passwordInput = "silos123"
        coEvery { repo.login("Carlos Silva", "silos123") } returns
            Result.success(Usuario(3, "Carlos Silva", Rol.SUPERVISOR))

        vm.autenticar(context) { usuarioLogueado = it }

        assertEquals("Carlos Silva", usuarioLogueado?.nombre)
        assertEquals(Rol.SUPERVISOR, usuarioLogueado?.rol)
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

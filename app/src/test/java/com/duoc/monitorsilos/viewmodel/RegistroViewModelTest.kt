package com.duoc.monitorsilos.viewmodel

import com.duoc.monitorsilos.MainDispatcherRule
import com.duoc.monitorsilos.data.repository.UsuarioRepository
import com.duoc.monitorsilos.model.Rol
import com.duoc.monitorsilos.model.Usuario
import io.mockk.coEvery
import io.mockk.mockk
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class RegistroViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repo = mockk<UsuarioRepository>()
    private val vm = RegistroViewModel(repo)

    private fun llenarValido() {
        vm.nombre = "Pedro Rojas"
        vm.password = "clave123"
        vm.confirmar = "clave123"
        vm.pregunta = "Mascota"
        vm.respuesta = "Rex"
    }

    @Test
    fun `formulario vacio muestra todos los errores`() {
        assertFalse(vm.validar())
        assertNotNull(vm.errorNombre)
        assertNotNull(vm.errorPassword)
        assertNotNull(vm.errorPregunta)
        assertNotNull(vm.errorRespuesta)
    }

    @Test
    fun `contrasenas distintas es invalido`() {
        llenarValido()
        vm.confirmar = "otra"

        assertFalse(vm.validar())
        assertNotNull(vm.errorConfirmar)
        assertNull(vm.errorNombre)
    }

    @Test
    fun `contrasena corta es invalida`() {
        llenarValido()
        vm.password = "123"
        vm.confirmar = "123"

        assertFalse(vm.validar())
        assertNotNull(vm.errorPassword)
    }

    @Test
    fun `registro exitoso ejecuta onExito`() {
        llenarValido()
        var exito = false
        coEvery { repo.registrar("Pedro Rojas", "clave123", "Mascota", "Rex") } returns
            Result.success(Usuario(9, "Pedro Rojas", Rol.OPERARIO))

        vm.registrar { exito = true }

        assertTrue(exito)
        assertFalse(vm.cargando)
    }

    @Test
    fun `nombre repetido (409) muestra error general`() {
        llenarValido()
        val http409 = HttpException(Response.error<Usuario>(409, "".toResponseBody(null)))
        coEvery { repo.registrar(any(), any(), any(), any()) } returns Result.failure(http409)

        vm.registrar { }

        assertEquals("Ese nombre de usuario ya está registrado", vm.errorGeneral)
    }
}

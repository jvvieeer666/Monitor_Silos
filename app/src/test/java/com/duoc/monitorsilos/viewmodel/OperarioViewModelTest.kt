package com.duoc.monitorsilos.viewmodel

import com.duoc.monitorsilos.MainDispatcherRule
import com.duoc.monitorsilos.data.repository.MovimientoRepository
import com.duoc.monitorsilos.data.repository.SiloRepository
import com.duoc.monitorsilos.model.EstadoSilo
import com.duoc.monitorsilos.model.Movimiento
import com.duoc.monitorsilos.model.Silo
import com.duoc.monitorsilos.model.TipoMovimiento
import io.mockk.coEvery
import io.mockk.coVerify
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
import java.io.IOException

class OperarioViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val siloRepo = mockk<SiloRepository>()
    private val movRepo = mockk<MovimientoRepository>()
    private val vm = OperarioViewModel(siloRepo, movRepo)

    private val silo = Silo(1, 1, "SILO-A1", 10000.0, 8500.0, "2026-09-25", EstadoSilo.NORMAL)

    private fun llenarFormularioValido() {
        vm.siloIdInput = "1"
        vm.cantidadInput = "500"
        vm.operarioNombreInput = "Juan Pérez"
        vm.tipoMovimientoSeleccionado = TipoMovimiento.CARGA
    }

    @Test
    fun `formulario vacio muestra los tres errores`() {
        val resultado = vm.validarYRegistrar()

        assertFalse(resultado)
        assertNotNull(vm.errorSiloId)
        assertNotNull(vm.errorCantidad)
        assertNotNull(vm.errorOperario)
    }

    @Test
    fun `silo no numerico es invalido`() {
        llenarFormularioValido()
        vm.siloIdInput = "abc"

        assertFalse(vm.validarYRegistrar())
        assertNotNull(vm.errorSiloId)
        assertNull(vm.errorCantidad)
    }

    @Test
    fun `cantidad cero o negativa es invalida`() {
        llenarFormularioValido()
        vm.cantidadInput = "0"
        assertFalse(vm.validarYRegistrar())
        assertNotNull(vm.errorCantidad)

        vm.cantidadInput = "-5"
        assertFalse(vm.validarYRegistrar())
        assertNotNull(vm.errorCantidad)
    }

    @Test
    fun `operario en blanco es invalido`() {
        llenarFormularioValido()
        vm.operarioNombreInput = "   "

        assertFalse(vm.validarYRegistrar())
        assertNotNull(vm.errorOperario)
    }

    @Test
    fun `silo inexistente (404) muestra error en el campo`() {
        llenarFormularioValido()
        val http404 = HttpException(Response.error<Silo>(404, "".toResponseBody(null)))
        coEvery { siloRepo.obtenerSilo(1) } returns Result.failure(http404)

        vm.validarYRegistrar()

        assertEquals("Silo no encontrado", vm.errorSiloId)
        assertFalse(vm.cargando)
    }

    @Test
    fun `sin conexion muestra mensaje de error general`() {
        llenarFormularioValido()
        coEvery { siloRepo.obtenerSilo(1) } returns Result.failure(IOException("sin red"))

        vm.validarYRegistrar()

        assertTrue(vm.mensajeError!!.contains("No se pudo conectar"))
        assertFalse(vm.cargando)
    }

    @Test
    fun `registro exitoso envia el movimiento y limpia el formulario`() {
        llenarFormularioValido()
        coEvery { siloRepo.obtenerSilo(1) } returns Result.success(silo)
        coEvery { movRepo.crearMovimiento(any()) } returns
            Result.success(Movimiento(10, 1, TipoMovimiento.CARGA, 500.0, "2026-09-25 10:00", "Juan Pérez"))

        val resultado = vm.validarYRegistrar()

        assertTrue(resultado)
        coVerify {
            movRepo.crearMovimiento(
                Movimiento(0, 1, TipoMovimiento.CARGA, 500.0, "", "Juan Pérez")
            )
        }
        assertNotNull(vm.mensajeExito)
        assertEquals("", vm.siloIdInput)
        assertEquals("", vm.cantidadInput)
        assertEquals("", vm.operarioNombreInput)
        assertFalse(vm.cargando)
    }

    @Test
    fun `error al crear el movimiento muestra mensaje`() {
        llenarFormularioValido()
        coEvery { siloRepo.obtenerSilo(1) } returns Result.success(silo)
        coEvery { movRepo.crearMovimiento(any()) } returns Result.failure(IOException("x"))

        vm.validarYRegistrar()

        assertNull(vm.mensajeExito)
        assertNotNull(vm.mensajeError)
        assertEquals("500", vm.cantidadInput)
    }
}

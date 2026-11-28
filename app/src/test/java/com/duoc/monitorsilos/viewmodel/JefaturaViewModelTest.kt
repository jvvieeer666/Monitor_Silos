package com.duoc.monitorsilos.viewmodel

import com.duoc.monitorsilos.MainDispatcherRule
import com.duoc.monitorsilos.data.repository.MovimientoRepository
import com.duoc.monitorsilos.data.repository.SiloRepository
import com.duoc.monitorsilos.model.EstadoSilo
import com.duoc.monitorsilos.model.Granja
import com.duoc.monitorsilos.model.Movimiento
import com.duoc.monitorsilos.model.Silo
import com.duoc.monitorsilos.model.TipoMovimiento
import com.duoc.monitorsilos.utils.Estado
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class JefaturaViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val movRepo = mockk<MovimientoRepository>()
    private val siloRepo = mockk<SiloRepository>()

    private val mov = Movimiento(1, 1, TipoMovimiento.CARGA, 5000.0, "2026-09-24 08:00", "Juan Pérez")
    private val silo = Silo(1, 1, "SILO-A1", 10000.0, 8500.0, "2026-09-25", EstadoSilo.NORMAL)
    private val granjas = listOf(Granja(1, "G1", "Ubicación", listOf(silo, silo.copy(id = 2))))

    private fun crearVm(): JefaturaViewModel {
        coEvery { movRepo.obtenerMovimientos() } returns Result.success(listOf(mov))
        coEvery { siloRepo.obtenerGranjas() } returns Result.success(granjas)
        return JefaturaViewModel(movRepo, siloRepo)
    }

    @Test
    fun `carga movimientos y resumen`() {
        val vm = crearVm()

        assertEquals(Estado.Exito(listOf(mov)), vm.movimientos.value)
        assertEquals(ResumenGeneral(totalGranjas = 1, totalSilos = 2), vm.resumen.value)
    }

    @Test
    fun `error al cargar movimientos`() {
        coEvery { movRepo.obtenerMovimientos() } returns Result.failure(IOException("x"))
        coEvery { siloRepo.obtenerGranjas() } returns Result.failure(IOException("x"))

        val vm = JefaturaViewModel(movRepo, siloRepo)

        assertTrue(vm.movimientos.value is Estado.Error)
        assertNull(vm.resumen.value)
    }

    @Test
    fun `editarCantidad envia el movimiento actualizado`() {
        val vm = crearVm()
        coEvery { movRepo.actualizarMovimiento(1, mov.copy(cantidadKg = 300.0)) } returns
            Result.success(mov.copy(cantidadKg = 300.0))

        vm.editarCantidad(mov, 300.0)

        coVerify { movRepo.actualizarMovimiento(1, mov.copy(cantidadKg = 300.0)) }
        assertEquals("Movimiento actualizado", vm.mensaje.value)
    }

    @Test
    fun `editarCantidad con error muestra mensaje`() {
        val vm = crearVm()
        coEvery { movRepo.actualizarMovimiento(any(), any()) } returns Result.failure(IOException("x"))

        vm.editarCantidad(mov, 300.0)

        assertTrue(vm.mensaje.value!!.contains("No se pudo conectar"))
    }

    @Test
    fun `eliminar borra el movimiento y recarga`() {
        val vm = crearVm()
        coEvery { movRepo.eliminarMovimiento(1) } returns Result.success(Unit)

        vm.eliminar(1)

        coVerify { movRepo.eliminarMovimiento(1) }
        assertEquals("Movimiento eliminado", vm.mensaje.value)
    }

    @Test
    fun `eliminar con error muestra mensaje`() {
        val vm = crearVm()
        coEvery { movRepo.eliminarMovimiento(1) } returns Result.failure(IOException("x"))

        vm.eliminar(1)

        assertTrue(vm.mensaje.value!!.contains("No se pudo conectar"))
    }

    @Test
    fun `limpiarMensaje borra el mensaje`() {
        val vm = crearVm()
        coEvery { movRepo.eliminarMovimiento(1) } returns Result.success(Unit)
        vm.eliminar(1)

        vm.limpiarMensaje()

        assertNull(vm.mensaje.value)
    }
}

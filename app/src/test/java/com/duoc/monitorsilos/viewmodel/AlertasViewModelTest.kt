package com.duoc.monitorsilos.viewmodel

import com.duoc.monitorsilos.MainDispatcherRule
import com.duoc.monitorsilos.data.repository.AlertaRepository
import com.duoc.monitorsilos.model.Alerta
import com.duoc.monitorsilos.model.EstadoSilo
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

class AlertasViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repo = mockk<AlertaRepository>()
    private val alertas = listOf(
        Alerta(1, 3, "SILO-A3 en nivel crítico", EstadoSilo.CRITICO, "2026-09-25 20:30"),
        Alerta(2, 2, "SILO-A2 en advertencia", EstadoSilo.ADVERTENCIA, "2026-09-25 20:30")
    )

    @Test
    fun `al iniciar carga las alertas del servidor`() {
        coEvery { repo.obtenerAlertas() } returns Result.success(alertas)

        val vm = AlertasViewModel(repo)

        assertEquals(Estado.Exito(alertas), vm.alertas.value)
    }

    @Test
    fun `si el servidor falla el estado es Error`() {
        coEvery { repo.obtenerAlertas() } returns Result.failure(IOException("sin red"))

        val vm = AlertasViewModel(repo)

        assertTrue(vm.alertas.value is Estado.Error)
    }

    @Test
    fun `atender llama al repositorio y recarga`() {
        coEvery { repo.obtenerAlertas() } returns Result.success(alertas)
        coEvery { repo.atenderAlerta(1) } returns Result.success(alertas[0].copy(atendida = true))
        val vm = AlertasViewModel(repo)

        vm.atender(1)

        coVerify { repo.atenderAlerta(1) }
        coVerify(exactly = 2) { repo.obtenerAlertas() }
        assertEquals("Reposición coordinada", vm.mensaje.value)
    }

    @Test
    fun `atender con error muestra mensaje`() {
        coEvery { repo.obtenerAlertas() } returns Result.success(alertas)
        coEvery { repo.atenderAlerta(1) } returns Result.failure(IOException("sin red"))
        val vm = AlertasViewModel(repo)

        vm.atender(1)

        assertTrue(vm.mensaje.value!!.contains("No se pudo conectar"))
    }

    @Test
    fun `eliminar llama al repositorio y recarga`() {
        coEvery { repo.obtenerAlertas() } returns Result.success(alertas)
        coEvery { repo.eliminarAlerta(2) } returns Result.success(Unit)
        val vm = AlertasViewModel(repo)

        vm.eliminar(2)

        coVerify { repo.eliminarAlerta(2) }
        assertEquals("Alerta eliminada", vm.mensaje.value)
    }

    @Test
    fun `eliminar con error muestra mensaje`() {
        coEvery { repo.obtenerAlertas() } returns Result.success(alertas)
        coEvery { repo.eliminarAlerta(2) } returns Result.failure(IOException("x"))
        val vm = AlertasViewModel(repo)

        vm.eliminar(2)

        assertTrue(vm.mensaje.value!!.contains("No se pudo conectar"))
    }

    @Test
    fun `limpiarMensaje borra el mensaje`() {
        coEvery { repo.obtenerAlertas() } returns Result.success(alertas)
        coEvery { repo.eliminarAlerta(2) } returns Result.success(Unit)
        val vm = AlertasViewModel(repo)
        vm.eliminar(2)

        vm.limpiarMensaje()

        assertNull(vm.mensaje.value)
    }
}

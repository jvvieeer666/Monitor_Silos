package com.duoc.monitorsilos.viewmodel

import com.duoc.monitorsilos.MainDispatcherRule
import com.duoc.monitorsilos.data.remote.ClimaActual
import com.duoc.monitorsilos.data.repository.ClimaRepository
import com.duoc.monitorsilos.data.repository.SiloRepository
import com.duoc.monitorsilos.model.EstadoSilo
import com.duoc.monitorsilos.model.Granja
import com.duoc.monitorsilos.model.Silo
import com.duoc.monitorsilos.utils.Estado
import io.mockk.coEvery
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class GranjasViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val siloRepo = mockk<SiloRepository>()
    private val climaRepo = mockk<ClimaRepository>()

    private val silo = Silo(1, 1, "SILO-A1", 10000.0, 8500.0, "2026-09-25 20:30", EstadoSilo.NORMAL)
    private val granja = Granja(1, "Granja Melipilla", "Melipilla, RM", listOf(silo), -33.69, -71.21)
    private val clima = ClimaActual(temperatura = 18.5, humedad = 60.0, viento = 10.0)

    @Test
    fun `carga granjas y clima`() {
        coEvery { siloRepo.obtenerGranjas() } returns Result.success(listOf(granja))
        coEvery { climaRepo.obtenerClima(-33.69, -71.21) } returns Result.success(clima)

        val vm = GranjasViewModel(siloRepo, climaRepo)

        assertEquals(Estado.Exito(listOf(granja)), vm.granjas.value)
        assertEquals(clima, vm.clima.value[1])
    }

    @Test
    fun `si falla el clima las granjas igual se muestran`() {
        coEvery { siloRepo.obtenerGranjas() } returns Result.success(listOf(granja))
        coEvery { climaRepo.obtenerClima(any(), any()) } returns Result.failure(IOException("sin red"))

        val vm = GranjasViewModel(siloRepo, climaRepo)

        assertEquals(Estado.Exito(listOf(granja)), vm.granjas.value)
        assertTrue(vm.clima.value.isEmpty())
    }

    @Test
    fun `si fallan las granjas el estado es Error`() {
        coEvery { siloRepo.obtenerGranjas() } returns Result.failure(IOException("sin red"))

        val vm = GranjasViewModel(siloRepo, climaRepo)

        assertTrue(vm.granjas.value is Estado.Error)
    }

    @Test
    fun `cargar reintenta despues de un error`() {
        coEvery { siloRepo.obtenerGranjas() } returns Result.failure(IOException("sin red"))
        coEvery { climaRepo.obtenerClima(any(), any()) } returns Result.success(clima)
        val vm = GranjasViewModel(siloRepo, climaRepo)

        coEvery { siloRepo.obtenerGranjas() } returns Result.success(listOf(granja))
        vm.cargar()

        assertEquals(Estado.Exito(listOf(granja)), vm.granjas.value)
    }
}

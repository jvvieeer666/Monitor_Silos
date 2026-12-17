package com.duoc.monitorsilos.repository

import com.duoc.monitorsilos.data.remote.ClimaActual
import com.duoc.monitorsilos.data.remote.ClimaApi
import com.duoc.monitorsilos.data.remote.ClimaResponse
import com.duoc.monitorsilos.data.remote.MovimientosApi
import com.duoc.monitorsilos.data.remote.SilosApi
import com.duoc.monitorsilos.data.repository.AlertaRepository
import com.duoc.monitorsilos.data.repository.ClimaRepository
import com.duoc.monitorsilos.data.repository.MovimientoRepository
import com.duoc.monitorsilos.data.repository.SiloRepository
import com.duoc.monitorsilos.model.Alerta
import com.duoc.monitorsilos.model.EstadoSilo
import com.duoc.monitorsilos.model.Granja
import com.duoc.monitorsilos.model.Movimiento
import com.duoc.monitorsilos.model.Silo
import com.duoc.monitorsilos.model.TipoMovimiento
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class SiloRepositoryTest {
    private val api = mockk<SilosApi>()
    private val repo = SiloRepository(api)
    private val silo = Silo(1, 1, "SILO-A1", 10000.0, 8500.0, "2026-09-25", EstadoSilo.NORMAL)
    private val granja = Granja(1, "G1", "Ubicación", listOf(silo))

    @Test
    fun `obtenerGranjas exito`() = runTest {
        coEvery { api.obtenerGranjas() } returns listOf(granja)
        assertEquals(listOf(granja), repo.obtenerGranjas().getOrNull())
    }

    @Test
    fun `obtenerGranjas error`() = runTest {
        coEvery { api.obtenerGranjas() } throws IOException("sin red")
        assertTrue(repo.obtenerGranjas().isFailure)
    }

    @Test
    fun `obtenerSilos y obtenerSilo`() = runTest {
        coEvery { api.obtenerSilos() } returns listOf(silo)
        coEvery { api.obtenerSilo(1) } returns silo
        assertEquals(listOf(silo), repo.obtenerSilos().getOrNull())
        assertEquals(silo, repo.obtenerSilo(1).getOrNull())
    }

    @Test
    fun `obtenerSilo 404 es fallo`() = runTest {
        coEvery { api.obtenerSilo(99) } throws HttpException(Response.error<Silo>(404, "".toResponseBody(null)))
        assertTrue(repo.obtenerSilo(99).exceptionOrNull() is HttpException)
    }

    @Test
    fun `crear y actualizar silo`() = runTest {
        coEvery { api.crearSilo(silo) } returns silo
        coEvery { api.actualizarSilo(1, silo) } returns silo
        assertEquals(silo, repo.crearSilo(silo).getOrNull())
        assertEquals(silo, repo.actualizarSilo(1, silo).getOrNull())
    }

    @Test
    fun `eliminar silo exito y fallo`() = runTest {
        coEvery { api.eliminarSilo(1) } returns Response.success(Unit)
        coEvery { api.eliminarSilo(2) } returns Response.error(404, "".toResponseBody(null))
        assertTrue(repo.eliminarSilo(1).isSuccess)
        assertTrue(repo.eliminarSilo(2).isFailure)
    }
}

class MovimientoRepositoryTest {
    private val api = mockk<MovimientosApi>()
    private val repo = MovimientoRepository(api)
    private val mov = Movimiento(1, 1, TipoMovimiento.CARGA, 500.0, "2026-09-25 10:00", "Juan")

    @Test
    fun `obtenerMovimientos exito y error`() = runTest {
        coEvery { api.obtenerMovimientos() } returns listOf(mov)
        assertEquals(listOf(mov), repo.obtenerMovimientos().getOrNull())

        coEvery { api.obtenerMovimientos() } throws IOException("x")
        assertTrue(repo.obtenerMovimientos().isFailure)
    }

    @Test
    fun `crear y actualizar movimiento`() = runTest {
        coEvery { api.crearMovimiento(mov) } returns mov
        coEvery { api.actualizarMovimiento(1, mov) } returns mov
        assertEquals(mov, repo.crearMovimiento(mov).getOrNull())
        assertEquals(mov, repo.actualizarMovimiento(1, mov).getOrNull())
    }

    @Test
    fun `crear movimiento con error`() = runTest {
        coEvery { api.crearMovimiento(mov) } throws IOException("x")
        assertTrue(repo.crearMovimiento(mov).isFailure)
    }

    @Test
    fun `eliminar movimiento exito y fallo`() = runTest {
        coEvery { api.eliminarMovimiento(1) } returns Response.success(Unit)
        coEvery { api.eliminarMovimiento(2) } returns Response.error(500, "".toResponseBody(null))
        assertTrue(repo.eliminarMovimiento(1).isSuccess)
        assertTrue(repo.eliminarMovimiento(2).isFailure)
    }
}

class AlertaRepositoryTest {
    private val api = mockk<MovimientosApi>()
    private val repo = AlertaRepository(api)
    private val alerta = Alerta(1, 3, "SILO-A3 crítico", EstadoSilo.CRITICO, "2026-09-25")

    @Test
    fun `obtenerAlertas exito y error`() = runTest {
        coEvery { api.obtenerAlertas() } returns listOf(alerta)
        assertEquals(listOf(alerta), repo.obtenerAlertas().getOrNull())

        coEvery { api.obtenerAlertas() } throws IOException("x")
        assertTrue(repo.obtenerAlertas().isFailure)
    }

    @Test
    fun `atender alerta`() = runTest {
        coEvery { api.atenderAlerta(1) } returns alerta.copy(atendida = true)
        assertTrue(repo.atenderAlerta(1).getOrNull()!!.atendida)
    }

    @Test
    fun `atender alerta con error`() = runTest {
        coEvery { api.atenderAlerta(1) } throws IOException("x")
        assertTrue(repo.atenderAlerta(1).isFailure)
    }

    @Test
    fun `eliminar alerta exito y fallo`() = runTest {
        coEvery { api.eliminarAlerta(1) } returns Response.success(Unit)
        coEvery { api.eliminarAlerta(2) } returns Response.error(404, "".toResponseBody(null))
        assertTrue(repo.eliminarAlerta(1).isSuccess)
        assertTrue(repo.eliminarAlerta(2).isFailure)
    }
}

class ClimaRepositoryTest {
    private val api = mockk<ClimaApi>()
    private val repo = ClimaRepository(api)

    @Test
    fun `obtenerClima devuelve el clima actual`() = runTest {
        val actual = ClimaActual(20.0, 55.0, 12.0)
        coEvery { api.obtenerClima(-33.69, -71.21, any()) } returns ClimaResponse(actual)
        assertEquals(actual, repo.obtenerClima(-33.69, -71.21).getOrNull())
    }

    @Test
    fun `obtenerClima con error`() = runTest {
        coEvery { api.obtenerClima(any(), any(), any()) } throws IOException("sin red")
        assertTrue(repo.obtenerClima(0.0, 0.0).isFailure)
    }
}

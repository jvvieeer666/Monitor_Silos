package com.duoc.monitorsilos.model

import com.duoc.monitorsilos.data.DatosSimulados
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ModelosTest {

    @Test
    fun `porcentajeDisponible se calcula correctamente`() {
        val silo = Silo(1, 1, "S", 10000.0, 2500.0, "", EstadoSilo.ADVERTENCIA)
        assertEquals(25.0, silo.porcentajeDisponible, 0.001)
    }

    @Test
    fun `porcentajeDisponible es 0 si la capacidad es 0`() {
        val silo = Silo(1, 1, "S", 0.0, 100.0, "", EstadoSilo.CRITICO)
        assertEquals(0.0, silo.porcentajeDisponible, 0.001)
    }

    @Test
    fun `validarUsuario ignora mayusculas y espacios`() {
        assertNotNull(DatosSimulados.validarUsuario("  juan pérez ", Rol.OPERARIO))
    }

    @Test
    fun `validarUsuario rechaza rol incorrecto o usuario desconocido`() {
        assertNull(DatosSimulados.validarUsuario("Juan Pérez", Rol.JEFATURA))
        assertNull(DatosSimulados.validarUsuario("Nadie", Rol.OPERARIO))
    }
}

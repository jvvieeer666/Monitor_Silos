package com.duoc.monitorsilos.utils

import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class EstadoTest {

    @Test
    fun `HttpException muestra el codigo`() {
        val e = HttpException(Response.error<Any>(500, "".toResponseBody(null)))
        assertEquals("Error del servidor (código 500)", e.mensajeAmigable())
    }

    @Test
    fun `IOException indica problema de conexion`() {
        assertTrue(IOException("x").mensajeAmigable().contains("No se pudo conectar"))
    }

    @Test
    fun `otras excepciones usan su mensaje`() {
        assertEquals("boom", IllegalStateException("boom").mensajeAmigable())
        assertEquals("Error desconocido", RuntimeException().mensajeAmigable())
    }
}

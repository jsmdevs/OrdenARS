package com.calvimonti.ordenars.ui

import com.calvimonti.ordenars.ui.components.cuantoFalta
import com.calvimonti.ordenars.ui.components.fechaCorta
import com.calvimonti.ordenars.ui.components.fechaLarga
import com.calvimonti.ordenars.ui.components.fechaPasada
import com.calvimonti.ordenars.ui.components.nombreDelMes
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class FechasTest {
    private val hoy = LocalDate.of(2027, 1, 28)

    @Test
    fun `cuanto falta`() {
        mapOf(
            0L to "hoy", 1L to "mañana", -1L to "ayer", -3L to "hace 3 días", 11L to "en 11 días", 342L to "en 11 meses"
        ).forEach { (dias, texto) -> assertEquals(texto, cuantoFalta(hoy.plusDays(dias), hoy)) }
    }

    @Test
    fun `el año va solo cuando hace falta`() {
        assertEquals("8 feb", fechaCorta(LocalDate.of(2027, 2, 8), hoy))
        assertEquals("5 ene 2028", fechaCorta(LocalDate.of(2028, 1, 5), hoy))
        assertEquals("8 de enero", fechaLarga(LocalDate.of(2027, 1, 8), hoy))
        assertEquals("8 de diciembre de 2026", fechaLarga(LocalDate.of(2026, 12, 8), hoy))
        assertEquals("8 de diciembre", fechaPasada(LocalDate.of(2026, 12, 8), hoy))
        assertEquals("28 de enero de 2026", fechaPasada(LocalDate.of(2026, 1, 28), hoy))
        assertEquals("diciembre", nombreDelMes(LocalDate.of(2026, 12, 8), hoy))
        assertEquals("diciembre de 2025", nombreDelMes(LocalDate.of(2025, 12, 8), hoy))
    }
}

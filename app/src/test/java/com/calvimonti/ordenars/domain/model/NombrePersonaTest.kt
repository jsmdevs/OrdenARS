package com.calvimonti.ordenars.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NombrePersonaTest {

    private val propio = "Martín Andrés Gómez"

    @Test
    fun `reconoce el nombre propio sin importar tildes, mayusculas ni orden`() {
        listOf("Martin Andres Gomez", "MARTIN ANDRES GOMEZ", "GOMEZ, MARTIN ANDRES", "Martin Gomez")
            .forEach { assertTrue(it, esNombrePropio(it, propio)) }
        assertTrue(esNombrePropio("Martin Andres Gomez", "Martín Gómez"))
    }

    @Test
    fun `otra persona no es el usuario aunque comparta nombre o apellido`() {
        listOf("Laura Gomez", "Martin Lopez", "Martin Ariel Gomez", "Gomez", "")
            .forEach { assertFalse(it, esNombrePropio(it, propio)) }
    }

    @Test
    fun `la clave de un consumo ignora el mes pero no el resto`() {
        assertEquals("tienda", claveDeConsumo("TIENDA* ENE.2026"))
        assertEquals(claveDeConsumo("TIENDA* JAN.2026"), claveDeConsumo("Tienda* Feb 2027"))
        assertEquals("pedidosya heladeria ven", claveDeConsumo("PEDIDOSYA*HELADERIA VEN"))
        assertEquals("carrefour 2026", claveDeConsumo("Carrefour 2026"))
        assertEquals("ene 2026", claveDeConsumo("ENE.2026"))
    }

    @Test
    fun `sin nombre cargado ninguna transferencia es propia`() {
        assertFalse(esNombrePropio("Martin Gomez", ""))
    }
}

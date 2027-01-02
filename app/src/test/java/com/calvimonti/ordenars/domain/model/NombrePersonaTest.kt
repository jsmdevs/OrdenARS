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
    fun `la clave de un consumo ignora los codigos que cambian en cada cobro`() {
        assertEquals("google google one", claveDeConsumo("GOOGLE *GOOGLE*ONE 11M"))
        assertEquals(claveDeConsumo("GOOGLE *GOOGLE*ONE 11M"), claveDeConsumo("GOOGLE *GOOGLE*ONE 09M"))
        assertEquals("google youtube", claveDeConsumo("GOOGLE *YouTube"))
        assertEquals("spotify", claveDeConsumo("Spotify P1B2C3D4E5"))
        assertEquals("uber", claveDeConsumo("UBER 8812345"))
        listOf("carrefour 123", "farmacia 24hs", "interserver net", "apple com bill", "3m", "a1b2c3d4")
            .forEach { assertEquals(it, claveDeConsumo(it)) }
    }

    @Test
    fun `sin nombre cargado ninguna transferencia es propia`() {
        assertFalse(esNombrePropio("Martin Gomez", ""))
    }

    @Test
    fun `el nombre para mostrar no tiene codigos ni mayusculas de mas`() {
        mapOf(
            "GOOGLE*ONE 11M" to "Google One",
            "Spotify P1B2C3D4E5" to "Spotify",
            "TIENDA* ENE.2026" to "Tienda",
            "YPF" to "YPF",
            "McDonald's" to "McDonald's",
            "INTERSERVER.NET" to "Interserver.net",
            "Carrefour 123" to "Carrefour 123",
            "ANA PEREZ" to "Ana Perez",
            "8812345" to "8812345",
            SIN_COMERCIO to SIN_COMERCIO,
        ).forEach { (descripcion, esperado) -> assertEquals(descripcion, esperado, nombreLegible(descripcion)) }
    }

    @Test
    fun `lo que sigue al asterisco es el comercio`() {
        mapOf(
            "MERPAGO*ALMACENLUNA" to "ALMACENLUNA",
            "PAYPAL *STEAM GAMES" to "STEAM GAMES",
            "PAYU*AR*UBER" to "UBER",
            "DLO*GOOGLE*ONE 11M" to "GOOGLE*ONE 11M",
            "DIA TIENDA 12" to "DIA",
        ).forEach { (escrito, esperado) -> assertEquals(escrito, esperado, sinProcesador(escrito)) }
    }

    @Test
    fun `no corta si antes hay un comercio conocido o despues no hay un nombre`() {
        listOf(
            "GOOGLE *GOOGLE*ONE 11M", "PEDIDOSYA*HELADERIA VEN", "AIRBNB * HM123", "SHARESUB*", "TIENDA* ENE.2026",
            "TIENDA*P1B2C3D4E5", "TIENDA*12345", "Kiosco", "TIENDA 12", "Carrefour 123"
        ).forEach { assertEquals(it, sinProcesador(it)) }
    }
}

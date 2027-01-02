package com.calvimonti.ordenars.ui

import com.calvimonti.ordenars.domain.model.Moneda
import com.calvimonti.ordenars.ui.components.formatearMonto
import com.calvimonti.ordenars.ui.components.formatearTotales
import com.calvimonti.ordenars.ui.screens.agregar.limpiarMonto
import org.junit.Assert.assertEquals
import org.junit.Test

class FormatoMontoTest {

    @Test
    fun `cada moneda con su simbolo y sus decimales`() {
        assertEquals("\$1.500", formatearMonto(1500.0))
        assertEquals("\$1.500,25", formatearMonto(1500.25, centavosEnPesos = true))
        assertEquals("\$1.500", formatearMonto(1500.0, centavosEnPesos = true))
        assertEquals("US\$10,50", formatearMonto(10.5, Moneda.USD))
        assertEquals("€2,00", formatearMonto(2.0, Moneda.EUR))
    }

    @Test
    fun `los totales se listan por separado`() {
        assertEquals("\$0", formatearTotales(emptyMap()))
        assertEquals("\$1.500 · US\$10,50", formatearTotales(mapOf(Moneda.ARS to 1500.0, Moneda.USD to 10.5)))
    }

    @Test
    fun `el monto escrito a mano acepta coma o punto y dos decimales`() {
        mapOf(
            "" to "", "1500" to "1500", "10,5" to "10,5", "10.50" to "10,50",
            "10,505" to "10,50", "10," to "10,", ",5" to "0,5", "1,2,3" to "1,23",
            "1234567890" to "123456789", "a1b" to "1",
        ).forEach { (entrada, esperado) -> assertEquals(entrada, esperado, limpiarMonto(entrada)) }
    }
}

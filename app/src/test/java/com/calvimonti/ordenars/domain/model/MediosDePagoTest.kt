package com.calvimonti.ordenars.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class MediosDePagoTest {

    private val billeteras = listOf("AstroPay", "Ualá", "ARQ", "Brubank")

    private fun gastos(vararg medios: String) = medios.map {
        Gasto(monto = 1.0, descripcion = "x", categoria = "Otros", fecha = 0, origen = OrigenGasto.MANUAL, nombreBilletera = it)
    }

    @Test
    fun `sin gastos no hay frecuentes`() {
        assertEquals(MediosDePago(emptyList(), OTROS_MEDIOS, billeteras), mediosDePago(emptyList(), billeteras))
    }

    @Test
    fun `los tres mas usados van primero y no se repiten abajo`() {
        val medios = mediosDePago(
            gastos("Ualá", "AstroPay", EFECTIVO, "AstroPay", EFECTIVO, "AstroPay", "Ualá", "ARQ"), billeteras
        )
        assertEquals("AstroPay", medios.frecuentes.first())
        assertEquals(setOf("AstroPay", "Ualá", EFECTIVO), medios.frecuentes.toSet())
        assertEquals(listOf(TARJETA), medios.otros)
        assertEquals(listOf("ARQ", "Brubank"), medios.billeteras)
    }

    @Test
    fun `no ofrece un medio vacio ni una billetera que ya no esta en la lista`() {
        assertEquals(emptyList<String>(), mediosDePago(gastos("", "", "Wilobank"), billeteras).frecuentes)
    }
}

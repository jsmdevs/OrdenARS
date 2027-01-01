package com.calvimonti.ordenars.ui.components

import com.calvimonti.ordenars.service.OrdenARSNotificationListener.Companion.BILLETERAS_CONOCIDAS
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LogosTest {

    @Test
    fun `cada billetera tiene su propio logo`() {
        val logos = BILLETERAS_CONOCIDAS.values.mapNotNull(::logoDeBilletera)
        assertEquals(BILLETERAS_CONOCIDAS.size, logos.toSet().size)
        assertNull(logoDeBilletera("Wilobank"))
    }

    @Test
    fun `un logo cuadrado llena el circulo y uno alargado entra completo`() {
        assertEquals(1f, escalaDelLogo(192, 192), 0.001f)
        assertEquals(1f, escalaDelLogo(192, 200), 0.001f)
        // 300 x 400 tiene una diagonal de 500: tiene que medir lo mismo que el círculo.
        assertEquals(192f / 500, escalaDelLogo(300, 400), 0.001f)
    }
}

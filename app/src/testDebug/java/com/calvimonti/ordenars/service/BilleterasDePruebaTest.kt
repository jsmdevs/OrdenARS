package com.calvimonti.ordenars.service

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BilleterasDePruebaTest {

    @Test
    fun `la etiqueta del aviso simulado elige la billetera`() {
        mapOf(
            "AstroPay-1" to "com.astropaycard.android",
            "astropay" to "com.astropaycard.android",
            "Santander-12" to "ar.com.santander.rio.mbanking",
            "MercadoPago-1" to "com.mercadopago.wallet",
            "Uala-1" to "ar.com.bancar.uala",
        ).forEach { (etiqueta, paquete) -> assertEquals(etiqueta, paquete, paqueteSimulado("com.android.shell", etiqueta)) }
    }

    @Test
    fun `otra etiqueta u otra app no simulan nada`() {
        assertNull(paqueteSimulado("com.android.shell", "prueba1"))
        assertNull(paqueteSimulado("com.android.shell", null))
        assertNull(paqueteSimulado("com.otra.app", "AstroPay-1"))
    }
}

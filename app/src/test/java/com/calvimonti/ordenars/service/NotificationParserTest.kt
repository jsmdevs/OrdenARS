package com.calvimonti.ordenars.service

import com.calvimonti.ordenars.domain.model.Moneda
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationParserTest {

    // --- parsear: pago con monto -------------------------------------------

    @Test
    fun `pago simple extrae monto y comercio`() {
        assertEquals(GastoDetectado(1500.0, "Rappi"), NotificationParser.parsear("Pagaste \$1.500 en Rappi"))
    }

    @Test
    fun `monto en formato argentino con miles y decimales`() {
        assertEquals(1500.50, NotificationParser.parsear("Pagaste \$1.500,50 en Carrefour")!!.monto, 0.001)
        assertEquals(12_345_678.0, NotificationParser.parsear("Pagaste \$12.345.678 en Garbarino")!!.monto, 0.001)
        assertEquals(12.5, NotificationParser.parsear("Pagaste \$12,5 en Kiosco")!!.monto, 0.001)
    }

    @Test
    fun `acepta espacio despues del signo, sin signo, minuscula y la variante 'Pagast'`() {
        assertEquals(GastoDetectado(800.0, "SUBE"), NotificationParser.parsear("Pagaste $ 800 en SUBE"))
        assertEquals(GastoDetectado(800.0, "SUBE"), NotificationParser.parsear("pagaste 800 en SUBE"))
        assertEquals(GastoDetectado(800.0, "SUBE"), NotificationParser.parsear("Pagast \$800 en SUBE"))
    }

    @Test
    fun `saca la puntuacion final del comercio`() {
        assertEquals("McDonald's", NotificationParser.parsear("Pagaste \$4.200 en McDonald's.")!!.descripcion)
        assertEquals("Netflix", NotificationParser.parsear("¡Pagaste \$7.999 en Netflix!")!!.descripcion)
    }

    @Test
    fun `encuentra el pago aunque haya texto antes`() {
        val gasto = NotificationParser.parsear("Mercado Pago: Pagaste \$2.000 en Uber")
        assertEquals(GastoDetectado(2000.0, "Uber"), gasto)
    }

    @Test
    fun `descriptor de tarjeta con asterisco queda entero`() {
        assertEquals("PEDIDOSYA*HELADERIA VEN", NotificationParser.parsear("Pagaste \$3.100 en PEDIDOSYA*HELADERIA VEN")!!.descripcion)
    }

    @Test
    fun `notificaciones que no son un pago no registran nada`() {
        listOf(
            "Te transfirieron \$5.000",
            "Tu saldo es \$12.000",
            "Recibiste \$3.000 de Juan",
            "¡20% de descuento en Rappi!",
            "Compraste en PEDIDOSYA*HELADERIA VEN",
            "",
        ).forEach { assertNull(it, NotificationParser.parsear(it)) }
    }

    @Test
    fun `monto que no es numero no registra nada`() {
        assertNull(NotificationParser.parsear("Pagaste \$.,. en Rappi"))
    }

    @Test
    fun `sin comercio no registra nada`() {
        assertNull(NotificationParser.parsear("Pagaste \$1.500 en "))
        assertNull(NotificationParser.parsear("Pagaste \$1.500 en ..."))
    }

    // --- parsearNotificacion: título y cuerpo por separado ------------------

    @Test
    fun `pago en el titulo no se mezcla con el boilerplate del cuerpo`() {
        // Antes se parseaba "titulo + texto" y el comercio quedaba
        // "Kiosco Con tu tarjeta Personal Pay" (y "Personal" -> Servicios).
        val gasto = NotificationParser.parsearNotificacion(
            titulo = "Pagaste \$1.500 en Kiosco",
            texto = "Con tu tarjeta Personal Pay"
        )
        assertEquals(GastoDetectado(1500.0, "Kiosco"), gasto)
    }

    @Test
    fun `pago en el cuerpo con el nombre de la billetera como titulo`() {
        val gasto = NotificationParser.parsearNotificacion(titulo = "Mercado Pago", texto = "Pagaste \$2.300 en Rappi")
        assertEquals(GastoDetectado(2300.0, "Rappi"), gasto)
    }

    @Test
    fun `pago partido entre titulo y cuerpo se arma con los dos`() {
        val gasto = NotificationParser.parsearNotificacion(titulo = "Pagaste \$990", texto = "en Spotify")
        assertEquals(GastoDetectado(990.0, "Spotify"), gasto)
    }

    @Test
    fun `notificacion sin pago devuelve null`() {
        assertNull(NotificationParser.parsearNotificacion("Mercado Pago", "Tu saldo es \$12.000"))
    }

    // --- monedas ---------------------------------------------------------------

    @Test
    fun `reconoce la moneda antes o despues del monto`() {
        mapOf(
            "US\$10,50" to Moneda.USD,
            "US\$ 10.50" to Moneda.USD,
            "US\$\u00A010,50" to Moneda.USD,
            "U\$S 10,50" to Moneda.USD,
            "u\$d 10,50" to Moneda.USD,
            "USD 10.50" to Moneda.USD,
            "10.50 USDC" to Moneda.USD,
            "10,50 dólares" to Moneda.USD,
            "\$10.50 USD" to Moneda.USD,
            "€10,50" to Moneda.EUR,
            "10.50 €" to Moneda.EUR,
            "EUR 10,50" to Moneda.EUR,
            "10,50 euros" to Moneda.EUR,
            "\$10,50" to Moneda.ARS,
            "ARS 10.50" to Moneda.ARS,
            "10,50 pesos" to Moneda.ARS,
            "10,50" to Moneda.ARS,
        ).forEach { (monto, moneda) ->
            assertEquals(monto, GastoDetectado(10.5, "Steam", moneda), NotificationParser.parsear("Pagaste $monto en Steam"))
        }
    }

    @Test
    fun `una moneda desconocida no se guarda como pesos`() {
        assertNull(NotificationParser.parsear("Pagaste R\$ 10 en Uber"))
        assertNull(NotificationParser.parsear("Pagaste 10 GBP en Uber"))
    }

    @Test
    fun `distingue separador de miles y de decimales`() {
        mapOf(
            "2.0" to 2.0,
            "10.50" to 10.5,
            "1.500" to 1500.0,
            "1,500" to 1500.0,
            "1,500.50" to 1500.5,
            "1.500,50" to 1500.5,
            "1,234,567.89" to 1234567.89,
            "0.125" to 0.125,
        ).forEach { (texto, monto) ->
            assertEquals(texto, monto, NotificationParser.parsear("Pagaste USD $texto en Steam")!!.monto, 0.0001)
        }
    }

    // --- parsearAstroPay ---------------------------------------------------------

    @Test
    fun `compra aprobada de AstroPay extrae monto, moneda y comercio`() {
        mapOf(
            "3 USD en INTERSERVER.NET." to GastoDetectado(3.0, "INTERSERVER.NET", Moneda.USD),
            "0,45 USD en INTERSERVER.NET." to GastoDetectado(0.45, "INTERSERVER.NET", Moneda.USD),
            "3,49 EUR en SHARESUB* DEC.2026." to GastoDetectado(3.49, "SHARESUB* DEC.2026", Moneda.EUR),
            "0,99 USD en APPLE.COM/BILL." to GastoDetectado(0.99, "APPLE.COM/BILL", Moneda.USD),
            "3.299 ARS en TIDAL." to GastoDetectado(3299.0, "TIDAL", Moneda.ARS),
            "4.470,05 ARS en GOOGLE *GOOGLE*ONE 11M." to GastoDetectado(4470.05, "GOOGLE *GOOGLE*ONE 11M", Moneda.ARS),
            "Tu compra de 2.0 EUR en TIENDA* ENE.2026 fue aprobada." to GastoDetectado(2.0, "TIENDA* ENE.2026", Moneda.EUR),
        ).forEach { (texto, esperado) -> assertEquals(texto, esperado, NotificationParser.parsearAstroPay(texto)) }
    }

    @Test
    fun `AstroPay ignora cancelaciones, promos y montos sin moneda`() {
        listOf(
            "Tu compra de 2.0 EUR en TIENDA fue cancelada",
            "Tu compra de 2.0 EUR en TIENDA está en proceso",
            "Ganá 5 USD en tu próxima compra",
            "5 USD en tu cuenta",
            "20% de descuento en tu compra de \$5.000 en TIENDA",
            "Recibiste 10 USD de Ana Perez",
            "3 en TIENDA",
        ).forEach { assertNull(it, NotificationParser.parsearAstroPay(it)) }
    }

    // --- parsearTransferencia ---------------------------------------------------

    @Test
    fun `transferencia enviada extrae monto y destinatario`() {
        mapOf(
            "Transferiste con éxito Enviaste \$ 20.000,00 a Ana Perez." to GastoDetectado(20000.0, "Ana Perez"),
            "Transferiste \$5.000 a J. Perez. Ver comprobante" to GastoDetectado(5000.0, "J. Perez"),
            "Enviaste 10.50 USD a Ana Perez" to GastoDetectado(10.5, "Ana Perez", Moneda.USD),
        ).forEach { (texto, esperado) ->
            assertEquals(texto, esperado, NotificationParser.parsearTransferencia(texto))
        }
    }

    @Test
    fun `lo que se recibe o va a una cuenta propia no es una transferencia enviada`() {
        listOf(
            "Te transfirieron \$5.000",
            "Recibiste \$3.000 de Ana Perez",
            "Ana Perez te envió \$3.000",
            "Transferiste \$5.000 a tu cuenta de Santander",
            "Transferiste con éxito",
            "Pagaste \$1.500 en Kiosco",
        ).forEach { assertNull(it, NotificationParser.parsearTransferencia(it)) }
    }

    // --- esRechazo (textos de ejemplo, no de notificaciones reales) ----------

    @Test
    fun `detecta rechazos en el titulo o en el cuerpo`() {
        listOf(
            "Pago rechazado" to "Pagaste \$1.500 en Rappi",
            "Compraste en Farmacity" to "La compra fue rechazada",
            "COMPRA RECHAZADA" to "",
            "Mercado Pago" to "Tu banco rechazó el pago de \$2.000 en Uber.",
            "EL BANCO RECHAZÓ TU COMPRA" to "",
            "Rechazamos tu pago" to "",
            "Rechazo por fondos insuficientes" to "Tu compra de 2.0 EUR en TIENDA* ENE.2026 fue rechazada.",
            "Aviso de rechazo" to "",
            "Compra denegada" to "",
            "Pago declinado" to "",
            "Ualá" to "No pudimos hacer el pago por fondos insuficientes",
            "Ualá" to "Saldo insuficiente para pagar \$900 en SUBE",
        ).forEach { (titulo, texto) ->
            assertTrue("$titulo | $texto", NotificationParser.esRechazo(titulo, texto))
        }
    }

    @Test
    fun `un rechazo dice el comercio y, si esta, el monto`() {
        listOf(
            // El único texto real, sin el comercio original.
            ("" to "Tu compra de 2.0 EUR en NETFLIX fue rechazada") to RechazoDetectado("NETFLIX", 2.0, Moneda.EUR),
            ("Mercado Pago" to "Tu banco rechazó el pago de \$2.000 en Spotify.") to RechazoDetectado("Spotify", 2000.0, Moneda.ARS),
            ("Rechazo por fondos insuficientes" to "Tu compra de 2.0 EUR en TIENDA* ENE.2026 fue rechazada.") to
                RechazoDetectado("TIENDA* ENE.2026", 2.0, Moneda.EUR),
            ("Pago rechazado" to "Tu pago a Netflix fue rechazado por fondos insuficientes") to
                RechazoDetectado("Netflix", null, Moneda.ARS),
            ("Pago en Google One rechazado" to "") to RechazoDetectado("Google One", null, Moneda.ARS),
            ("Compraste en Farmacity" to "La compra fue rechazada") to RechazoDetectado("Farmacity", null, Moneda.ARS),
            ("Pago rechazado" to "Tu pago de \$500 no se hizo") to null,
            ("EL BANCO RECHAZÓ TU COMPRA" to "") to null
        ).forEach { (aviso, esperado) ->
            assertEquals("$aviso", esperado, NotificationParser.parsearRechazo(aviso.first, aviso.second))
        }
    }

    @Test
    fun `los pagos aprobados no cuentan como rechazo`() {
        listOf(
            "Pagaste \$1.500 en Rappi" to "Con tu tarjeta Personal Pay",
            "Pago aprobado" to "Pagaste \$2.300 en Carrefour",
            "Compraste en PEDIDOSYA*HELADERIA VEN" to "Con tu tarjeta Personal Pay",
            "Pagaste \$800 en SUBE" to "Si no fuiste vos, rechazala desde la app",
            "" to "",
        ).forEach { (titulo, texto) ->
            assertFalse("$titulo | $texto", NotificationParser.esRechazo(titulo, texto))
        }
    }

    // --- parsearCompraSinMonto -------------------------------------------------

    @Test
    fun `compra sin monto devuelve el comercio`() {
        assertEquals("PEDIDOSYA*HELADERIA VEN", NotificationParser.parsearCompraSinMonto("Compraste en PEDIDOSYA*HELADERIA VEN"))
        assertEquals("Farmacity", NotificationParser.parsearCompraSinMonto("compraste en Farmacity."))
    }

    @Test
    fun `compra sin monto ignora lo que no es una compra`() {
        assertNull(NotificationParser.parsearCompraSinMonto("Pagaste \$1.500 en Rappi"))
        assertNull(NotificationParser.parsearCompraSinMonto("Compraste en "))
        assertNull(NotificationParser.parsearCompraSinMonto("Compraste en !"))
    }

    // --- parsearPagoSinComercio --------------------------------------------------

    private fun sinComercio(titulo: String, texto: String = "") = NotificationParser.parsearPagoSinComercio(titulo, texto)

    @Test
    fun `un pago que no dice el comercio queda sin comercio`() {
        listOf(
            "Pagaste \$5.000" to "",
            "¡Listo! Pagaste \$5.000,00." to "Con tu tarjeta",
            "AstroPay" to "Tu compra de 5000 ARS fue aprobada.",
            "Ualá" to "Compraste por \$5.000 con QR",
        ).forEach { (titulo, texto) ->
            assertEquals("$titulo | $texto", GastoDetectado(5000.0, "Sin comercio"), sinComercio(titulo, texto))
        }
        assertEquals(GastoDetectado(3.0, "Sin comercio", Moneda.USD), sinComercio("Pagaste 3 USD"))
        assertEquals(GastoDetectado(900.0, "Farmacity"), sinComercio("Compraste en Farmacity", "Pagaste \$900"))
    }

    @Test
    fun `no inventa pagos sin comercio`() {
        listOf(
            "Si pagaste \$5.000 este mes, participás",
            "Pagaste 3 cuotas",
            "Pagaste \$500 menos",
            "Pagaste \$1.500 de menos",
            "Pagaste \$0",
            "Tu compra de \$5.000 tiene 20% de descuento",
            "Tu compra de \$5.000 fue cancelada",
            "Tu pago de \$5.000 vence mañana",
            "Recibiste \$5.000",
            "Ganá \$5.000 en tu próxima compra",
        ).forEach { assertNull(it, sinComercio(it)) }
    }

    // --- parsearSantander (formato real, datos inventados) -------------------

    private val cuerpoSantander = "con tu Tarjeta Santander Visa Débito terminada en 1234, el 05/03/2026 a las 10:50 horas."

    @Test
    fun `lee el comercio de una compra con Santander`() {
        mapOf(
            "MERPAGO*ALMACENLUNA" to "ALMACENLUNA",
            "PVS*BAZAR EL EJEMPLO" to "BAZAR EL EJEMPLO",
            "FARMACIA EJEMPLO" to "FARMACIA EJEMPLO",
            "DIA TIENDA 12" to "DIA",
        ).forEach { (escrito, esperado) ->
            assertEquals(
                GastoDetectado(1234.5, esperado),
                NotificationParser.parsearSantander("Pagaste \$1.234,50", "A $escrito $cuerpoSantander")
            )
        }
        // La fecha y la tarjeta no se toman como comercio ni como otro formato de pago.
        assertNull(NotificationParser.parsearNotificacion("Pagaste \$1.234,50", "A ALMACENLUNA $cuerpoSantander"))
    }

    @Test
    fun `Santander sin comercio o sin pago no inventa un comercio`() {
        assertNull(NotificationParser.parsearSantander("Pagaste \$1.234,50", "Con tu Tarjeta Santander"))
        assertNull(NotificationParser.parsearSantander("Transferiste con éxito", "Enviaste \$ 1.000,00 a ANA PEREZ."))
        assertNull(NotificationParser.parsearSantander("Si pagaste \$500", "A ALMACENLUNA $cuerpoSantander"))
    }

    @Test
    fun `saca al procesador del cobro en cualquier billetera`() {
        assertEquals("ALMACENLUNA", NotificationParser.parsear("Pagaste \$100 en MERPAGO*ALMACENLUNA")!!.descripcion)
        assertEquals("ALMACENLUNA", NotificationParser.parsearAstroPay("3 USD en MERPAGO*ALMACENLUNA.")!!.descripcion)
        assertEquals("ALMACENLUNA", NotificationParser.parsearCompraSinMonto("Compraste en MERPAGO*ALMACENLUNA"))
        assertEquals("NETFLIX", NotificationParser.parsearRechazo("Pago rechazado", "Tu compra en DLO*NETFLIX fue rechazada")!!.comercio)
    }
}

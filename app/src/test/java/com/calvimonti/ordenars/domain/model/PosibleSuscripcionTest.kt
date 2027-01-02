package com.calvimonti.ordenars.domain.model

import com.calvimonti.ordenars.data.repository.ComercioRepository
import com.calvimonti.ordenars.data.repository.GastoRepository
import com.calvimonti.ordenars.data.repository.SuscripcionRepository
import com.calvimonti.ordenars.domain.usecase.MarcarSuscripcionUseCase
import com.calvimonti.ordenars.domain.usecase.ObtenerPosiblesSuscripcionesUseCase
import com.calvimonti.ordenars.fakes.FakeComercioDao
import com.calvimonti.ordenars.fakes.FakeGastoDao
import com.calvimonti.ordenars.fakes.FakeSuscripcionDao
import com.calvimonti.ordenars.ui.screens.suscripciones.cobrosDe
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PosibleSuscripcionTest {

    private val hoy = LocalDate.of(2027, 1, 28)

    private fun pago(
        fecha: LocalDate,
        monto: Double = 18_000.0,
        comercio: String = "GIMNASIO",
        moneda: Moneda = Moneda.ARS,
        categoria: String = "Salud"
    ) = Gasto(
        monto = monto, descripcion = comercio, categoria = categoria, moneda = moneda, origen = OrigenGasto.NOTIFICACION,
        fecha = fecha.atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(), textoOriginal = "aviso"
    )

    private fun pago(fecha: String, monto: Double = 18_000.0) = pago(LocalDate.parse(fecha), monto)

    private fun pregunta(vararg pagos: Gasto, elegidas: Map<String, Boolean> = emptyMap(), hoy: LocalDate = this.hoy) =
        posiblesSuscripciones(pagos.toList(), elegidas, hoy).isNotEmpty()

    @Test
    fun `pregunta por dos cobros parecidos en meses seguidos`() {
        assertTrue(pregunta(pago("2026-12-20"), pago("2027-01-20")))
        assertTrue(pregunta(pago("2026-12-20"), pago("2027-01-24", 22_000.0)))
        assertTrue(pregunta(pago("2026-12-20"), pago("2027-01-16")))
        assertTrue(pregunta(pago("2027-01-31"), pago("2027-02-28"), hoy = LocalDate.of(2027, 3, 1)))
    }

    @Test
    fun `no pregunta si no parece mensual`() {
        assertFalse(pregunta(pago("2027-01-20")))
        assertFalse("otra fecha", pregunta(pago("2026-12-20"), pago("2027-01-25")))
        assertFalse("otro monto", pregunta(pago("2026-12-20"), pago("2027-01-20", 23_000.0)))
        assertFalse("se va seguido", pregunta(pago("2026-12-20"), pago("2027-01-05"), pago("2027-01-20")))
        assertFalse("hace mucho", pregunta(pago("2026-10-20"), pago("2026-11-20")))
        assertFalse("otra moneda", pregunta(pago("2026-12-20"), pago("2027-01-20").copy(moneda = Moneda.USD)))
        assertFalse("sin comercio", pregunta(*arrayOf("2026-12-20", "2027-01-20").map { pago(it).copy(descripcion = SIN_COMERCIO) }.toTypedArray()))
    }

    @Test
    fun `no pregunta por lo que ya se sabe`() {
        val pagos = arrayOf(pago("2026-12-20"), pago("2027-01-20"))
        assertFalse(pregunta(*pagos, elegidas = mapOf("gimnasio" to false)))
        assertFalse(pregunta(pagos[0].copy(suscripcion = true), pagos[1]))
    }

    @Test
    fun `dice los dos cobros`() {
        val igual = posiblesSuscripciones(listOf(pago("2026-12-20"), pago("2027-01-20")), emptyMap(), hoy).single()
        assertEquals("Te cobró \$18.000 el 20 de diciembre y el 20 de enero.", cobrosDe(igual, hoy))
        val subio = igual.copy(ultimo = igual.ultimo.copy(monto = 19_500.0))
        assertEquals("Te cobró \$18.000 el 20 de diciembre y \$19.500 el 20 de enero.", cobrosDe(subio, hoy))
    }

    @Test
    fun `la respuesta vale para todos los pagos y no se vuelve a preguntar`() = runTest {
        val gastos = GastoRepository(FakeGastoDao())
        val suscripciones = SuscripcionRepository(FakeSuscripcionDao())
        val comercios = ComercioRepository(FakeComercioDao())
        val posibles = ObtenerPosiblesSuscripcionesUseCase(gastos, suscripciones, comercios)
        val marcar = MarcarSuscripcionUseCase(gastos, suscripciones, comercios)
        val ayer = LocalDate.now().minusDays(1)
        listOf("GIMNASIO", "CLUB", "Ana Perez").forEach { comercio ->
            val categoria = if (comercio == "Ana Perez") "Transferencias" else "Salud"
            listOf(ayer, ayer.minusMonths(1)).forEach { gastos.insertar(pago(it, comercio = comercio, categoria = categoria)) }
        }
        val (gimnasio, club) = listOf("gimnasio", "club").map { clave -> posibles().first().single { it.servicio == clave } }
        assertEquals("sin la transferencia", 2, posibles().first().size)

        marcar(gimnasio.ultimo, suscripcion = true, todos = true)
        marcar(club.ultimo, suscripcion = false, todos = true)
        assertEquals(emptyList<PosibleSuscripcion>(), posibles().first())
        assertEquals(setOf("GIMNASIO"), gastos.obtenerTodos().first().filter { it.suscripcion }.map { it.descripcion }.toSet())
        assertEquals(2, gastos.obtenerTodos().first().count { it.suscripcion })
        assertTrue(suscripciones.esSuscripcion("GIMNASIO"))
        assertFalse(suscripciones.esSuscripcion("CLUB"))
    }
}

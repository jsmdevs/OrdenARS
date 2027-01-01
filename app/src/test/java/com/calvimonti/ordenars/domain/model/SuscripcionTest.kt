package com.calvimonti.ordenars.domain.model

import com.calvimonti.ordenars.data.repository.GastoRepository
import com.calvimonti.ordenars.data.repository.SuscripcionRepository
import com.calvimonti.ordenars.domain.usecase.EditarSuscripcionUseCase
import com.calvimonti.ordenars.domain.usecase.ObtenerSuscripcionesUseCase
import com.calvimonti.ordenars.fakes.FakeGastoDao
import com.calvimonti.ordenars.fakes.FakeSuscripcionDao
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SuscripcionTest {

    private val hoy = dia("2027-01-28")

    private fun dia(texto: String): LocalDate = LocalDate.parse(texto)

    private fun LocalDate.aLas(hora: Int = 23): Long =
        atTime(hora, 30).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    private fun pago(fecha: String, monto: Double = 9000.0, comercio: String = "NETFLIX", moneda: Moneda = Moneda.ARS) =
        Gasto(
            monto = monto, descripcion = comercio, categoria = "Entretenimiento", fecha = dia(fecha).aLas(),
            origen = OrigenGasto.NOTIFICACION, moneda = moneda, suscripcion = true
        )

    private fun una(
        vararg fechas: String,
        ajuste: AjusteSuscripcion = AjusteSuscripcion("netflix"),
        hoy: LocalDate = this.hoy
    ) = suscripcionesDe(fechas.map { pago(it) }, mapOf("netflix" to ajuste), hoy).single()

    private fun periodo(desde: String, hasta: String) = Suscripcion.Periodo(dia(desde), dia(hasta))

    @Test
    fun `el periodo sale del primer pago y un pago posterior demorado no lo corre`() {
        val netflix = una("2026-11-08", "2026-12-15", "2027-01-08")
        assertEquals(dia("2026-11-08"), netflix.inicio)
        assertEquals(periodo("2027-01-08", "2027-02-07"), netflix.periodo)
        assertEquals(dia("2027-02-08"), netflix.proximoCobro)
        assertEquals(EstadoSuscripcion.AL_DIA, netflix.estado)
        assertEquals(20f / 31, netflix.periodo.transcurrido(hoy), 0.001f)
    }

    @Test
    fun `cambiar el inicio corrige un primer pago que entro tarde`() {
        val netflix = una("2027-01-25", ajuste = AjusteSuscripcion("netflix", inicio = dia("2027-01-08")))
        assertEquals(periodo("2027-01-08", "2027-02-07"), netflix.periodo)
        assertEquals(dia("2027-02-08"), netflix.proximoCobro)
    }

    @Test
    fun `una del 31 vuelve al 31 despues de febrero`() {
        val pagos = arrayOf("2026-12-31", "2027-01-31", "2027-02-28")
        assertEquals(periodo("2027-02-28", "2027-03-30"), una(*pagos, hoy = dia("2027-03-10")).periodo)
        assertEquals(dia("2027-03-31"), una(*pagos, hoy = dia("2027-03-10")).proximoCobro)
    }

    @Test
    fun `un cobro que entra dos dias antes paga el periodo siguiente`() {
        val netflix = una("2026-12-30", "2027-01-28")
        assertEquals(dia("2027-02-28"), netflix.proximoCobro)
        assertEquals(periodo("2026-12-30", "2027-01-29"), netflix.periodo)
    }

    @Test
    fun `si el primero entro tarde, los siguientes en su dia no figuran sin cobro`() {
        val pagos = arrayOf("2026-11-14", "2026-12-08", "2027-01-08")
        val sinCorregir = una(*pagos)
        assertEquals(EstadoSuscripcion.AL_DIA to dia("2027-02-14"), sinCorregir.let { it.estado to it.proximoCobro })
        val corregida = una(*pagos, ajuste = AjusteSuscripcion("netflix", inicio = dia("2026-11-08")))
        assertEquals(EstadoSuscripcion.AL_DIA to dia("2027-02-08"), corregida.let { it.estado to it.proximoCobro })
    }

    @Test
    fun `si el cobro no llega espera tres dias y despues lo avisa`() {
        val pagos = arrayOf("2026-11-25", "2026-12-25")
        assertEquals(EstadoSuscripcion.AL_DIA, una(*pagos).estado)
        val sinCobro = una(*pagos, hoy = dia("2027-01-29"))
        assertEquals(EstadoSuscripcion.SIN_COBRO, sinCobro.estado)
        assertEquals(dia("2027-01-25"), sinCobro.proximoCobro)
        assertEquals(periodo("2026-12-25", "2027-01-24"), sinCobro.periodo)
        assertEquals(1f, sinCobro.periodo.transcurrido(hoy))
    }

    @Test
    fun `semanal y anual`() {
        val semanal = una("2027-01-11", "2027-01-25", ajuste = AjusteSuscripcion("netflix", frecuencia = Frecuencia.SEMANAL))
        assertEquals(periodo("2027-01-25", "2027-01-31"), semanal.periodo)
        val anual = una("2027-01-05", ajuste = AjusteSuscripcion("netflix", frecuencia = Frecuencia.ANUAL))
        assertEquals(dia("2028-01-05"), anual.proximoCobro)
    }

    @Test
    fun `un inicio posterior al ultimo pago no rompe`() {
        val netflix = una("2027-01-05", ajuste = AjusteSuscripcion("netflix", inicio = dia("2027-01-20")))
        assertEquals(dia("2027-01-20"), netflix.proximoCobro)
        assertEquals(EstadoSuscripcion.SIN_COBRO, netflix.estado)
    }

    @Test
    fun `agrupa por comercio, ordena por proximo cobro y deja afuera lo que no es suscripcion`() {
        val suscripciones = suscripcionesDe(
            listOf(
                pago("2027-01-14", comercio = "SPOTIFY"), pago("2027-01-08", comercio = "NETFLIX ENE.2027"),
                pago("2026-12-08"), pago("2027-01-09", comercio = "Kiosco").copy(suscripcion = false),
                pago("2027-01-09", comercio = SIN_COMERCIO)
            ),
            emptyMap(), hoy
        )
        assertEquals(listOf("netflix" to 2, "spotify" to 1), suscripciones.map { it.clave to it.pagos.size })
    }

    @Test
    fun `el total por mes prorratea, separa monedas y no suma las que no estan al dia`() {
        val suscripciones = suscripcionesDe(
            listOf(
                pago("2027-01-08"), pago("2026-12-08", 7900.0), pago("2027-01-05", 32400.0, "Google One"),
                pago("2027-01-13", 20.0, "ChatGPT", Moneda.USD), pago("2026-12-20", 6500.0, "Prime Video"),
                pago("2027-01-20", 100.0, "Gimnasio")
            ),
            mapOf(
                "google one" to AjusteSuscripcion("google one", frecuencia = Frecuencia.ANUAL),
                "gimnasio" to AjusteSuscripcion("gimnasio", terminada = hoy.aLas())
            ),
            hoy
        )
        assertEquals(mapOf(Moneda.ARS to 11700.0, Moneda.USD to 20.0), suscripciones.totalPorMes())
    }

    @Test
    fun `el ultimo aumento no compara monedas distintas ni cuenta una baja`() {
        fun aumento(vararg pagos: Gasto) = suscripcionesDe(pagos.toList(), emptyMap(), hoy).single().ultimoAumento
        assertEquals(
            Suscripcion.Aumento(1100.0, Moneda.ARS, dia("2026-12-08")),
            aumento(pago("2027-01-08"), pago("2026-12-08"), pago("2026-11-08", 7900.0))
        )
        assertNull(aumento(pago("2027-01-08", 8000.0), pago("2026-12-08")))
        assertNull(aumento(pago("2027-01-08"), pago("2026-12-08", 9.0, moneda = Moneda.USD)))
    }

    private val gastos = GastoRepository(FakeGastoDao())
    private val repositorio = SuscripcionRepository(FakeSuscripcionDao())
    private val editar = EditarSuscripcionUseCase(repositorio)
    private val obtener = ObtenerSuscripcionesUseCase(gastos, repositorio)
    private suspend fun actual() = obtener().first().single()

    @Test
    fun `guardar sin tocar la fecha no la fija`() = runTest {
        gastos.insertar(pago("2026-06-08"))
        editar.guardar(actual(), dia("2026-06-08"), Frecuencia.ANUAL)
        gastos.insertar(pago("2026-05-20"))
        assertEquals(dia("2026-05-20") to Frecuencia.ANUAL, actual().let { it.inicio to it.frecuencia })
        editar.guardar(actual(), dia("2026-05-01"), Frecuencia.MENSUAL)
        assertEquals(dia("2026-05-01") to Frecuencia.MENSUAL, actual().let { it.inicio to it.frecuencia })
    }

    @Test
    fun `terminarla se puede deshacer, y un pago nuevo la reactiva con otro periodo`() = runTest {
        gastos.insertar(pago("2026-06-08"))
        editar.guardar(actual(), dia("2026-06-01"), Frecuencia.MENSUAL)
        editar.terminar(actual(), ahora = dia("2026-07-01").aLas())
        assertEquals(EstadoSuscripcion.TERMINADA, actual().estado)
        editar.guardar(actual(), dia("2026-06-02"), Frecuencia.MENSUAL)
        assertEquals(EstadoSuscripcion.TERMINADA to dia("2026-06-02"), actual().let { it.estado to it.inicio })
        editar.reactivar(actual())
        assertEquals(dia("2026-06-02"), actual().inicio)
        assertEquals(null, repositorio.obtenerAjustes().first().getValue("netflix").terminada)

        editar.terminar(actual(), ahora = dia("2026-07-01").aLas())
        gastos.insertar(pago("2026-11-20"))
        assertEquals(dia("2026-11-20"), actual().inicio)
        editar.guardar(actual(), dia("2026-11-15"), Frecuencia.MENSUAL)
        assertEquals(dia("2026-11-15"), actual().inicio)
    }
}

package com.calvimonti.ordenars.domain.model

import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Test

class FiltrosHistorialTest {

    private fun fecha(mes: Int, dia: Int, hora: Int = 12) =
        Calendar.getInstance().apply { clear(); set(2027, mes - 1, dia, hora, 0) }.timeInMillis

    private fun gasto(nombre: String, fecha: Long, categoria: String = "Comida", suscripcion: Boolean = false) = Gasto(
        monto = 1.0, descripcion = nombre, categoria = categoria, fecha = fecha, origen = OrigenGasto.MANUAL,
        suscripcion = suscripcion
    )

    private val ahora = fecha(5, 14)
    private val gastos = listOf(
        gasto("hoy", ahora),
        gasto("netflix", fecha(5, 10), "Entretenimiento", suscripcion = true),
        gasto("chatgpt", fecha(5, 1, hora = 0), "Productividad", suscripcion = true),
        gasto("cine", fecha(5, 2), "Entretenimiento"),
        gasto("abril", fecha(4, 30, hora = 23), "Entretenimiento", suscripcion = true),
        gasto("enero", fecha(1, 5)),
    )

    private fun filtrar(filtros: FiltrosHistorial) = filtros.aplicar(gastos, ahora).map { it.descripcion }

    @Test
    fun `cada periodo deja solo lo suyo`() {
        assertEquals(gastos.size, filtrar(FiltrosHistorial()).size)
        assertEquals(listOf("hoy", "netflix"), filtrar(FiltrosHistorial(Periodo.ESTA_SEMANA)))
        assertEquals(listOf("hoy", "netflix", "chatgpt", "cine"), filtrar(FiltrosHistorial(Periodo.ESTE_MES)))
        assertEquals(gastos.size - 1, filtrar(FiltrosHistorial(Periodo.ULTIMOS_3_MESES)).size)
    }

    @Test
    fun `los filtros se combinan`() {
        assertEquals(listOf("netflix", "chatgpt", "abril"), filtrar(FiltrosHistorial(suscripcion = true)))
        assertEquals(listOf("hoy", "cine", "enero"), filtrar(FiltrosHistorial(suscripcion = false)))
        assertEquals(
            listOf("netflix"),
            filtrar(FiltrosHistorial(Periodo.ESTE_MES, suscripcion = true, categoria = "Entretenimiento"))
        )
    }
}

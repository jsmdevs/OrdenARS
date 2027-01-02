package com.calvimonti.ordenars.domain.model

import com.calvimonti.ordenars.ui.components.claveDeServicio
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlin.math.abs

/** Un comercio que cobró dos meses seguidos y del que el usuario no dijo si es una suscripción. */
data class PosibleSuscripcion(val servicio: String, val ultimo: Gasto, val anterior: Gasto)

// Un cobro mensual se corre unos días por los fines de semana, y sube de un mes a otro.
private const val DIAS_DE_DIFERENCIA = 4L
private const val VARIACION_MAXIMA = 1.25

// Más viejo que esto ya no es algo que se esté pagando.
private const val DIAS_DESDE_EL_ULTIMO = 35L

/**
 * Mira los dos últimos pagos de cada comercio: uno al que se va seguido tiene otra compra
 * en el medio y queda afuera. [elegidas] es lo que el usuario ya dijo, por clave: no se
 * vuelve a preguntar.
 */
fun posiblesSuscripciones(
    gastos: List<Gasto>,
    elegidas: Map<String, Boolean>,
    hoy: LocalDate,
    zona: ZoneId = ZoneId.systemDefault(),
    comercios: Map<String, Comercio> = emptyMap()
): List<PosibleSuscripcion> = gastos
    .filter { it.textoDelComercio != null && it.dia(zona) <= hoy }
    .groupBy { claveDeConsumo(it.textoDelComercio!!) }
    .entries.groupBy { (clave, _) -> claveDeServicio(clave, comercios) } // aunque cambie la billetera
    .filterValues { grupos -> grupos.none { it.key in elegidas } }
    .mapValues { (_, grupos) -> grupos.flatMap { it.value } }
    .filterValues { pagos -> pagos.size > 1 && pagos.none { it.suscripcion } }
    .map { (servicio, pagos) ->
        val (ultimo, anterior) = pagos.sortedByDescending { it.fecha }
        PosibleSuscripcion(servicio, ultimo, anterior)
    }
    .filter { it.pareceMensual(zona) && it.ultimo.dia(zona) >= hoy.minusDays(DIAS_DESDE_EL_ULTIMO) }
    .sortedByDescending { it.ultimo.fecha }

private fun PosibleSuscripcion.pareceMensual(zona: ZoneId): Boolean {
    val corrido = ChronoUnit.DAYS.between(anterior.dia(zona).plusMonths(1), ultimo.dia(zona))
    val (menor, mayor) = listOf(ultimo.monto, anterior.monto).sorted()
    return ultimo.moneda == anterior.moneda && abs(corrido) <= DIAS_DE_DIFERENCIA && mayor <= menor * VARIACION_MAXIMA
}

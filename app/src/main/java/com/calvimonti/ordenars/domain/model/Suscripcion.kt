package com.calvimonti.ordenars.domain.model

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * Un pago que entra hasta [diasDeAdelanto] días antes de un período es el de ese
 * período. Es un tercio del mes porque, si el primer pago se demoró por rechazos, los
 * siguientes llegan siempre "antes"; uno más adelantado es el período anterior, pagado tarde.
 */
enum class Frecuencia(val unidad: ChronoUnit, val vecesPorMes: Double, val diasDeAdelanto: Long) {
    SEMANAL(ChronoUnit.WEEKS, 52.0 / 12, 2),
    MENSUAL(ChronoUnit.MONTHS, 1.0, 10),
    ANUAL(ChronoUnit.YEARS, 1.0 / 12, 30)
}

/** Lo que el usuario corrigió de una suscripción. */
data class AjusteSuscripcion(
    val clave: String, // ver claveDeConsumo()
    /** null: los períodos se cuentan desde el primer pago registrado. */
    val inicio: LocalDate? = null,
    val frecuencia: Frecuencia = Frecuencia.MENSUAL,
    /** Cuándo dijo que ya no la tiene (epoch ms). Un pago posterior la reactiva. */
    val terminada: Long? = null
)

enum class EstadoSuscripcion { AL_DIA, SIN_COBRO, TERMINADA }

data class Suscripcion(
    val clave: String,
    /** Nunca vacía, del más nuevo al más viejo. */
    val pagos: List<Gasto>,
    val inicio: LocalDate,
    val frecuencia: Frecuencia,
    /** El período en curso o, si falta un cobro, el último pagado. */
    val periodo: Periodo,
    val proximoCobro: LocalDate,
    val estado: EstadoSuscripcion
) {
    /** El último día es inclusive. */
    data class Periodo(val desde: LocalDate, val hasta: LocalDate) {
        /** Qué parte ya pasó, entre 0 y 1. */
        fun transcurrido(hoy: LocalDate): Float {
            val dias = ChronoUnit.DAYS.between(desde, hasta) + 1
            return (ChronoUnit.DAYS.between(desde, hoy).toFloat() / dias).coerceIn(0f, 1f)
        }
    }

    data class Aumento(val diferencia: Double, val moneda: Moneda, val fecha: LocalDate)

    val ultimoPago: Gasto get() = pagos.first()

    val ultimoAumento: Aumento?
        get() = pagos.zipWithNext().firstOrNull { (nuevo, anterior) ->
            nuevo.moneda == anterior.moneda && nuevo.monto > anterior.monto
        }?.let { (nuevo, anterior) -> Aumento(nuevo.monto - anterior.monto, nuevo.moneda, nuevo.dia()) }
}

// Lo que se espera un cobro antes de avisar que no llegó.
private const val DIAS_DE_ESPERA = 3L

/**
 * Arma las suscripciones a partir de los gastos marcados, primero las de cobro más
 * cercano. Los que no dicen el comercio quedan afuera: no se sabe de cuál son. Tampoco
 * cuentan los de una fecha que todavía no llegó.
 */
fun suscripcionesDe(
    gastos: List<Gasto>,
    ajustes: Map<String, AjusteSuscripcion>,
    hoy: LocalDate,
    zona: ZoneId = ZoneId.systemDefault()
): List<Suscripcion> = gastos
    .filter { it.suscripcion && it.textoDelComercio != null && it.dia(zona) <= hoy }
    .groupBy { claveDeConsumo(it.textoDelComercio!!) }
    .map { (clave, pagos) ->
        armarSuscripcion(pagos.sortedByDescending { it.fecha }, ajustes[clave] ?: AjusteSuscripcion(clave), hoy, zona)
    }
    .sortedBy { it.proximoCobro }

private fun armarSuscripcion(
    pagos: List<Gasto>,
    ajuste: AjusteSuscripcion,
    hoy: LocalDate,
    zona: ZoneId
): Suscripcion {
    // Si la dejó y volvió a pagarla, los períodos arrancan de nuevo.
    val desdeQueVolvio = ajuste.terminada?.let { fin -> pagos.filter { it.fecha > fin } }.orEmpty()
    val volvio = desdeQueVolvio.isNotEmpty()
    val inicio = when {
        volvio -> desdeQueVolvio.last().dia(zona)
        else -> ajuste.inicio ?: pagos.last().dia(zona)
    }
    val unidad = ajuste.frecuencia.unidad
    // Siempre desde el inicio: sumando de a un mes, una del 31 quedaría corrida después de febrero.
    fun comienzo(numero: Long): LocalDate = inicio.plus(numero, unidad)
    fun numeroDe(dia: LocalDate): Long {
        var numero = unidad.between(inicio, dia)
        while (comienzo(numero) > dia) numero--
        while (comienzo(numero + 1) <= dia) numero++
        return numero
    }

    val pagado = numeroDe(pagos.first().dia(zona).plusDays(ajuste.frecuencia.diasDeAdelanto))
    val mostrado = minOf(pagado, numeroDe(hoy))
    val proximo = comienzo(pagado + 1)
    return Suscripcion(
        clave = ajuste.clave,
        pagos = pagos,
        inicio = inicio,
        frecuencia = ajuste.frecuencia,
        periodo = Suscripcion.Periodo(comienzo(mostrado), comienzo(mostrado + 1).minusDays(1)),
        proximoCobro = proximo,
        estado = when {
            ajuste.terminada != null && !volvio -> EstadoSuscripcion.TERMINADA
            hoy > proximo.plusDays(DIAS_DE_ESPERA) -> EstadoSuscripcion.SIN_COBRO
            else -> EstadoSuscripcion.AL_DIA
        }
    )
}

fun Gasto.dia(zona: ZoneId = ZoneId.systemDefault()): LocalDate =
    Instant.ofEpochMilli(fecha).atZone(zona).toLocalDate()

/** Lo que se paga por mes, por moneda. Una anual suma su doceava parte y las que no están al día no suman. */
fun List<Suscripcion>.totalPorMes(): Map<Moneda, Double> = filter { it.estado == EstadoSuscripcion.AL_DIA }
    .groupBy { it.ultimoPago.moneda }
    .toSortedMap()
    .mapValues { (_, lista) -> lista.sumOf { it.ultimoPago.monto * it.frecuencia.vecesPorMes } }

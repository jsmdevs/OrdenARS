package com.calvimonti.ordenars.domain.model

import com.calvimonti.ordenars.ui.components.claveDeServicio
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
    val terminada: Long? = null,
    val precio: PrecioElegido? = null
) {
    /**
     * En qué moneda está el precio. Con los pagos en pesos no se puede saber que es en dólares.
     * Vale hasta que llega un cobro en otra moneda después de [fijado] (epoch ms).
     */
    data class PrecioElegido(val moneda: Moneda, val monto: Double?, val fijado: Long)
}

/** En el orden en que se muestran en Inicio. */
enum class EstadoSuscripcion { RECHAZADA, AL_DIA, SIN_COBRO, TERMINADA }

data class Suscripcion(
    /** La de su ajuste o, si no tiene, la del primer pago. */
    val clave: String,
    /** Las de todos sus pagos: cada billetera puede escribir distinto el comercio. */
    val claves: Set<String>,
    /** Nunca vacía, del más nuevo al más viejo. */
    val pagos: List<Gasto>,
    val inicio: LocalDate,
    val frecuencia: Frecuencia,
    /** El período en curso o, si falta un cobro, el último pagado. */
    val periodo: Periodo,
    val proximoCobro: LocalDate,
    val estado: EstadoSuscripcion,
    /** Del más nuevo al más viejo, también los de cobros que después entraron. */
    val rechazos: List<PagoRechazado> = emptyList(),
    /** Los del cobro que todavía no entró. */
    val rechazosPendientes: List<PagoRechazado> = emptyList(),
    private val precioElegido: AjusteSuscripcion.PrecioElegido? = null
) {
    /** El último día es inclusive. */
    data class Periodo(val desde: LocalDate, val hasta: LocalDate) {
        /** Qué parte ya pasó, entre 0 y 1. */
        fun transcurrido(hoy: LocalDate): Float {
            val dias = ChronoUnit.DAYS.between(desde, hasta) + 1
            return (ChronoUnit.DAYS.between(desde, hoy).toFloat() / dias).coerceIn(0f, 1f)
        }
    }

    data class Precio(val moneda: Moneda, val monto: Double?)

    data class Aumento(val diferencia: Double, val moneda: Moneda, val fecha: LocalDate)

    val ultimoPago: Gasto get() = pagos.first()

    /** El precio en dólares o euros, aunque se pague en pesos. null si está en pesos. */
    val precioOriginal: Precio?
        get() {
            val ultimoCobro = pagos.firstOrNull { it.moneda != Moneda.ARS }
            if (precioElegido == null || (ultimoCobro != null && ultimoCobro.fecha > precioElegido.fijado)) {
                return ultimoCobro?.let { Precio(it.moneda, it.monto) }
            }
            val moneda = precioElegido.moneda.takeIf { it != Moneda.ARS } ?: return null
            return Precio(moneda, precioElegido.monto ?: pagos.firstOrNull { it.moneda == moneda }?.monto)
        }

    /** Solo en la moneda del precio: si es en dólares, pagar más pesos puede ser solo que subió el dólar. */
    val ultimoAumento: Aumento?
        get() {
            val moneda = precioOriginal?.moneda ?: Moneda.ARS
            val precios = pagos.filter { it.moneda == moneda }.map { it.fecha to it.monto } +
                listOfNotNull(precioElegido?.takeIf { it.moneda == moneda }?.let { elegido -> elegido.monto?.let { elegido.fijado to it } })
            return precios.sortedByDescending { it.first }.zipWithNext()
                .firstOrNull { (nuevo, anterior) -> nuevo.second > anterior.second }
                ?.let { (nuevo, anterior) -> Aumento(nuevo.second - anterior.second, moneda, diaDe(nuevo.first)) }
        }

    /** Cómo quedaría con otros ajustes. */
    fun con(ajuste: AjusteSuscripcion, hoy: LocalDate, zona: ZoneId = ZoneId.systemDefault()): Suscripcion =
        armarSuscripcion(claves, pagos, rechazos, ajuste, hoy, zona)
}

// Lo que se espera un cobro antes de avisar que no llegó.
private const val DIAS_DE_ESPERA = 3L

// Si en este tiempo no hubo otro intento ni entró el pago, ya no lo están por cobrar.
private const val DIAS_DE_RECHAZO = 30L

/**
 * Arma las suscripciones a partir de los gastos marcados, primero las de cobro más
 * cercano. Los que no dicen el comercio quedan afuera: no se sabe de cuál son. Tampoco
 * cuentan los de una fecha que todavía no llegó. Los pagos del mismo servicio van juntos
 * aunque se hayan hecho con billeteras distintas, ver [claveDeServicio].
 */
fun suscripcionesDe(
    gastos: List<Gasto>,
    ajustes: Map<String, AjusteSuscripcion>,
    hoy: LocalDate,
    zona: ZoneId = ZoneId.systemDefault(),
    comercios: Map<String, Comercio> = emptyMap(),
    rechazos: List<PagoRechazado> = emptyList()
): List<Suscripcion> {
    val rechazosPorServicio = rechazos.filter { it.dia(zona) <= hoy }
        .sortedByDescending { it.fecha }
        .groupBy { claveDeServicio(claveDeConsumo(it.descripcion), comercios) }
    return gastos
        .filter { it.suscripcion && it.textoDelComercio != null && it.dia(zona) <= hoy }
        .sortedByDescending { it.fecha }
        .groupBy { claveDeConsumo(it.textoDelComercio!!) }
        .entries.groupBy { (clave, _) -> claveDeServicio(clave, comercios) }
        .map { (servicio, grupos) ->
            val claves = grupos.map { it.key } // la del último pago primero
            val pagos = grupos.flatMap { it.value }.sortedByDescending { it.fecha }
            val ajuste = claves.firstNotNullOfOrNull { ajustes[it] }
                ?: AjusteSuscripcion(claveDeConsumo(pagos.last().textoDelComercio!!))
            armarSuscripcion(claves.toSet(), pagos, rechazosPorServicio[servicio].orEmpty(), ajuste, hoy, zona)
        }
        .sortedBy { it.proximoCobro }
}

private fun armarSuscripcion(
    claves: Set<String>,
    pagos: List<Gasto>,
    rechazos: List<PagoRechazado>,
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
    val pendientes = rechazos.filter { numeroDe(it.dia(zona).plusDays(ajuste.frecuencia.diasDeAdelanto)) > pagado }
    val rechazada = pendientes.isNotEmpty() && hoy <= pendientes.first().dia(zona).plusDays(DIAS_DE_RECHAZO)
    return Suscripcion(
        clave = ajuste.clave,
        claves = claves,
        pagos = pagos,
        inicio = inicio,
        frecuencia = ajuste.frecuencia,
        periodo = Suscripcion.Periodo(comienzo(mostrado), comienzo(mostrado + 1).minusDays(1)),
        proximoCobro = proximo,
        estado = when {
            ajuste.terminada != null && !volvio -> EstadoSuscripcion.TERMINADA
            rechazada -> EstadoSuscripcion.RECHAZADA
            hoy > proximo.plusDays(DIAS_DE_ESPERA) -> EstadoSuscripcion.SIN_COBRO
            else -> EstadoSuscripcion.AL_DIA
        },
        rechazos = rechazos,
        rechazosPendientes = pendientes,
        precioElegido = ajuste.precio
    )
}

fun Gasto.dia(zona: ZoneId = ZoneId.systemDefault()): LocalDate = diaDe(fecha, zona)

private fun diaDe(fecha: Long, zona: ZoneId = ZoneId.systemDefault()): LocalDate =
    Instant.ofEpochMilli(fecha).atZone(zona).toLocalDate()

/** Las que se siguen cobrando: con un pago rechazado la billetera o el servicio suelen volver a intentar. */
val Suscripcion.activa: Boolean
    get() = estado == EstadoSuscripcion.AL_DIA || estado == EstadoSuscripcion.RECHAZADA

/** Lo que se paga por mes, por moneda. Una anual suma su doceava parte y las que no están activas no suman. */
fun List<Suscripcion>.totalPorMes(): Map<Moneda, Double> = filter { it.activa }
    .groupBy { it.ultimoPago.moneda }
    .toSortedMap()
    .mapValues { (_, lista) -> lista.sumOf { it.ultimoPago.monto * it.frecuencia.vecesPorMes } }

/**
 * El pago del que salen el nombre y el logo: el del comercio que editó el usuario o, si no,
 * el de nombre más corto. Entre "Spotify" y "Dlo Spotify", el primero.
 */
fun Map<String, Comercio>.representanteDe(suscripcion: Suscripcion): Gasto {
    val distintos = suscripcion.pagos.distinctBy { it.textoDelComercio?.let(::claveDeConsumo) }
    return distintos.firstOrNull { de(it) != null } ?: distintos.minBy { nombreDe(it).length }
}

fun Map<String, Comercio>.nombreDe(suscripcion: Suscripcion): String = nombreDe(representanteDe(suscripcion))

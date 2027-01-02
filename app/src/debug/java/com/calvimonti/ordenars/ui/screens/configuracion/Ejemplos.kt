package com.calvimonti.ordenars.ui.screens.configuracion

import com.calvimonti.ordenars.domain.model.AjusteSuscripcion
import com.calvimonti.ordenars.domain.model.Frecuencia
import com.calvimonti.ordenars.domain.model.Gasto
import com.calvimonti.ordenars.domain.model.Moneda
import com.calvimonti.ordenars.domain.model.OrigenGasto
import com.calvimonti.ordenars.domain.model.SIN_COMERCIO
import com.calvimonti.ordenars.domain.model.claveDeConsumo
import java.time.LocalDate
import java.time.ZoneId
import kotlin.random.Random

/** Lo que distingue a un ejemplo de un gasto real. Se ve en el detalle, como notificación original. */
internal const val MARCA_DE_EJEMPLO = "Consumo de ejemplo de OrdenARS (no es real)"

internal class Ejemplos(val gastos: List<Gasto>, val ajustes: List<AjusteSuscripcion>)

private class Compra(
    val comercio: String,
    val categoria: String,
    val billetera: String, // vacía: cargado a mano
    val montos: IntRange,
    val moneda: Moneda = Moneda.ARS
)

// Cada categoría y cada medio de pago, con comercios que tienen logo y otros que no.
private val COMPRAS = listOf(
    Compra("CARREFOUR", "Comida", "Ualá", 25_000..140_000),
    Compra("YPF", "Transporte", "Santander", 24_000..60_000),
    Compra("Café Ejemplo", "Comida", "Mercado Pago", 4_000..12_000),
    Compra("STEAM", "Entretenimiento", "AstroPay", 5..40, Moneda.USD),
    Compra("Farmacia Ejemplo", "Salud", "Brubank", 8_000..45_000),
    Compra("UBER", "Transporte", "Naranja X", 3_000..15_000),
    Compra("EDESUR", "Servicios", "Personal Pay", 22_000..50_000),
    Compra("RAPPI", "Comida", "Mercado Pago", 9_000..32_000),
    Compra("Ana Perez", "Transferencias", "Santander", 10_000..80_000),
    Compra("Librería Ejemplo", "Productividad", "Galicia", 9_000..40_000),
    Compra("BOOKING", "Otros", "Wise", 40..160, Moneda.EUR),
    Compra("Kiosco Ejemplo", "Comida", "", 1_000..6_000),
    Compra(SIN_COMERCIO, "Otros", "MODO", 2_000..30_000)
)

private const val CANTIDAD_DE_COMPRAS = 90
private const val DIAS_ENTRE_COMPRAS = 2 // cubren 6 meses, y cada categoría aparece todos los meses

/** [montos] va del más nuevo al más viejo: uno por período hacia atrás desde hace [diasDelUltimo] días. */
private class Abono(
    val comercio: String,
    val categoria: String,
    val billetera: String,
    val diasDelUltimo: Long,
    val montos: List<Int>,
    val moneda: Moneda = Moneda.ARS,
    val frecuencia: Frecuencia = Frecuencia.MENSUAL,
    /** Cuántos días tarde entró cada pago, por su lugar en [montos]: lo que pasa después de varios rechazos. */
    val demoras: Map<Int, Long> = emptyMap(),
    val terminadaHace: Long? = null,
    val marcado: Boolean = true
)

private val ABONOS = listOf(
    // Con un aumento, y un pago del medio que entró tarde: el período no se corre.
    Abono("NETFLIX", "Entretenimiento", "Mercado Pago", 27, listOf(9_000, 9_000, 7_900, 7_900, 7_900, 7_900), demoras = mapOf(3 to 4)),
    Abono("CHATGPT", "Productividad", "AstroPay", 15, List(5) { 20 }, Moneda.USD),
    // El primer pago entró 6 días tarde: hay que corregirle la fecha de inicio.
    Abono("SPOTIFY", "Entretenimiento", "AstroPay", 24, List(4) { 3_300 }, demoras = mapOf(3 to 6)),
    Abono("Hosting Ejemplo", "Servicios", "ARQ", 10, List(6) { 12 }, Moneda.EUR),
    Abono("GOOGLE ONE", "Servicios", "Naranja X", 23, listOf(32_400), frecuencia = Frecuencia.ANUAL),
    Abono("Clase Ejemplo", "Salud", "Brubank", 2, List(10) { 6_000 }, frecuencia = Frecuencia.SEMANAL),
    // Hace más de un mes que no se cobra.
    Abono("PRIME VIDEO", "Entretenimiento", "Ualá", 40, listOf(6_500, 6_500, 5_900)),
    Abono("DISNEY PLUS", "Entretenimiento", "Santander", 75, listOf(10_900, 9_800), terminadaHace = 60),
    // Sin marcar: la app pregunta si es una suscripción.
    Abono("Gimnasio Ejemplo", "Salud", "Mercado Pago", 8, listOf(18_000, 18_000), marcado = false)
)

/** Seis meses hacia atrás desde [hoy], siempre los mismos para la misma fecha. */
internal fun generarEjemplos(hoy: LocalDate): Ejemplos {
    val azar = Random(7)
    val compras = List(CANTIDAD_DE_COMPRAS) { indice ->
        val compra = COMPRAS[indice % COMPRAS.size]
        // Una vez barato y la siguiente caro: con dos montos parecidos, la app preguntaría si es una suscripción.
        val tercio = (compra.montos.last - compra.montos.first) / 3
        val desde = if (indice / COMPRAS.size % 2 == 0) compra.montos.first else compra.montos.last - tercio
        val entero = azar.nextInt(desde, desde + tercio + 1)
        ejemplo(
            comercio = compra.comercio,
            categoria = compra.categoria,
            billetera = compra.billetera,
            moneda = compra.moneda,
            monto = if (compra.moneda == Moneda.ARS) (entero / 50 * 50).toDouble() else entero + 0.99,
            // Los de hoy van a la medianoche, para no quedar en el futuro.
            fecha = hoy.minusDays(indice.toLong() * DIAS_ENTRE_COMPRAS).aLas(if (indice == 0) 0 else azar.nextInt(8, 23))
        )
    }
    val pagos = ABONOS.flatMap { abono ->
        val ultimo = hoy.minusDays(abono.diasDelUltimo)
        abono.montos.mapIndexed { indice, monto ->
            ejemplo(
                comercio = abono.comercio,
                categoria = abono.categoria,
                billetera = abono.billetera,
                moneda = abono.moneda,
                monto = monto.toDouble(),
                fecha = ultimo.minus(indice.toLong(), abono.frecuencia.unidad)
                    .plusDays(abono.demoras[indice] ?: 0).aLas(10),
                suscripcion = abono.marcado
            )
        }
    }
    val ajustes = ABONOS.filter { it.frecuencia != Frecuencia.MENSUAL || it.terminadaHace != null }.map { abono ->
        AjusteSuscripcion(
            clave = claveDeConsumo(abono.comercio),
            frecuencia = abono.frecuencia,
            terminada = abono.terminadaHace?.let { hoy.minusDays(it).aLas(12) }
        )
    }
    return Ejemplos(compras + pagos, ajustes)
}

private fun LocalDate.aLas(hora: Int): Long = atTime(hora, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

private fun ejemplo(
    comercio: String,
    categoria: String,
    billetera: String,
    moneda: Moneda,
    monto: Double,
    fecha: Long,
    suscripcion: Boolean = false
) = Gasto(
    monto = monto,
    moneda = moneda,
    descripcion = comercio,
    categoria = categoria,
    fecha = fecha,
    origen = if (billetera.isEmpty()) OrigenGasto.MANUAL else OrigenGasto.NOTIFICACION,
    nombreBilletera = billetera,
    textoOriginal = MARCA_DE_EJEMPLO,
    suscripcion = suscripcion
)

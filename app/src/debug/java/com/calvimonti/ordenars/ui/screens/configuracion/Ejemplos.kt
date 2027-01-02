package com.calvimonti.ordenars.ui.screens.configuracion

import com.calvimonti.ordenars.domain.model.AjusteSuscripcion
import com.calvimonti.ordenars.domain.model.Frecuencia
import com.calvimonti.ordenars.domain.model.Gasto
import com.calvimonti.ordenars.domain.model.Moneda
import com.calvimonti.ordenars.domain.model.OrigenGasto
import com.calvimonti.ordenars.domain.model.PagoRechazado
import com.calvimonti.ordenars.domain.model.SIN_COMERCIO
import com.calvimonti.ordenars.domain.model.claveDeConsumo
import java.time.LocalDate
import java.time.ZoneId
import kotlin.random.Random

/** Lo que distingue a un ejemplo de un gasto real. Se ve en el detalle, como notificación original. */
internal const val MARCA_DE_EJEMPLO = "Consumo de ejemplo de OrdenARS (no es real)"

internal class Ejemplos(
    val gastos: List<Gasto>,
    val ajustes: List<AjusteSuscripcion>,
    val rechazos: List<PagoRechazado>
)

private class Compra(
    val comercio: String,
    val categoria: String,
    val billetera: String, // vacía: cargado a mano
    val montos: IntRange,
    val moneda: Moneda = Moneda.ARS
)

// Cada categoría y cada medio de pago, con comercios que tienen logo y otros que no.
private val COMPRAS = listOf(
    Compra("CARREFOUR", "Supermercados", "Ualá", 25_000..140_000),
    Compra("YPF", "Auto", "Santander", 24_000..60_000),
    Compra("Café Ejemplo", "Comida", "Mercado Pago", 4_000..12_000),
    Compra("Peluquería Ejemplo", "Belleza", "AstroPay", 9_000..28_000),
    Compra("STEAM", "Gaming", "AstroPay", 5..40, Moneda.USD),
    Compra("Farmacia Ejemplo", "Salud", "Brubank", 8_000..45_000),
    Compra("UBER", "Transporte", "Naranja X", 3_000..15_000),
    Compra("Parrilla Ejemplo", "Restaurant", "Mercado Pago", 18_000..60_000),
    Compra("EDESUR", "Servicios", "Personal Pay", 22_000..50_000),
    Compra("RAPPI", "Delivery", "Mercado Pago", 9_000..32_000),
    Compra("Ana Perez", "Transferencias", "Santander", 10_000..80_000),
    Compra("Librería Ejemplo", "Educación", "Galicia", 9_000..40_000),
    Compra("Cervecería Ejemplo", "Bares", "AstroPay", 8_000..26_000),
    Compra("BOOKING", "Viajes", "Wise", 40..160, Moneda.EUR),
    Compra("Veterinaria Ejemplo", "Mascotas", "AstroPay", 12_000..48_000),
    Compra("Kiosco Ejemplo", "Comida", "", 1_000..6_000),
    Compra("Impuesto Ejemplo", "Impuestos", "Galicia", 15_000..52_000),
    Compra("NIKE", "Vestimenta", "Naranja X", 35_000..120_000),
    Compra("MERCADO LIBRE", "Shopping", "Mercado Pago", 10_000..90_000),
    Compra("EASY", "Hogar", "Ualá", 12_000..75_000),
    Compra("Taller de motos Ejemplo", "Moto", "Brubank", 14_000..70_000),
    Compra("Perfumería Ejemplo", "Cuidado personal", "Ualá", 7_000..36_000),
    Compra("FRAVEGA", "Tecnología", "Santander", 40_000..190_000),
    Compra("Teatro Ejemplo", "Salidas", "AstroPay", 12_000..44_000),
    Compra("Juguetería Ejemplo", "Hijos", "Mercado Pago", 9_000..38_000),
    Compra("Regalo para mamá", "Familia", "", 10_000..50_000),
    Compra("Asado con amigos", "Amigos", "", 8_000..30_000),
    Compra("Cancha Ejemplo", "Deportes", "Mercado Pago", 5_000..18_000),
    Compra("Pinturería Ejemplo", "Hobbies", "Ualá", 6_000..25_000),
    Compra("TEMU", "Boludeces", "AstroPay", 4..30, Moneda.USD),
    Compra("Oficina Ejemplo", "Trabajo", "Galicia", 10_000..42_000),
    Compra("Insumos Ejemplo", "Mi Negocio", "Santander", 20_000..95_000),
    Compra("Cajero Ejemplo", "Cajeros", "Galicia", 20_000..100_000),
    Compra("Fondo Ejemplo", "Inversiones", "Ualá", 30_000..150_000),
    Compra("Comedor Ejemplo", "Donaciones", "Mercado Pago", 3_000..15_000),
    Compra("Varios Ejemplo", "Otros", "", 2_000..20_000),
    Compra(SIN_COMERCIO, "Sin categoría", "MODO", 2_000..30_000)
)

private const val CANTIDAD_DE_COMPRAS = 180
private const val DIAS_ENTRE_COMPRAS = 1 // cubren 6 meses: cada categoría aparece varias veces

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
    val marcado: Boolean = true,
    /** Los últimos pagos, si se hicieron con otra billetera: cuántos son y cómo los avisa. */
    val cambio: Cambio? = null,
    /** Hace cuántos días rechazó cada intento del cobro que falta. */
    val rechazos: List<Long> = emptyList()
)

private class Cambio(val cantidad: Int, val billetera: String, val comercio: String, val moneda: Moneda = Moneda.ARS)

private val ABONOS = listOf(
    // Con un aumento, y un pago del medio que entró tarde: el período no se corre.
    Abono("NETFLIX", "Entretenimiento", "Mercado Pago", 27, listOf(9_000, 9_000, 7_900, 7_900, 7_900, 7_900), demoras = mapOf(3 to 4)),
    Abono("CHATGPT", "Productividad", "AstroPay", 15, listOf(31_500, 30_000, 20, 20, 20), Moneda.USD,
        // Otra billetera la avisa en pesos: la suba es del dólar y no del servicio.
        cambio = Cambio(2, "Mercado Pago", "CHATGPT")),
    Abono("CLAUDE", "Productividad", "AstroPay", 12, List(3) { 20 }, Moneda.USD),
    // Pasó un mes, y los dos intentos de cobro se rechazaron.
    Abono("PARAMOUNT PLUS", "Entretenimiento", "AstroPay", 32, List(3) { 5_300 }, rechazos = listOf(1, 2)),
    // El primer pago entró 6 días tarde: hay que corregirle la fecha de inicio.
    Abono("SPOTIFY", "Entretenimiento", "AstroPay", 24, List(4) { 3_300 }, demoras = mapOf(3 to 6),
        // La otra billetera escribe distinto el comercio: sigue siendo la misma.
        cambio = Cambio(1, "Mercado Pago", "DLO*SPOTIFY")),
    Abono("Hosting Ejemplo", "Servicios", "ARQ", 10, List(6) { 12 }, Moneda.EUR),
    Abono("GOOGLE ONE", "Servicios", "Naranja X", 23, listOf(32_400), frecuencia = Frecuencia.ANUAL),
    Abono("Clase Ejemplo", "Educación", "Brubank", 2, List(10) { 6_000 }, frecuencia = Frecuencia.SEMANAL),
    // Hace más de un mes que no se cobra.
    Abono("PRIME VIDEO", "Entretenimiento", "Ualá", 40, listOf(6_500, 6_500, 5_900)),
    Abono("DISNEY PLUS", "Entretenimiento", "Santander", 75, listOf(10_900, 9_800), terminadaHace = 60),
    // Sin marcar: la app pregunta si es una suscripción.
    Abono("Gimnasio Ejemplo", "Deportes", "Mercado Pago", 8, listOf(18_000, 18_000), marcado = false)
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
            val cambio = abono.cambio?.takeIf { indice < it.cantidad }
            ejemplo(
                comercio = cambio?.comercio ?: abono.comercio,
                categoria = abono.categoria,
                billetera = cambio?.billetera ?: abono.billetera,
                moneda = cambio?.moneda ?: abono.moneda,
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
    val rechazos = ABONOS.flatMap { abono ->
        abono.rechazos.map { dias ->
            PagoRechazado(
                descripcion = abono.comercio,
                monto = abono.montos.first().toDouble(),
                moneda = abono.moneda,
                fecha = hoy.minusDays(dias).aLas(9),
                nombreBilletera = abono.billetera,
                textoOriginal = MARCA_DE_EJEMPLO
            )
        }
    }
    return Ejemplos(compras + pagos, ajustes, rechazos)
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

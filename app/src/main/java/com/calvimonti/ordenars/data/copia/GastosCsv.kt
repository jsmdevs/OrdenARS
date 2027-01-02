package com.calvimonti.ordenars.data.copia

import com.calvimonti.ordenars.domain.model.ArchivoInvalidoException
import com.calvimonti.ordenars.domain.model.Gasto
import com.calvimonti.ordenars.domain.model.Moneda
import com.calvimonti.ordenars.domain.model.OrigenGasto
import com.calvimonti.ordenars.domain.model.nombreActualDeBilletera
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val ENCABEZADO = "Fecha,Monto,Moneda,Categoria,Descripcion,Origen,Billetera"
private const val ENCABEZADO_1_0 = "Fecha,Monto,Categoria,Descripcion,Origen,Billetera" // todo en pesos

private fun formatoFecha() =
    SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("es", "AR")).apply { isLenient = false }

fun escribirCsv(gastos: List<Gasto>): String = buildString {
    val formatoFecha = formatoFecha()
    appendLine(ENCABEZADO)
    gastos.forEach { gasto ->
        appendLine(
            listOf(
                formatoFecha.format(Date(gasto.fecha)),
                gasto.monto.toString(),
                gasto.moneda.name,
                gasto.categoria.sinComasNiSaltos(),
                gasto.descripcion.sinComasNiSaltos(),
                gasto.origen.name,
                gasto.nombreBilletera
            ).joinToString(",")
        )
    }
}

fun esCsvDeGastos(texto: String): Boolean =
    texto.lineSequence().first().trim() in listOf(ENCABEZADO, ENCABEZADO_1_0)

/** Lee los CSV de esta versión y de la 1.0. Si una línea no se entiende, no importa ninguna. */
fun leerCsv(texto: String): List<Gasto> {
    val formatoFecha = formatoFecha()
    val lineas = texto.lines()
    val conMoneda = lineas.first().trim() == ENCABEZADO
    return lineas.drop(1).withIndex().filter { it.value.isNotBlank() }.map { (indice, linea) ->
        try {
            val campos = linea.split(",").toMutableList()
            if (!conMoneda) campos.add(2, Moneda.ARS.name)
            require(campos.size == 7)
            Gasto(
                fecha = formatoFecha.parse(campos[0])!!.time,
                monto = campos[1].toDouble().also { require(it.isFinite()) },
                moneda = Moneda.valueOf(campos[2]),
                categoria = campos[3],
                descripcion = campos[4],
                origen = OrigenGasto.valueOf(campos[5]),
                nombreBilletera = nombreActualDeBilletera(campos[6].trim())
            )
        } catch (e: ParseException) {
            throw lineaInvalida(indice)
        } catch (e: IllegalArgumentException) { // incluye NumberFormatException
            throw lineaInvalida(indice)
        }
    }
}

private fun lineaInvalida(indice: Int) =
    ArchivoInvalidoException("No se entiende la línea ${indice + 2} del CSV")

// Una coma o un salto de línea rompería las columnas.
internal fun String.sinComasNiSaltos(): String =
    replace(",", ";").replace("\r", " ").replace("\n", " ")

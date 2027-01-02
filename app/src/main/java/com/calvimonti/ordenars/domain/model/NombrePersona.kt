package com.calvimonti.ordenars.domain.model

import com.calvimonti.ordenars.ui.components.logoIncluidoDe
import java.text.Normalizer

private val TILDES = Regex("""\p{Mn}+""")
private val SEPARADORES = Regex("""[^\p{L}\p{N}]+""")

/** Minúsculas, sin tildes ni puntuación: los bancos escriben el mismo nombre de varias formas. */
fun normalizarNombre(nombre: String): String =
    Normalizer.normalize(nombre, Normalizer.Form.NFD)
        .replace(TILDES, "")
        .lowercase()
        .replace(SEPARADORES, " ")
        .trim()

private val MES_Y_ANIO = Regex(
    """(?<!\p{L})(?:ene|jan|feb|mar|abr|apr|may|jun|jul|ago|aug|sep|set|oct|nov|dic|dec)\p{L}* 20\d{2}(?!\d)"""
)

// Códigos que cambian en cada cobro: "GOOGLE*ONE 11M", "Spotify P1B2C3D4E5", "UBER 8812345".
// Los números cortos quedan: "Carrefour 123" puede ser una sucursal.
private const val CODIGO = """(?:\d{1,2}m|\d{5,}|(?=\p{L}*\d)(?=\d*\p{L})(?=(?:\p{L}*\d){2})[\p{L}\d]{6,})"""
private val CODIGO_FINAL = Regex("(?: $CODIGO)+$")
private val SOLO_CODIGO = Regex("$CODIGO(?: $CODIGO)*")

/**
 * Identifica un comercio o destinatario para recordar su categoría. Saca el mes
 * ("TIENDA* ENE.2026") y el código que algunos cobros agregan al final, porque
 * si no cada cobro parecería de un comercio nuevo.
 */
fun claveDeConsumo(descripcion: String): String {
    val nombre = normalizarNombre(descripcion)
    return nombre.replace(MES_Y_ANIO, " ").replace(SEPARADORES, " ").trim()
        .replace(CODIGO_FINAL, "")
        .ifEmpty { nombre }
}

private val SUCURSAL_FINAL = Regex("""(?<=\S)\s+TIENDA\s+\d+$""", RegexOption.IGNORE_CASE)

/**
 * El comercio de un aviso sin quién procesó el cobro, que va antes del asterisco:
 * "MERPAGO*KIOSCO" (Mercado Pago) es "KIOSCO". Queda entero si lo de antes ya es un
 * comercio conocido ("GOOGLE*ONE", "PEDIDOSYA*HELADERIA") o si lo de después no es un
 * nombre ("TIENDA* ENE.2026"). También saca el número de sucursal: "DIA TIENDA 25" es "DIA".
 */
fun sinProcesador(comercio: String): String {
    var nombre = comercio.trim()
    while ('*' in nombre) {
        val despues = nombre.substringAfter('*').trim()
        if (!diceUnNombre(despues) || logoIncluidoDe(nombre.substringBefore('*')) != null) break
        nombre = despues
    }
    return nombre.replace(SUCURSAL_FINAL, "")
}

/** False si es solo un código, una fecha o nada. */
private fun diceUnNombre(texto: String): Boolean {
    val resto = normalizarNombre(texto).replace(MES_Y_ANIO, " ").replace(SEPARADORES, " ").trim()
    return resto.any { it.isLetter() } && !SOLO_CODIGO.matches(resto)
}

private val SEPARADORES_DE_PALABRAS = Regex("""[\s*_]+""")

// Más corto que esto puede ser una sigla: "YPF", "OCA".
private const val LARGO_MINIMO_NOMBRE = 4

/** El nombre del comercio para mostrar: "GOOGLE*ONE 11M" queda "Google One". */
fun nombreLegible(descripcion: String): String {
    val palabras = descripcion.split(SEPARADORES_DE_PALABRAS).filter { it.isNotEmpty() }
        .filterNot { MES_Y_ANIO.matches(normalizarNombre(it)) }
        .dropLastWhile { SOLO_CODIGO.matches(normalizarNombre(it)) }
    val nombre = palabras.joinToString(" ")
    if (nombre.isEmpty()) return descripcion
    val esSigla = palabras.size == 1 && nombre.length < LARGO_MINIMO_NOMBRE
    if (esSigla || nombre.any { it.isLowerCase() }) return nombre
    return palabras.joinToString(" ") { it.lowercase().replaceFirstChar(Char::uppercase) }
}

/**
 * True si [destinatario] es la misma persona que [nombrePropio]. No importan el
 * orden ("PEREZ ANA") ni que a uno le falte un segundo nombre, pero tienen que
 * coincidir al menos dos palabras: compartir solo el apellido no alcanza.
 */
fun esNombrePropio(destinatario: String, nombrePropio: String): Boolean {
    val a = normalizarNombre(destinatario).split(' ').filter { it.isNotEmpty() }.toSet()
    val b = normalizarNombre(nombrePropio).split(' ').filter { it.isNotEmpty() }.toSet()
    if (a.isEmpty() || b.isEmpty()) return false
    if (a == b) return true
    return minOf(a.size, b.size) >= 2 && (a.containsAll(b) || b.containsAll(a))
}

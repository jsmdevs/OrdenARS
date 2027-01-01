package com.calvimonti.ordenars.domain.model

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
private val CODIGO_FINAL = Regex("""(?: (?:\d{1,2}m|\d{5,}|(?=\p{L}*\d)(?=\d*\p{L})(?=(?:\p{L}*\d){2})[\p{L}\d]{6,}))+$""")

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

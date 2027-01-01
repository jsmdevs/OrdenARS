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

/**
 * Identifica un comercio o destinatario para recordar su categoría. Saca el mes
 * que algunas suscripciones agregan ("TIENDA* ENE.2026"), porque si no cada mes
 * parecería un comercio nuevo.
 */
fun claveDeConsumo(descripcion: String): String {
    val nombre = normalizarNombre(descripcion)
    return nombre.replace(MES_Y_ANIO, " ").replace(SEPARADORES, " ").trim().ifEmpty { nombre }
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

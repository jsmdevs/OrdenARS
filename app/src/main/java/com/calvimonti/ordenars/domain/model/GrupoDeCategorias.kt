package com.calvimonti.ordenars.domain.model

const val CATEGORIA_OTROS = "Otros"

/** Donde va lo que la app no reconoce, hasta que el usuario lo clasifique. */
const val CATEGORIA_SIN_CLASIFICAR = "Sin categoría"

/** No se pueden borrar: la app las usa cuando no hay otra. */
val CATEGORIAS_PROTEGIDAS = setOf(CATEGORIA_OTROS, CATEGORIA_SIN_CLASIFICAR)

data class GrupoDeCategorias(val titulo: String, val categorias: List<Categoria>)

private val GRUPOS = listOf(
    "Comida" to listOf("Comida", "Supermercados", "Restaurant", "Bares", "Delivery"),
    "Familia y vínculos" to listOf("Familia", "Hijos", "Amigos", "Mascotas"),
    "Salud y cuidado" to listOf("Salud", "Cuidado personal", "Belleza", "Deportes"),
    "Salidas y ocio" to listOf("Entretenimiento", "Salidas", "Gaming", "Hobbies", "Boludeces"),
    "Trabajo y estudio" to listOf("Trabajo", "Mi Negocio", "Productividad", "Educación"),
    "Plata" to listOf("Transferencias", "Cajeros", "Inversiones", "Donaciones"),
    "Compras" to listOf("Shopping", "Vestimenta", "Tecnología"),
    "Casa y cuentas" to listOf("Hogar", "Servicios", "Impuestos"),
    "Moverse" to listOf("Transporte", "Auto", "Moto", "Viajes"),
    "Sueltas" to listOf(CATEGORIA_OTROS, CATEGORIA_SIN_CLASIFICAR)
)

/** Las que creó el usuario van primero. Con [busqueda], solo las que la tienen en el nombre o en el del grupo. */
fun agruparCategorias(categorias: List<Categoria>, busqueda: String = ""): List<GrupoDeCategorias> {
    val porNombre = categorias.associateBy { it.nombre }
    val deFabrica = GRUPOS.flatMap { it.second }.toSet()
    val grupos = listOf(GrupoDeCategorias("Creadas por vos", categorias.filter { it.nombre !in deFabrica })) +
        GRUPOS.map { (titulo, nombres) -> GrupoDeCategorias(titulo, nombres.mapNotNull { porNombre[it] }) }
    val buscado = normalizarNombre(busqueda)
    return grupos.map { grupo ->
        if (buscado in normalizarNombre(grupo.titulo)) {
            grupo
        } else {
            grupo.copy(categorias = grupo.categorias.filter { buscado in normalizarNombre(it.nombre) })
        }
    }.filter { it.categorias.isNotEmpty() }
}

private const val CANTIDAD_DE_FRECUENTES = 5

/** Cuántos gastos tiene cada categoría. */
fun usosPorCategoria(gastos: List<Gasto>): Map<String, Int> = gastos.groupingBy { it.categoria }.eachCount()

/**
 * Las que se ofrecen sin abrir la lista completa: las más usadas y, si no está entre ellas,
 * la elegida en el último lugar. "Sin categoría" no es algo para sugerir.
 */
fun categoriasFrecuentes(categorias: List<Categoria>, usos: Map<String, Int>, elegida: String?): List<Categoria> {
    val frecuentes = categorias.filter { it.nombre != CATEGORIA_SIN_CLASIFICAR }
        .sortedByDescending { usos[it.nombre] ?: 0 } // estable: sin gastos queda el orden de siempre
        .take(CANTIDAD_DE_FRECUENTES)
    val aparte = categorias.find { it.nombre == elegida }?.takeIf { it !in frecuentes } ?: return frecuentes
    return frecuentes.take(CANTIDAD_DE_FRECUENTES - 1) + aparte
}

private const val GRIS = "#9E9E9E"

/** Hay más categorías que colores que se distingan: con más de estas, las menores van juntas. */
private const val MAXIMO_SIN_AGRUPAR = 7
internal const val CATEGORIAS_CON_COLOR = 6

// Tantos como MAXIMO_SIN_AGRUPAR, para que siempre quede uno libre.
private val COLORES_DE_REEMPLAZO =
    listOf("#00D4AA", "#FF6B6B", "#6C63FF", "#FFD166", "#BA68C8", "#FFB347", "#EC6FA9", "#4FC3F7")

/**
 * El color de cada categoría en un gráfico, de mayor a menor gasto. Cada una usa el suyo; si
 * coincide con el de una mayor, toma uno libre. null para las que van juntas en "Otras", que es gris.
 */
fun coloresDelGrafico(deMayorAMenor: List<Categoria>): List<String?> {
    val agrupa = deMayorAMenor.size > MAXIMO_SIN_AGRUPAR
    val conColor = if (agrupa) deMayorAMenor.take(CATEGORIAS_CON_COLOR) else deMayorAMenor
    val propios = conColor.map { it.color.uppercase() }
    val usados = mutableSetOf<String>()
    if (agrupa) usados += GRIS
    val colores = propios.map { propio ->
        val color = if (propio !in usados) propio else COLORES_DE_REEMPLAZO.first { it !in usados && it !in propios }
        color.also { usados += it }
    }
    return colores + List(deMayorAMenor.size - conColor.size) { null }
}

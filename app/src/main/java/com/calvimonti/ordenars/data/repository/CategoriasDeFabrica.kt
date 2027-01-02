package com.calvimonti.ordenars.data.repository

import com.calvimonti.ordenars.data.local.entity.CategoriaEntity
import com.calvimonti.ordenars.domain.model.CATEGORIA_OTROS
import com.calvimonti.ordenars.domain.model.CATEGORIA_SIN_CLASIFICAR
import org.json.JSONArray

internal fun palabrasAJson(palabras: List<String>): String = JSONArray(palabras).toString()

internal fun jsonAPalabras(json: String): List<String> {
    val array = if (json.isBlank()) JSONArray() else JSONArray(json)
    return List(array.length()) { array.getString(it) }
}

private fun deFabrica(nombre: String, icono: String, color: String, vararg palabrasClave: String) =
    CategoriaEntity(nombre, icono, color, palabrasAJson(palabrasClave.toList()))

internal val CATEGORIA_PRODUCTIVIDAD =
    deFabrica("Productividad", "💼", "#2D9CDB", "ChatGPT", "OpenAI", "Claude.ai", "Notion", "Microsoft 365")

private val PALABRAS_DE_COMIDA = listOf("kiosco", "panadería", "heladería", "cafetería", "almacén")

/**
 * Las categorías que trae la app. El emoji es lo que se guarda: la app lo muestra con el
 * ícono que le da Iconos.deCategoria(). Los comercios conocidos no están acá sino en
 * LogosDeComercios.kt, que los reconoce sin confundirlos con otras palabras.
 */
internal val CATEGORIAS_DE_FABRICA = listOf(
    deFabrica("Comida", "🍔", "#FFB347", *PALABRAS_DE_COMIDA.toTypedArray()),
    deFabrica("Transporte", "🚗", "#00D4AA", "SUBE", "Uber", "Cabify"),
    deFabrica("Entretenimiento", "🎮", "#6C63FF", "Netflix", "Spotify", "cinema", "cine"),
    deFabrica("Servicios", "💡", "#4FC3F7", "Edesur", "Edenor", "Metrogas", "Telecom", "Personal", "Movistar"),
    deFabrica("Salud", "💊", "#FF6B6B", "farmacia", "médico", "clínica", "OSDE", "Swiss Medical"),
    CATEGORIA_PRODUCTIVIDAD,
    deFabrica(CATEGORIA_OTROS, "📦", "#9E9E9E"),
    deFabrica("Transferencias", "💸", "#BA68C8"),
    deFabrica("Supermercados", "🛒", "#00D4AA", "supermercado", "hipermercado", "Carrefour", "Dia"),
    deFabrica("Restaurant", "🍝", "#FF6B6B", "restaurant", "parrilla", "pizzería", "McDonald's"),
    deFabrica("Bares", "🍺", "#FFD166", "bar", "pub", "cervecería"),
    deFabrica("Delivery", "🛵", "#BA68C8", "Rappi", "PedidosYa", "delivery"),
    deFabrica("Familia", "👪", "#6C63FF"),
    deFabrica("Hijos", "👶", "#4FC3F7", "juguetería", "pañalera"),
    deFabrica("Amigos", "👥", "#FFB347"),
    deFabrica("Mascotas", "🐾", "#8BC34A", "veterinaria", "pet shop", "petshop", "Puppis"),
    deFabrica("Cuidado personal", "🧴", "#2D9CDB", "perfumería"),
    deFabrica("Belleza", "💄", "#EC6FA9", "peluquería", "barbería", "manicura"),
    deFabrica("Deportes", "🏀", "#8BC34A", "gimnasio"),
    deFabrica("Salidas", "🌙", "#A78BFA"),
    deFabrica("Gaming", "👾", "#BA68C8", "Steam"),
    deFabrica("Hobbies", "🎨", "#00D4AA"),
    deFabrica("Boludeces", "🎈", "#EC6FA9"),
    deFabrica("Trabajo", "📛", "#2D9CDB"),
    deFabrica("Mi Negocio", "🏪", "#FFB347"),
    deFabrica("Educación", "🎓", "#FFD166", "librería", "colegio", "universidad"),
    deFabrica("Cajeros", "🏧", "#8BC34A", "cajero"),
    deFabrica("Inversiones", "📈", "#00D4AA"),
    deFabrica("Donaciones", "💝", "#FF6B6B", "donación"),
    deFabrica("Shopping", "👜", "#EC6FA9"),
    deFabrica("Vestimenta", "👕", "#FFB347", "indumentaria", "zapatería"),
    deFabrica("Tecnología", "💻", "#6C63FF"),
    deFabrica("Hogar", "🛋️", "#8C1B1B", "ferretería", "mueblería"),
    deFabrica("Impuestos", "🧾", "#8C1B1B", "AFIP", "AGIP", "monotributo", "VEP"),
    deFabrica("Auto", "🚙", "#FFD166", "nafta", "peaje", "YPF", "Shell", "estacionamiento", "gomería"),
    deFabrica("Moto", "🏍️", "#FF6B6B"),
    deFabrica("Viajes", "🛫", "#4FC3F7", "aerolíneas", "Flybondi", "JetSMART"),
    deFabrica(CATEGORIA_SIN_CLASIFICAR, "❓", "#9E9E9E"),
)

/** Palabras que hasta la versión 6 de la base estaban en una categoría más general. */
private val PALABRAS_MOVIDAS = mapOf(
    "Comida" to setOf("McDonald's", "Rappi", "PedidosYa", "supermercado", "Carrefour", "Dia"),
    "Transporte" to setOf("nafta", "peaje", "YPF", "Shell"),
    "Entretenimiento" to setOf("Steam")
)

/** Las categorías que cedieron palabras a las nuevas. */
internal val CATEGORIAS_CON_PALABRAS_MOVIDAS = PALABRAS_MOVIDAS.keys

/**
 * Las palabras clave de una categoría de antes de las nuevas, sin las que pasaron a otra:
 * si quedaran, le ganarían a la nueva. Las que agregó el usuario se conservan.
 */
internal fun sinPalabrasMovidas(categoria: String, palabras: List<String>): List<String> {
    val movidas = PALABRAS_MOVIDAS[categoria] ?: return palabras
    val quedan = palabras.filterNot { it in movidas }
    return if (categoria == "Comida") (quedan + PALABRAS_DE_COMIDA).distinct() else quedan
}

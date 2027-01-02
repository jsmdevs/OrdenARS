package com.calvimonti.ordenars.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.calvimonti.ordenars.ui.theme.TextoPrimario

/** Íconos de línea de la app, todos con el mismo trazo. */
object Iconos {
    val Inicio = trazo("M4 11l8-7 8 7v9h-5v-6H9v6H4z")
    val Historial = trazo("M4 7h16M4 12h16M4 17h10")
    val Agregar = trazo("M12 5v14M5 12h14")
    val Ajustes = trazo("M4 7h9M17 7h3M4 17h3M11 17h9" + circulo(15f, 7f, 2f) + circulo(9f, 17f, 2f))
    val Volver = trazo("M20 12H5M11 6l-6 6 6 6")
    val Cerrar = trazo("M6 6l12 12M18 6L6 18")
    val Buscar = trazo("M16 16l4 4" + circulo(11f, 11f, 6f))
    val Calendario = trazo("M5 6h14v14H5zM5 10h14M9 3v4M15 3v4")
    val Siguiente = trazo("M9 6l6 6-6 6")
    val Elegido = trazo("M5 12l5 5 9-10")
    val Lista = trazo("M4 6h16M4 12h11M4 18h6")
    val Grafico = trazo("M12 4v5M12 15v5" + circulo(12f, 12f, 8f) + circulo(12f, 12f, 3f))
    val Efectivo = trazo("M3 7h18v10H3z" + circulo(12f, 12f, 2.5f))
    val Tarjeta = trazo("M3 6h18v12H3zM3 10h18")

    val Suscripcion = trazo("M5 11a7 7 0 0 1 12-4l2 2M19 4v5h-5M19 13a7 7 0 0 1-12 4l-2-2M5 20v-5h5")
    val Desplegar = trazo("M6 9l6 6 6-6")

    private val comida = trazo("M7 3v7a2 2 0 0 0 4 0V3M9 12v9M17 21v-7M17 14c-2 0-3-2-3-5.5S15.5 3 17 3z")
    private val transporte = trazo("M5 16v-4l2-5h10l2 5v4zM5 12h14M7 16v2M17 16v2")
    private val entretenimiento = trazo("M8 5l11 7-11 7z")
    private val servicios = trazo("M13 3L6 13h5l-1 8 7-10h-5z")
    private val salud = trazo("M12 20s-7-4.5-7-10a4 4 0 0 1 7-2.5A4 4 0 0 1 19 10c0 5.5-7 10-7 10z")
    private val productividad = trazo("M4 8h16v11H4zM9 8V5h6v3M4 13h16")
    private val transferencias = trazo("M4 9h15l-4-4M20 15H5l4 4")
    private val otros = trazo(circulo(6f, 12f, 0.75f) + circulo(12f, 12f, 0.75f) + circulo(18f, 12f, 0.75f))

    private val supermercados = trazo("M3 4h2.5l2 11h10l2-8H6" + circulo(9f, 19f, 1.25f) + circulo(16f, 19f, 1.25f))
    private val restaurant = trazo("M4 16a8 8 0 0 1 16 0zM3 19.5h18M12 8V5.5M10.5 5.5h3")
    private val bares = trazo(
        "M6 9h10v11H6zM16 12h1.5a2.5 2.5 0 0 1 0 5H16M9.5 12.5v4M12.5 12.5v4M6 9a2.5 2.5 0 0 1 1-4.5 4 4 0 0 1 7 0A2.5 2.5 0 0 1 16 9"
    )
    private val delivery = trazo(
        circulo(6.5f, 18f, 2f) +
            circulo(18f, 18f, 2f) +
            "M4 7h7v5H4zM15 5h2.5l1.5 8M4.5 18H3v-2a4 4 0 0 1 4-4h5v4h2l4.5-4M8.5 18H14l1.5-2"
    )
    private val familia = trazo(
        circulo(7f, 7f, 2.25f) +
            circulo(17f, 7f, 2.25f) +
            circulo(12f, 13f, 1.75f) +
            "M3 19v-3a4 4 0 0 1 5-3.9M21 19v-3a4 4 0 0 0-5-3.9M8.5 20.5a3.5 3.5 0 0 1 7 0"
    )
    private val hijos = trazo(
        "M4 11a7 7 0 0 1 7-7v7zM4 11h14M4 11a6 6 0 0 0 6 5h2a6 6 0 0 0 6-5l1-4h2" +
            circulo(8f, 19f, 1.25f) +
            circulo(14f, 19f, 1.25f)
    )
    private val amigos = trazo(
        circulo(9f, 8f, 2.75f) +
            "M3.5 19a5.5 5.5 0 0 1 11 0M15.5 5.4a2.75 2.75 0 0 1 0 5.2M17 13.8a5.5 5.5 0 0 1 3.5 5.2"
    )
    private val mascotas = trazo(
        circulo(5.5f, 11f, 1.5f) +
            circulo(9.5f, 6.5f, 1.5f) +
            circulo(14.5f, 6.5f, 1.5f) +
            circulo(18.5f, 11f, 1.5f) +
            "M12 11.5c-2.5 0-4.5 3-4.5 5.2a2.5 2.5 0 0 0 3 2.4 6 6 0 0 1 3 0 2.5 2.5 0 0 0 3-2.4c0-2.2-2-5.2-4.5-5.2z"
    )
    private val cuidadoPersonal = trazo("M7 11h10v9H7zM9.5 11V8h5v3M12 8V4H8v1.5")
    private val belleza = trazo("M8 13h8v7H8zM9.5 13V7l5-3v9M9.5 9.5h5")
    private val deportes = trazo(
        circulo(12f, 12f, 8f) +
            "M4 12h16M12 4v16M6.3 6.3a8 8 0 0 1 0 11.4M17.7 6.3a8 8 0 0 0 0 11.4"
    )
    private val salidas = trazo("M19.5 14.5A7.75 7.75 0 1 1 10 4.5a6.2 6.2 0 0 0 9.5 10zM17 4v5M14.5 6.5h5")
    private val gaming = trazo(
        "M8 7h8a5 5 0 0 1 5 5v3.5a2.5 2.5 0 0 1-4.5 1.5L15 15H9l-1.5 2A2.5 2.5 0 0 1 3 15.5V12a5 5 0 0 1 5-5zM8.5 9.5v3M7 11h3" +
            circulo(15.75f, 11f, 0.5f)
    )
    private val hobbies = trazo(
        "M12 4a8 8 0 1 0 0 16c1.5 0 2-1 1.5-2-.7-1.5.2-3 2-3H18a2 2 0 0 0 2-2c0-5-3.6-9-8-9z" +
            circulo(8f, 12f, 0.5f) +
            circulo(10.5f, 8f, 0.5f) +
            circulo(15f, 8.5f, 0.5f)
    )
    private val boludeces = trazo(
        "M12 3a5.5 6 0 0 1 5.5 6c0 3.5-3 6.5-5.5 6.5S6.5 12.5 6.5 9A5.5 6 0 0 1 12 3zM10.5 17.5l1.5-2 1.5 2zM12 17.5c0 2-1.5 1.5-1.5 3.5"
    )
    private val trabajo = trazo("M5 6h14v14H5zM10 6V3.5h4V6" + circulo(12f, 11f, 1.75f) + "M8.75 17a3.25 3.25 0 0 1 6.5 0")
    private val miNegocio = trazo(
        "M4.5 4h15L21 9H3zM3 9a2.25 2.25 0 0 0 4.5 0 2.25 2.25 0 0 0 4.5 0 2.25 2.25 0 0 0 4.5 0A2.25 2.25 0 0 0 21 9M5 13v7h14v-7M10 20v-4.5h4V20"
    )
    private val educacion = trazo("M12 5L2.5 9.5 12 14l9.5-4.5zM6 11.5V16c0 1.5 3 3 6 3s6-1.5 6-3v-4.5M21.5 9.5V15")
    private val cajeros = trazo("M6 12H3V5h18v7h-3M6 9h12M7 9v10h10V9" + circulo(12f, 14f, 1.75f))
    private val inversiones = trazo("M4 5v14h16M7.5 14.5l4-4 3 3L20 8M16 8h4v4")
    private val donaciones = trazo(
        "M13 10.5s-3.5-2.2-3.5-4.7A2 2 0 0 1 13 4.6a2 2 0 0 1 3.5 1.2c0 2.5-3.5 4.7-3.5 4.7zM3 13.5h4c2 0 3 1 4.5 1H14a1.5 1.5 0 0 1 0 3h-3M15.3 16.3l3.6-2.3a1.4 1.4 0 0 1 1.6 2.3L15.5 20H8l-1.5-1H3"
    )
    private val shopping = trazo("M5 8h14l1 12H4zM9 11V7a3 3 0 0 1 6 0v4")
    private val vestimenta = trazo("M9 4L4 7l2 4 2-1v10h8V10l2 1 2-4-5-3a3 3 0 0 1-6 0z")
    private val tecnologia = trazo("M5 6h14v9.5H5zM3 19h18")
    private val hogar = trazo(
        "M6 10.5V8a2 2 0 0 1 2-2h8a2 2 0 0 1 2 2v2.5M3 12.5a1.75 1.75 0 0 1 3.5 0V14h11v-1.5a1.75 1.75 0 0 1 3.5 0V18H3zM6 18v2M18 18v2"
    )
    private val impuestos = trazo(
        "M6 3h12v18l-3-1.75L12 21l-3-1.75L6 21zM9.5 13.5l5-5" +
            circulo(9.75f, 8.75f, 0.6f) +
            circulo(14.25f, 13.25f, 0.6f)
    )
    private val auto = trazo(circulo(12f, 12f, 8f) + circulo(12f, 12f, 2f) + "M4.3 10.3l5.8 1.1M19.7 10.3l-5.8 1.1M12 14v6")
    private val moto = trazo("M20.5 11.5a8.5 8 0 0 0-17 1V17a2 2 0 0 0 2 2H17l2-3M20.5 11.5H13a2.25 2.25 0 0 0 0 4.5h6z")
    private val viajes = trazo(
        "M12 3c1 0 1.5 1 1.5 2.5V9l7 4.5v2l-7-2V18l2 1.5V21L12 20l-3.5 1v-1.5l2-1.5v-4.5l-7 2v-2l7-4.5V5.5C10.5 4 11 3 12 3z"
    )
    private val sinCategoria = trazo(
        circulo(12f, 12f, 8f) +
            "M9.75 10a2.25 2.25 0 1 1 3.4 2c-.8.5-1.15.9-1.15 1.75" +
            circulo(12f, 16.4f, 0.3f)
    )

    /** Por el emoji que traen las categorías de fábrica. null para cualquier otro: se muestra el emoji. */
    internal fun deCategoria(emoji: String): ImageVector? = when (emoji) {
        "🍔" -> comida
        "🚗" -> transporte
        "🎮" -> entretenimiento
        "💡" -> servicios
        "💊" -> salud
        "💼" -> productividad
        "💸" -> transferencias
        "📦" -> otros
        "🛒" -> supermercados
        "🍝" -> restaurant
        "🍺" -> bares
        "🛵" -> delivery
        "👪" -> familia
        "👶" -> hijos
        "👥" -> amigos
        "🐾" -> mascotas
        "🧴" -> cuidadoPersonal
        "💄" -> belleza
        "🏀" -> deportes
        "🌙" -> salidas
        "👾" -> gaming
        "🎨" -> hobbies
        "🎈" -> boludeces
        "📛" -> trabajo
        "🏪" -> miNegocio
        "🎓" -> educacion
        "🏧" -> cajeros
        "📈" -> inversiones
        "💝" -> donaciones
        "👜" -> shopping
        "👕" -> vestimenta
        "💻" -> tecnologia
        "🛋️" -> hogar
        "🧾" -> impuestos
        "🚙" -> auto
        "🏍️" -> moto
        "🛫" -> viajes
        "❓" -> sinCategoria
        else -> null
    }
}

private fun circulo(x: Float, y: Float, r: Float) = "M${x - r} ${y}a$r $r 0 1 0 ${2 * r} 0a$r $r 0 1 0 ${-2 * r} 0z"

private fun trazo(camino: String): ImageVector =
    ImageVector.Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
        .addPath(
            pathData = addPathNodes(camino),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.75f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()

/** El nombre de la categoría siempre está al lado, así que no lo repite para TalkBack. */
@Composable
fun IconoCategoria(icono: String, modifier: Modifier = Modifier, tamano: Dp = 20.dp, color: Color = TextoPrimario) {
    val vector = Iconos.deCategoria(icono)
    if (vector != null) {
        Icon(vector, contentDescription = null, tint = color, modifier = modifier.size(tamano))
    } else {
        Box(modifier, contentAlignment = Alignment.Center) {
            Text(icono, fontSize = with(LocalDensity.current) { (tamano * 0.85f).toSp() }, color = color)
        }
    }
}

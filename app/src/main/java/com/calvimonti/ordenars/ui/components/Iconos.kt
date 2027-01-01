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

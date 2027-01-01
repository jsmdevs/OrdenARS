package com.calvimonti.ordenars.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import com.calvimonti.ordenars.ui.theme.TextoPrimario

private val Moneda = Color(0xFFE0892B)

/**
 * La C con una moneda en la abertura, igual que `drawable/ic_launcher_foreground.xml`.
 * La C toma el color del texto, así que se ve bien en el tema claro y en el oscuro.
 */
@Composable
fun LogoConsumos(tamano: Dp, modifier: Modifier = Modifier) {
    val colorLetra = TextoPrimario
    Canvas(modifier.size(tamano)) {
        // El dibujo ocupa un cuadrado de 52 unidades de lado.
        val unidad = size.minDimension / 52f
        val trazo = 11f * unidad
        drawArc(
            color = colorLetra,
            startAngle = 46f,
            sweepAngle = 268f,
            useCenter = false,
            topLeft = Offset(trazo / 2, trazo / 2),
            size = Size(41f * unidad, 41f * unidad),
            style = Stroke(width = trazo, cap = StrokeCap.Round)
        )
        drawCircle(Moneda, radius = 6.5f * unidad, center = Offset(44.5f * unidad, 26f * unidad))
    }
}

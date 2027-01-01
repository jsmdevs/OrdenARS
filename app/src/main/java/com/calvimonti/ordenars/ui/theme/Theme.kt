package com.calvimonti.ordenars.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp
import com.calvimonti.ordenars.domain.model.Tema

private val FormasOrdenARS = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
)

// Para los componentes de Material (diálogos, calendario, avisos) que eligen sus colores solos.
private fun esquema(c: Colores) = (if (c.esOscuro) darkColorScheme() else lightColorScheme()).copy(
    primary = c.textoPrimario,
    onPrimary = c.fondoPrincipal,
    primaryContainer = c.fondoSecundario,
    onPrimaryContainer = c.textoPrimario,
    secondary = c.textoPrimario,
    onSecondary = c.fondoPrincipal,
    secondaryContainer = c.fondoSecundario,
    onSecondaryContainer = c.textoPrimario,
    background = c.fondoPrincipal,
    onBackground = c.textoPrimario,
    surface = c.fondoPrincipal,
    onSurface = c.textoPrimario,
    surfaceVariant = c.fondoCard,
    onSurfaceVariant = c.textoSecundario,
    surfaceContainerLowest = c.fondoPrincipal,
    surfaceContainerLow = c.fondoPrincipal,
    surfaceContainer = c.fondoCard,
    surfaceContainerHigh = c.fondoCard,
    surfaceContainerHighest = c.fondoSecundario,
    surfaceTint = c.fondoCard,
    inverseSurface = c.textoPrimario,
    inverseOnSurface = c.fondoPrincipal,
    inversePrimary = c.fondoPrincipal,
    error = c.alerta,
    onError = c.fondoPrincipal,
    outline = c.textoSecundario,
    outlineVariant = c.borderSutil,
)

private val EsquemaOscuro = esquema(ColoresOscuros)
private val EsquemaClaro = esquema(ColoresClaros)

@Composable
fun Tema.esOscuro(): Boolean = when (this) {
    Tema.CLARO -> false
    Tema.OSCURO -> true
    Tema.SISTEMA -> isSystemInDarkTheme()
}

@Composable
fun OrdenARSTheme(oscuro: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalColores provides if (oscuro) ColoresOscuros else ColoresClaros) {
        MaterialTheme(
            colorScheme = if (oscuro) EsquemaOscuro else EsquemaClaro,
            typography = Typography,
            shapes = FormasOrdenARS,
            content = content
        )
    }
}

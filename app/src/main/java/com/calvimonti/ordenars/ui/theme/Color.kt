package com.calvimonti.ordenars.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
internal data class Colores(
    val esOscuro: Boolean,
    val fondoPrincipal: Color,
    val fondoCard: Color,
    val fondoSecundario: Color,
    val borderSutil: Color,
    val textoPrimario: Color,
    val textoSecundario: Color,
    val alerta: Color,
    val advertencia: Color
)

internal val ColoresOscuros = Colores(
    esOscuro = true,
    fondoPrincipal = Color(0xFF0F1011),
    fondoCard = Color(0xFF1A1C1E),
    fondoSecundario = Color(0xFF282B2E),
    borderSutil = Color(0xFF282B2E),
    textoPrimario = Color(0xFFF4F4F2),
    textoSecundario = Color(0xFFA3A6AA),
    alerta = Color(0xFFF08A8A),
    advertencia = Color(0xFFF2B35B)
)

internal val ColoresClaros = Colores(
    esOscuro = false,
    fondoPrincipal = Color(0xFFFFFFFF),
    fondoCard = Color(0xFFF3F3F2),
    fondoSecundario = Color(0xFFE4E4E2),
    borderSutil = Color(0xFFE4E4E2),
    textoPrimario = Color(0xFF131415),
    textoSecundario = Color(0xFF5F6266),
    alerta = Color(0xFFB3372F),
    advertencia = Color(0xFF8F5200)
)

internal val LocalColores = staticCompositionLocalOf { ColoresOscuros }

val FondoPrincipal: Color @Composable @ReadOnlyComposable get() = LocalColores.current.fondoPrincipal

/** Superficie apenas despegada del fondo: campos, botones secundarios, íconos. */
val FondoCard: Color @Composable @ReadOnlyComposable get() = LocalColores.current.fondoCard

/** Un paso más que [FondoCard], para lo que va encima de él. */
val FondoSecundario: Color @Composable @ReadOnlyComposable get() = LocalColores.current.fondoSecundario
val BorderSutil: Color @Composable @ReadOnlyComposable get() = LocalColores.current.borderSutil

/** Lo elegido y los botones principales. Lo que va encima se pinta con [SobrePrimario]. */
val Primario: Color @Composable @ReadOnlyComposable get() = LocalColores.current.textoPrimario
val SobrePrimario: Color @Composable @ReadOnlyComposable get() = LocalColores.current.fondoPrincipal

val TextoPrimario: Color @Composable @ReadOnlyComposable get() = LocalColores.current.textoPrimario
val TextoSecundario: Color @Composable @ReadOnlyComposable get() = LocalColores.current.textoSecundario
val Alerta: Color @Composable @ReadOnlyComposable get() = LocalColores.current.alerta
val Advertencia: Color @Composable @ReadOnlyComposable get() = LocalColores.current.advertencia

/**
 * Las categorías guardan un color fijo, pensado para el diseño anterior. Acá se
 * traduce a un tono que se lee bien en cada tema: (oscuro, claro).
 */
private val TONOS_DE_CATEGORIA = mapOf(
    "#FFB347" to (Color(0xFFE8A45C) to Color(0xFFD98324)),
    "#00D4AA" to (Color(0xFF6CC5A8) to Color(0xFF2F9E7C)),
    "#6C63FF" to (Color(0xFF8FA8F0) to Color(0xFF5573D9)),
    "#4FC3F7" to (Color(0xFF7CBFE0) to Color(0xFF3C93BE)),
    "#FF6B6B" to (Color(0xFFE58A8A) to Color(0xFFD45F5F)),
    "#9E9E9E" to (Color(0xFFA3A6AA) to Color(0xFF7C8084)),
    "#2D9CDB" to (Color(0xFF6FA3D8) to Color(0xFF2F78B5)),
    "#8C1B1B" to (Color(0xFFC9666B) to Color(0xFF8C1B1B)),
    "#FFD166" to (Color(0xFFE6CB7A) to Color(0xFFB58A12)),
    "#A78BFA" to (Color(0xFFA9A4F5) to Color(0xFF6F66D9)),
    "#BA68C8" to (Color(0xFFB49BE8) to Color(0xFF8A68D6)),
    "#EC6FA9" to (Color(0xFFE58FC0) to Color(0xFFC2478F)),
    "#8BC34A" to (Color(0xFFA9BF62) to Color(0xFF71851F))
)

internal fun tonoDeCategoria(hex: String, oscuro: Boolean): Color? =
    TONOS_DE_CATEGORIA[hex.uppercase()]?.let { (enOscuro, enClaro) -> if (oscuro) enOscuro else enClaro }

/** Un color que no está en la paleta (de una copia editada a mano) se usa tal cual. */
@Composable
@ReadOnlyComposable
fun colorDeCategoria(hex: String): Color =
    tonoDeCategoria(hex, LocalColores.current.esOscuro) ?: Color(android.graphics.Color.parseColor(hex))

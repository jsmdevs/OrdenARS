package com.calvimonti.ordenars.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.calvimonti.ordenars.domain.model.Categoria
import com.calvimonti.ordenars.domain.model.Moneda
import com.calvimonti.ordenars.domain.model.coloresDelGrafico
import com.calvimonti.ordenars.ui.theme.FondoCard
import com.calvimonti.ordenars.ui.theme.TextoPrimario
import com.calvimonti.ordenars.ui.theme.TextoSecundario
import com.calvimonti.ordenars.ui.theme.colorDeCategoria
import kotlin.math.roundToInt

/**
 * Un dato para los gráficos: una porción con su etiqueta, su valor absoluto,
 * el color con el que se dibuja y (opcional) un emoji para la leyenda / las
 * barras. Se arma en el ViewModel/pantalla para no acoplar los gráficos a los
 * modelos de dominio.
 */
data class RebanadaGrafico(
    val etiqueta: String,
    val valor: Double,
    val color: Color,
    val icono: String = ""
)

/** Las categorías de un gráfico, de mayor a menor, con colores que no se repiten. */
@Composable
fun rebanadasDe(categorias: List<Pair<Categoria, Double>>): List<RebanadaGrafico> {
    val colores = coloresDelGrafico(categorias.map { it.first })
    val colorOtras = ColorOtras
    return categorias.mapIndexed { indice, (categoria, monto) ->
        RebanadaGrafico(categoria.nombre, monto, colores[indice]?.let { colorDeCategoria(it) } ?: colorOtras, categoria.icono)
    }
}

/** El de las que van juntas porque no alcanzan los colores. */
val ColorOtras: Color @Composable @ReadOnlyComposable get() = TextoSecundario.copy(alpha = 0.5f)

/** Cuántas de [rebanadasDe] van cada una con su color; las demás se juntan en "Otras". */
@Composable
@ReadOnlyComposable
private fun List<RebanadaGrafico>.cantidadConColor(): Int = count { it.color != ColorOtras }

/** Las de [rebanadasDe], con las que no tienen color propio sumadas en una sola. */
@Composable
fun List<RebanadaGrafico>.conOtrasJuntas(): List<RebanadaGrafico> {
    val otras = drop(cantidadConColor())
    if (otras.isEmpty()) return this
    return dropLast(otras.size) + RebanadaGrafico("Otras ${otras.size}", otras.sumOf { it.valor }, ColorOtras, "📦")
}

/**
 * Gráfico de torta (en realidad una dona) de [datos] según su
 * [RebanadaGrafico.valor], con una leyenda al costado. Las porciones entran
 * animadas la primera vez que se muestran.
 *
 * Si se pasa [maxRebanadas], las porciones que sobran se juntan en una sola
 * llamada "Otras" — sirve para lugares con poco espacio, como el Dashboard.
 * Sin [conLeyenda] queda la dona sola, centrada.
 */
@Composable
fun GraficoTorta(
    datos: List<RebanadaGrafico>,
    modifier: Modifier = Modifier,
    tamanoDona: Dp = 150.dp,
    maxRebanadas: Int? = null,
    colorOtras: Color = TextoSecundario,
    conLeyenda: Boolean = true
) {
    val datosMostrados = remember(datos, maxRebanadas, colorOtras) {
        if (maxRebanadas == null || datos.size <= maxRebanadas) {
            datos
        } else {
            val visibles = datos.take(maxRebanadas - 1)
            val resto = datos.drop(maxRebanadas - 1).sumOf { it.valor }
            visibles + RebanadaGrafico("Otras", resto, colorOtras)
        }
    }
    val total = datosMostrados.sumOf { it.valor }
    if (datosMostrados.isEmpty() || total <= 0.0) return

    val progreso = remember { Animatable(0f) }
    LaunchedEffect(datosMostrados) {
        progreso.snapTo(0f)
        progreso.animateTo(1f, tween(700))
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally)
    ) {
        Canvas(modifier = Modifier.size(tamanoDona)) {
            val grosor = size.minDimension * 0.18f
            val diametro = size.minDimension - grosor
            val esquina = Offset((size.width - diametro) / 2f, (size.height - diametro) / 2f)
            val tamanoArco = Size(diametro, diametro)
            val trazo = Stroke(width = grosor, cap = StrokeCap.Butt)

            var anguloInicio = -90f
            datosMostrados.forEach { rebanada ->
                val barrido = (rebanada.valor / total).toFloat() * 360f
                val separacion = if (datosMostrados.size > 1 && barrido > 6f) 2f else 0f
                drawArc(
                    color = rebanada.color,
                    startAngle = anguloInicio,
                    sweepAngle = (barrido * progreso.value - separacion).coerceAtLeast(0f),
                    useCenter = false,
                    topLeft = esquina,
                    size = tamanoArco,
                    style = trazo
                )
                anguloInicio += barrido
            }
        }

        if (conLeyenda) Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            datosMostrados.forEach { rebanada ->
                val porcentaje = (rebanada.valor / total * 100).roundToInt()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(rebanada.color)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = rebanada.etiqueta,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextoPrimario,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "$porcentaje%",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextoSecundario
                    )
                }
            }
        }
    }
}

/** Las porciones una al lado de la otra, en una sola barra fina. */
@Composable
fun BarraApilada(datos: List<RebanadaGrafico>, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth().height(10.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        // weight() no acepta cero.
        datos.filter { it.valor > 0 }.forEach { rebanada ->
            Box(
                Modifier
                    .weight(rebanada.valor.toFloat())
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(3.dp))
                    .background(rebanada.color)
            )
        }
    }
}

/**
 * Barras horizontales: la más larga es la del valor máximo y el resto se escala
 * contra esa. Entran animadas la primera vez.
 */
@Composable
fun GraficoBarras(
    datos: List<RebanadaGrafico>,
    modifier: Modifier = Modifier,
    moneda: Moneda = Moneda.ARS
) {
    val maximo = datos.maxOfOrNull { it.valor } ?: 0.0
    val total = datos.sumOf { it.valor }
    if (datos.isEmpty() || maximo <= 0.0) return

    val progreso = remember { Animatable(0f) }
    LaunchedEffect(datos) {
        progreso.snapTo(0f)
        progreso.animateTo(1f, tween(700))
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(28.dp)) {
        datos.forEach { rebanada ->
            val fraccion = (rebanada.valor / maximo).toFloat().coerceIn(0f, 1f)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoCategoria(rebanada.icono)
                    Spacer(Modifier.width(12.dp))
                    FilaDeMonto(rebanada, total, moneda)
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(FondoCard)
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(fraccion * progreso.value)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(3.dp))
                            .background(rebanada.color)
                    )
                }
            }
        }
    }
}

/** La referencia de un gráfico de [rebanadasDe], con el monto de cada porción. "Otras" se abre al tocarla. */
@Composable
fun LeyendaConMontos(datos: List<RebanadaGrafico>, moneda: Moneda, modifier: Modifier = Modifier) {
    val total = datos.sumOf { it.valor }
    val conColor = datos.cantidadConColor()
    val otras = datos.drop(conColor)
    var abierta by rememberSaveable { mutableStateOf(false) }
    Column(modifier = modifier) {
        datos.take(conColor).forEach { FilaDeLeyenda(it, total, moneda) }
        if (otras.isNotEmpty()) {
            FilaDeLeyenda(
                datos.conOtrasJuntas().last(),
                total,
                moneda,
                Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(
                        role = Role.Button,
                        onClickLabel = if (abierta) "Ocultar las categorías" else "Ver las categorías",
                        onClick = { abierta = !abierta }
                    )
                    .semantics { stateDescription = if (abierta) "Abierta" else "Cerrada" }
            ) {
                Icon(
                    Iconos.Desplegar,
                    contentDescription = null,
                    tint = TextoSecundario,
                    modifier = Modifier.padding(start = 6.dp).size(18.dp).rotate(if (abierta) 180f else 0f)
                )
            }
            if (abierta) otras.forEach { FilaDeLeyenda(it, total, moneda) }
        }
    }
}

@Composable
private fun FilaDeLeyenda(
    rebanada: RebanadaGrafico,
    total: Double,
    moneda: Moneda,
    modifier: Modifier = Modifier,
    alFinal: @Composable () -> Unit = {}
) {
    Row(modifier.heightIn(min = 44.dp), verticalAlignment = Alignment.CenterVertically) {
        MarcaDeColor(rebanada.color)
        Spacer(Modifier.width(12.dp))
        IconoCategoria(rebanada.icono)
        Spacer(Modifier.width(12.dp))
        FilaDeMonto(rebanada, total, moneda)
        alFinal()
    }
}

@Composable
fun MarcaDeColor(color: Color, modifier: Modifier = Modifier) {
    Box(modifier.size(10.dp).clip(RoundedCornerShape(3.dp)).background(color))
}

@Composable
private fun RowScope.FilaDeMonto(rebanada: RebanadaGrafico, total: Double, moneda: Moneda) {
    Text(
        text = rebanada.etiqueta,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.Medium,
        color = TextoPrimario,
        modifier = Modifier.weight(1f)
    )
    MontoText(
        porcentajeDe(rebanada.valor, total),
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Normal,
        color = TextoSecundario
    )
    MontoText(
        formatearMonto(rebanada.valor, moneda),
        modifier = Modifier.widthIn(min = 92.dp).padding(start = 12.dp).wrapContentWidth(Alignment.End)
    )
}

internal fun porcentajeDe(valor: Double, total: Double): String = "${(valor / total * 100).roundToInt()}%"

package com.calvimonti.ordenars.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.calvimonti.ordenars.domain.model.Moneda
import com.calvimonti.ordenars.domain.model.VistaConsumos
import com.calvimonti.ordenars.ui.theme.Advertencia
import com.calvimonti.ordenars.ui.theme.Alerta
import com.calvimonti.ordenars.ui.theme.BorderSutil
import com.calvimonti.ordenars.ui.theme.FondoCard
import com.calvimonti.ordenars.ui.theme.FondoPrincipal
import com.calvimonti.ordenars.ui.theme.FondoSecundario
import com.calvimonti.ordenars.ui.theme.Primario
import com.calvimonti.ordenars.ui.theme.SobrePrimario
import com.calvimonti.ordenars.ui.theme.TextoPrimario
import com.calvimonti.ordenars.ui.theme.TextoSecundario
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

private val formatoPesos: NumberFormat by lazy {
    NumberFormat.getNumberInstance(Locale("es", "AR")).apply {
        maximumFractionDigits = 0
    }
}

private val formatoConCentavos: NumberFormat by lazy {
    NumberFormat.getNumberInstance(Locale("es", "AR")).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }
}

/** Los pesos van sin centavos, salvo que se pidan; dólares y euros, siempre con dos decimales. */
fun formatearMonto(monto: Double, moneda: Moneda = Moneda.ARS, centavosEnPesos: Boolean = false): String {
    val formato = if (moneda == Moneda.ARS && !(centavosEnPesos && monto % 1.0 != 0.0)) {
        formatoPesos
    } else {
        formatoConCentavos
    }
    return moneda.simbolo + formato.format(monto)
}

/** "$1.500 · US$10,50": un total por moneda, sin sumarlas entre sí. */
fun formatearTotales(totales: Map<Moneda, Double>): String =
    if (totales.isEmpty()) {
        formatearMonto(0.0)
    } else {
        totales.entries.joinToString(" · ") { (moneda, total) -> formatearMonto(total, moneda) }
    }

/** Con los mismos cortes que las alertas: avisa desde el 80% y marca en rojo desde el 100%. */
@Composable
fun colorDePresupuesto(porcentajeUsado: Float, normal: Color = Primario): Color = when {
    porcentajeUsado >= 1f -> Alerta
    porcentajeUsado >= 0.8f -> Advertencia
    else -> normal
}

/** "93% del presupuesto, cerca del límite" */
fun textoDePresupuesto(porcentajeUsado: Float): String =
    "${(porcentajeUsado * 100).roundToInt()}% del presupuesto" + when {
        porcentajeUsado > 1f -> ", superado"
        porcentajeUsado >= 0.8f -> ", cerca del límite"
        else -> ""
    }

/** Cifras de ancho fijo, para que los montos queden alineados en las listas. */
@Composable
fun MontoText(
    texto: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyLarge,
    fontWeight: FontWeight = FontWeight.Medium,
    color: Color = TextoPrimario
) {
    Text(
        text = texto,
        modifier = modifier,
        style = style.copy(fontFeatureSettings = "tnum"),
        fontWeight = fontWeight,
        color = color
    )
}

@Composable
fun BotonPrincipal(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = habilitado,
        modifier = modifier.heightIn(min = 56.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Primario,
            contentColor = SobrePrimario,
            disabledContainerColor = FondoSecundario,
            disabledContentColor = TextoSecundario
        )
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun SeccionTitulo(
    titulo: String,
    modifier: Modifier = Modifier,
    textoAccion: String? = null,
    onAccionClick: () -> Unit = {}
) {
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = TextoPrimario,
            modifier = Modifier.weight(1f).semantics { heading() }
        )
        if (textoAccion != null) {
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(role = Role.Button, onClick = onAccionClick)
                    .padding(start = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(textoAccion, style = MaterialTheme.typography.labelMedium, color = TextoSecundario)
            }
        }
    }
}

/** La etiqueta gris que va arriba de un grupo de filas o de un campo. */
@Composable
fun Etiqueta(texto: String, modifier: Modifier = Modifier) {
    Text(
        text = texto,
        style = MaterialTheme.typography.labelMedium,
        color = TextoSecundario,
        modifier = modifier
    )
}

/** Encabezado de las pantallas que se abren desde otra. */
@Composable
fun EncabezadoPantalla(
    titulo: String,
    onVolver: () -> Unit,
    icono: ImageVector = Iconos.Volver,
    accion: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(FondoPrincipal)
            .statusBarsPadding()
            .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onVolver) {
            Icon(icono, contentDescription = "Volver", tint = TextoPrimario)
        }
        Text(
            text = titulo,
            style = MaterialTheme.typography.headlineMedium,
            color = TextoPrimario,
            modifier = Modifier.weight(1f).semantics { heading() }
        )
        accion()
    }
}

/** El total en pesos en grande y abajo lo que haya en otras monedas. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TotalPorMoneda(titulo: String, totales: Map<Moneda, Double>, modifier: Modifier = Modifier) {
    val otrasMonedas = totales - Moneda.ARS
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(titulo, style = MaterialTheme.typography.bodyMedium, color = TextoSecundario)
        MontoText(
            formatearMonto(totales[Moneda.ARS] ?: 0.0),
            style = MaterialTheme.typography.displayLarge,
            fontWeight = FontWeight.SemiBold
        )
        if (otrasMonedas.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                otrasMonedas.forEach { (moneda, total) ->
                    MontoText(formatearMonto(total, moneda), style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
fun BotonEditar(accion: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .padding(end = 12.dp)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(FondoCard)
            .clickable(role = Role.Button, onClickLabel = accion, onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text("Editar", style = MaterialTheme.typography.labelMedium, color = TextoPrimario)
    }
}

@Composable
fun Divisor() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(BorderSutil))
}

/** Parece un campo de texto, pero al tocarlo se elige en otro lado. */
@Composable
fun CampoQueAbre(onClick: () -> Unit, contenido: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(FondoCard)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        content = contenido
    )
}

/** Botones pegados, de los que se elige uno. */
@Composable
fun <T> Segmentos(
    opciones: List<Pair<T, String>>,
    seleccionada: T,
    onElegir: (T) -> Unit,
    modifier: Modifier = Modifier,
    icono: (T) -> ImageVector? = { null }
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(FondoCard)
            .padding(4.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        opciones.forEach { (valor, texto) ->
            val elegida = valor == seleccionada
            val color = if (elegida) SobrePrimario else TextoPrimario
            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (elegida) Primario else Color.Transparent)
                    .selectable(selected = elegida, role = Role.RadioButton, onClick = { onElegir(valor) }),
                horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                icono(valor)?.let { Icon(it, contentDescription = null, tint = color, modifier = Modifier.size(16.dp)) }
                Text(texto, style = MaterialTheme.typography.labelMedium, color = color)
            }
        }
    }
}

/** Alterna el desglose por categoría entre la lista y el gráfico. */
@Composable
fun SelectorVista(vista: VistaConsumos, onElegir: (VistaConsumos) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(15.dp))
            .background(FondoCard)
            .padding(3.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        VistaConsumos.entries.forEach { opcion ->
            val elegida = opcion == vista
            Box(
                modifier = Modifier
                    .size(48.dp, 44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (elegida) Primario else Color.Transparent)
                    .selectable(selected = elegida, role = Role.RadioButton, onClick = { onElegir(opcion) }),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (opcion == VistaConsumos.LISTA) Iconos.Lista else Iconos.Grafico,
                    contentDescription = if (opcion == VistaConsumos.LISTA) "Ver como lista" else "Ver como gráfico",
                    tint = if (elegida) SobrePrimario else TextoSecundario,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun coloresDeCampo(): TextFieldColors = TextFieldDefaults.colors(
    focusedContainerColor = FondoCard,
    unfocusedContainerColor = FondoCard,
    focusedIndicatorColor = Color.Transparent,
    unfocusedIndicatorColor = Color.Transparent,
    focusedTextColor = TextoPrimario,
    unfocusedTextColor = TextoPrimario,
    focusedPlaceholderColor = TextoSecundario,
    unfocusedPlaceholderColor = TextoSecundario,
    cursorColor = Primario
)

@Composable
fun coloresDeSwitch(): SwitchColors = SwitchDefaults.colors(
    checkedTrackColor = Primario,
    checkedThumbColor = SobrePrimario,
    uncheckedTrackColor = FondoCard,
    uncheckedThumbColor = TextoSecundario,
    uncheckedBorderColor = TextoSecundario
)

val NOMBRES_DE_MONEDAS = listOf(Moneda.ARS to "Pesos", Moneda.USD to "Dólares", Moneda.EUR to "Euros")

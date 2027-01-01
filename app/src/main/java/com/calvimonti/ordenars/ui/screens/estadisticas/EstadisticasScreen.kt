package com.calvimonti.ordenars.ui.screens.estadisticas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.calvimonti.ordenars.domain.model.Moneda
import com.calvimonti.ordenars.domain.model.ResumenMoneda
import com.calvimonti.ordenars.domain.model.ResumenTipo
import com.calvimonti.ordenars.domain.model.VistaConsumos
import com.calvimonti.ordenars.ui.components.BarraApilada
import com.calvimonti.ordenars.ui.components.EncabezadoPantalla
import com.calvimonti.ordenars.ui.components.GraficoBarras
import com.calvimonti.ordenars.ui.components.GraficoTorta
import com.calvimonti.ordenars.ui.components.Iconos
import com.calvimonti.ordenars.ui.components.LeyendaConMontos
import com.calvimonti.ordenars.ui.components.MarcaDeColor
import com.calvimonti.ordenars.ui.components.MontoText
import com.calvimonti.ordenars.ui.components.NOMBRES_DE_MONEDAS
import com.calvimonti.ordenars.ui.components.RebanadaGrafico
import com.calvimonti.ordenars.ui.components.Segmentos
import com.calvimonti.ordenars.ui.components.SelectorVista
import com.calvimonti.ordenars.ui.components.formatearMonto
import com.calvimonti.ordenars.ui.components.porcentajeDe
import com.calvimonti.ordenars.ui.theme.FondoPrincipal
import com.calvimonti.ordenars.ui.theme.Primario
import com.calvimonti.ordenars.ui.theme.TextoPrimario
import com.calvimonti.ordenars.ui.theme.TextoSecundario
import com.calvimonti.ordenars.ui.theme.colorDeCategoria

@Composable
fun EstadisticasScreen(
    modifier: Modifier = Modifier,
    onVolver: () -> Unit = {},
    onVerSuscripciones: () -> Unit = {},
    onVerComprasUnicas: () -> Unit = {},
    viewModel: EstadisticasViewModel = hiltViewModel()
) {
    val resumenPorMoneda by viewModel.resumenPorMoneda.collectAsStateWithLifecycle()
    val vista by viewModel.vista.collectAsStateWithLifecycle()
    var monedaElegida by rememberSaveable { mutableStateOf<Moneda?>(null) }

    Scaffold(
        modifier = modifier,
        containerColor = FondoPrincipal,
        topBar = { EncabezadoPantalla("Estadísticas", onVolver) }
    ) { padding ->
        val resumenes = resumenPorMoneda ?: return@Scaffold
        // Mientras no elija otra, la primera moneda que tenga gastos.
        val moneda = monedaElegida ?: resumenes.firstOrNull()?.moneda ?: Moneda.ARS
        val resumen = resumenes.find { it.moneda == moneda } ?: ResumenMoneda(moneda, emptyList())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Segmentos(NOMBRES_DE_MONEDAS, moneda, onElegir = { monedaElegida = it })
            Spacer(Modifier.height(32.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    viewModel.tituloPeriodo,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextoSecundario
                )
                MontoText(
                    formatearMonto(resumen.total, moneda),
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(32.dp))
            if (resumen.categorias.isEmpty()) {
                Text(
                    "No hay gastos en ${moneda.nombre.lowercase()} este mes.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextoSecundario
                )
            } else {
                PorTipo(resumen, onVerSuscripciones, onVerComprasUnicas)
                Spacer(Modifier.height(24.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TituloSeccion("Por categoría", Modifier.weight(1f))
                    SelectorVista(vista, viewModel::elegirVista)
                }
                Spacer(Modifier.height(20.dp))
                Desglose(resumen, vista)
            }
        }
    }
}

@Composable
private fun TituloSeccion(texto: String, modifier: Modifier = Modifier) {
    Text(
        texto,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = TextoPrimario,
        modifier = modifier.semantics { heading() }
    )
}

/** Cuánto se fue en suscripciones y cuánto en compras únicas. */
@Composable
private fun PorTipo(resumen: ResumenMoneda, onVerSuscripciones: () -> Unit, onVerComprasUnicas: () -> Unit) {
    val colorUnicas = TextoSecundario.copy(alpha = 0.5f)
    val suscripciones = RebanadaGrafico("Suscripciones", resumen.suscripciones.monto, Primario)
    val unicas = RebanadaGrafico("Compras únicas", resumen.comprasUnicas.monto, colorUnicas)
    TituloSeccion("Suscripciones y compras únicas")
    Spacer(Modifier.height(14.dp))
    BarraApilada(listOf(suscripciones, unicas))
    Spacer(Modifier.height(8.dp))
    FilaTipo(suscripciones, resumen.suscripciones, resumen, onVerSuscripciones)
    FilaTipo(unicas, resumen.comprasUnicas, resumen, onVerComprasUnicas)
}

@Composable
private fun FilaTipo(rebanada: RebanadaGrafico, tipo: ResumenTipo, resumen: ResumenMoneda, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MarcaDeColor(rebanada.color)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                rebanada.etiqueta,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = TextoPrimario
            )
            Text(
                "${tipo.cantidad} este mes",
                style = MaterialTheme.typography.bodySmall,
                color = TextoSecundario
            )
        }
        MontoText(
            porcentajeDe(tipo.monto, resumen.total),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Normal,
            color = TextoSecundario
        )
        MontoText(formatearMonto(tipo.monto, resumen.moneda), Modifier.padding(start = 12.dp, end = 8.dp))
        Icon(Iconos.Siguiente, contentDescription = null, tint = TextoSecundario, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun Desglose(resumen: ResumenMoneda, vista: VistaConsumos) {
    val rebanadas = resumen.categorias.map { item ->
        RebanadaGrafico(
            etiqueta = item.categoria.nombre,
            valor = item.monto,
            color = colorDeCategoria(item.categoria.color),
            icono = item.categoria.icono
        )
    }
    when (vista) {
        VistaConsumos.LISTA -> GraficoBarras(rebanadas, Modifier.fillMaxWidth(), resumen.moneda)
        VistaConsumos.GRAFICO -> {
            GraficoTorta(rebanadas, Modifier.fillMaxWidth(), tamanoDona = 220.dp, conLeyenda = false)
            Spacer(Modifier.height(32.dp))
            LeyendaConMontos(rebanadas, resumen.moneda)
        }
    }
}

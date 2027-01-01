package com.calvimonti.ordenars.ui.screens.estadisticas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.calvimonti.ordenars.domain.model.Moneda
import com.calvimonti.ordenars.domain.model.ResumenMoneda
import com.calvimonti.ordenars.domain.model.VistaConsumos
import com.calvimonti.ordenars.ui.components.EncabezadoPantalla
import com.calvimonti.ordenars.ui.components.GraficoBarras
import com.calvimonti.ordenars.ui.components.GraficoTorta
import com.calvimonti.ordenars.ui.components.LeyendaConMontos
import com.calvimonti.ordenars.ui.components.MontoText
import com.calvimonti.ordenars.ui.components.NOMBRES_DE_MONEDAS
import com.calvimonti.ordenars.ui.components.RebanadaGrafico
import com.calvimonti.ordenars.ui.components.Segmentos
import com.calvimonti.ordenars.ui.components.SelectorVista
import com.calvimonti.ordenars.ui.components.formatearMonto
import com.calvimonti.ordenars.ui.theme.FondoPrincipal
import com.calvimonti.ordenars.ui.theme.TextoSecundario
import com.calvimonti.ordenars.ui.theme.colorDeCategoria

@Composable
fun EstadisticasScreen(
    modifier: Modifier = Modifier,
    onVolver: () -> Unit = {},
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
            Row(verticalAlignment = Alignment.Bottom) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
                if (resumen.categorias.isNotEmpty()) SelectorVista(vista, viewModel::elegirVista)
            }
            Spacer(Modifier.height(32.dp))
            if (resumen.categorias.isEmpty()) {
                Text(
                    "No hay gastos en ${moneda.nombre.lowercase()} este mes.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextoSecundario
                )
            } else {
                Desglose(resumen, vista)
            }
        }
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

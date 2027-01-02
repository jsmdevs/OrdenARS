package com.calvimonti.ordenars.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.calvimonti.ordenars.domain.model.CategoriasDelMes
import com.calvimonti.ordenars.domain.model.Gasto
import com.calvimonti.ordenars.domain.model.GastoPorCategoria
import com.calvimonti.ordenars.domain.model.Moneda
import com.calvimonti.ordenars.domain.model.VistaConsumos
import com.calvimonti.ordenars.domain.model.de
import com.calvimonti.ordenars.domain.model.nombreDe
import com.calvimonti.ordenars.ui.components.BarraApilada
import com.calvimonti.ordenars.ui.components.FilaGasto
import com.calvimonti.ordenars.ui.components.GraficoTorta
import com.calvimonti.ordenars.ui.components.Iconos
import com.calvimonti.ordenars.ui.components.LogoConsumos
import com.calvimonti.ordenars.ui.components.MarcaDeColor
import com.calvimonti.ordenars.ui.components.MontoText
import com.calvimonti.ordenars.ui.components.SeccionTitulo
import com.calvimonti.ordenars.ui.components.SelectorVista
import com.calvimonti.ordenars.ui.components.TotalPorMoneda
import com.calvimonti.ordenars.ui.components.colorDePresupuesto
import com.calvimonti.ordenars.ui.components.ColorOtras
import com.calvimonti.ordenars.ui.components.conOtrasJuntas
import com.calvimonti.ordenars.ui.components.formatearMonto
import com.calvimonti.ordenars.ui.components.rebanadasDe
import com.calvimonti.ordenars.ui.components.textoDePresupuesto
import com.calvimonti.ordenars.ui.navigation.OrdenARSBottomBar
import com.calvimonti.ordenars.ui.navigation.RutasOrdenARS
import com.calvimonti.ordenars.ui.screens.suscripciones.BloqueSuscripciones
import com.calvimonti.ordenars.ui.theme.FondoCard
import com.calvimonti.ordenars.ui.theme.FondoPrincipal
import com.calvimonti.ordenars.ui.theme.TextoPrimario
import com.calvimonti.ordenars.ui.theme.TextoSecundario
import com.calvimonti.ordenars.ui.theme.colorDeCategoria

@Composable
fun DashboardScreen(
    modifier: Modifier = Modifier,
    onNavegar: (String) -> Unit = {},
    onVerPresupuesto: (categoria: String) -> Unit = {},
    onVerTodoMovimientos: () -> Unit = {},
    onGastoClick: (Gasto) -> Unit = {},
    onVerEstadisticas: () -> Unit = {},
    onVerSuscripciones: () -> Unit = {},
    onClickConfiguracion: () -> Unit = {},
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val totalesMesActual by viewModel.totalesMesActual.collectAsStateWithLifecycle()
    val categoriasDelMes by viewModel.categoriasDelMes.collectAsStateWithLifecycle()
    val vista by viewModel.vista.collectAsStateWithLifecycle()
    val ultimosGastos by viewModel.ultimosGastos.collectAsStateWithLifecycle()
    val categorias by viewModel.categorias.collectAsStateWithLifecycle()
    val comercios by viewModel.comercios.collectAsStateWithLifecycle()
    val suscripciones by viewModel.suscripciones.collectAsStateWithLifecycle()
    val cantidadDePosibles by viewModel.cantidadDePosibles.collectAsStateWithLifecycle()
    val categoriaPorNombre = remember(categorias) { categorias.associateBy { it.nombre } }

    Scaffold(
        modifier = modifier,
        containerColor = FondoPrincipal,
        bottomBar = { OrdenARSBottomBar(RutasOrdenARS.DASHBOARD, onNavegar) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp)
        ) {
            item { EncabezadoDashboard(onClickConfiguracion) }

            item {
                TotalPorMoneda(
                    titulo = "Gastado en ${viewModel.mesActual}",
                    totales = totalesMesActual,
                    modifier = Modifier.padding(top = 24.dp, bottom = 24.dp)
                )
            }

            item {
                BloqueSuscripciones(
                    suscripciones = suscripciones,
                    cantidadDePosibles = cantidadDePosibles,
                    comercios = comercios,
                    categorias = categorias,
                    hoy = viewModel.hoy,
                    onClick = onVerSuscripciones,
                    modifier = Modifier.padding(bottom = 24.dp)
                )
            }

            item {
                EnQueSeFue(
                    datos = categoriasDelMes,
                    vista = vista,
                    onElegirVista = viewModel::elegirVista,
                    onVerPresupuesto = onVerPresupuesto,
                    onVerEstadisticas = onVerEstadisticas
                )
            }

            item {
                SeccionTitulo(
                    titulo = "Últimos movimientos",
                    textoAccion = "Ver todos",
                    onAccionClick = onVerTodoMovimientos,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            if (ultimosGastos.isEmpty()) {
                item { Aclaracion("Todavía no registraste ningún gasto.") }
            } else {
                items(ultimosGastos, key = { it.id }) { gasto ->
                    FilaGasto(
                        gasto = gasto,
                        nombre = comercios.nombreDe(gasto),
                        comercio = comercios.de(gasto),
                        categoria = categoriaPorNombre[gasto.categoria],
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClickLabel = "Ver detalle", onClick = { onGastoClick(gasto) })
                    )
                }
            }
        }
    }
}

@Composable
private fun EncabezadoDashboard(onClickConfiguracion: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LogoConsumos(28.dp)
        Text(
            "Consumos",
            style = MaterialTheme.typography.headlineMedium,
            color = TextoPrimario,
            modifier = Modifier.weight(1f).semantics { heading() }
        )
        // Corrido para que el dibujo, y no el área táctil, quede alineado al margen.
        IconButton(onClick = onClickConfiguracion, modifier = Modifier.offset(x = 12.dp)) {
            Icon(Iconos.Ajustes, contentDescription = "Configuración", tint = TextoPrimario)
        }
    }
}

@Composable
private fun EnQueSeFue(
    datos: CategoriasDelMes,
    vista: VistaConsumos,
    onElegirVista: (VistaConsumos) -> Unit,
    onVerPresupuesto: (String) -> Unit,
    onVerEstadisticas: () -> Unit
) {
    Column {
        val rebanadas = rebanadasDe(datos.categorias.filter { it.montoGastado > 0 }.map { it.categoria to it.montoGastado })
        val colores = rebanadas.associate { it.etiqueta to it.color }
        Row(verticalAlignment = Alignment.CenterVertically) {
            SeccionTitulo(
                titulo = when (datos.moneda) {
                    Moneda.ARS -> "En qué se fue"
                    else -> "En qué se fue, en ${datos.moneda.nombre.lowercase()}"
                },
                modifier = Modifier.weight(1f)
            )
            if (rebanadas.isNotEmpty()) SelectorVista(vista, onElegirVista)
        }
        Spacer(Modifier.height(12.dp))

        if (datos.categorias.isEmpty()) {
            Aclaracion("Todavía no hay gastos este mes.")
        } else {
            if (vista == VistaConsumos.LISTA || rebanadas.isEmpty()) {
                if (rebanadas.isNotEmpty()) BarraApilada(rebanadas.conOtrasJuntas(), Modifier.padding(bottom = 8.dp))
                // Con muchas categorías, las menores van juntas, como en la barra. Las que tienen presupuesto se ven siempre.
                val (visibles, otras) = datos.categorias.partition {
                    it.montoPresupuestado != null || colores[it.categoria.nombre] != ColorOtras
                }
                visibles.forEach { item ->
                    FilaCategoria(
                        item = item,
                        color = colores[item.categoria.nombre] ?: colorDeCategoria(item.categoria.color),
                        moneda = datos.moneda,
                        onClick = { onVerPresupuesto(item.categoria.nombre) }
                    )
                }
                if (otras.isNotEmpty()) FilaOtras(otras, datos.moneda, onVerEstadisticas)
            } else {
                GraficoTorta(datos = rebanadas, modifier = Modifier.fillMaxWidth(), maxRebanadas = 5)
                Spacer(Modifier.height(16.dp))
                // La dona no dice nada de los presupuestos: acá van solo los que necesitan atención.
                datos.categorias.filter { it.porcentajeUsado >= 0.8f }.forEach { item ->
                    AvisoDePresupuesto(item, onClick = { onVerPresupuesto(item.categoria.nombre) })
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onVerEstadisticas),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Ver estadísticas",
                style = MaterialTheme.typography.labelMedium,
                color = TextoSecundario,
                modifier = Modifier.weight(1f)
            )
            Icon(Iconos.Siguiente, contentDescription = null, tint = TextoSecundario, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun FilaCategoria(item: GastoPorCategoria, color: Color, moneda: Moneda, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClickLabel = "Ver presupuesto", onClick = onClick)
            .padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MarcaDeColor(color)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                item.categoria.nombre,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = TextoPrimario
            )
            // Los presupuestos son en pesos: en otra moneda no hay nada que comparar.
            if (moneda == Moneda.ARS) {
                Text(
                    if (item.montoPresupuestado == null) "Sin presupuesto" else textoDePresupuesto(item.porcentajeUsado),
                    style = MaterialTheme.typography.bodySmall,
                    color = colorDePresupuesto(item.porcentajeUsado, normal = TextoSecundario)
                )
            }
        }
        MontoText(formatearMonto(item.montoGastado, moneda))
    }
}

@Composable
private fun FilaOtras(otras: List<GastoPorCategoria>, moneda: Moneda, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClickLabel = "Ver estadísticas", onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MarcaDeColor(ColorOtras)
        Text(
            otras.singleOrNull()?.categoria?.nombre ?: "Otras ${otras.size}",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = TextoPrimario,
            modifier = Modifier.weight(1f)
        )
        MontoText(formatearMonto(otras.sumOf { it.montoGastado }, moneda))
    }
}

@Composable
private fun AvisoDePresupuesto(item: GastoPorCategoria, onClick: () -> Unit) {
    Text(
        text = "${item.categoria.nombre}: ${textoDePresupuesto(item.porcentajeUsado)}",
        style = MaterialTheme.typography.labelMedium,
        color = colorDePresupuesto(item.porcentajeUsado),
        modifier = Modifier
            .padding(bottom = 8.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(FondoCard)
            .clickable(onClickLabel = "Ver presupuesto", onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp)
    )
}

@Composable
private fun Aclaracion(texto: String) {
    Text(texto, style = MaterialTheme.typography.bodyMedium, color = TextoSecundario)
}

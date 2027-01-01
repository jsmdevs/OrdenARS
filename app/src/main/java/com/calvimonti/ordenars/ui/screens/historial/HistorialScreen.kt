package com.calvimonti.ordenars.ui.screens.historial

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.calvimonti.ordenars.domain.model.Categoria
import com.calvimonti.ordenars.domain.model.Comercio
import com.calvimonti.ordenars.domain.model.FiltroHistorial
import com.calvimonti.ordenars.domain.model.Gasto
import com.calvimonti.ordenars.domain.model.Moneda
import com.calvimonti.ordenars.domain.model.de
import com.calvimonti.ordenars.domain.model.nombreDe
import com.calvimonti.ordenars.ui.components.Etiqueta
import com.calvimonti.ordenars.ui.components.FilaGasto
import com.calvimonti.ordenars.ui.components.Iconos
import com.calvimonti.ordenars.ui.components.MontoText
import com.calvimonti.ordenars.ui.components.coloresDeCampo
import com.calvimonti.ordenars.ui.components.formatearMonto
import com.calvimonti.ordenars.ui.navigation.OrdenARSBottomBar
import com.calvimonti.ordenars.ui.navigation.RutasOrdenARS
import com.calvimonti.ordenars.ui.theme.Alerta
import com.calvimonti.ordenars.ui.theme.FondoCard
import com.calvimonti.ordenars.ui.theme.FondoPrincipal
import com.calvimonti.ordenars.ui.theme.Primario
import com.calvimonti.ordenars.ui.theme.SobrePrimario
import com.calvimonti.ordenars.ui.theme.TextoPrimario
import com.calvimonti.ordenars.ui.theme.TextoSecundario

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HistorialScreen(
    modifier: Modifier = Modifier,
    onNavegar: (String) -> Unit = {},
    onGastoClick: (Gasto) -> Unit = {},
    viewModel: HistorialViewModel = hiltViewModel()
) {
    val gastosFiltrados by viewModel.gastosFiltrados.collectAsStateWithLifecycle()
    val totalesFiltrados by viewModel.totalesFiltrados.collectAsStateWithLifecycle()
    val cantidadFiltrada by viewModel.cantidadFiltrada.collectAsStateWithLifecycle()
    val filtroActivo by viewModel.filtroActivo.collectAsStateWithLifecycle()
    val busqueda by viewModel.busqueda.collectAsStateWithLifecycle()
    val comercios by viewModel.comercios.collectAsStateWithLifecycle()
    val categorias by viewModel.categorias.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        containerColor = FondoPrincipal,
        bottomBar = {
            OrdenARSBottomBar(RutasOrdenARS.HISTORIAL, onNavegar)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp)) {
                Text(
                    "Historial",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextoPrimario,
                    modifier = Modifier.semantics { heading() }
                )
                Totales(cantidad = cantidadFiltrada, totales = totalesFiltrados)
                Spacer(Modifier.height(18.dp))
                BarraBusqueda(busqueda = busqueda, onBusquedaChange = viewModel::buscar)
            }
            Spacer(Modifier.height(12.dp))
            FiltrosRow(
                filtroActivo = filtroActivo,
                categorias = categorias,
                onFiltrarPorPeriodo = viewModel::filtrarPorPeriodo,
                onFiltrarPorCategoria = viewModel::filtrarPorCategoria
            )

            if (gastosFiltrados.isEmpty()) {
                EstadoVacio(modifier = Modifier.fillMaxSize())
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 16.dp)
                ) {
                    gastosFiltrados.forEach { (etiqueta, gastos) ->
                        stickyHeader { EncabezadoFecha(etiqueta) }
                        items(gastos, key = { it.id }) { gasto ->
                            FilaGastoHistorial(
                                gasto = gasto,
                                nombre = comercios.nombreDe(gasto),
                                comercio = comercios.de(gasto),
                                categoria = categorias.find { it.nombre == gasto.categoria },
                                onClick = { onGastoClick(gasto) },
                                onEliminar = { viewModel.eliminarGasto(gasto) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BarraBusqueda(busqueda: String, onBusquedaChange: (String) -> Unit) {
    TextField(
        value = busqueda,
        onValueChange = onBusquedaChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("Buscar gasto") },
        leadingIcon = { Icon(Iconos.Buscar, contentDescription = null, tint = TextoSecundario) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = coloresDeCampo()
    )
}

@Composable
private fun FiltrosRow(
    filtroActivo: FiltroHistorial,
    categorias: List<Categoria>,
    onFiltrarPorPeriodo: (FiltroHistorial) -> Unit,
    onFiltrarPorCategoria: (String) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            ChipFiltro(
                texto = "Todos",
                seleccionado = filtroActivo == FiltroHistorial.Todos,
                onClick = { onFiltrarPorPeriodo(FiltroHistorial.Todos) }
            )
        }
        item {
            ChipFiltro(
                texto = "Esta semana",
                seleccionado = filtroActivo == FiltroHistorial.EstaSemana,
                onClick = { onFiltrarPorPeriodo(FiltroHistorial.EstaSemana) }
            )
        }
        item {
            ChipFiltro(
                texto = "Este mes",
                seleccionado = filtroActivo == FiltroHistorial.EsteMes,
                onClick = { onFiltrarPorPeriodo(FiltroHistorial.EsteMes) }
            )
        }
        item {
            ChipFiltro(
                texto = "Últimos 3 meses",
                seleccionado = filtroActivo == FiltroHistorial.Ultimos3Meses,
                onClick = { onFiltrarPorPeriodo(FiltroHistorial.Ultimos3Meses) }
            )
        }
        items(categorias, key = { it.nombre }) { categoria ->
            ChipFiltro(
                texto = categoria.nombre,
                seleccionado = filtroActivo == FiltroHistorial.Categoria(categoria.nombre),
                onClick = { onFiltrarPorCategoria(categoria.nombre) }
            )
        }
    }
}

@Composable
private fun ChipFiltro(texto: String, seleccionado: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (seleccionado) Primario else FondoCard)
            .selectable(selected = seleccionado, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelMedium,
            color = if (seleccionado) SobrePrimario else TextoPrimario
        )
    }
}

@Composable
private fun EncabezadoFecha(etiqueta: String) {
    Etiqueta(
        etiqueta,
        Modifier
            .fillMaxWidth()
            .background(FondoPrincipal)
            .padding(top = 18.dp, bottom = 4.dp)
            .semantics { heading() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilaGastoHistorial(
    gasto: Gasto,
    nombre: String,
    comercio: Comercio?,
    categoria: Categoria?,
    onClick: () -> Unit,
    onEliminar: () -> Unit
) {
    val estadoSwipe = rememberSwipeToDismissBoxState(
        confirmValueChange = { valor ->
            if (valor == SwipeToDismissBoxValue.EndToStart) {
                onEliminar()
                true
            } else {
                false
            }
        }
    )

    SwipeToDismissBox(
        state = estadoSwipe,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Alerta),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = "Eliminar",
                    tint = FondoPrincipal,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }
    ) {
        FilaGasto(
            gasto = gasto,
            nombre = nombre,
            comercio = comercio,
            categoria = categoria,
            modifier = Modifier.background(FondoPrincipal).clickable(onClick = onClick)
        )
    }
}

@Composable
private fun EstadoVacio(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Iconos.Buscar,
            contentDescription = null,
            tint = TextoSecundario,
            modifier = Modifier.size(64.dp)
        )
        Spacer(Modifier.height(16.dp))
        Text("Sin resultados", style = MaterialTheme.typography.bodyLarge, color = TextoPrimario)
        Spacer(Modifier.height(4.dp))
        Text("Probá con otros filtros", style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Totales(cantidad: Int, totales: Map<Moneda, Double>) {
    FlowRow(
        modifier = Modifier.padding(top = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "$cantidad ${if (cantidad == 1) "gasto" else "gastos"}",
            style = MaterialTheme.typography.bodyMedium,
            color = TextoSecundario
        )
        totales.forEach { (moneda, total) ->
            MontoText(formatearMonto(total, moneda), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.calvimonti.ordenars.domain.model.Categoria
import com.calvimonti.ordenars.domain.model.Comercio
import com.calvimonti.ordenars.domain.model.FiltrosHistorial
import com.calvimonti.ordenars.domain.model.Gasto
import com.calvimonti.ordenars.domain.model.Moneda
import com.calvimonti.ordenars.domain.model.Periodo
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
    val filtros by viewModel.filtros.collectAsStateWithLifecycle()
    val busqueda by viewModel.busqueda.collectAsStateWithLifecycle()
    val comercios by viewModel.comercios.collectAsStateWithLifecycle()
    val categorias by viewModel.categorias.collectAsStateWithLifecycle()
    val categoriasConGastos by viewModel.categoriasConGastos.collectAsStateWithLifecycle()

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
            FilaDeFiltros(filtros = filtros, categorias = categoriasConGastos, onFiltrar = viewModel::filtrar)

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

private val PERIODOS = listOf(
    Periodo.TODOS to "Todos",
    Periodo.ESTA_SEMANA to "Esta semana",
    Periodo.ESTE_MES to "Este mes",
    Periodo.ULTIMOS_3_MESES to "Últimos 3 meses"
)

private val TIPOS = listOf(null to "Todos", true to "Suscripciones", false to "Compras únicas")

private enum class Filtro { PERIODO, TIPO, CATEGORIA }

/** Un botón por filtro. Cada uno dice lo elegido y abre sus opciones. */
@Composable
internal fun FilaDeFiltros(
    filtros: FiltrosHistorial,
    categorias: List<String>,
    onFiltrar: (FiltrosHistorial) -> Unit
) {
    var abierto by rememberSaveable { mutableStateOf<Filtro?>(null) }

    LazyRow(
        contentPadding = PaddingValues(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            BotonFiltro(
                nombre = "Período",
                elegido = PERIODOS.textoDe(filtros.periodo).takeIf { filtros.periodo != Periodo.TODOS },
                onClick = { abierto = Filtro.PERIODO }
            )
        }
        item {
            BotonFiltro(
                nombre = "Tipo",
                elegido = filtros.suscripcion?.let { TIPOS.textoDe(it) },
                onClick = { abierto = Filtro.TIPO }
            )
        }
        item {
            BotonFiltro(nombre = "Categoría", elegido = filtros.categoria, onClick = { abierto = Filtro.CATEGORIA })
        }
    }

    val cerrar = { abierto = null }
    when (abierto) {
        Filtro.PERIODO -> HojaDeOpciones("Período", PERIODOS, filtros.periodo, cerrar) {
            onFiltrar(filtros.copy(periodo = it))
        }
        Filtro.TIPO -> HojaDeOpciones("Tipo de consumo", TIPOS, filtros.suscripcion, cerrar) {
            onFiltrar(filtros.copy(suscripcion = it))
        }
        Filtro.CATEGORIA -> HojaDeOpciones(
            "Categoría",
            listOf(null to "Todas") + (categorias + listOfNotNull(filtros.categoria)).distinct().map { it to it },
            filtros.categoria,
            cerrar
        ) {
            onFiltrar(filtros.copy(categoria = it))
        }
        null -> Unit
    }
}

private fun <T> List<Pair<T, String>>.textoDe(valor: T): String = first { it.first == valor }.second

@Composable
private fun BotonFiltro(nombre: String, elegido: String?, onClick: () -> Unit) {
    val color = if (elegido != null) SobrePrimario else TextoPrimario
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (elegido != null) Primario else FondoCard)
            .clickable(role = Role.Button, onClickLabel = "Cambiar filtro", onClick = onClick)
            .semantics { contentDescription = if (elegido != null) "$nombre: $elegido" else nombre }
            .padding(start = 14.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(elegido ?: nombre, style = MaterialTheme.typography.labelMedium, color = color)
        Icon(
            Iconos.Desplegar,
            contentDescription = null,
            tint = if (elegido != null) SobrePrimario else TextoSecundario,
            modifier = Modifier.size(16.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> HojaDeOpciones(
    titulo: String,
    opciones: List<Pair<T, String>>,
    elegida: T,
    onCerrar: () -> Unit,
    onElegir: (T) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onCerrar,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = FondoPrincipal
    ) {
        ListaDeOpciones(titulo, opciones, elegida) {
            onElegir(it)
            onCerrar()
        }
    }
}

@Composable
internal fun <T> ListaDeOpciones(
    titulo: String,
    opciones: List<Pair<T, String>>,
    elegida: T,
    onElegir: (T) -> Unit
) {
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(bottom = 16.dp)
            .selectableGroup()
    ) {
        Text(
            titulo,
            style = MaterialTheme.typography.headlineMedium,
            color = TextoPrimario,
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 6.dp).semantics { heading() }
        )
        opciones.forEach { (valor, texto) ->
            val seleccionada = valor == elegida
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .selectable(selected = seleccionada, role = Role.RadioButton, onClick = { onElegir(valor) })
                    .padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    texto,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (seleccionada) FontWeight.SemiBold else FontWeight.Normal,
                    color = TextoPrimario,
                    modifier = Modifier.weight(1f)
                )
                if (seleccionada) {
                    Icon(Iconos.Elegido, contentDescription = null, tint = TextoPrimario, modifier = Modifier.size(22.dp))
                }
            }
        }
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

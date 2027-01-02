package com.calvimonti.ordenars.ui.screens.presupuesto

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.calvimonti.ordenars.domain.model.Categoria
import com.calvimonti.ordenars.domain.model.PresupuestoConGasto
import com.calvimonti.ordenars.ui.components.BotonPrincipal
import com.calvimonti.ordenars.ui.components.CampoQueAbre
import com.calvimonti.ordenars.ui.components.EncabezadoPantalla
import com.calvimonti.ordenars.ui.components.IconoCategoria
import com.calvimonti.ordenars.ui.components.Iconos
import com.calvimonti.ordenars.ui.components.ListaDeCategorias
import com.calvimonti.ordenars.ui.components.MontoText
import com.calvimonti.ordenars.ui.components.colorDePresupuesto
import com.calvimonti.ordenars.ui.components.formatearMonto
import com.calvimonti.ordenars.ui.components.textoDePresupuesto
import com.calvimonti.ordenars.ui.theme.Alerta
import com.calvimonti.ordenars.ui.theme.FondoCard
import com.calvimonti.ordenars.ui.theme.FondoPrincipal
import com.calvimonti.ordenars.ui.theme.Primario
import com.calvimonti.ordenars.ui.theme.TextoPrimario
import com.calvimonti.ordenars.ui.theme.TextoSecundario
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PresupuestoScreen(
    modifier: Modifier = Modifier,
    onVolver: () -> Unit = {},
    viewModel: PresupuestoViewModel = hiltViewModel()
) {
    val presupuestos by viewModel.presupuestosPorCategoria.collectAsStateWithLifecycle()
    val totalPresupuestado by viewModel.totalPresupuestado.collectAsStateWithLifecycle()
    val totalGastado by viewModel.totalGastado.collectAsStateWithLifecycle()
    val categorias by viewModel.categorias.collectAsStateWithLifecycle()

    val categoriaPedida by viewModel.categoriaPedida.collectAsStateWithLifecycle()

    var presupuestoEnEdicion by remember { mutableStateOf<PresupuestoConGasto?>(null) }
    var categoriaNueva by remember { mutableStateOf<String?>(null) }
    var mostrarHoja by remember { mutableStateOf(false) }

    // Se llegó tocando una categoría: abre su presupuesto o, si no tiene, uno nuevo para ella.
    LaunchedEffect(categoriaPedida) {
        categoriaPedida?.let { (nombre, existente) ->
            presupuestoEnEdicion = existente
            categoriaNueva = nombre
            mostrarHoja = true
            viewModel.ackCategoriaPedida()
        }
    }

    fun abrirNuevo() {
        presupuestoEnEdicion = null
        categoriaNueva = null
        mostrarHoja = true
    }

    Scaffold(
        modifier = modifier,
        containerColor = FondoPrincipal,
        topBar = {
            EncabezadoPantalla("Presupuestos", onVolver) {
                IconButton(onClick = ::abrirNuevo) {
                    Icon(Iconos.Agregar, contentDescription = "Agregar presupuesto", tint = TextoPrimario)
                }
            }
        }
    ) { padding ->
        if (presupuestos.isEmpty()) {
            EstadoVacio(
                modifier = Modifier.fillMaxSize().padding(padding),
                onEmpezar = ::abrirNuevo
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp)
            ) {
                item { ResumenGeneral(viewModel.tituloPeriodo, totalPresupuestado, totalGastado) }
                items(presupuestos, key = { it.categoria.nombre }) { item ->
                    FilaPresupuesto(
                        item = item,
                        onClick = {
                            presupuestoEnEdicion = item
                            mostrarHoja = true
                        }
                    )
                }
            }
        }
    }

    if (mostrarHoja) {
        HojaAgregarPresupuesto(
            categorias = categorias,
            categoriaInicial = presupuestoEnEdicion?.categoria?.nombre ?: categoriaNueva,
            esNuevo = presupuestoEnEdicion == null,
            montoInicial = presupuestoEnEdicion?.montoMaximo,
            periodo = viewModel.tituloPeriodo,
            onGuardar = { categoria, monto ->
                if (presupuestoEnEdicion != null) {
                    viewModel.editarPresupuesto(categoria, monto)
                } else {
                    viewModel.agregarPresupuesto(categoria, monto)
                }
                mostrarHoja = false
            },
            onEliminar = presupuestoEnEdicion?.let { enEdicion ->
                {
                    viewModel.eliminarPresupuesto(enEdicion.categoria.nombre)
                    mostrarHoja = false
                }
            },
            onDismiss = { mostrarHoja = false }
        )
    }
}

@Composable
private fun ResumenGeneral(periodo: String, total: Double, gastado: Double) {
    val disponible = total - gastado
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            if (disponible >= 0) "Te queda en ${periodo.lowercase()}" else "Te pasaste en ${periodo.lowercase()}",
            style = MaterialTheme.typography.bodyMedium,
            color = TextoSecundario
        )
        MontoText(
            formatearMonto(abs(disponible)),
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (disponible < 0) Alerta else TextoPrimario
        )
        Text(
            "Gastaste ${formatearMonto(gastado)} de ${formatearMonto(total)}",
            style = MaterialTheme.typography.bodyMedium,
            color = TextoSecundario
        )
        Spacer(Modifier.height(12.dp))
        BarraDeUso(if (total > 0) (gastado / total).toFloat() else 0f)
    }
}

@Composable
private fun BarraDeUso(porcentajeUsado: Float) {
    val animado by animateFloatAsState(targetValue = porcentajeUsado.coerceIn(0f, 1f), label = "barraDeUso")
    Box(
        Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(FondoCard)
    ) {
        Box(
            Modifier
                .fillMaxWidth(animado)
                .fillMaxHeight()
                .clip(RoundedCornerShape(3.dp))
                .background(colorDePresupuesto(porcentajeUsado))
        )
    }
}

@Composable
private fun FilaPresupuesto(item: PresupuestoConGasto, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClickLabel = "Editar presupuesto", onClick = onClick)
            .padding(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            IconoCategoria(item.categoria.icono)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.categoria.nombre,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = TextoPrimario
                )
                Text(
                    textoDePresupuesto(item.porcentajeUsado),
                    style = MaterialTheme.typography.bodySmall,
                    color = colorDePresupuesto(item.porcentajeUsado, normal = TextoSecundario)
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                MontoText(formatearMonto(item.montoGastado))
                MontoText(
                    "de ${formatearMonto(item.montoMaximo)}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Normal,
                    color = TextoSecundario
                )
            }
        }
        BarraDeUso(item.porcentajeUsado)
    }
}

@Composable
private fun EstadoVacio(modifier: Modifier = Modifier, onEmpezar: () -> Unit) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Filled.TrackChanges,
            contentDescription = null,
            tint = TextoSecundario,
            modifier = Modifier.size(64.dp)
        )
        Spacer(Modifier.height(16.dp))
        Text("Sin presupuestos", style = MaterialTheme.typography.bodyLarge, color = TextoPrimario)
        Spacer(Modifier.height(4.dp))
        Text(
            "Configurá límites para cada categoría",
            style = MaterialTheme.typography.bodySmall,
            color = TextoSecundario
        )
        Spacer(Modifier.height(20.dp))
        BotonPrincipal(texto = "Empezar", onClick = onEmpezar, modifier = Modifier.fillMaxWidth())
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun HojaAgregarPresupuesto(
    categorias: List<Categoria>,
    categoriaInicial: String?,
    esNuevo: Boolean,
    montoInicial: Double?,
    periodo: String,
    onGuardar: (categoria: String, monto: Double) -> Unit,
    onEliminar: (() -> Unit)?,
    onDismiss: () -> Unit
) {
    val estadoHoja = rememberModalBottomSheetState()
    var categoriaSeleccionada by remember { mutableStateOf(categoriaInicial) }
    var eligiendoCategoria by remember { mutableStateOf(false) }
    var monto by remember { mutableStateOf(montoInicial?.let { it.toInt().toString() } ?: "") }
    var mostrarConfirmarBorrado by remember { mutableStateOf(false) }

    val teclado = LocalSoftwareKeyboardController.current
    val focoActual = LocalFocusManager.current
    val tecladoVisible = WindowInsets.isImeVisible
    BackHandler(enabled = tecladoVisible) {
        teclado?.hide()
        focoActual.clearFocus()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = estadoHoja,
        containerColor = FondoPrincipal,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        if (eligiendoCategoria) {
            ListaDeCategorias(
                categorias = categorias,
                seleccionada = categoriaSeleccionada,
                onSeleccionar = {
                    categoriaSeleccionada = it
                    eligiendoCategoria = false
                }
            )
            return@ModalBottomSheet
        }
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
            Text(
                text = if (!esNuevo) "Editar presupuesto" else "Nuevo presupuesto",
                style = MaterialTheme.typography.headlineMedium,
                color = TextoPrimario
            )
            Spacer(Modifier.height(20.dp))

            Text("Categoría", style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
            Spacer(Modifier.height(8.dp))
            val elegida = categorias.find { it.nombre == categoriaSeleccionada }
            CampoQueAbre(onClick = { eligiendoCategoria = true }) {
                elegida?.let { IconoCategoria(it.icono) }
                Text(
                    elegida?.nombre ?: "Elegir categoría",
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (elegida == null) TextoSecundario else TextoPrimario,
                    modifier = Modifier.weight(1f)
                )
                Icon(Iconos.Siguiente, contentDescription = null, tint = TextoSecundario, modifier = Modifier.size(20.dp))
            }

            Spacer(Modifier.height(20.dp))
            Text("Monto máximo", style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(FondoCard)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("$", style = MaterialTheme.typography.bodyLarge, color = Primario, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(6.dp))
                BasicTextField(
                    value = monto,
                    onValueChange = { nuevo -> monto = nuevo.filter { it.isDigit() }.take(9) },
                    textStyle = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextoPrimario),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    cursorBrush = SolidColor(Primario),
                    decorationBox = { campoInterno ->
                        if (monto.isEmpty()) {
                            Text("0", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextoSecundario)
                        }
                        campoInterno()
                    }
                )
            }

            Spacer(Modifier.height(20.dp))
            Text("Mes", style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
            Spacer(Modifier.height(8.dp))
            Text(periodo, style = MaterialTheme.typography.bodyLarge, color = TextoPrimario)

            Spacer(Modifier.height(28.dp))
            val montoDouble = monto.toDoubleOrNull() ?: 0.0
            BotonPrincipal(
                texto = "Guardar",
                habilitado = categoriaSeleccionada != null && montoDouble > 0.0,
                onClick = {
                    val categoria = categoriaSeleccionada
                    if (categoria != null && montoDouble > 0.0) {
                        onGuardar(categoria, montoDouble)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            if (onEliminar != null) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { mostrarConfirmarBorrado = true }
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text("Eliminar presupuesto", style = MaterialTheme.typography.labelMedium, color = Alerta)
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }

    if (mostrarConfirmarBorrado && onEliminar != null) {
        AlertDialog(
            onDismissRequest = { mostrarConfirmarBorrado = false },
            title = { Text("¿Eliminar el presupuesto de \"${categoriaInicial.orEmpty()}\"?") },
            text = {
                Text(
                    "Se borra el límite de gasto de esta categoría para $periodo. " +
                        "Los gastos que ya cargaste no se tocan."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    mostrarConfirmarBorrado = false
                    onEliminar()
                }) {
                    Text("Eliminar", color = Alerta)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarConfirmarBorrado = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

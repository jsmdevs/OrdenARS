package com.calvimonti.ordenars.ui.screens.agregar

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.calvimonti.ordenars.domain.model.Categoria
import com.calvimonti.ordenars.domain.model.Moneda
import com.calvimonti.ordenars.ui.components.BotonPrincipal
import com.calvimonti.ordenars.ui.components.EncabezadoPantalla
import com.calvimonti.ordenars.ui.components.Etiqueta
import com.calvimonti.ordenars.ui.components.IconoCategoria
import com.calvimonti.ordenars.ui.components.Iconos
import com.calvimonti.ordenars.ui.components.LogoBilletera
import com.calvimonti.ordenars.ui.components.NOMBRES_DE_MONEDAS
import com.calvimonti.ordenars.ui.components.Segmentos
import com.calvimonti.ordenars.ui.components.coloresDeCampo
import com.calvimonti.ordenars.ui.theme.FondoCard
import com.calvimonti.ordenars.ui.theme.FondoPrincipal
import com.calvimonti.ordenars.ui.theme.Primario
import com.calvimonti.ordenars.ui.theme.SobrePrimario
import com.calvimonti.ordenars.ui.theme.TextoPrimario
import com.calvimonti.ordenars.ui.theme.TextoSecundario
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun AgregarGastoScreen(
    modifier: Modifier = Modifier,
    onVolver: () -> Unit = {},
    viewModel: AgregarGastoViewModel = hiltViewModel()
) {
    val monto by viewModel.monto.collectAsStateWithLifecycle()
    val moneda by viewModel.moneda.collectAsStateWithLifecycle()
    val categoriaSeleccionada by viewModel.categoriaSeleccionada.collectAsStateWithLifecycle()
    val descripcion by viewModel.descripcion.collectAsStateWithLifecycle()
    val medioDePago by viewModel.medioDePago.collectAsStateWithLifecycle()
    val mediosDePago by viewModel.mediosDePago.collectAsStateWithLifecycle()
    val fecha by viewModel.fecha.collectAsStateWithLifecycle()
    val categorias by viewModel.categorias.collectAsStateWithLifecycle()
    val formularioValido by viewModel.formularioValido.collectAsStateWithLifecycle()
    val gastoGuardado by viewModel.gastoGuardado.collectAsStateWithLifecycle()

    var eligiendoMedio by rememberSaveable { mutableStateOf(false) }
    // Acá y no en CampoMonto: al volver de elegir el medio no hay que abrir el teclado otra vez.
    var yaPidioFoco by rememberSaveable { mutableStateOf(false) }
    val desplazamiento = rememberScrollState()

    LaunchedEffect(gastoGuardado) {
        if (gastoGuardado) {
            delay(700)
            onVolver()
        }
    }

    if (eligiendoMedio) {
        BackHandler { eligiendoMedio = false }
        MedioDePagoScreen(
            medios = mediosDePago,
            elegido = medioDePago,
            onElegir = {
                viewModel.onMedioDePagoChange(it)
                eligiendoMedio = false
            },
            onVolver = { eligiendoMedio = false },
            modifier = modifier
        )
        return
    }

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            containerColor = FondoPrincipal,
            topBar = { EncabezadoPantalla("Nuevo gasto", onVolver, icono = Iconos.Cerrar) },
            bottomBar = {
                BotonPrincipal(
                    texto = "Guardar gasto",
                    onClick = viewModel::guardarGasto,
                    habilitado = formularioValido && !gastoGuardado,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(FondoPrincipal)
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .consumeWindowInsets(padding)
                    .verticalScroll(desplazamiento)
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                Segmentos(NOMBRES_DE_MONEDAS, moneda, viewModel::onMonedaChange)
                CampoMonto(
                    monto = monto,
                    moneda = moneda,
                    onMontoChange = viewModel::onMontoChange,
                    pedirFoco = !yaPidioFoco,
                    onFocoPedido = { yaPidioFoco = true }
                )
                SelectorCategoria(
                    categorias = categorias,
                    seleccionada = categoriaSeleccionada,
                    onSeleccionar = viewModel::onCategoriaSeleccionada
                )
                Spacer(Modifier.height(28.dp))
                CampoDescripcion(descripcion = descripcion, onDescripcionChange = viewModel::onDescripcionChange)
                Spacer(Modifier.height(20.dp))
                CampoMedioDePago(medio = medioDePago, onClick = { eligiendoMedio = true })
                Spacer(Modifier.height(20.dp))
                SelectorFecha(fecha = fecha, onFechaChange = viewModel::onFechaChange)
            }
        }

        AnimatedVisibility(
            visible = gastoGuardado,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            ConfirmacionGuardado()
        }
    }
}

@Composable
private fun CampoMonto(
    monto: String,
    moneda: Moneda,
    onMontoChange: (String) -> Unit,
    pedirFoco: Boolean,
    onFocoPedido: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        if (pedirFoco) {
            focusRequester.requestFocus()
            onFocoPedido()
        }
    }
    // Un monto largo no entra a este tamaño.
    val tamano = if (monto.length <= 7) 56.sp else 40.sp
    val estilo = MaterialTheme.typography.displayLarge.copy(
        fontSize = tamano,
        color = TextoPrimario,
        fontFeatureSettings = "tnum"
    )

    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        Text(moneda.simbolo, style = estilo)
        BasicTextField(
            value = monto,
            onValueChange = onMontoChange,
            modifier = Modifier
                .focusRequester(focusRequester)
                .width(IntrinsicSize.Min)
                .semantics { contentDescription = "Monto en ${moneda.nombre.lowercase()}" },
            textStyle = estilo,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            cursorBrush = SolidColor(Primario),
            decorationBox = { campoInterno ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (monto.isEmpty()) Text("0", style = estilo, color = TextoSecundario)
                    campoInterno()
                }
            }
        )
    }
}

@Composable
private fun SelectorCategoria(
    categorias: List<Categoria>,
    seleccionada: String?,
    onSeleccionar: (String) -> Unit
) {
    Column(modifier = Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Etiqueta("Categoría", Modifier.padding(bottom = 4.dp))
        categorias.chunked(3).forEach { fila ->
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                fila.forEach { categoria ->
                    ItemCategoria(
                        categoria = categoria,
                        seleccionada = categoria.nombre == seleccionada,
                        onClick = { onSeleccionar(categoria.nombre) },
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                }
                repeat(3 - fila.size) { Spacer(modifier = Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun ItemCategoria(
    categoria: Categoria,
    seleccionada: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val color = if (seleccionada) SobrePrimario else TextoPrimario
    Column(
        modifier = modifier
            .heightIn(min = 84.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (seleccionada) Primario else FondoCard)
            .selectable(selected = seleccionada, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
    ) {
        IconoCategoria(categoria.icono, tamano = 22.dp, color = color)
        Text(
            text = categoria.nombre,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp, lineHeight = 16.sp),
            color = color,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun CampoDescripcion(descripcion: String, onDescripcionChange: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Etiqueta("Descripción")
        TextField(
            value = descripcion,
            onValueChange = onDescripcionChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("¿En qué gastaste?") },
            shape = RoundedCornerShape(14.dp),
            singleLine = true,
            colors = coloresDeCampo()
        )
    }
}

@Composable
private fun CampoMedioDePago(medio: String, onClick: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Etiqueta("Medio de pago")
        CampoQueAbre(onClick = onClick) {
            LogoBilletera(medio, 24.dp)
            Text(
                medio.ifEmpty { "Elegir (opcional)" },
                style = MaterialTheme.typography.bodyLarge,
                color = if (medio.isEmpty()) TextoSecundario else TextoPrimario,
                modifier = Modifier.weight(1f)
            )
            Icon(Iconos.Siguiente, contentDescription = null, tint = TextoSecundario, modifier = Modifier.size(20.dp))
        }
    }
}

/** Parece un campo de texto, pero al tocarlo se elige en otro lado. */
@Composable
private fun CampoQueAbre(onClick: () -> Unit, contenido: @Composable RowScope.() -> Unit) {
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorFecha(fecha: Long, onFechaChange: (Long) -> Unit) {
    var mostrarSelector by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Etiqueta("Fecha")
        CampoQueAbre(onClick = { mostrarSelector = true }) {
            Icon(Iconos.Calendario, contentDescription = null, tint = TextoSecundario, modifier = Modifier.size(20.dp))
            Text(formatearFechaLarga(fecha), color = TextoPrimario, style = MaterialTheme.typography.bodyLarge)
        }
    }

    if (mostrarSelector) {
        val estado = rememberDatePickerState(initialSelectedDateMillis = localAPickerUtc(fecha))
        DatePickerDialog(
            onDismissRequest = { mostrarSelector = false },
            confirmButton = {
                TextButton(onClick = {
                    estado.selectedDateMillis?.let { onFechaChange(pickerUtcALocal(it)) }
                    mostrarSelector = false
                }) { Text("Aceptar", color = Primario) }
            },
            dismissButton = {
                TextButton(onClick = { mostrarSelector = false }) { Text("Cancelar", color = TextoSecundario) }
            }
        ) {
            DatePicker(state = estado)
        }
    }
}

@Composable
private fun ConfirmacionGuardado() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoPrincipal.copy(alpha = 0.95f)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(Primario),
                contentAlignment = Alignment.Center
            ) {
                Icon(Iconos.Elegido, contentDescription = null, tint = SobrePrimario, modifier = Modifier.size(48.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Gasto guardado",
                style = MaterialTheme.typography.titleMedium,
                color = TextoPrimario
            )
        }
    }
}

private fun formatearFechaLarga(fechaMillis: Long): String {
    val fecha = SimpleDateFormat("d 'de' MMMM", Locale("es", "AR")).format(Date(fechaMillis))
    val esHoy = Instant.ofEpochMilli(fechaMillis).atZone(ZoneId.systemDefault()).toLocalDate() == LocalDate.now()
    return if (esHoy) "Hoy, $fecha" else fecha
}

// El DatePicker de Material3 trabaja en UTC: `selectedDateMillis` es la
// medianoche UTC del día elegido. Como el resto de la app formatea las fechas
// en la zona horaria local (Argentina, UTC-3), guardar ese valor crudo hacía
// que el gasto apareciera un día antes. Estas dos funciones traducen entre el
// "día en UTC" del picker y un instante local del mismo día (mediodía, para no
// pisarse con ningún cambio de hora).
private fun pickerUtcALocal(utcMillis: Long): Long =
    Instant.ofEpochMilli(utcMillis)
        .atZone(ZoneOffset.UTC)
        .toLocalDate()
        .atTime(12, 0)
        .atZone(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()

private fun localAPickerUtc(millisLocal: Long): Long =
    Instant.ofEpochMilli(millisLocal)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
        .atStartOfDay(ZoneOffset.UTC)
        .toInstant()
        .toEpochMilli()

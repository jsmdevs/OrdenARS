package com.calvimonti.ordenars.ui.screens.detalle

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.calvimonti.ordenars.domain.model.GastoPorCategoria
import com.calvimonti.ordenars.domain.model.OrigenGasto
import com.calvimonti.ordenars.domain.model.de
import com.calvimonti.ordenars.domain.model.nombreDe
import com.calvimonti.ordenars.domain.model.textoDelComercio
import com.calvimonti.ordenars.ui.components.EncabezadoPantalla
import com.calvimonti.ordenars.ui.components.IconoCategoria
import com.calvimonti.ordenars.ui.components.IconoDeGasto
import com.calvimonti.ordenars.ui.components.Iconos
import com.calvimonti.ordenars.ui.components.LogoBilletera
import com.calvimonti.ordenars.ui.components.MontoText
import com.calvimonti.ordenars.ui.components.NOMBRES_DE_TIPOS
import com.calvimonti.ordenars.ui.components.colorDePresupuesto
import com.calvimonti.ordenars.ui.components.formatearMonto
import com.calvimonti.ordenars.ui.components.logoIncluidoDe
import com.calvimonti.ordenars.ui.theme.BorderSutil
import com.calvimonti.ordenars.ui.theme.FondoCard
import com.calvimonti.ordenars.ui.theme.FondoPrincipal
import com.calvimonti.ordenars.ui.theme.FondoSecundario
import com.calvimonti.ordenars.ui.theme.TextoPrimario
import com.calvimonti.ordenars.ui.theme.TextoSecundario
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun DetalleGastoScreen(
    modifier: Modifier = Modifier,
    onVolver: () -> Unit = {},
    viewModel: DetalleGastoViewModel = hiltViewModel()
) {
    val gasto by viewModel.gasto.collectAsStateWithLifecycle()
    val categoria by viewModel.categoria.collectAsStateWithLifecycle()
    val presupuestoDeCategoria by viewModel.presupuestoDeCategoria.collectAsStateWithLifecycle()
    val categorias by viewModel.categorias.collectAsStateWithLifecycle()
    val comercios by viewModel.comercios.collectAsStateWithLifecycle()
    val comercioEsSuscripcion by viewModel.comercioEsSuscripcion.collectAsStateWithLifecycle()
    var editando by rememberSaveable { mutableStateOf(false) }

    val gastoAEditar = gasto
    if (editando && gastoAEditar != null) {
        BackHandler { editando = false }
        EditarGastoScreen(
            gasto = gastoAEditar,
            nombreActual = if (gastoAEditar.textoDelComercio == null) "" else comercios.nombreDe(gastoAEditar),
            logoActual = comercios.de(gastoAEditar)?.logo,
            categorias = categorias,
            comercioEsSuscripcion = comercioEsSuscripcion,
            onGuardar = {
                viewModel.editar(it)
                editando = false
            },
            onEliminar = { viewModel.eliminar(onVolver) },
            onVolver = { editando = false },
            modifier = modifier
        )
        return
    }

    Scaffold(
        modifier = modifier,
        containerColor = FondoPrincipal,
        topBar = {
            EncabezadoPantalla("Detalle del gasto", onVolver) {
                if (gasto != null) BotonEditar(onClick = { editando = true })
            }
        }
    ) { padding ->
        val gastoActual = gasto
        if (gastoActual == null) {
            // Puede pasar por un id inválido, o justo después de borrar el
            // gasto (el flow emite null antes de que `onVolver` saque la
            // pantalla del stack) — en cualquier caso, un placeholder alcanza.
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No se encontró el gasto",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextoSecundario
                )
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            val comercio = comercios.de(gastoActual)
            val nombre = comercios.nombreDe(gastoActual)
            val incluido = remember(gastoActual, comercio) { logoIncluidoDe(gastoActual, comercio) }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoDeGasto(logo = comercio?.logo, incluido = incluido, categoria = categoria, tamano = 64.dp)
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    MontoText(
                        formatearMonto(gastoActual.monto, gastoActual.moneda, centavosEnPesos = true),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = nombre,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextoPrimario
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                FilaDetalle(etiqueta = "Categoría") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoCategoria(categoria?.icono ?: "📦")
                        Spacer(Modifier.width(8.dp))
                        Text(gastoActual.categoria, style = MaterialTheme.typography.bodyLarge, color = TextoPrimario)
                    }
                }
                Divisor()
                FilaDetalle(etiqueta = "Tipo de consumo") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (gastoActual.suscripcion) {
                            Icon(
                                Iconos.Suscripcion,
                                contentDescription = null,
                                tint = TextoPrimario,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(
                            NOMBRES_DE_TIPOS.first { it.first == gastoActual.suscripcion }.second,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextoPrimario
                        )
                    }
                }
                Divisor()
                FilaDetalle(etiqueta = "Moneda") {
                    Text(gastoActual.moneda.nombre, style = MaterialTheme.typography.bodyLarge, color = TextoPrimario)
                }
                Divisor()
                FilaDetalle(etiqueta = "Fecha") {
                    Text(
                        formatearFechaLarga(gastoActual.fecha),
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextoPrimario
                    )
                }
                Divisor()
                if (gastoActual.nombreBilletera.isNotBlank()) {
                    FilaDetalle(etiqueta = "Medio de pago") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LogoBilletera(gastoActual.nombreBilletera, 24.dp)
                            Text(
                                gastoActual.nombreBilletera,
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextoPrimario
                            )
                        }
                    }
                    Divisor()
                }
                FilaDetalle(etiqueta = "Origen") {
                    Text(
                        text = when (gastoActual.origen) {
                            OrigenGasto.NOTIFICACION -> "Detectado automáticamente"
                            OrigenGasto.MANUAL -> "Cargado a mano"
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextoPrimario
                    )
                }
                if (gastoActual.textoOriginal.isNotBlank()) {
                    Divisor()
                    FilaDetalle(etiqueta = "Notificación original") {
                        Text(
                            gastoActual.textoOriginal,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextoPrimario
                        )
                    }
                }
            }

            presupuestoDeCategoria?.let { item ->
                Spacer(Modifier.height(16.dp))
                TarjetaPresupuestoGasto(item = item, montoDelGasto = gastoActual.monto)
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun BotonEditar(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .padding(end = 12.dp)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(FondoCard)
            .clickable(role = Role.Button, onClickLabel = "Editar gasto", onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text("Editar", style = MaterialTheme.typography.labelMedium, color = TextoPrimario)
    }
}

@Composable
private fun FilaDetalle(
    etiqueta: String,
    modifier: Modifier = Modifier,
    contenido: @Composable () -> Unit
) {
    Column(modifier = modifier.fillMaxWidth().padding(vertical = 14.dp)) {
        Text(etiqueta, style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
        Spacer(Modifier.height(6.dp))
        contenido()
    }
}

@Composable
private fun TarjetaPresupuestoGasto(item: GastoPorCategoria, montoDelGasto: Double) {
    val montoMaximo = item.montoPresupuestado ?: return
    val porcentaje = item.porcentajeUsado
    val color = colorDePresupuesto(porcentaje)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(FondoCard)
            .padding(16.dp)
    ) {
        Text(
            "Presupuesto de ${item.categoria.nombre}",
            style = MaterialTheme.typography.bodySmall,
            color = TextoSecundario
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "${formatearMonto(item.montoGastado)} de ${formatearMonto(montoMaximo)}",
                style = MaterialTheme.typography.bodyLarge,
                color = TextoPrimario
            )
            Text(
                "${(porcentaje * 100).roundToInt()}%",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = color
            )
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { porcentaje.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50)),
            color = color,
            trackColor = FondoSecundario
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Este gasto es el ${(montoDelGasto / montoMaximo * 100).roundToInt()}% del presupuesto del mes",
            style = MaterialTheme.typography.bodySmall,
            color = TextoSecundario
        )
    }
}

@Composable
private fun Divisor() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(BorderSutil))
}

private fun formatearFechaLarga(fechaMillis: Long): String =
    SimpleDateFormat("EEEE d 'de' MMMM 'de' yyyy · HH:mm", Locale("es", "AR"))
        .format(Date(fechaMillis))
        .replaceFirstChar { it.uppercase(Locale("es", "AR")) }

package com.calvimonti.ordenars.ui.screens.suscripciones

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.calvimonti.ordenars.domain.model.AjusteSuscripcion
import com.calvimonti.ordenars.domain.model.Categoria
import com.calvimonti.ordenars.domain.model.Comercio
import com.calvimonti.ordenars.domain.model.EstadoSuscripcion
import com.calvimonti.ordenars.domain.model.Frecuencia
import com.calvimonti.ordenars.domain.model.Gasto
import com.calvimonti.ordenars.domain.model.Suscripcion
import com.calvimonti.ordenars.domain.model.dia
import com.calvimonti.ordenars.domain.model.nombreDe
import com.calvimonti.ordenars.domain.model.suscripcionesDe
import com.calvimonti.ordenars.domain.model.totalPorMoneda
import com.calvimonti.ordenars.ui.components.BotonEditar
import com.calvimonti.ordenars.ui.components.BotonPrincipal
import com.calvimonti.ordenars.ui.components.CampoQueAbre
import com.calvimonti.ordenars.ui.components.DialogoDeFecha
import com.calvimonti.ordenars.ui.components.Divisor
import com.calvimonti.ordenars.ui.components.EncabezadoPantalla
import com.calvimonti.ordenars.ui.components.Etiqueta
import com.calvimonti.ordenars.ui.components.Iconos
import com.calvimonti.ordenars.ui.components.LogoBilletera
import com.calvimonti.ordenars.ui.components.MontoText
import com.calvimonti.ordenars.ui.components.SeccionTitulo
import com.calvimonti.ordenars.ui.components.Segmentos
import com.calvimonti.ordenars.ui.components.cuantoFalta
import com.calvimonti.ordenars.ui.components.fechaCorta
import com.calvimonti.ordenars.ui.components.fechaLarga
import com.calvimonti.ordenars.ui.components.fechaPasada
import com.calvimonti.ordenars.ui.components.formatearMonto
import com.calvimonti.ordenars.ui.components.formatearTotales
import com.calvimonti.ordenars.ui.components.nombreDelMes
import com.calvimonti.ordenars.ui.theme.Advertencia
import com.calvimonti.ordenars.ui.theme.Alerta
import com.calvimonti.ordenars.ui.theme.FondoCard
import com.calvimonti.ordenars.ui.theme.FondoPrincipal
import com.calvimonti.ordenars.ui.theme.FondoSecundario
import com.calvimonti.ordenars.ui.theme.Primario
import com.calvimonti.ordenars.ui.theme.TextoPrimario
import com.calvimonti.ordenars.ui.theme.TextoSecundario
import java.time.LocalDate

private const val PAGOS_A_LA_VISTA = 3

@Composable
fun SuscripcionScreen(
    modifier: Modifier = Modifier,
    onVolver: () -> Unit = {},
    onVerGasto: (Gasto) -> Unit = {},
    viewModel: SuscripcionesViewModel = hiltViewModel()
) {
    val suscripciones by viewModel.suscripciones.collectAsStateWithLifecycle()
    val comercios by viewModel.comercios.collectAsStateWithLifecycle()
    val categorias by viewModel.categorias.collectAsStateWithLifecycle()
    var editando by rememberSaveable { mutableStateOf(false) }
    val suscripcion = suscripciones?.find { it.clave == viewModel.clave }

    if (editando && suscripcion != null) {
        BackHandler { editando = false }
        EditarSuscripcionScreen(
            suscripcion = suscripcion,
            nombre = comercios.nombreDe(suscripcion.ultimoPago),
            hoy = viewModel.hoy,
            logo = { LogoDeSuscripcion(suscripcion.ultimoPago, comercios, categorias) },
            onGuardar = { inicio, frecuencia ->
                viewModel.guardar(suscripcion, inicio, frecuencia)
                editando = false
            },
            onTerminar = { viewModel.terminar(suscripcion, onVolver) },
            onReactivar = {
                viewModel.reactivar(suscripcion)
                editando = false
            },
            onVolver = { editando = false },
            modifier = modifier
        )
        return
    }

    Scaffold(
        modifier = modifier,
        containerColor = FondoPrincipal,
        topBar = {
            EncabezadoPantalla("Suscripción", onVolver) {
                if (suscripcion != null) BotonEditar("Editar suscripción", onClick = { editando = true })
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            when {
                suscripciones == null -> Unit
                // Se borraron sus pagos o dejaron de estar marcados.
                suscripcion == null -> Aclaracion("Ya no hay pagos de esta suscripción.")
                else -> Detalle(suscripcion, comercios, categorias, viewModel.hoy, onVerGasto)
            }
        }
    }
}

@Composable
private fun Detalle(
    suscripcion: Suscripcion,
    comercios: Map<String, Comercio>,
    categorias: List<Categoria>,
    hoy: LocalDate,
    onVerGasto: (Gasto) -> Unit
) {
    val pago = suscripcion.ultimoPago
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        LogoDeSuscripcion(pago, comercios, categorias, tamano = 64.dp)
        Column(Modifier.weight(1f)) {
            MontoText(
                formatearMonto(pago.monto, pago.moneda),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(comercios.nombreDe(pago), style = MaterialTheme.typography.titleMedium, color = TextoPrimario)
        }
    }
    Spacer(Modifier.height(20.dp))
    TarjetaPeriodo(suscripcion, hoy)
    Spacer(Modifier.height(12.dp))

    Dato("Se cobra", when (suscripcion.frecuencia) {
        Frecuencia.SEMANAL -> "Todas las semanas"
        Frecuencia.MENSUAL -> "Todos los meses"
        Frecuencia.ANUAL -> "Todos los años"
    })
    Dato("Desde", fechaLarga(suscripcion.inicio))
    Dato("Categoría", pago.categoria)
    if (pago.nombreBilletera.isNotBlank()) {
        Dato("Medio de pago", pago.nombreBilletera) { LogoBilletera(pago.nombreBilletera, 20.dp) }
    }
    Dato("Total pagado", formatearTotales(suscripcion.pagos.totalPorMoneda()))
    suscripcion.ultimoAumento?.let {
        Dato("Último aumento", "${formatearMonto(it.diferencia, it.moneda)} en ${nombreDelMes(it.fecha, hoy)}")
    }

    var verTodos by rememberSaveable { mutableStateOf(false) }
    val cantidad = suscripcion.pagos.size
    SeccionTitulo(
        "Pagos",
        Modifier.padding(top = 12.dp),
        textoAccion = "Ver los $cantidad".takeIf { cantidad > PAGOS_A_LA_VISTA && !verTodos },
        onAccionClick = { verTodos = true }
    )
    suscripcion.pagos.take(if (verTodos) cantidad else PAGOS_A_LA_VISTA).forEach { anterior ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(role = Role.Button, onClickLabel = "Ver el gasto") { onVerGasto(anterior) },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                fechaPasada(anterior.dia(), hoy),
                style = MaterialTheme.typography.bodyLarge,
                color = TextoPrimario,
                modifier = Modifier.weight(1f)
            )
            MontoText(formatearMonto(anterior.monto, anterior.moneda))
        }
    }
}

@Composable
private fun TarjetaPeriodo(suscripcion: Suscripcion, hoy: LocalDate) {
    val estado = suscripcion.estado
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(FondoCard)
            .padding(16.dp)
    ) {
        Text(
            if (estado == EstadoSuscripcion.AL_DIA) "Período actual" else "Último período pagado",
            style = MaterialTheme.typography.bodySmall,
            color = TextoSecundario
        )
        Text(
            if (suscripcion.frecuencia == Frecuencia.ANUAL) {
                "${fechaLarga(suscripcion.periodo.desde)} al ${fechaLarga(suscripcion.periodo.hasta)}"
            } else {
                "${fechaPasada(suscripcion.periodo.desde, hoy)} al ${fechaLarga(suscripcion.periodo.hasta, hoy)}"
            },
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = TextoPrimario,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
        )
        if (estado == EstadoSuscripcion.AL_DIA) {
            LinearProgressIndicator(
                progress = { suscripcion.periodo.transcurrido(hoy) },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                color = Primario,
                trackColor = FondoSecundario,
                gapSize = 0.dp,
                drawStopIndicator = {}
            )
            Row(Modifier.padding(top = 10.dp)) {
                Text(
                    "Próximo cobro: ${fechaCorta(suscripcion.proximoCobro, hoy)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextoSecundario,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    cuantoFalta(suscripcion.proximoCobro, hoy),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextoSecundario
                )
            }
        } else {
            val sinCobro = estado == EstadoSuscripcion.SIN_COBRO
            Text(
                if (sinCobro) {
                    "Se esperaba el cobro el ${fechaLarga(suscripcion.proximoCobro, hoy)}"
                } else {
                    "Ya no la tenés"
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (sinCobro) Advertencia else TextoSecundario
            )
        }
    }
}

@Composable
private fun Dato(etiqueta: String, valor: String, icono: @Composable () -> Unit = {}) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(etiqueta, style = MaterialTheme.typography.bodyMedium, color = TextoSecundario)
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
        ) {
            icono()
            Text(
                valor,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = TextoPrimario,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f, fill = false)
            )
        }
    }
    Divisor()
}

private val FRECUENCIAS = Frecuencia.entries.map { it to nombreDe(it).replaceFirstChar(Char::uppercase) }

@Composable
private fun EditarSuscripcionScreen(
    suscripcion: Suscripcion,
    nombre: String,
    hoy: LocalDate,
    logo: @Composable () -> Unit,
    onGuardar: (LocalDate, Frecuencia) -> Unit,
    onTerminar: () -> Unit,
    onReactivar: () -> Unit,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    var inicio by rememberSaveable { mutableStateOf(suscripcion.inicio) }
    var frecuencia by rememberSaveable { mutableStateOf(suscripcion.frecuencia) }
    var eligiendoFecha by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        containerColor = FondoPrincipal,
        topBar = { EncabezadoPantalla("Editar suscripción", onVolver, icono = Iconos.Cerrar) },
        bottomBar = {
            BotonPrincipal(
                texto = "Guardar cambios",
                onClick = { onGuardar(inicio, frecuencia) },
                modifier = Modifier
                    .fillMaxWidth()
                    .background(FondoPrincipal)
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                logo()
                Text(nombre, style = MaterialTheme.typography.titleMedium, color = TextoPrimario)
            }
            Spacer(Modifier.height(24.dp))

            Etiqueta("Inicio del período", Modifier.padding(bottom = 8.dp))
            CampoQueAbre(onClick = { eligiendoFecha = true }) {
                Icon(
                    Iconos.Calendario,
                    contentDescription = null,
                    tint = TextoSecundario,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    fechaLarga(inicio),
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextoPrimario,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    Iconos.Siguiente,
                    contentDescription = null,
                    tint = TextoSecundario,
                    modifier = Modifier.size(20.dp)
                )
            }
            Aclaracion(
                "Si no la cambiás, es la fecha del primer pago que registró la app. Cambiala si la tenías de antes o " +
                    "si ese cobro se demoró por un rechazo."
            )
            Spacer(Modifier.height(12.dp))

            Etiqueta("Se cobra cada", Modifier.padding(bottom = 8.dp))
            Segmentos(FRECUENCIAS, frecuencia, onElegir = { frecuencia = it })
            Spacer(Modifier.height(24.dp))

            VistaPrevia(suscripcion, inicio, frecuencia, hoy)
            Spacer(Modifier.height(20.dp))

            val terminada = suscripcion.estado == EstadoSuscripcion.TERMINADA
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                TextButton(onClick = if (terminada) onReactivar else onTerminar) {
                    Text(
                        if (terminada) "La sigo teniendo" else "Ya no la tengo",
                        color = if (terminada) TextoPrimario else Alerta
                    )
                }
                Text(
                    if (terminada) "Vuelve a las activas." else "Sale de las activas. Los pagos quedan en el historial.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextoSecundario,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    if (eligiendoFecha) {
        DialogoDeFecha(inicio, onElegir = { inicio = it }, onCerrar = { eligiendoFecha = false }, hasta = hoy)
    }
}

/** Cómo quedaría con lo elegido, antes de guardar. */
@Composable
private fun VistaPrevia(suscripcion: Suscripcion, inicio: LocalDate, frecuencia: Frecuencia, hoy: LocalDate) {
    val ajuste = AjusteSuscripcion(suscripcion.clave, inicio, frecuencia)
    val futura = suscripcionesDe(suscripcion.pagos, mapOf(ajuste.clave to ajuste), hoy).first()
    val alDia = futura.estado == EstadoSuscripcion.AL_DIA
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(FondoCard)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Etiqueta("Con estos datos")
        val periodo = futura.periodo
        listOf(
            (if (alDia) "Período actual" else "Último período") to
                "${fechaCorta(periodo.desde, hoy)} al ${fechaCorta(periodo.hasta, hoy)}",
            (if (alDia) "Próximo cobro" else "Se esperaba") to fechaLarga(futura.proximoCobro, hoy)
        ).forEach { (etiqueta, valor) ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(etiqueta, style = MaterialTheme.typography.bodyLarge, color = TextoPrimario)
                Text(
                    valor,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = TextoPrimario,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

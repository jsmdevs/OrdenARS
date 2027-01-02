package com.calvimonti.ordenars.ui.screens.suscripciones

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.calvimonti.ordenars.domain.model.Categoria
import com.calvimonti.ordenars.domain.model.Comercio
import com.calvimonti.ordenars.domain.model.EstadoSuscripcion
import com.calvimonti.ordenars.domain.model.Frecuencia
import com.calvimonti.ordenars.domain.model.Gasto
import com.calvimonti.ordenars.domain.model.PagoRechazado
import com.calvimonti.ordenars.domain.model.PosibleSuscripcion
import com.calvimonti.ordenars.domain.model.Suscripcion
import com.calvimonti.ordenars.domain.model.activa
import com.calvimonti.ordenars.domain.model.de
import com.calvimonti.ordenars.domain.model.dia
import com.calvimonti.ordenars.domain.model.nombreDe
import com.calvimonti.ordenars.domain.model.representanteDe
import com.calvimonti.ordenars.domain.model.totalPorMes
import com.calvimonti.ordenars.ui.components.EncabezadoPantalla
import com.calvimonti.ordenars.ui.components.IconoDeGasto
import com.calvimonti.ordenars.ui.components.Iconos
import com.calvimonti.ordenars.ui.components.MontoText
import com.calvimonti.ordenars.ui.components.SeccionTitulo
import com.calvimonti.ordenars.ui.components.TotalPorMoneda
import com.calvimonti.ordenars.ui.components.cuantoFalta
import com.calvimonti.ordenars.ui.components.fechaCorta
import com.calvimonti.ordenars.ui.components.fechaPasada
import com.calvimonti.ordenars.ui.components.formatearMonto
import com.calvimonti.ordenars.ui.components.logoIncluidoDe
import com.calvimonti.ordenars.ui.theme.Advertencia
import com.calvimonti.ordenars.ui.theme.Alerta
import com.calvimonti.ordenars.ui.theme.FondoCard
import com.calvimonti.ordenars.ui.theme.FondoPrincipal
import com.calvimonti.ordenars.ui.theme.Primario
import com.calvimonti.ordenars.ui.theme.SobrePrimario
import com.calvimonti.ordenars.ui.theme.TextoPrimario
import com.calvimonti.ordenars.ui.theme.TextoSecundario
import java.time.LocalDate

@Composable
fun SuscripcionesScreen(
    modifier: Modifier = Modifier,
    onVolver: () -> Unit = {},
    onVerSuscripcion: (clave: String) -> Unit = {},
    viewModel: SuscripcionesViewModel = hiltViewModel()
) {
    val cargadas by viewModel.suscripciones.collectAsStateWithLifecycle()
    val comercios by viewModel.comercios.collectAsStateWithLifecycle()
    val categorias by viewModel.categorias.collectAsStateWithLifecycle()
    val posibles by viewModel.posibles.collectAsStateWithLifecycle()
    val pagosSinComercio by viewModel.pagosSinComercio.collectAsStateWithLifecycle()
    val hoy = viewModel.hoy

    Scaffold(
        modifier = modifier,
        containerColor = FondoPrincipal,
        topBar = { EncabezadoPantalla("Suscripciones", onVolver) }
    ) { padding ->
        val suscripciones = cargadas ?: return@Scaffold
        val porEstado = suscripciones.groupBy { it.estado }
        val alDia = porEstado[EstadoSuscripcion.AL_DIA].orEmpty()

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp)
        ) {
            if (suscripciones.isEmpty()) {
                item {
                    Aclaracion(
                        "Todavía no marcaste ninguna. Abrí un gasto, tocá Editar y elegí \"Suscripción\" en el tipo de consumo."
                    )
                }
            } else {
                item {
                    Column(Modifier.padding(bottom = 20.dp)) {
                        TotalPorMoneda("Por mes", suscripciones.totalPorMes())
                        val activas = suscripciones.count { it.activa }
                        Text(
                            if (activas == 1) "1 activa" else "$activas activas",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextoSecundario,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            fun grupo(titulo: String, lista: List<Suscripcion>, aclaracion: String? = null) {
                if (lista.isEmpty()) return
                item { SeccionTitulo(titulo, Modifier.padding(top = 4.dp)) }
                items(lista, key = { it.clave }) { suscripcion ->
                    FilaSuscripcion(suscripcion, comercios, categorias, hoy) { onVerSuscripcion(suscripcion.clave) }
                }
                if (aclaracion != null) item { Aclaracion(aclaracion, Modifier.padding(bottom = 12.dp)) }
            }
            grupo(
                "Pago rechazado",
                porEstado[EstadoSuscripcion.RECHAZADA].orEmpty(),
                "Revisá el medio de pago. Cuando el cobro entre, el aviso se va solo."
            )
            items(posibles, key = { "posible-${it.servicio}" }) { posible ->
                PreguntaSuscripcion(
                    posible, comercios, categorias, hoy,
                    onResponder = { viewModel.responder(posible, it) },
                    modifier = Modifier.padding(bottom = 20.dp)
                )
            }
            grupo("Próximos cobros", alDia)
            grupo(
                "Sin cobro en la fecha",
                porEstado[EstadoSuscripcion.SIN_COBRO].orEmpty(),
                "Puede que el pago se haya rechazado o que la hayas cancelado. No suma en el total."
            )
            grupo("Ya no las tenés", porEstado[EstadoSuscripcion.TERMINADA].orEmpty().sortedByDescending { it.ultimoPago.fecha })

            if (pagosSinComercio > 0) {
                item {
                    Aclaracion(
                        (if (pagosSinComercio == 1) "Hay 1 pago de suscripción que no dice" else "Hay $pagosSinComercio pagos de suscripción que no dicen") +
                            " el comercio. Editalo desde el historial y ponele un nombre para verlo acá."
                    )
                }
            }
        }
    }
}

@Composable
private fun FilaSuscripcion(
    suscripcion: Suscripcion,
    comercios: Map<String, Comercio>,
    categorias: List<Categoria>,
    hoy: LocalDate,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        LogoDeSuscripcion(comercios.representanteDe(suscripcion), comercios, categorias)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                comercios.nombreDe(suscripcion),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = TextoPrimario,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            val proximo = suscripcion.proximoCobro
            val (texto, color) = when (suscripcion.estado) {
                EstadoSuscripcion.AL_DIA -> "${fechaCorta(proximo, hoy)} · ${cuantoFalta(proximo, hoy)}" to TextoSecundario
                EstadoSuscripcion.RECHAZADA -> intentos(suscripcion.rechazosPendientes, hoy) to Alerta
                EstadoSuscripcion.SIN_COBRO -> "Se esperaba el ${fechaCorta(proximo, hoy)}" to Advertencia
                EstadoSuscripcion.TERMINADA ->
                    "Último pago: ${fechaCorta(suscripcion.ultimoPago.dia(), hoy)}" to TextoSecundario
            }
            Text(texto, style = MaterialTheme.typography.bodySmall, color = color)
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            MontoText(formatearMonto(suscripcion.ultimoPago.monto, suscripcion.ultimoPago.moneda))
            Text(
                "por ${nombreDe(suscripcion.frecuencia)}",
                style = MaterialTheme.typography.bodySmall,
                color = TextoSecundario
            )
        }
    }
}

/** "2 intentos · último ayer" */
internal fun intentos(rechazos: List<PagoRechazado>, hoy: LocalDate): String {
    val ultimo = cuantoFalta(rechazos.first().dia(), hoy)
    return if (rechazos.size == 1) "1 intento · $ultimo" else "${rechazos.size} intentos · último $ultimo"
}

internal fun nombreDe(frecuencia: Frecuencia): String = when (frecuencia) {
    Frecuencia.SEMANAL -> "semana"
    Frecuencia.MENSUAL -> "mes"
    Frecuencia.ANUAL -> "año"
}

@Composable
internal fun LogoDeSuscripcion(
    pago: Gasto,
    comercios: Map<String, Comercio>,
    categorias: List<Categoria>,
    tamano: Dp = 40.dp,
    fondo: Color = FondoCard
) {
    val comercio = comercios.de(pago)
    IconoDeGasto(
        logo = comercio?.logo,
        incluido = remember(pago, comercio) { logoIncluidoDe(pago, comercio) },
        categoria = categorias.find { it.nombre == pago.categoria },
        tamano = tamano,
        fondo = fondo
    )
}

@Composable
private fun PreguntaSuscripcion(
    posible: PosibleSuscripcion,
    comercios: Map<String, Comercio>,
    categorias: List<Categoria>,
    hoy: LocalDate,
    onResponder: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(FondoCard)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            LogoDeSuscripcion(posible.ultimo, comercios, categorias, fondo = FondoPrincipal)
            Text(
                "¿${comercios.nombreDe(posible.ultimo)} es una suscripción?",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = TextoPrimario,
                modifier = Modifier.weight(1f)
            )
        }
        Text(
            cobrosDe(posible, hoy),
            style = MaterialTheme.typography.bodyMedium,
            color = TextoSecundario,
            modifier = Modifier.padding(top = 10.dp, bottom = 14.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BotonRespuesta("No", FondoPrincipal, TextoPrimario, Modifier.weight(1f)) { onResponder(false) }
            BotonRespuesta("Sí, lo es", Primario, SobrePrimario, Modifier.weight(1f)) { onResponder(true) }
        }
    }
}

/** "Te cobró $18.000 el 20 de diciembre y el 20 de enero." */
internal fun cobrosDe(posible: PosibleSuscripcion, hoy: LocalDate): String {
    val (antes, ahora) = listOf(posible.anterior, posible.ultimo).map { formatearMonto(it.monto, it.moneda) }
    val monto = if (antes == ahora) "" else "$ahora "
    return "Te cobró $antes el ${fechaPasada(posible.anterior.dia(), hoy)} y ${monto}el ${fechaPasada(posible.ultimo.dia(), hoy)}."
}

@Composable
private fun BotonRespuesta(texto: String, fondo: Color, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = fondo, contentColor = color)
    ) {
        Text(texto, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

/** El acceso desde Inicio: los logos de las próximas y cuándo se cobra la primera, un pago rechazado o algo para contestar. */
@Composable
internal fun BloqueSuscripciones(
    suscripciones: List<Suscripcion>,
    cantidadDePosibles: Int,
    comercios: Map<String, Comercio>,
    categorias: List<Categoria>,
    hoy: LocalDate,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Primero las rechazadas, que hay que mirar. El aviso de un cobro que no llegó no tapa al próximo.
    val visibles = suscripciones.filter { it.estado != EstadoSuscripcion.TERMINADA }.sortedBy { it.estado }
    val primera = visibles.firstOrNull()
    if (primera == null && cantidadDePosibles == 0) return
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(FondoCard)
            .clickable(role = Role.Button, onClickLabel = "Ver suscripciones", onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (visibles.isNotEmpty()) Row(horizontalArrangement = Arrangement.spacedBy((-12).dp)) {
            visibles.take(3).forEachIndexed { indice, suscripcion ->
                // El borde del color del bloque separa un logo del otro.
                Box(
                    Modifier
                        .zIndex(-indice.toFloat())
                        .clip(RoundedCornerShape(percent = 30))
                        .background(FondoCard)
                        .padding(2.5.dp)
                ) {
                    LogoDeSuscripcion(comercios.representanteDe(suscripcion), comercios, categorias, tamano = 34.dp, fondo = FondoPrincipal)
                }
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                "Suscripciones",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = TextoPrimario
            )
            val rechazadas = visibles.count { it.estado == EstadoSuscripcion.RECHAZADA }
            val detalle = when {
                primera != null && rechazadas == 1 -> "${comercios.nombreDe(primera)}, pago rechazado"
                rechazadas > 1 -> "$rechazadas pagos rechazados"
                cantidadDePosibles == 1 -> "1 posible suscripción"
                primera == null || cantidadDePosibles > 1 -> "$cantidadDePosibles posibles suscripciones"
                else -> comercios.nombreDe(primera) + when (primera.estado) {
                    EstadoSuscripcion.AL_DIA -> ", ${cuantoFalta(primera.proximoCobro, hoy)}"
                    else -> ", sin cobro en la fecha"
                }
            }
            Text(
                detalle,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (rechazadas > 0) FontWeight.Medium else null,
                color = if (rechazadas > 0) Alerta else TextoSecundario,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(Iconos.Siguiente, contentDescription = null, tint = TextoSecundario, modifier = Modifier.size(20.dp))
    }
}

@Composable
internal fun Aclaracion(texto: String, modifier: Modifier = Modifier) {
    Text(
        texto,
        style = MaterialTheme.typography.bodySmall,
        color = TextoSecundario,
        modifier = modifier.padding(vertical = 8.dp)
    )
}

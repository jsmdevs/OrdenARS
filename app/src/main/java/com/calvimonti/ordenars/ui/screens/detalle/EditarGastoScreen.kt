package com.calvimonti.ordenars.ui.screens.detalle

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.calvimonti.ordenars.domain.model.Categoria
import com.calvimonti.ordenars.domain.model.Comercio
import com.calvimonti.ordenars.domain.model.Gasto
import com.calvimonti.ordenars.domain.model.diceElComercio
import com.calvimonti.ordenars.domain.usecase.EdicionDeGasto
import com.calvimonti.ordenars.ui.components.BotonPrincipal
import com.calvimonti.ordenars.ui.components.ElegirCategoriaScreen
import com.calvimonti.ordenars.ui.components.EncabezadoPantalla
import com.calvimonti.ordenars.ui.components.Etiqueta
import com.calvimonti.ordenars.ui.components.IconoDeGasto
import com.calvimonti.ordenars.ui.components.Iconos
import com.calvimonti.ordenars.ui.components.SelectorCategoria
import com.calvimonti.ordenars.ui.components.SelectorTipo
import com.calvimonti.ordenars.ui.components.coloresDeCampo
import com.calvimonti.ordenars.ui.components.coloresDeSwitch
import com.calvimonti.ordenars.ui.components.logoIncluidoDe
import com.calvimonti.ordenars.ui.components.prepararLogo
import com.calvimonti.ordenars.ui.theme.Alerta
import com.calvimonti.ordenars.ui.theme.FondoPrincipal
import com.calvimonti.ordenars.ui.theme.TextoPrimario
import com.calvimonti.ordenars.ui.theme.TextoSecundario
import kotlinx.coroutines.launch

/**
 * Todo lo que se puede cambiar de un gasto. [nombreActual] vacío es que no se sabe
 * el comercio; [comercioEsSuscripcion] es cómo se guardan los próximos gastos de él.
 */
@Composable
internal fun EditarGastoScreen(
    gasto: Gasto,
    nombreActual: String,
    logoActual: ByteArray?,
    categorias: List<Categoria>,
    usosPorCategoria: Map<String, Int>,
    comercioEsSuscripcion: Boolean?,
    onGuardar: (EdicionDeGasto) -> Unit,
    onEliminar: () -> Unit,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contexto = LocalContext.current
    val alcance = rememberCoroutineScope()
    // Saveable: Android puede cerrar la pantalla mientras se elige la imagen.
    var nombre by rememberSaveable { mutableStateOf(nombreActual) }
    var logo by rememberSaveable { mutableStateOf(logoActual) }
    var falloElLogo by rememberSaveable { mutableStateOf(false) }
    var categoriaElegida by rememberSaveable { mutableStateOf(gasto.categoria) }
    var suscripcion by rememberSaveable { mutableStateOf(gasto.suscripcion) }
    // Arranca apagado si este gasto es una excepción a lo que se marcó para el comercio.
    val eraParaTodos = gasto.suscripcion == (comercioEsSuscripcion ?: false)
    var paraTodos by rememberSaveable { mutableStateOf(eraParaTodos) }
    var confirmarBorrado by rememberSaveable { mutableStateOf(false) }

    var eligiendoCategoria by rememberSaveable { mutableStateOf(false) }
    val desplazamiento = rememberScrollState()

    // El selector del sistema entrega solo la imagen elegida: no pide permiso para ver la galería.
    val selector = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            alcance.launch {
                val preparado = prepararLogo(contexto, uri)
                falloElLogo = preparado == null
                if (preparado != null) logo = preparado
            }
        }
    }

    val hayComercio = nombre.isNotBlank()
    val cambioElLogo = !logo.contentEquals(logoActual)
    val edicion = EdicionDeGasto(
        comercio = EdicionDeGasto.NombreYLogo(nombre, logo).takeIf {
            hayComercio && (nombre.trim() != nombreActual || cambioElLogo)
        },
        categoria = categoriaElegida.takeIf { it != gasto.categoria },
        tipo = EdicionDeGasto.Tipo(suscripcion, todosLosDelComercio = hayComercio && paraTodos).takeIf {
            suscripcion != gasto.suscripcion || (hayComercio && paraTodos && !eraParaTodos)
        }
    )

    if (eligiendoCategoria) {
        ElegirCategoriaScreen(
            categorias = categorias,
            seleccionada = categoriaElegida,
            onElegir = {
                categoriaElegida = it
                eligiendoCategoria = false
            },
            onVolver = { eligiendoCategoria = false },
            modifier = modifier
        )
        return
    }

    Scaffold(
        modifier = modifier,
        containerColor = FondoPrincipal,
        topBar = { EncabezadoPantalla("Editar gasto", onVolver, icono = Iconos.Cerrar) },
        bottomBar = {
            BotonPrincipal(
                texto = "Guardar cambios",
                onClick = { onGuardar(edicion) },
                // Sin nombre no hay a qué ponerle el logo, ni se puede borrar el que ya tenía.
                habilitado = hayComercio || (nombreActual.isEmpty() && !cambioElLogo),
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
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            Etiqueta("Comercio", Modifier.padding(bottom = 8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // El incluido cambia mientras se escribe el nombre.
                IconoDeGasto(
                    logo = logo,
                    incluido = logoIncluidoDe(gasto.copy(categoria = categoriaElegida), Comercio("", nombre)),
                    categoria = categorias.find { it.nombre == categoriaElegida },
                    tamano = 56.dp
                )
                TextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Nombre del comercio") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(14.dp),
                    colors = coloresDeCampo()
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(
                    onClick = {
                        selector.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    contentPadding = PaddingValues(end = 12.dp) // alineado con el resto de la pantalla
                ) {
                    Text(if (logo == null) "Elegir logo" else "Cambiar logo", color = TextoPrimario)
                }
                if (logo != null) {
                    TextButton(onClick = { logo = null }) { Text("Quitar logo", color = Alerta) }
                }
            }
            if (falloElLogo) Aclaracion("No se pudo leer esa imagen")
            Aclaracion(
                if (gasto.diceElComercio) {
                    "El nombre y el logo se usan en todos sus consumos."
                } else {
                    "Este consumo no dice en qué comercio fue: el nombre queda solo en él."
                }
            )

            Spacer(Modifier.height(20.dp))
            SelectorCategoria(
                categorias = categorias,
                seleccionada = categoriaElegida,
                usos = usosPorCategoria,
                onSeleccionar = { categoriaElegida = it },
                onVerTodas = { eligiendoCategoria = true }
            )
            if (hayComercio) {
                Spacer(Modifier.height(8.dp))
                Aclaracion("Si la cambiás, vale también para los próximos.")
            }

            Spacer(Modifier.height(20.dp))
            SelectorTipo(suscripcion = suscripcion, onElegir = { suscripcion = it })
            if (hayComercio) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(value = paraTodos, role = Role.Switch, onValueChange = { paraTodos = it })
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Marcar todos los de ${nombre.trim()}",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = TextoPrimario
                        )
                        Aclaracion("Los que ya tenés y los próximos")
                    }
                    Switch(checked = paraTodos, onCheckedChange = null, colors = coloresDeSwitch())
                }
            }

            Spacer(Modifier.height(12.dp))
            TextButton(onClick = { confirmarBorrado = true }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("Eliminar gasto", color = Alerta)
            }
        }
    }

    if (confirmarBorrado) {
        AlertDialog(
            onDismissRequest = { confirmarBorrado = false },
            title = { Text("¿Eliminar este gasto?") },
            text = {
                Text(
                    "Se borra de forma permanente. Si estaba contando para un " +
                        "presupuesto, ese total se recalcula."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmarBorrado = false
                    onEliminar()
                }) {
                    Text("Eliminar", color = Alerta)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarBorrado = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun Aclaracion(texto: String) {
    Text(texto, style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
}

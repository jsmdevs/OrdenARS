package com.calvimonti.ordenars.ui.screens.agregar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.calvimonti.ordenars.domain.model.EFECTIVO
import com.calvimonti.ordenars.domain.model.MediosDePago
import com.calvimonti.ordenars.domain.model.OTROS_MEDIOS
import com.calvimonti.ordenars.ui.components.EncabezadoPantalla
import com.calvimonti.ordenars.ui.components.Etiqueta
import com.calvimonti.ordenars.ui.components.Iconos
import com.calvimonti.ordenars.ui.components.LogoBilletera
import com.calvimonti.ordenars.ui.theme.FondoCard
import com.calvimonti.ordenars.ui.theme.FondoPrincipal
import com.calvimonti.ordenars.ui.theme.TextoPrimario

@Composable
internal fun MedioDePagoScreen(
    medios: MediosDePago,
    elegido: String,
    onElegir: (String) -> Unit,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        containerColor = FondoPrincipal,
        topBar = { EncabezadoPantalla("Medio de pago", onVolver) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 24.dp)
        ) {
            grupo("Los que más usás", medios.frecuentes, elegido, onElegir)
            grupo("Otros medios", medios.otros, elegido, onElegir)
            item { FilaMedio("", elegido.isEmpty(), onClick = { onElegir("") }) }
            grupo("Más billeteras", medios.billeteras, elegido, onElegir)
        }
    }
}

private fun LazyListScope.grupo(titulo: String, medios: List<String>, elegido: String, onElegir: (String) -> Unit) {
    if (medios.isEmpty()) return
    item { Etiqueta(titulo, Modifier.padding(top = 18.dp, bottom = 2.dp).semantics { heading() }) }
    items(medios) { medio -> FilaMedio(medio, medio == elegido, onClick = { onElegir(medio) }) }
}

/** [nombre] vacío es la opción de no indicar ninguno. */
@Composable
private fun FilaMedio(nombre: String, elegido: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clip(RoundedCornerShape(8.dp))
            .selectable(selected = elegido, role = Role.RadioButton, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (nombre.isEmpty() || nombre in OTROS_MEDIOS) {
            Box(
                Modifier.size(36.dp).clip(RoundedCornerShape(9.dp)).background(FondoCard),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (nombre) {
                        "" -> Iconos.Cerrar
                        EFECTIVO -> Iconos.Efectivo
                        else -> Iconos.Tarjeta
                    },
                    contentDescription = null,
                    tint = TextoPrimario,
                    modifier = Modifier.size(20.dp)
                )
            }
        } else {
            LogoBilletera(nombre, 36.dp)
        }
        Text(
            nombre.ifEmpty { "Sin especificar" },
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = TextoPrimario,
            modifier = Modifier.weight(1f)
        )
        if (elegido) Icon(Iconos.Elegido, contentDescription = null, tint = TextoPrimario, modifier = Modifier.size(22.dp))
    }
}

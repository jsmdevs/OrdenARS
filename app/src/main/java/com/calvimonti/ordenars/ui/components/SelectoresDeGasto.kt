package com.calvimonti.ordenars.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calvimonti.ordenars.domain.model.Categoria
import com.calvimonti.ordenars.ui.theme.FondoCard
import com.calvimonti.ordenars.ui.theme.Primario
import com.calvimonti.ordenars.ui.theme.SobrePrimario
import com.calvimonti.ordenars.ui.theme.TextoPrimario

/** Las categorías en una grilla, de la que se elige una. */
@Composable
fun SelectorCategoria(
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

val NOMBRES_DE_TIPOS = listOf(false to "Compra única", true to "Suscripción")

@Composable
fun SelectorTipo(suscripcion: Boolean, onElegir: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Etiqueta("Tipo de consumo")
        Segmentos(
            NOMBRES_DE_TIPOS,
            suscripcion,
            onElegir,
            icono = { esSuscripcion -> Iconos.Suscripcion.takeIf { esSuscripcion } }
        )
    }
}

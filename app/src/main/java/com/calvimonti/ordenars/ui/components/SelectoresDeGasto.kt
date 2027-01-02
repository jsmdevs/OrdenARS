package com.calvimonti.ordenars.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calvimonti.ordenars.domain.model.Categoria
import com.calvimonti.ordenars.domain.model.agruparCategorias
import com.calvimonti.ordenars.domain.model.categoriasFrecuentes
import com.calvimonti.ordenars.ui.theme.FondoCard
import com.calvimonti.ordenars.ui.theme.FondoPrincipal
import com.calvimonti.ordenars.ui.theme.Primario
import com.calvimonti.ordenars.ui.theme.SobrePrimario
import com.calvimonti.ordenars.ui.theme.TextoPrimario
import com.calvimonti.ordenars.ui.theme.TextoSecundario

/** Las categorías que más usa y la elegida; el resto está en "Ver todas". */
@Composable
fun SelectorCategoria(
    categorias: List<Categoria>,
    usos: Map<String, Int>,
    seleccionada: String?,
    onSeleccionar: (String) -> Unit,
    onVerTodas: () -> Unit
) {
    Column(modifier = Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Etiqueta("Categoría", Modifier.padding(bottom = 4.dp))
        val frecuentes = categoriasFrecuentes(categorias, usos, seleccionada)
        (frecuentes + null).chunked(POR_FILA).forEach { fila ->
            FilaDeItems(fila) { categoria, modifier ->
                if (categoria == null) {
                    ItemVerTodas(onVerTodas, modifier)
                } else {
                    ItemCategoria(categoria, categoria.nombre == seleccionada, { onSeleccionar(categoria.nombre) }, modifier)
                }
            }
        }
    }
}

/** Todas las categorías por grupos, con un buscador arriba. */
@Composable
fun ListaDeCategorias(
    categorias: List<Categoria>,
    seleccionada: String?,
    onSeleccionar: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var busqueda by rememberSaveable { mutableStateOf("") }
    val grupos = remember(categorias, busqueda) { agruparCategorias(categorias, busqueda) }
    Column(modifier) {
        TextField(
            value = busqueda,
            onValueChange = { busqueda = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            placeholder = { Text("Buscar categoría") },
            leadingIcon = { Icon(Iconos.Buscar, contentDescription = null, tint = TextoSecundario) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = coloresDeCampo()
        )
        LazyColumn(
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().selectableGroup()
        ) {
            if (grupos.isEmpty()) {
                item {
                    Text(
                        "No hay ninguna con ese nombre. Podés crearla en Configuración, Categorías.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextoSecundario,
                        modifier = Modifier.padding(top = 20.dp)
                    )
                }
            }
            grupos.forEach { grupo ->
                item { Etiqueta(grupo.titulo, Modifier.padding(top = 14.dp).semantics { heading() }) }
                items(grupo.categorias.chunked(POR_FILA)) { fila ->
                    FilaDeItems(fila) { categoria, modifier ->
                        ItemCategoria(categoria, categoria.nombre == seleccionada, { onSeleccionar(categoria.nombre) }, modifier)
                    }
                }
            }
        }
    }
}

/** [ListaDeCategorias] en una pantalla propia, que se abre desde un formulario. */
@Composable
internal fun ElegirCategoriaScreen(
    categorias: List<Categoria>,
    seleccionada: String?,
    onElegir: (String) -> Unit,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onVolver)
    Scaffold(
        modifier = modifier,
        containerColor = FondoPrincipal,
        topBar = { EncabezadoPantalla("Elegir categoría", onVolver, icono = Iconos.Cerrar) }
    ) { padding ->
        ListaDeCategorias(
            categorias,
            seleccionada,
            onElegir,
            Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding()
        )
    }
}

private const val POR_FILA = 3

@Composable
private fun <T> FilaDeItems(items: List<T>, item: @Composable (T, Modifier) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { item(it, Modifier.weight(1f).fillMaxHeight()) }
        repeat(POR_FILA - items.size) { Spacer(modifier = Modifier.weight(1f)) }
    }
}

@Composable
private fun ItemVerTodas(onClick: () -> Unit, modifier: Modifier = Modifier) {
    ContenidoDeItem(
        "Ver todas",
        TextoPrimario,
        modifier.clip(RoundedCornerShape(16.dp)).background(FondoCard).clickable(role = Role.Button, onClick = onClick)
    ) {
        Icon(Iconos.Siguiente, contentDescription = null, tint = TextoPrimario, modifier = Modifier.size(22.dp))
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
    ContenidoDeItem(
        categoria.nombre,
        color,
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (seleccionada) Primario else FondoCard)
            .selectable(selected = seleccionada, role = Role.RadioButton, onClick = onClick)
    ) {
        IconoCategoria(categoria.icono, tamano = 22.dp, color = color)
    }
}

@Composable
private fun ContenidoDeItem(texto: String, color: Color, modifier: Modifier, icono: @Composable () -> Unit) {
    Column(
        modifier = modifier.heightIn(min = 84.dp).padding(horizontal = 4.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
    ) {
        icono()
        Text(
            text = texto,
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

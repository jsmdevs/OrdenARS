package com.calvimonti.ordenars.ui.screens.configuracion

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.calvimonti.ordenars.ui.components.OrdenARSCard
import com.calvimonti.ordenars.ui.theme.BorderSutil

/** Solo en debug: para ver la app con varios meses de consumos. */
internal fun LazyListScope.seccionEjemplos(mensajes: SnackbarHostState) {
    item { SeccionEjemplos(mensajes) }
}

@Composable
internal fun SeccionEjemplos(mensajes: SnackbarHostState, viewModel: EjemplosViewModel = hiltViewModel()) {
    val mensaje by viewModel.mensaje.collectAsStateWithLifecycle()
    LaunchedEffect(mensaje) {
        mensaje?.let {
            mensajes.showSnackbar(it)
            viewModel.ackMensaje()
        }
    }
    Column {
        TituloSeccion("Consumos de ejemplo · solo versión de prueba")
        OrdenARSCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                FilaNavegable(
                    icono = Icons.Filled.Science,
                    titulo = "Cargar consumos de ejemplo",
                    subtitulo = "$CANTIDAD_DE_EJEMPLOS, repartidos en 6 meses",
                    onClick = viewModel::cargar
                )
                HorizontalDivider(color = BorderSutil, thickness = 1.dp)
                FilaNavegable(
                    icono = Icons.Filled.DeleteOutline,
                    titulo = "Borrar consumos de ejemplo",
                    subtitulo = "Tus consumos reales no se tocan",
                    onClick = viewModel::borrar
                )
            }
        }
    }
}

package com.calvimonti.ordenars.ui.screens.configuracion

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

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
        FilaNavegable(
            "Cargar consumos de ejemplo",
            onClick = viewModel::cargar,
            subtitulo = "$CANTIDAD_DE_EJEMPLOS, repartidos en 6 meses"
        )
        FilaNavegable(
            "Borrar consumos de ejemplo",
            onClick = viewModel::borrar,
            subtitulo = "Tus consumos reales no se tocan"
        )
    }
}

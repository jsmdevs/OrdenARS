package com.calvimonti.ordenars.ui.screens.configuracion

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.calvimonti.ordenars.data.FechaSimulada
import com.calvimonti.ordenars.data.Reloj
import com.calvimonti.ordenars.ui.components.DialogoDeFecha
import com.calvimonti.ordenars.ui.components.fechaLarga
import java.time.LocalDate

/** Solo en debug: para ver la app con varios meses de consumos y en cualquier fecha. */
internal fun LazyListScope.seccionEjemplos(mensajes: SnackbarHostState) {
    item { SeccionEjemplos(mensajes) }
}

@Composable
internal fun SeccionEjemplos(mensajes: SnackbarHostState, viewModel: EjemplosViewModel = hiltViewModel()) {
    val contexto = LocalContext.current
    val mensaje by viewModel.mensaje.collectAsStateWithLifecycle()
    var eligiendoFecha by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(mensaje) {
        mensaje?.let {
            mensajes.showSnackbar(it)
            viewModel.ackMensaje()
        }
    }
    Column {
        TituloSeccion("Para probar · solo versión de prueba")
        val simulada = FechaSimulada.dia
        FilaNavegable(
            "Simular otra fecha",
            onClick = { eligiendoFecha = true },
            subtitulo = if (simulada == null) "La app usa la fecha del teléfono" else "Hoy es ${fechaLarga(simulada)}"
        )
        if (simulada != null) {
            FilaNavegable("Volver a la fecha del teléfono", onClick = { contexto.cambiarDeDia(null) })
        }
        FilaNavegable(
            "Cargar consumos de ejemplo",
            onClick = viewModel::cargar,
            subtitulo = "Seis meses con suscripciones, hasta el ${fechaLarga(Reloj.hoy())}"
        )
        FilaNavegable(
            "Borrar consumos de ejemplo",
            onClick = viewModel::borrar,
            subtitulo = "Tus consumos reales no se tocan"
        )
    }
    if (eligiendoFecha) {
        DialogoDeFecha(Reloj.hoy(), onElegir = { contexto.cambiarDeDia(it) }, onCerrar = { eligiendoFecha = false })
    }
}

/** Abre la app de nuevo: los view models leen la fecha una sola vez, al crearse. */
private fun Context.cambiarDeDia(dia: LocalDate?) {
    FechaSimulada.elegir(this, dia)
    val inicio = packageManager.getLaunchIntentForPackage(packageName)?.component ?: return
    startActivity(Intent.makeRestartActivityTask(inicio))
}

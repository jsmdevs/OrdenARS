package com.calvimonti.ordenars.data

import android.content.Context

internal fun milisegundosActuales(): Long = System.currentTimeMillis()

/** Simular otra fecha es solo para debug. */
@Suppress("UNUSED_PARAMETER")
internal fun cargarFechaSimulada(contexto: Context) = Unit

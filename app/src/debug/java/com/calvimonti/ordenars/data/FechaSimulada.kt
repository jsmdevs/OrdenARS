package com.calvimonti.ordenars.data

import android.content.Context
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** Solo en debug: el día que la app toma como hoy, o null para usar el del teléfono. La hora es siempre la real. */
internal object FechaSimulada {
    private const val ARCHIVO = "fecha_simulada"
    private const val CLAVE = "dia"

    @Volatile
    var dia: LocalDate? = null
        private set

    fun cargar(contexto: Context) {
        dia = preferencias(contexto).getString(CLAVE, null)?.let(LocalDate::parse)
    }

    fun elegir(contexto: Context, nuevo: LocalDate?) {
        preferencias(contexto).edit().putString(CLAVE, nuevo?.toString()).commit()
        dia = nuevo
    }

    private fun preferencias(contexto: Context) = contexto.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
}

internal fun milisegundosActuales(): Long =
    FechaSimulada.dia?.atTime(LocalTime.now())?.atZone(ZoneId.systemDefault())?.toInstant()?.toEpochMilli()
        ?: System.currentTimeMillis()

internal fun cargarFechaSimulada(contexto: Context) = FechaSimulada.cargar(contexto)

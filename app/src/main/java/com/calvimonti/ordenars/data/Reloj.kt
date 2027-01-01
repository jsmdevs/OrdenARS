package com.calvimonti.ordenars.data

import java.time.LocalDate
import java.time.ZoneId
import java.time.Instant
import java.util.Calendar

/** Qué hora es para la app. Siempre la del teléfono, salvo en debug, donde se puede simular otro día. */
object Reloj {
    fun ahora(): Long = milisegundosActuales()
    fun hoy(): LocalDate = Instant.ofEpochMilli(ahora()).atZone(ZoneId.systemDefault()).toLocalDate()
    fun calendario(): Calendar = Calendar.getInstance().apply { timeInMillis = ahora() }
}

package com.calvimonti.ordenars.domain.model

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Un intento de cobro de una suscripción que la billetera rechazó. No es un gasto: nunca suma. */
data class PagoRechazado(
    val id: Long = 0,
    val descripcion: String,
    /** null si el aviso no lo decía. */
    val monto: Double?,
    val moneda: Moneda,
    val fecha: Long,
    val nombreBilletera: String,
    val textoOriginal: String = ""
) {
    fun dia(zona: ZoneId = ZoneId.systemDefault()): LocalDate =
        Instant.ofEpochMilli(fecha).atZone(zona).toLocalDate()
}

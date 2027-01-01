package com.calvimonti.ordenars.domain.model

data class Gasto(
    val id: Long = 0,
    val monto: Double,
    val descripcion: String,
    val categoria: String,
    val fecha: Long,
    val origen: OrigenGasto,
    val nombreBilletera: String = "",
    val textoOriginal: String = "",
    val moneda: Moneda = Moneda.ARS,
    /** El nombre que puso el usuario cuando el gasto no decía el comercio. */
    val comercio: String = "",
    /** false es una compra única. */
    val suscripcion: Boolean = false
)

enum class OrigenGasto {
    MANUAL,
    NOTIFICACION
}

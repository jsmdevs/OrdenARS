package com.calvimonti.ordenars.domain.model

/** Descripción de un pago cuyo aviso no dice en qué comercio fue. */
const val SIN_COMERCIO = "Sin comercio"

/**
 * El nombre y el logo que el usuario le puso a un comercio o destinatario. No es
 * data class porque compararía el logo por referencia.
 */
class Comercio(
    val clave: String, // ver claveDeConsumo()
    val nombre: String,
    val logo: ByteArray? = null
)

/**
 * False si no hay nada que identifique el comercio: el aviso no lo decía, o es un
 * gasto manual sin descripción (que lleva el nombre de su categoría). El nombre
 * que le ponga el usuario vale solo para ese gasto.
 */
val Gasto.diceElComercio: Boolean
    get() = descripcion != SIN_COMERCIO && !(descripcion == categoria && textoOriginal.isBlank())

/** Con qué se reconoce el comercio de este gasto, o null si no se sabe cuál es. */
val Gasto.textoDelComercio: String?
    get() = comercio.ifBlank { null } ?: descripcion.takeIf { diceElComercio }

fun Map<String, Comercio>.de(gasto: Gasto): Comercio? = gasto.textoDelComercio?.let { this[claveDeConsumo(it)] }

/** El nombre que eligió el usuario o, si no eligió ninguno, el del aviso sin códigos. */
fun Map<String, Comercio>.nombreDe(gasto: Gasto): String = de(gasto)?.nombre
    ?: gasto.comercio.ifBlank { null }
    ?: if (gasto.origen == OrigenGasto.NOTIFICACION) nombreLegible(gasto.descripcion) else gasto.descripcion

// DolarApp pasó a llamarse ARQ: los gastos y las copias anteriores traen el nombre viejo.
fun nombreActualDeBilletera(nombre: String): String = if (nombre == "DolarApp") "ARQ" else nombre

package com.calvimonti.ordenars.service

import com.calvimonti.ordenars.data.Reloj
import com.calvimonti.ordenars.domain.model.normalizarNombre

/**
 * Solo en debug: las notificaciones publicadas con
 * `adb shell cmd notification post` llegan con el paquete de la shell.
 * Tratarlas como una billetera más permite que los tests E2E simulen un
 * pago real de punta a punta. El build de release usa un mapa vacío.
 */
internal val BILLETERAS_DE_PRUEBA = mapOf(
    PAQUETE_SHELL to "Simulador (adb)"
)

private const val PAQUETE_SHELL = "com.android.shell"

/**
 * Solo en debug: con la etiqueta "AstroPay-1", un aviso de la shell se procesa
 * como si fuera de AstroPay. El número permite mandar varios sin que Android los
 * tome por el mismo aviso. Devuelve null si no es un aviso simulado o la etiqueta
 * no nombra una billetera.
 */
internal fun paqueteSimulado(paquete: String, etiqueta: String?): String? {
    if (paquete != PAQUETE_SHELL || etiqueta == null) return null
    val buscada = etiqueta.substringBeforeLast('-').aClave()
    return OrdenARSNotificationListener.BILLETERAS_CONOCIDAS.entries
        .find { (_, nombre) -> nombre.aClave() == buscada }?.key
}

/** Un aviso simulado entra en la fecha simulada; uno real conserva la suya. */
internal fun fechaDeAviso(paquete: String, publicado: Long): Long =
    if (paquete == PAQUETE_SHELL) Reloj.ahora() else publicado

private fun String.aClave() = normalizarNombre(this).replace(" ", "")

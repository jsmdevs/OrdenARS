package com.calvimonti.ordenars.domain.model

import com.calvimonti.ordenars.data.Reloj
import java.util.Calendar

enum class Periodo { TODOS, ESTA_SEMANA, ESTE_MES, ULTIMOS_3_MESES }

/** Los filtros del historial. Se combinan entre sí; null es "todos". */
data class FiltrosHistorial(
    val periodo: Periodo = Periodo.TODOS,
    val suscripcion: Boolean? = null,
    val categoria: String? = null
) {
    fun aplicar(gastos: List<Gasto>, ahora: Long = Reloj.ahora()): List<Gasto> {
        val desde = periodo.desde(ahora)
        return gastos.filter {
            it.fecha >= desde &&
                (suscripcion == null || it.suscripcion == suscripcion) &&
                (categoria == null || it.categoria == categoria)
        }
    }
}

private fun Periodo.desde(ahora: Long): Long {
    if (this == Periodo.TODOS) return Long.MIN_VALUE
    return Calendar.getInstance().apply {
        timeInMillis = ahora
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        when (this@desde) {
            Periodo.ESTA_SEMANA -> add(Calendar.DAY_OF_YEAR, -7)
            Periodo.ESTE_MES -> set(Calendar.DAY_OF_MONTH, 1)
            else -> add(Calendar.MONTH, -3)
        }
    }.timeInMillis
}

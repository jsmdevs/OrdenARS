package com.calvimonti.ordenars.domain.usecase

import com.calvimonti.ordenars.data.repository.ComercioRepository
import com.calvimonti.ordenars.data.repository.GastoRepository
import com.calvimonti.ordenars.data.repository.SuscripcionRepository
import com.calvimonti.ordenars.domain.model.Gasto
import com.calvimonti.ordenars.domain.model.claveDeConsumo
import com.calvimonti.ordenars.domain.model.textoDelComercio
import com.calvimonti.ordenars.ui.components.claveDeServicio
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/**
 * Marca un gasto como suscripción o compra única. Con `todos`, también los
 * demás del mismo comercio, y los próximos se guardan igual.
 */
class MarcarSuscripcionUseCase @Inject constructor(
    private val gastoRepository: GastoRepository,
    private val suscripcionRepository: SuscripcionRepository,
    private val comercioRepository: ComercioRepository
) {
    suspend operator fun invoke(gasto: Gasto, suscripcion: Boolean, todos: Boolean) {
        val comercio = gasto.textoDelComercio
        val cambian = if (todos && comercio != null) {
            val comercios = comercioRepository.obtenerTodos().first()
            fun servicioDe(texto: String) = claveDeServicio(claveDeConsumo(texto), comercios)
            val servicio = servicioDe(comercio)
            val delServicio = gastoRepository.obtenerTodos().first()
                .filter { otro -> otro.textoDelComercio?.let(::servicioDe) == servicio }
            // Una por cada forma en que las billeteras lo escribieron.
            (delServicio.mapNotNull { it.textoDelComercio } + comercio).distinctBy(::claveDeConsumo)
                .forEach { suscripcionRepository.recordar(it, suscripcion) }
            delServicio
        } else {
            listOf(gasto)
        }
        cambian.filter { it.suscripcion != suscripcion }
            .forEach { gastoRepository.insertar(it.copy(suscripcion = suscripcion)) } // mismo id: reemplaza
    }
}

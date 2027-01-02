package com.calvimonti.ordenars.domain.usecase

import com.calvimonti.ordenars.data.repository.ComercioRepository
import com.calvimonti.ordenars.data.repository.GastoRepository
import com.calvimonti.ordenars.data.repository.SuscripcionRepository
import com.calvimonti.ordenars.domain.model.PagoRechazado
import com.calvimonti.ordenars.domain.model.claveDeConsumo
import com.calvimonti.ordenars.domain.model.textoDelComercio
import com.calvimonti.ordenars.ui.components.claveDeServicio
import javax.inject.Inject
import kotlin.math.abs
import kotlinx.coroutines.flow.first

// Las billeteras actualizan un aviso que ya mandaron: no es otro intento.
private const val MISMO_AVISO = 60_000L

/** Guarda un pago rechazado solo si es de una suscripción. El resto se ignora: no se gastó nada. */
class RegistrarRechazoUseCase @Inject constructor(
    private val gastoRepository: GastoRepository,
    private val suscripcionRepository: SuscripcionRepository,
    private val comercioRepository: ComercioRepository
) {
    suspend operator fun invoke(rechazo: PagoRechazado) {
        if (!esDeUnaSuscripcion(rechazo.descripcion)) return
        val repetido = suscripcionRepository.obtenerRechazos().first().any {
            it.copy(id = rechazo.id, fecha = rechazo.fecha) == rechazo && abs(it.fecha - rechazo.fecha) < MISMO_AVISO
        }
        if (!repetido) suscripcionRepository.guardarRechazo(rechazo)
    }

    private suspend fun esDeUnaSuscripcion(descripcion: String): Boolean {
        if (suscripcionRepository.esSuscripcion(descripcion)) return true
        val comercios = comercioRepository.obtenerTodos().first()
        fun servicioDe(texto: String) = claveDeServicio(claveDeConsumo(texto), comercios)
        val servicio = servicioDe(descripcion)
        return gastoRepository.obtenerTodos().first()
            .any { it.suscripcion && it.textoDelComercio?.let(::servicioDe) == servicio }
    }
}

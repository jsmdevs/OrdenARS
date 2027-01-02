package com.calvimonti.ordenars.domain.usecase

import com.calvimonti.ordenars.data.Reloj
import com.calvimonti.ordenars.data.repository.ComercioRepository
import com.calvimonti.ordenars.data.repository.GastoRepository
import com.calvimonti.ordenars.data.repository.SuscripcionRepository
import com.calvimonti.ordenars.domain.model.PosibleSuscripcion
import com.calvimonti.ordenars.domain.model.posiblesSuscripciones
import com.calvimonti.ordenars.ui.components.esTransferencia
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class ObtenerPosiblesSuscripcionesUseCase @Inject constructor(
    private val gastoRepository: GastoRepository,
    private val suscripcionRepository: SuscripcionRepository,
    private val comercioRepository: ComercioRepository
) {
    /** Sin las transferencias: mandarle plata a alguien todos los meses no es una suscripción. */
    operator fun invoke(): Flow<List<PosibleSuscripcion>> = combine(
        gastoRepository.obtenerTodos(),
        suscripcionRepository.obtenerTodas(),
        comercioRepository.obtenerTodos()
    ) { gastos, elegidas, comercios ->
        posiblesSuscripciones(gastos, elegidas, Reloj.hoy(), comercios = comercios).filterNot { it.ultimo.esTransferencia }
    }
}

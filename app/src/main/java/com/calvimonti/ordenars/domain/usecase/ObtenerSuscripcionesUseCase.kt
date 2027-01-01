package com.calvimonti.ordenars.domain.usecase

import com.calvimonti.ordenars.data.Reloj
import com.calvimonti.ordenars.data.repository.GastoRepository
import com.calvimonti.ordenars.data.repository.SuscripcionRepository
import com.calvimonti.ordenars.domain.model.Suscripcion
import com.calvimonti.ordenars.domain.model.suscripcionesDe
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class ObtenerSuscripcionesUseCase @Inject constructor(
    private val gastoRepository: GastoRepository,
    private val suscripcionRepository: SuscripcionRepository
) {
    operator fun invoke(): Flow<List<Suscripcion>> = combine(
        gastoRepository.obtenerTodos(),
        suscripcionRepository.obtenerAjustes()
    ) { gastos, ajustes -> suscripcionesDe(gastos, ajustes, Reloj.hoy()) }
}

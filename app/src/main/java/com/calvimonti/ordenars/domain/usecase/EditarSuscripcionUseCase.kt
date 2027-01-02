package com.calvimonti.ordenars.domain.usecase

import com.calvimonti.ordenars.data.Reloj
import com.calvimonti.ordenars.data.repository.SuscripcionRepository
import com.calvimonti.ordenars.domain.model.AjusteSuscripcion
import com.calvimonti.ordenars.domain.model.EstadoSuscripcion
import com.calvimonti.ordenars.domain.model.Frecuencia
import com.calvimonti.ordenars.domain.model.Suscripcion
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.first

class EditarSuscripcionUseCase @Inject constructor(
    private val suscripcionRepository: SuscripcionRepository
) {
    /** [precio] es null si no se tocó. */
    suspend fun guardar(
        suscripcion: Suscripcion,
        inicio: LocalDate,
        frecuencia: Frecuencia,
        precio: Suscripcion.Precio? = null,
        ahora: Long = Reloj.ahora()
    ) {
        var ajuste = actual(suscripcion).copy(frecuencia = frecuencia)
        // Sin cambios no se fija: así sigue al primer pago si después se carga uno anterior.
        if (inicio != suscripcion.inicio) {
            ajuste = ajuste.copy(
                inicio = inicio,
                // Si había vuelto a pagarla, la fecha elegida reemplaza a la de la vuelta.
                terminada = ajuste.terminada.takeIf { suscripcion.estado == EstadoSuscripcion.TERMINADA }
            )
        }
        if (precio != null) {
            ajuste = ajuste.copy(precio = AjusteSuscripcion.PrecioElegido(precio.moneda, precio.monto, fijado = ahora))
        }
        suscripcionRepository.guardarAjuste(ajuste)
    }

    /** Ya no la tiene. Los pagos no se tocan, y si se vuelve a cobrar se reactiva sola. */
    suspend fun terminar(suscripcion: Suscripcion, ahora: Long = Reloj.ahora()) =
        suscripcionRepository.guardarAjuste(actual(suscripcion).copy(terminada = ahora))

    suspend fun reactivar(suscripcion: Suscripcion) =
        suscripcionRepository.guardarAjuste(actual(suscripcion).copy(terminada = null))

    private suspend fun actual(suscripcion: Suscripcion): AjusteSuscripcion =
        suscripcionRepository.obtenerAjustes().first()[suscripcion.clave] ?: AjusteSuscripcion(suscripcion.clave)
}

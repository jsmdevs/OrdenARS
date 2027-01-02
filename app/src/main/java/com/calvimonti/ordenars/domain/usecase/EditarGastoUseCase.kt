package com.calvimonti.ordenars.domain.usecase

import com.calvimonti.ordenars.data.Transaccion
import com.calvimonti.ordenars.data.repository.GastoRepository
import com.calvimonti.ordenars.domain.model.Gasto
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** Lo que cambió en la pantalla de edición. null es "no lo tocó". */
class EdicionDeGasto(
    val comercio: NombreYLogo? = null,
    val categoria: String? = null,
    val tipo: Tipo? = null
) {
    class NombreYLogo(val nombre: String, val logo: ByteArray?)
    data class Tipo(val suscripcion: Boolean, val todosLosDelComercio: Boolean)
}

/** Guarda junto todo lo que se cambió de un gasto. */
class EditarGastoUseCase @Inject constructor(
    private val gastoRepository: GastoRepository,
    private val editarComercioUseCase: EditarComercioUseCase,
    private val cambiarCategoriaUseCase: CambiarCategoriaUseCase,
    private val marcarSuscripcionUseCase: MarcarSuscripcionUseCase,
    private val transaccion: Transaccion
) {
    suspend operator fun invoke(gasto: Gasto, edicion: EdicionDeGasto) = transaccion.ejecutar {
        // El comercio va primero: la categoría y el tipo se recuerdan con el nombre nuevo.
        edicion.comercio?.let { editarComercioUseCase(gasto, it.nombre, it.logo) }
        edicion.categoria?.let { categoria -> actual(gasto)?.let { cambiarCategoriaUseCase(it, categoria) } }
        edicion.tipo?.let { tipo ->
            actual(gasto)?.let { marcarSuscripcionUseCase(it, tipo.suscripcion, tipo.todosLosDelComercio) }
        }
    }

    private suspend fun actual(gasto: Gasto): Gasto? = gastoRepository.obtenerPorId(gasto.id).first()
}

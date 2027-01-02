package com.calvimonti.ordenars.domain.usecase

import com.calvimonti.ordenars.data.repository.ComercioRepository
import com.calvimonti.ordenars.data.repository.GastoRepository
import com.calvimonti.ordenars.domain.model.Comercio
import com.calvimonti.ordenars.domain.model.Gasto
import com.calvimonti.ordenars.domain.model.claveDeConsumo
import com.calvimonti.ordenars.domain.model.diceElComercio
import com.calvimonti.ordenars.domain.model.textoDelComercio
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/**
 * Le pone nombre y logo al comercio de un gasto, y con eso a todos los gastos del
 * mismo comercio. Si el gasto no dice el comercio, el nombre queda solo en él.
 */
class EditarComercioUseCase @Inject constructor(
    private val gastoRepository: GastoRepository,
    private val comercioRepository: ComercioRepository
) {
    suspend operator fun invoke(gasto: Gasto, nombre: String, logo: ByteArray?) {
        val limpio = nombre.trim()
        if (limpio.isEmpty()) return
        if (gasto.diceElComercio) {
            comercioRepository.guardar(Comercio(claveDeConsumo(gasto.descripcion), limpio, logo))
            return
        }
        val clave = claveDeConsumo(limpio)
        // Puede ser un comercio que ya tiene logo: no elegir ninguno acá no es quitárselo.
        val esOtro = gasto.textoDelComercio?.let(::claveDeConsumo) != clave
        val existente = comercioRepository.obtenerTodos().first()[clave].takeIf { esOtro }
        comercioRepository.guardar(Comercio(clave, existente?.nombre ?: limpio, logo ?: existente?.logo))
        gastoRepository.insertar(gasto.copy(comercio = limpio)) // mismo id: reemplaza
    }
}

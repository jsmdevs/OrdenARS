package com.calvimonti.ordenars.domain.usecase

import com.calvimonti.ordenars.data.repository.CategoriaRecordadaRepository
import com.calvimonti.ordenars.data.repository.GastoRepository
import com.calvimonti.ordenars.domain.model.Gasto
import javax.inject.Inject

/**
 * Cambia la categoría de un gasto ya guardado y recuerda la elección para los
 * próximos gastos del mismo comercio o destinatario.
 */
class CambiarCategoriaUseCase @Inject constructor(
    private val gastoRepository: GastoRepository,
    private val categoriaRecordadaRepository: CategoriaRecordadaRepository,
    private val verificarAlertaPresupuestoUseCase: VerificarAlertaPresupuestoUseCase
) {
    suspend operator fun invoke(gasto: Gasto, categoria: String) {
        // Un gasto manual sin descripción lleva el nombre de su categoría: no
        // identifica ningún comercio.
        if (gasto.descripcion != gasto.categoria) categoriaRecordadaRepository.recordar(gasto.descripcion, categoria)
        if (categoria == gasto.categoria) return
        gastoRepository.insertar(gasto.copy(categoria = categoria)) // mismo id: reemplaza
        // El total cambió en las dos: una puede rearmar su alerta y la otra dispararla.
        verificarAlertaPresupuestoUseCase(gasto.categoria)
        verificarAlertaPresupuestoUseCase(categoria)
    }
}

package com.calvimonti.ordenars.domain.usecase

import com.calvimonti.ordenars.data.repository.CategoriaRecordadaRepository
import com.calvimonti.ordenars.data.repository.CategoriaRepository
import com.calvimonti.ordenars.domain.model.Categoria
import javax.inject.Inject

val CATEGORIA_TRANSFERENCIAS = Categoria("Transferencias", "💸", "#BA68C8", emptyList())

/**
 * La categoría que el usuario eligió antes para ese destinatario o, si no eligió
 * ninguna, "Transferencias". Esa categoría se crea acá la primera vez que hace
 * falta, así también la tienen los que ya usaban la app.
 */
class CategorizarTransferenciaUseCase @Inject constructor(
    private val categoriaRepository: CategoriaRepository,
    private val categoriaRecordadaRepository: CategoriaRecordadaRepository
) {
    suspend operator fun invoke(destinatario: String): String {
        categoriaRecordadaRepository.obtener(destinatario)?.let { return it }
        categoriaRepository.crearSiFalta(CATEGORIA_TRANSFERENCIAS)
        return CATEGORIA_TRANSFERENCIAS.nombre
    }
}

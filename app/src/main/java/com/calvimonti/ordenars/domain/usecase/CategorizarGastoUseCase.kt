package com.calvimonti.ordenars.domain.usecase

import com.calvimonti.ordenars.data.repository.CategoriaRecordadaRepository
import com.calvimonti.ordenars.data.repository.CategoriaRepository
import com.calvimonti.ordenars.domain.model.CATEGORIA_SIN_CLASIFICAR
import com.calvimonti.ordenars.ui.components.categoriaConocidaDe
import java.text.Normalizer
import javax.inject.Inject
import kotlinx.coroutines.flow.first

// Palabras clave de hasta este largo tienen que aparecer como palabra
// completa: "Dia" (el súper) como substring matchea "Radio", "Claudia",
// "Diario"... Las largas siguen siendo substring para no perder
// descriptores de tarjeta pegados ("STEAMPOWERED.COM", "RAPPI*RESTO").
private const val LARGO_MAXIMO_PALABRA_COMPLETA = 3

/**
 * Si el usuario ya eligió a mano una categoría para ese comercio, usa esa. Si no, la de la
 * palabra clave que aparezca primero en la descripción (sin importar mayúsculas ni tildes):
 * "PEDIDOSYA*HELADERIA" es un delivery. Después prueba con los comercios que la app conoce,
 * y si no es ninguno queda en "Sin categoría".
 */
class CategorizarGastoUseCase @Inject constructor(
    private val categoriaRepository: CategoriaRepository,
    private val categoriaRecordadaRepository: CategoriaRecordadaRepository
) {
    suspend operator fun invoke(descripcion: String): String {
        categoriaRecordadaRepository.obtener(descripcion)?.let { return it }
        val texto = descripcion.sinTildes()
        val categorias = categoriaRepository.obtenerTodas().first()
        val porPalabraClave = categorias
            .mapNotNull { categoria ->
                categoria.palabrasClave.mapNotNull { posicion(texto, it.sinTildes()) }.minOrNull()?.let { categoria.nombre to it }
            }
            .minByOrNull { (_, posicion) -> posicion }?.first
        return porPalabraClave
            ?: categoriaConocidaDe(descripcion)?.takeIf { conocida -> categorias.any { it.nombre == conocida } }
            ?: CATEGORIA_SIN_CLASIFICAR
    }

    private fun posicion(texto: String, palabraClave: String): Int? {
        if (palabraClave.isBlank()) return null
        if (palabraClave.length > LARGO_MAXIMO_PALABRA_COMPLETA) return texto.indexOf(palabraClave).takeIf { it >= 0 }
        return Regex("""(?<![\p{L}\d])${Regex.escape(palabraClave)}(?![\p{L}\d])""").find(texto)?.range?.first
    }
}

private val TILDES = Regex("""\p{Mn}+""")

private fun String.sinTildes(): String = Normalizer.normalize(this, Normalizer.Form.NFD).replace(TILDES, "").lowercase()

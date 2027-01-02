package com.calvimonti.ordenars.data.repository

import com.calvimonti.ordenars.data.local.dao.CategoriaDao
import com.calvimonti.ordenars.data.local.entity.CategoriaEntity
import com.calvimonti.ordenars.domain.model.Categoria
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

@Singleton
class CategoriaRepository @Inject constructor(
    private val categoriaDao: CategoriaDao
) {

    fun obtenerTodas(): Flow<List<Categoria>> =
        categoriaDao.obtenerTodas().map { categorias -> categorias.map { it.aDominio() } }

    suspend fun obtenerPorNombre(nombre: String): Categoria? =
        categoriaDao.obtenerPorNombre(nombre)?.aDominio()

    suspend fun sembrarPorDefectoSiVacio() {
        if (categoriaDao.obtenerTodas().first().isEmpty()) {
            categoriaDao.insertarTodas(CATEGORIAS_DE_FABRICA)
        }
    }

    /** false si ya existe una categoría con ese nombre (es la PK). */
    suspend fun crear(categoria: Categoria): Boolean {
        if (categoriaDao.obtenerPorNombre(categoria.nombre) != null) return false
        categoriaDao.insertar(categoria.aEntidad())
        return true
    }

    suspend fun crearSiFalta(categoria: Categoria) {
        categoriaDao.insertarTodas(listOf(categoria.aEntidad())) // ignora las que ya existen
    }

    /** Crea la categoría o reemplaza la que tenga el mismo nombre. */
    suspend fun guardar(categoria: Categoria) {
        crearSiFalta(categoria)
        actualizar(categoria)
    }

    suspend fun actualizar(categoria: Categoria) {
        categoriaDao.actualizar(categoria.aEntidad())
    }

    suspend fun eliminar(nombre: String) {
        categoriaDao.eliminar(nombre)
    }
}

private fun Categoria.aEntidad(): CategoriaEntity = CategoriaEntity(
    nombre = nombre,
    icono = icono,
    color = color,
    palabrasClave = palabrasAJson(palabrasClave)
)

private fun CategoriaEntity.aDominio(): Categoria = Categoria(
    nombre = nombre,
    icono = icono,
    color = color,
    palabrasClave = jsonAPalabras(palabrasClave)
)

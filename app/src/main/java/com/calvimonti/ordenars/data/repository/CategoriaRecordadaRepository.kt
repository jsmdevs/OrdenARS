package com.calvimonti.ordenars.data.repository

import com.calvimonti.ordenars.data.local.dao.CategoriaRecordadaDao
import com.calvimonti.ordenars.data.local.entity.CategoriaRecordadaEntity
import com.calvimonti.ordenars.domain.model.claveDeConsumo
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoriaRecordadaRepository @Inject constructor(
    private val dao: CategoriaRecordadaDao
) {
    suspend fun recordar(descripcion: String, categoria: String) =
        dao.guardar(CategoriaRecordadaEntity(claveDeConsumo(descripcion), categoria))

    suspend fun obtener(descripcion: String): String? = dao.obtener(claveDeConsumo(descripcion))

    suspend fun obtenerTodas(): Map<String, String> = dao.obtenerTodas().associate { it.clave to it.categoria }

    suspend fun eliminarPorCategoria(categoria: String) = dao.eliminarPorCategoria(categoria)
}

package com.calvimonti.ordenars.data.repository

import com.calvimonti.ordenars.data.local.dao.ComercioDao
import com.calvimonti.ordenars.data.local.entity.ComercioEntity
import com.calvimonti.ordenars.domain.model.Comercio
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class ComercioRepository @Inject constructor(
    private val dao: ComercioDao
) {
    suspend fun guardar(comercio: Comercio) =
        dao.guardar(ComercioEntity(comercio.clave, comercio.nombre, comercio.logo))

    /** Por clave, para buscarlos con [com.calvimonti.ordenars.domain.model.de]. */
    fun obtenerTodos(): Flow<Map<String, Comercio>> =
        dao.obtenerTodos().map { lista -> lista.associate { it.clave to Comercio(it.clave, it.nombre, it.logo) } }
}

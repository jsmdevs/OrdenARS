package com.calvimonti.ordenars.data.repository

import com.calvimonti.ordenars.data.local.dao.SuscripcionDao
import com.calvimonti.ordenars.data.local.entity.SuscripcionEntity
import com.calvimonti.ordenars.domain.model.claveDeConsumo
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** Los comercios que el usuario marcó como suscripción, para reconocer sus próximos gastos. */
@Singleton
class SuscripcionRepository @Inject constructor(
    private val dao: SuscripcionDao
) {
    suspend fun recordar(descripcion: String) = dao.guardar(SuscripcionEntity(claveDeConsumo(descripcion)))

    suspend fun olvidar(descripcion: String) = dao.eliminar(claveDeConsumo(descripcion))

    suspend fun esSuscripcion(descripcion: String): Boolean =
        claveDeConsumo(descripcion) in obtenerTodas().first()

    /** Las claves, ver [claveDeConsumo]. */
    fun obtenerTodas(): Flow<Set<String>> = dao.obtenerTodas().map { it.toSet() }
}

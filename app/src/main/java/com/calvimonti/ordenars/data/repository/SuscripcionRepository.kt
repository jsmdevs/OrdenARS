package com.calvimonti.ordenars.data.repository

import com.calvimonti.ordenars.data.local.dao.SuscripcionDao
import com.calvimonti.ordenars.data.local.entity.AjusteSuscripcionEntity
import com.calvimonti.ordenars.data.local.entity.SuscripcionEntity
import com.calvimonti.ordenars.domain.model.AjusteSuscripcion
import com.calvimonti.ordenars.domain.model.Frecuencia
import com.calvimonti.ordenars.domain.model.claveDeConsumo
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** Los comercios que el usuario marcó como suscripción, para reconocer sus próximos gastos, y lo que corrigió de cada una. */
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

    suspend fun guardarAjuste(ajuste: AjusteSuscripcion) = dao.guardarAjuste(
        AjusteSuscripcionEntity(ajuste.clave, ajuste.inicio?.toEpochDay(), ajuste.frecuencia.name, ajuste.terminada)
    )

    suspend fun olvidarAjuste(clave: String) = dao.eliminarAjuste(clave)

    /** Por clave, ver [claveDeConsumo]. */
    fun obtenerAjustes(): Flow<Map<String, AjusteSuscripcion>> = dao.obtenerAjustes().map { ajustes ->
        ajustes.associate {
            it.clave to AjusteSuscripcion(
                clave = it.clave,
                inicio = it.inicio?.let(LocalDate::ofEpochDay),
                frecuencia = Frecuencia.valueOf(it.frecuencia),
                terminada = it.terminada
            )
        }
    }
}

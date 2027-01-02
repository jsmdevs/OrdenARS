package com.calvimonti.ordenars.data.repository

import com.calvimonti.ordenars.data.local.dao.SuscripcionDao
import com.calvimonti.ordenars.data.local.entity.AjusteSuscripcionEntity
import com.calvimonti.ordenars.data.local.entity.PagoRechazadoEntity
import com.calvimonti.ordenars.data.local.entity.SuscripcionEntity
import com.calvimonti.ordenars.domain.model.AjusteSuscripcion
import com.calvimonti.ordenars.domain.model.AjusteSuscripcion.PrecioElegido
import com.calvimonti.ordenars.domain.model.Frecuencia
import com.calvimonti.ordenars.domain.model.Moneda
import com.calvimonti.ordenars.domain.model.PagoRechazado
import com.calvimonti.ordenars.domain.model.claveDeConsumo
import java.time.LocalDate
import com.calvimonti.ordenars.ui.components.claveDeServicio
import com.calvimonti.ordenars.ui.components.sueleSerSuscripcion
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** Qué comercios son una suscripción, para reconocer sus próximos gastos, y lo que el usuario corrigió de cada una. */
@Singleton
class SuscripcionRepository @Inject constructor(
    private val dao: SuscripcionDao
) {
    suspend fun recordar(descripcion: String, esSuscripcion: Boolean = true) =
        dao.guardar(SuscripcionEntity(claveDeConsumo(descripcion), esSuscripcion))

    /** Vuelve a lo que la app supone para ese comercio. */
    suspend fun olvidar(descripcion: String) = dao.eliminar(claveDeConsumo(descripcion))

    suspend fun esSuscripcion(descripcion: String, esTransferencia: Boolean = false): Boolean =
        obtenerTodas().first().esSuscripcion(descripcion, esTransferencia)

    /** Lo que eligió el usuario, por clave (ver [claveDeConsumo]): true es suscripción y false, compra única. */
    fun obtenerTodas(): Flow<Map<String, Boolean>> =
        dao.obtenerTodas().map { elegidas -> elegidas.associate { it.clave to it.esSuscripcion } }

    suspend fun guardarAjuste(ajuste: AjusteSuscripcion) = dao.guardarAjuste(
        AjusteSuscripcionEntity(ajuste.clave, ajuste.inicio?.toEpochDay(), ajuste.frecuencia.name, ajuste.terminada,
            ajuste.precio?.moneda?.name, ajuste.precio?.monto, ajuste.precio?.fijado)
    )

    suspend fun olvidarAjuste(clave: String) = dao.eliminarAjuste(clave)

    /** Por clave, ver [claveDeConsumo]. */
    fun obtenerAjustes(): Flow<Map<String, AjusteSuscripcion>> = dao.obtenerAjustes().map { ajustes ->
        ajustes.associate {
            it.clave to AjusteSuscripcion(
                clave = it.clave,
                inicio = it.inicio?.let(LocalDate::ofEpochDay),
                frecuencia = Frecuencia.valueOf(it.frecuencia),
                terminada = it.terminada,
                precio = it.monedaDelPrecio?.let { moneda ->
                    PrecioElegido(Moneda.valueOf(moneda), it.precio, it.precioFijado ?: 0)
                }
            )
        }
    }

    suspend fun guardarRechazo(rechazo: PagoRechazado) = dao.guardarRechazo(
        PagoRechazadoEntity(
            descripcion = rechazo.descripcion,
            monto = rechazo.monto,
            moneda = rechazo.moneda.name,
            fecha = rechazo.fecha,
            nombreBilletera = rechazo.nombreBilletera,
            textoOriginal = rechazo.textoOriginal
        )
    )

    suspend fun eliminarRechazo(rechazo: PagoRechazado) = dao.eliminarRechazo(rechazo.id)

    suspend fun eliminarRechazos() = dao.eliminarRechazos()

    /** Del más nuevo al más viejo. */
    fun obtenerRechazos(): Flow<List<PagoRechazado>> = dao.obtenerRechazos().map { rechazos ->
        rechazos.map {
            PagoRechazado(
                it.id, it.descripcion, it.monto, Moneda.valueOf(it.moneda), it.fecha, it.nombreBilletera, it.textoOriginal
            )
        }
    }
}

/**
 * Gana lo que eligió el usuario. Si no eligió nada, los servicios conocidos son una
 * suscripción, salvo en una transferencia: el destinatario puede ser una persona.
 */
fun Map<String, Boolean>.esSuscripcion(descripcion: String, esTransferencia: Boolean = false): Boolean =
    this[claveDeConsumo(descripcion)] ?: (!esTransferencia && (delMismoServicio(descripcion) ?: sueleSerSuscripcion(descripcion)))

/** Lo que eligió para el mismo servicio, si otra billetera escribió distinto el comercio. */
private fun Map<String, Boolean>.delMismoServicio(descripcion: String): Boolean? {
    val servicio = claveDeServicio(claveDeConsumo(descripcion))
    return entries.firstOrNull { claveDeServicio(it.key) == servicio }?.value
}

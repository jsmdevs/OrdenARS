package com.calvimonti.ordenars.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.calvimonti.ordenars.data.local.entity.AjusteSuscripcionEntity
import com.calvimonti.ordenars.data.local.entity.PagoRechazadoEntity
import com.calvimonti.ordenars.data.local.entity.SuscripcionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SuscripcionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(suscripcion: SuscripcionEntity)

    @Query("DELETE FROM suscripciones WHERE clave = :clave")
    suspend fun eliminar(clave: String)

    @Query("SELECT * FROM suscripciones")
    fun obtenerTodas(): Flow<List<SuscripcionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarAjuste(ajuste: AjusteSuscripcionEntity)

    @Query("DELETE FROM ajustes_suscripciones WHERE clave = :clave")
    suspend fun eliminarAjuste(clave: String)

    @Query("SELECT * FROM ajustes_suscripciones")
    fun obtenerAjustes(): Flow<List<AjusteSuscripcionEntity>>

    @Insert
    suspend fun guardarRechazo(rechazo: PagoRechazadoEntity)

    @Query("DELETE FROM pagos_rechazados WHERE id = :id")
    suspend fun eliminarRechazo(id: Long)

    @Query("DELETE FROM pagos_rechazados")
    suspend fun eliminarRechazos()

    @Query("SELECT * FROM pagos_rechazados ORDER BY fecha DESC")
    fun obtenerRechazos(): Flow<List<PagoRechazadoEntity>>
}

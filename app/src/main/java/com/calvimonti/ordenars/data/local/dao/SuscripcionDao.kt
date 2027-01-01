package com.calvimonti.ordenars.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.calvimonti.ordenars.data.local.entity.SuscripcionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SuscripcionDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun guardar(suscripcion: SuscripcionEntity)

    @Query("DELETE FROM suscripciones WHERE clave = :clave")
    suspend fun eliminar(clave: String)

    @Query("SELECT clave FROM suscripciones")
    fun obtenerTodas(): Flow<List<String>>
}

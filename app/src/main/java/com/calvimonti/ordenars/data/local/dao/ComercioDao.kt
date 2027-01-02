package com.calvimonti.ordenars.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.calvimonti.ordenars.data.local.entity.ComercioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ComercioDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(comercio: ComercioEntity)

    @Query("SELECT * FROM comercios")
    fun obtenerTodos(): Flow<List<ComercioEntity>>
}

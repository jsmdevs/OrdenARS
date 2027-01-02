package com.calvimonti.ordenars.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.calvimonti.ordenars.data.local.entity.CategoriaRecordadaEntity

@Dao
interface CategoriaRecordadaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(recordada: CategoriaRecordadaEntity)

    @Query("SELECT categoria FROM categorias_recordadas WHERE clave = :clave")
    suspend fun obtener(clave: String): String?

    @Query("SELECT * FROM categorias_recordadas")
    suspend fun obtenerTodas(): List<CategoriaRecordadaEntity>

    @Query("DELETE FROM categorias_recordadas WHERE categoria = :categoria")
    suspend fun eliminarPorCategoria(categoria: String)
}

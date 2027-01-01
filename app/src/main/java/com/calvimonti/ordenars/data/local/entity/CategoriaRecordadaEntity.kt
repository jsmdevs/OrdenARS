package com.calvimonti.ordenars.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** La categoría que el usuario eligió a mano para un comercio o un destinatario. */
@Entity(tableName = "categorias_recordadas")
data class CategoriaRecordadaEntity(
    @PrimaryKey val clave: String, // ver claveDeConsumo()
    val categoria: String
)

package com.calvimonti.ordenars.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Lo que el usuario eligió para los próximos gastos de un comercio o destinatario. */
@Entity(tableName = "suscripciones")
data class SuscripcionEntity(
    @PrimaryKey val clave: String, // ver claveDeConsumo()
    /** false es "compra única": sin guardarlo, Netflix se volvería a marcar solo. */
    @ColumnInfo(defaultValue = "1") val esSuscripcion: Boolean = true
)

package com.calvimonti.ordenars.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Lo que el usuario corrigió de una suscripción. Sin fila valen los datos de los pagos. */
@Entity(tableName = "ajustes_suscripciones")
data class AjusteSuscripcionEntity(
    @PrimaryKey val clave: String, // ver claveDeConsumo()
    val inicio: Long?, // LocalDate.toEpochDay()
    val frecuencia: String,
    val terminada: Long? // epoch ms
)

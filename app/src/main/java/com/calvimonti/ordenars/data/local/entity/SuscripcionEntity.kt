package com.calvimonti.ordenars.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Un comercio o destinatario cuyos próximos gastos se guardan como suscripción. */
@Entity(tableName = "suscripciones")
data class SuscripcionEntity(
    @PrimaryKey val clave: String // ver claveDeConsumo()
)

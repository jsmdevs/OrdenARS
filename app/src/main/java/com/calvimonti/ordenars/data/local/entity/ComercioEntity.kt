package com.calvimonti.ordenars.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** El nombre y el logo que el usuario le puso a un comercio o destinatario. */
@Entity(tableName = "comercios")
class ComercioEntity(
    @PrimaryKey val clave: String, // ver claveDeConsumo()
    val nombre: String,
    val logo: ByteArray? // imagen chica, ver prepararLogo()
)

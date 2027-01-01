package com.calvimonti.ordenars.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "gastos",
    indices = [Index("categoria"), Index("fecha")]
)
data class GastoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val monto: Double,
    val descripcion: String,
    val categoria: String,
    val fecha: Long, // timestamp en milisegundos
    val origen: String, // "MANUAL" o "NOTIFICACION"
    val nombreBilletera: String = "", // "Personal Pay", "Naranja X", etc.
    val textoOriginal: String = "", // texto crudo de la notificación
    // "ARS", "USD" o "EUR". El default deja en pesos los gastos de la versión 1.
    @ColumnInfo(defaultValue = "ARS") val moneda: String = "ARS",
    @ColumnInfo(defaultValue = "") val comercio: String = "", // ver Gasto.comercio
    @ColumnInfo(defaultValue = "0") val suscripcion: Boolean = false
)

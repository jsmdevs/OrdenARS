package com.calvimonti.ordenars.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Va aparte de los gastos para que ningún total lo sume. */
@Entity(tableName = "pagos_rechazados")
data class PagoRechazadoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val descripcion: String,
    val monto: Double?,
    val moneda: String,
    val fecha: Long,
    val nombreBilletera: String,
    val textoOriginal: String
)

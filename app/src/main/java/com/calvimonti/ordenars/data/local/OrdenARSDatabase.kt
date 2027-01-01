package com.calvimonti.ordenars.data.local

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import com.calvimonti.ordenars.data.local.dao.CategoriaDao
import com.calvimonti.ordenars.data.local.dao.CategoriaRecordadaDao
import com.calvimonti.ordenars.data.local.dao.ComercioDao
import com.calvimonti.ordenars.data.local.dao.GastoDao
import com.calvimonti.ordenars.data.local.dao.PresupuestoDao
import com.calvimonti.ordenars.data.local.entity.CategoriaEntity
import com.calvimonti.ordenars.data.local.entity.CategoriaRecordadaEntity
import com.calvimonti.ordenars.data.local.entity.ComercioEntity
import com.calvimonti.ordenars.data.local.entity.GastoEntity
import com.calvimonti.ordenars.data.local.entity.PresupuestoEntity

@Database(
    entities = [
        GastoEntity::class, CategoriaEntity::class, PresupuestoEntity::class, CategoriaRecordadaEntity::class,
        ComercioEntity::class
    ],
    version = 2,
    exportSchema = true,
    autoMigrations = [
        AutoMigration(from = 1, to = 2) // agrega gastos.moneda, gastos.comercio, categorias_recordadas y comercios
    ]
)
abstract class OrdenARSDatabase : RoomDatabase() {

    abstract fun gastoDao(): GastoDao
    abstract fun categoriaDao(): CategoriaDao
    abstract fun presupuestoDao(): PresupuestoDao
    abstract fun categoriaRecordadaDao(): CategoriaRecordadaDao
    abstract fun comercioDao(): ComercioDao

    companion object {
        const val NOMBRE_BASE_DATOS = "ordenars.db"
    }
}

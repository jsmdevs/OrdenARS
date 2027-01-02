package com.calvimonti.ordenars.data.local

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.AutoMigrationSpec
import androidx.sqlite.db.SupportSQLiteDatabase
import com.calvimonti.ordenars.data.local.dao.CategoriaDao
import com.calvimonti.ordenars.data.local.dao.CategoriaRecordadaDao
import com.calvimonti.ordenars.data.local.dao.ComercioDao
import com.calvimonti.ordenars.data.local.dao.GastoDao
import com.calvimonti.ordenars.data.local.dao.PresupuestoDao
import com.calvimonti.ordenars.data.local.dao.SuscripcionDao
import com.calvimonti.ordenars.data.local.entity.AjusteSuscripcionEntity
import com.calvimonti.ordenars.data.local.entity.CategoriaEntity
import com.calvimonti.ordenars.data.local.entity.CategoriaRecordadaEntity
import com.calvimonti.ordenars.data.local.entity.ComercioEntity
import com.calvimonti.ordenars.data.local.entity.GastoEntity
import com.calvimonti.ordenars.data.local.entity.PagoRechazadoEntity
import com.calvimonti.ordenars.data.local.entity.PresupuestoEntity
import com.calvimonti.ordenars.data.local.entity.SuscripcionEntity
import com.calvimonti.ordenars.data.repository.CATEGORIA_PRODUCTIVIDAD

@Database(
    entities = [
        GastoEntity::class, CategoriaEntity::class, PresupuestoEntity::class, CategoriaRecordadaEntity::class,
        ComercioEntity::class, SuscripcionEntity::class, AjusteSuscripcionEntity::class, PagoRechazadoEntity::class
    ],
    version = 6,
    exportSchema = true,
    autoMigrations = [
        AutoMigration(from = 1, to = 2), // agrega gastos.moneda, gastos.comercio, categorias_recordadas y comercios
        AutoMigration(from = 2, to = 3, spec = AgregarProductividad::class), // agrega gastos.suscripcion y suscripciones
        AutoMigration(from = 3, to = 4), // agrega ajustes_suscripciones
        AutoMigration(from = 4, to = 5), // agrega suscripciones.esSuscripcion
        AutoMigration(from = 5, to = 6) // agrega pagos_rechazados y el precio en ajustes_suscripciones
    ]
)
abstract class OrdenARSDatabase : RoomDatabase() {

    abstract fun gastoDao(): GastoDao
    abstract fun categoriaDao(): CategoriaDao
    abstract fun presupuestoDao(): PresupuestoDao
    abstract fun categoriaRecordadaDao(): CategoriaRecordadaDao
    abstract fun comercioDao(): ComercioDao
    abstract fun suscripcionDao(): SuscripcionDao

    companion object {
        const val NOMBRE_BASE_DATOS = "ordenars.db"
    }
}

/**
 * Suma la categoría Productividad a las bases que ya tienen categorías; a una
 * vacía se la da la siembra inicial. Pasa una sola vez: si después se borra, no vuelve.
 */
class AgregarProductividad : AutoMigrationSpec {
    override fun onPostMigrate(db: SupportSQLiteDatabase) {
        val categoria = CATEGORIA_PRODUCTIVIDAD
        db.execSQL(
            "INSERT OR IGNORE INTO categorias (nombre, icono, color, palabrasClave) " +
                "SELECT ?, ?, ?, ? WHERE EXISTS (SELECT 1 FROM categorias)",
            arrayOf(categoria.nombre, categoria.icono, categoria.color, categoria.palabrasClave)
        )
    }
}

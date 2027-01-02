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
import com.calvimonti.ordenars.data.repository.CATEGORIAS_CON_PALABRAS_MOVIDAS
import com.calvimonti.ordenars.data.repository.CATEGORIAS_DE_FABRICA
import com.calvimonti.ordenars.data.repository.CATEGORIA_PRODUCTIVIDAD
import com.calvimonti.ordenars.data.repository.jsonAPalabras
import com.calvimonti.ordenars.data.repository.palabrasAJson
import com.calvimonti.ordenars.data.repository.sinPalabrasMovidas

@Database(
    entities = [
        GastoEntity::class, CategoriaEntity::class, PresupuestoEntity::class, CategoriaRecordadaEntity::class,
        ComercioEntity::class, SuscripcionEntity::class, AjusteSuscripcionEntity::class, PagoRechazadoEntity::class
    ],
    version = 7,
    exportSchema = true,
    autoMigrations = [
        AutoMigration(from = 1, to = 2), // agrega gastos.moneda, gastos.comercio, categorias_recordadas y comercios
        AutoMigration(from = 2, to = 3, spec = AgregarProductividad::class), // agrega gastos.suscripcion y suscripciones
        AutoMigration(from = 3, to = 4), // agrega ajustes_suscripciones
        AutoMigration(from = 4, to = 5), // agrega suscripciones.esSuscripcion
        AutoMigration(from = 5, to = 6), // agrega pagos_rechazados y el precio en ajustes_suscripciones
        AutoMigration(from = 6, to = 7, spec = AgregarCategorias::class) // no cambia las tablas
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
    override fun onPostMigrate(db: SupportSQLiteDatabase) = db.agregarSiFalta(CATEGORIA_PRODUCTIVIDAD)
}

/**
 * Suma las categorías nuevas y les pasa las palabras clave que estaban en otra más general.
 * Los gastos guardados, las categorías recordadas y las que ya existían con ese nombre quedan igual.
 */
class AgregarCategorias : AutoMigrationSpec {
    override fun onPostMigrate(db: SupportSQLiteDatabase) {
        CATEGORIAS_DE_FABRICA.forEach { db.agregarSiFalta(it) }
        CATEGORIAS_CON_PALABRAS_MOVIDAS.forEach { nombre ->
            val palabras = db.query("SELECT palabrasClave FROM categorias WHERE nombre = ?", arrayOf<Any?>(nombre))
                .use { if (it.moveToFirst()) jsonAPalabras(it.getString(0)) else null }
            if (palabras != null) {
                db.execSQL(
                    "UPDATE categorias SET palabrasClave = ? WHERE nombre = ?",
                    arrayOf<Any?>(palabrasAJson(sinPalabrasMovidas(nombre, palabras)), nombre)
                )
            }
        }
    }
}

private fun SupportSQLiteDatabase.agregarSiFalta(categoria: CategoriaEntity) = execSQL(
    "INSERT OR IGNORE INTO categorias (nombre, icono, color, palabrasClave) " +
        "SELECT ?, ?, ?, ? WHERE EXISTS (SELECT 1 FROM categorias)",
    arrayOf<Any?>(categoria.nombre, categoria.icono, categoria.color, categoria.palabrasClave)
)

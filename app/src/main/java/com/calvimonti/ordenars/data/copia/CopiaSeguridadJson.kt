package com.calvimonti.ordenars.data.copia

import com.calvimonti.ordenars.domain.model.ArchivoInvalidoException
import com.calvimonti.ordenars.domain.model.Categoria
import com.calvimonti.ordenars.domain.model.CopiaSeguridad
import com.calvimonti.ordenars.domain.model.Gasto
import com.calvimonti.ordenars.domain.model.Moneda
import com.calvimonti.ordenars.domain.model.OrigenGasto
import com.calvimonti.ordenars.domain.model.Presupuesto
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

private const val FORMATO = "ordenars-copia"

// Subirla solo si una app vieja no podría leer bien el archivo nuevo.
private const val VERSION = 1

// Un color mal escrito haría fallar las pantallas que lo dibujan.
private val COLOR_VALIDO = Regex("#(?:[0-9a-fA-F]{6}|[0-9a-fA-F]{8})")

fun escribirCopia(copia: CopiaSeguridad): String = JSONObject()
    .put("formato", FORMATO)
    .put("version", VERSION)
    .put("gastos", copia.gastos.aJson { gasto ->
        JSONObject()
            .put("monto", gasto.monto)
            .put("moneda", gasto.moneda.name)
            .put("descripcion", gasto.descripcion)
            .put("categoria", gasto.categoria)
            .put("fecha", gasto.fecha)
            .put("origen", gasto.origen.name)
            .put("billetera", gasto.nombreBilletera)
            .put("textoOriginal", gasto.textoOriginal)
    })
    .put("categorias", copia.categorias.aJson { categoria ->
        JSONObject()
            .put("nombre", categoria.nombre)
            .put("icono", categoria.icono)
            .put("color", categoria.color)
            .put("palabrasClave", JSONArray(categoria.palabrasClave))
    })
    .put("presupuestos", copia.presupuestos.aJson { presupuesto ->
        JSONObject()
            .put("categoria", presupuesto.categoria)
            .put("montoMaximo", presupuesto.montoMaximo)
            .put("mes", presupuesto.mes)
            .put("anio", presupuesto.anio)
    })
    .put("categoriasRecordadas", JSONObject(copia.categoriasRecordadas))
    .apply {
        copia.configuracion?.let { configuracion ->
            put("configuracion", JSONObject()
                .put("nombrePropio", configuracion.nombrePropio)
                .put("billeterasDeshabilitadas", JSONArray(configuracion.billeterasDeshabilitadas.toList())))
        }
    }
    .toString(2)

/** Lee y valida el archivo entero antes de devolver nada, para no importar a medias. */
fun leerCopia(texto: String): CopiaSeguridad {
    val raiz = try {
        JSONObject(texto)
    } catch (e: JSONException) {
        throw ArchivoInvalidoException("El archivo está dañado o incompleto")
    }
    if (raiz.optString("formato") != FORMATO) {
        throw ArchivoInvalidoException("El archivo no es una copia de OrdenARS")
    }
    if (raiz.optInt("version") > VERSION) {
        throw ArchivoInvalidoException("La copia se hizo con una versión más nueva de la app. Actualizala para importarla")
    }
    return try {
        CopiaSeguridad(
            gastos = raiz.getJSONArray("gastos").objetos().map { it.aGasto() },
            categorias = raiz.getJSONArray("categorias").objetos().map { it.aCategoria() },
            presupuestos = raiz.getJSONArray("presupuestos").objetos().map {
                Presupuesto(it.getString("categoria"), it.getDouble("montoMaximo"), it.getInt("mes"), it.getInt("anio"))
            },
            categoriasRecordadas = raiz.getJSONObject("categoriasRecordadas").let { recordadas ->
                recordadas.keys().asSequence().associateWith { recordadas.getString(it) }
            },
            configuracion = raiz.optJSONObject("configuracion")?.let {
                CopiaSeguridad.Configuracion(
                    nombrePropio = it.getString("nombrePropio"),
                    billeterasDeshabilitadas = it.getJSONArray("billeterasDeshabilitadas").textos().toSet()
                )
            }
        )
    } catch (e: JSONException) {
        throw ArchivoInvalidoException("El archivo está dañado o incompleto")
    } catch (e: IllegalArgumentException) { // moneda, origen o color desconocidos
        throw ArchivoInvalidoException("El archivo está dañado o incompleto")
    }
}

private fun JSONObject.aGasto() = Gasto(
    monto = getDouble("monto"),
    moneda = Moneda.valueOf(getString("moneda")),
    descripcion = getString("descripcion"),
    categoria = getString("categoria"),
    fecha = getLong("fecha"),
    origen = OrigenGasto.valueOf(getString("origen")),
    nombreBilletera = getString("billetera"),
    textoOriginal = getString("textoOriginal")
)

private fun JSONObject.aCategoria(): Categoria {
    val color = getString("color")
    require(COLOR_VALIDO.matches(color))
    return Categoria(getString("nombre"), getString("icono"), color, getJSONArray("palabrasClave").textos())
}

private fun <T> List<T>.aJson(convertir: (T) -> JSONObject): JSONArray =
    JSONArray().also { array -> forEach { array.put(convertir(it)) } }

private fun JSONArray.objetos(): List<JSONObject> = List(length()) { getJSONObject(it) }

private fun JSONArray.textos(): List<String> = List(length()) { getString(it) }

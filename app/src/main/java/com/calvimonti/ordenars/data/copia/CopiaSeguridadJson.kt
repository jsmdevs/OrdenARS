package com.calvimonti.ordenars.data.copia

import com.calvimonti.ordenars.domain.model.AjusteSuscripcion
import com.calvimonti.ordenars.domain.model.ArchivoInvalidoException
import com.calvimonti.ordenars.domain.model.Categoria
import com.calvimonti.ordenars.domain.model.Comercio
import com.calvimonti.ordenars.domain.model.CopiaSeguridad
import com.calvimonti.ordenars.domain.model.Frecuencia
import com.calvimonti.ordenars.domain.model.Gasto
import com.calvimonti.ordenars.domain.model.Moneda
import com.calvimonti.ordenars.domain.model.PagoRechazado
import com.calvimonti.ordenars.domain.model.OrigenGasto
import com.calvimonti.ordenars.domain.model.Presupuesto
import com.calvimonti.ordenars.domain.model.Tema
import com.calvimonti.ordenars.domain.model.VistaConsumos
import com.calvimonti.ordenars.domain.model.nombreActualDeBilletera
import java.time.DateTimeException
import java.time.LocalDate
import java.util.Base64
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

private const val FORMATO = "ordenars-copia"

// Subirla solo si una app vieja no podría leer bien el archivo nuevo.
private const val VERSION = 1

// Un color mal escrito haría fallar las pantallas que lo dibujan.
private val COLOR_VALIDO = Regex("#(?:[0-9a-fA-F]{6}|[0-9a-fA-F]{8})")

// Un logo de la app pesa menos de 50 KB. Uno enorme no entraría en la base.
private const val LOGO_MAXIMO = 300_000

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
            .put("comercio", gasto.comercio)
            .put("suscripcion", gasto.suscripcion)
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
    .put("comercios", copia.comercios.aJson { comercio ->
        JSONObject()
            .put("clave", comercio.clave)
            .put("nombre", comercio.nombre)
            .apply { comercio.logo?.let { put("logo", Base64.getEncoder().encodeToString(it)) } }
    })
    .put("suscripciones", JSONArray(copia.suscripciones.toList()))
    .put("comprasUnicas", JSONArray(copia.comprasUnicas.toList()))
    .put("ajustesDeSuscripciones", copia.ajustesDeSuscripciones.aJson { ajuste ->
        JSONObject()
            .put("clave", ajuste.clave)
            .put("frecuencia", ajuste.frecuencia.name)
            // Con null, put() no agrega la clave.
            .put("inicio", ajuste.inicio?.toString())
            .put("terminada", ajuste.terminada)
            .put("monedaDelPrecio", ajuste.precio?.moneda?.name)
            .put("precio", ajuste.precio?.monto)
            .put("precioFijado", ajuste.precio?.fijado)
    })
    .put("pagosRechazados", copia.rechazos.aJson { rechazo ->
        JSONObject()
            .put("descripcion", rechazo.descripcion)
            .put("monto", rechazo.monto)
            .put("moneda", rechazo.moneda.name)
            .put("fecha", rechazo.fecha)
            .put("billetera", rechazo.nombreBilletera)
            .put("textoOriginal", rechazo.textoOriginal)
    })
    .apply {
        copia.configuracion?.let { configuracion ->
            put("configuracion", JSONObject()
                .put("nombrePropio", configuracion.nombrePropio)
                .put("billeterasDeshabilitadas", JSONArray(configuracion.billeterasDeshabilitadas.toList()))
                // Con null, put() no agrega la clave.
                .put("tema", configuracion.tema?.name)
                .put("vistaConsumos", configuracion.vistaConsumos?.name))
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
        throw ArchivoInvalidoException("El archivo no es una copia de seguridad de Consumos")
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
            // No están en las copias hechas antes de que existieran los logos.
            comercios = raiz.optJSONArray("comercios")?.objetos().orEmpty().map { it.aComercio() },
            suscripciones = raiz.optJSONArray("suscripciones")?.textos().orEmpty().toSet(),
            comprasUnicas = raiz.optJSONArray("comprasUnicas")?.textos().orEmpty().toSet(),
            ajustesDeSuscripciones = raiz.optJSONArray("ajustesDeSuscripciones")?.objetos().orEmpty().map { it.aAjuste() },
            rechazos = raiz.optJSONArray("pagosRechazados")?.objetos().orEmpty().map { it.aRechazo() },
            configuracion = raiz.optJSONObject("configuracion")?.let {
                CopiaSeguridad.Configuracion(
                    nombrePropio = it.getString("nombrePropio"),
                    billeterasDeshabilitadas = it.getJSONArray("billeterasDeshabilitadas").textos().toSet(),
                    // Un valor desconocido no invalida la copia: se conserva lo elegido en este teléfono.
                    tema = Tema.entries.find { tema -> tema.name == it.optString("tema") },
                    vistaConsumos = VistaConsumos.entries.find { vista -> vista.name == it.optString("vistaConsumos") }
                )
            }
        )
    } catch (e: JSONException) {
        throw ArchivoInvalidoException("El archivo está dañado o incompleto")
    } catch (e: DateTimeException) {
        throw ArchivoInvalidoException("El archivo está dañado o incompleto")
    } catch (e: IllegalArgumentException) { // moneda, origen, color, logo o frecuencia inválidos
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
    nombreBilletera = nombreActualDeBilletera(getString("billetera")),
    textoOriginal = getString("textoOriginal"),
    comercio = optString("comercio"),
    suscripcion = optBoolean("suscripcion")
)

private fun JSONObject.aAjuste() = AjusteSuscripcion(
    clave = getString("clave"),
    frecuencia = Frecuencia.valueOf(getString("frecuencia")),
    inicio = if (has("inicio")) LocalDate.parse(getString("inicio")) else null,
    terminada = if (has("terminada")) getLong("terminada") else null,
    precio = if (has("monedaDelPrecio")) {
        AjusteSuscripcion.PrecioElegido(
            moneda = Moneda.valueOf(getString("monedaDelPrecio")),
            monto = if (has("precio")) getDouble("precio") else null,
            fijado = getLong("precioFijado")
        )
    } else {
        null
    }
)

private fun JSONObject.aRechazo() = PagoRechazado(
    descripcion = getString("descripcion"),
    monto = if (has("monto")) getDouble("monto") else null,
    moneda = Moneda.valueOf(getString("moneda")),
    fecha = getLong("fecha"),
    nombreBilletera = nombreActualDeBilletera(getString("billetera")),
    textoOriginal = getString("textoOriginal")
)

private fun JSONObject.aComercio(): Comercio {
    val logo = if (has("logo")) Base64.getDecoder().decode(getString("logo")) else null
    require(logo == null || logo.size <= LOGO_MAXIMO)
    return Comercio(getString("clave"), getString("nombre"), logo)
}

private fun JSONObject.aCategoria(): Categoria {
    val color = getString("color")
    require(COLOR_VALIDO.matches(color))
    return Categoria(getString("nombre"), getString("icono"), color, getJSONArray("palabrasClave").textos())
}

private fun <T> List<T>.aJson(convertir: (T) -> JSONObject): JSONArray =
    JSONArray().also { array -> forEach { array.put(convertir(it)) } }

private fun JSONArray.objetos(): List<JSONObject> = List(length()) { getJSONObject(it) }

private fun JSONArray.textos(): List<String> = List(length()) { getString(it) }

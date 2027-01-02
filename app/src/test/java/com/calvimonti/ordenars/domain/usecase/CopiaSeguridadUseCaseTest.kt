package com.calvimonti.ordenars.domain.usecase

import com.calvimonti.ordenars.data.Transaccion
import com.calvimonti.ordenars.data.copia.escribirCsv
import com.calvimonti.ordenars.data.repository.CategoriaRecordadaRepository
import com.calvimonti.ordenars.data.repository.CategoriaRepository
import com.calvimonti.ordenars.data.repository.ComercioRepository
import com.calvimonti.ordenars.data.repository.GastoRepository
import com.calvimonti.ordenars.data.repository.PreferenciasRepository
import com.calvimonti.ordenars.data.repository.PresupuestoRepository
import com.calvimonti.ordenars.data.repository.SuscripcionRepository
import com.calvimonti.ordenars.domain.model.AjusteSuscripcion
import com.calvimonti.ordenars.domain.model.AjusteSuscripcion.PrecioElegido
import com.calvimonti.ordenars.domain.model.ArchivoInvalidoException
import com.calvimonti.ordenars.domain.model.Categoria
import com.calvimonti.ordenars.domain.model.Comercio
import com.calvimonti.ordenars.domain.model.Frecuencia
import com.calvimonti.ordenars.domain.model.Gasto
import com.calvimonti.ordenars.domain.model.Moneda
import com.calvimonti.ordenars.domain.model.OrigenGasto
import com.calvimonti.ordenars.domain.model.PagoRechazado
import com.calvimonti.ordenars.domain.model.Presupuesto
import com.calvimonti.ordenars.domain.model.SIN_COMERCIO
import com.calvimonti.ordenars.domain.model.Tema
import com.calvimonti.ordenars.domain.model.VistaConsumos
import com.calvimonti.ordenars.domain.usecase.CopiaSeguridadUseCase.Resultado
import com.calvimonti.ordenars.fakes.FakeCategoriaDao
import com.calvimonti.ordenars.fakes.FakeCategoriaRecordadaDao
import com.calvimonti.ordenars.fakes.FakeComercioDao
import com.calvimonti.ordenars.fakes.FakeDataStore
import com.calvimonti.ordenars.fakes.FakeGastoDao
import com.calvimonti.ordenars.fakes.FakePresupuestoDao
import com.calvimonti.ordenars.fakes.FakeSuscripcionDao
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class CopiaSeguridadUseCaseTest {

    private class Telefono {
        val gastos = GastoRepository(FakeGastoDao())
        val categorias = CategoriaRepository(FakeCategoriaDao())
        val presupuestos = PresupuestoRepository(FakePresupuestoDao())
        val recordadas = CategoriaRecordadaRepository(FakeCategoriaRecordadaDao())
        val comercios = ComercioRepository(FakeComercioDao())
        val suscripciones = SuscripcionRepository(FakeSuscripcionDao())
        val preferencias = PreferenciasRepository(FakeDataStore())
        val copia = CopiaSeguridadUseCase(
            gastos, categorias, presupuestos, recordadas, comercios, suscripciones, preferencias, Transaccion { it() }
        )

        suspend fun todosLosGastos() = gastos.obtenerTodos().first().map { it.copy(id = 0) }
    }

    private val fecha = 1_767_280_000_123L
    private val compra = Gasto(
        monto = 10.5, moneda = Moneda.USD, descripcion = "Café, \"El Ñandú\"\n☕", categoria = "Comida", fecha = fecha,
        origen = OrigenGasto.NOTIFICACION, nombreBilletera = "AstroPay", textoOriginal = "Tu compra de 10.50 USD",
        suscripcion = true
    )
    private val manual = Gasto(
        monto = 1500.0, descripcion = "Ana Perez", categoria = "Mascotas", fecha = fecha + 90_000, origen = OrigenGasto.MANUAL
    )

    private suspend fun telefonoConDatos() = Telefono().apply {
        categorias.sembrarPorDefectoSiVacio()
        categorias.actualizar(Categoria("Comida", "🍕", "#FFB347", listOf("pizza")))
        categorias.guardar(Categoria("Mascotas", "🐶", "#112233", listOf("Puppis")))
        listOf(compra, manual).forEach { gastos.insertar(it) }
        presupuestos.guardar(Presupuesto("Comida", 90000.0, 12, 2026))
        recordadas.recordar("Ana Perez", "Mascotas")
        comercios.guardar(Comercio("cafe el nandu", "El Ñandú", LOGO))
        comercios.guardar(Comercio("ana perez", "Ana"))
        suscripciones.recordar("Ana Perez")
        suscripciones.recordar("NETFLIX.COM", esSuscripcion = false)
        AJUSTES.forEach { suscripciones.guardarAjuste(it) }
        RECHAZOS.forEach { suscripciones.guardarRechazo(it) }
        preferencias.setNombrePropio("Martín Gómez")
        preferencias.setBilleteraHabilitada("com.brubank", false)
        preferencias.setTema(Tema.OSCURO)
        preferencias.setVistaConsumos(VistaConsumos.GRAFICO)
    }

    @Test
    fun `una copia recupera todo en otro telefono`() = runTest {
        val viejo = telefonoConDatos()
        val nuevo = Telefono().apply { categorias.sembrarPorDefectoSiVacio() }

        assertEquals(Resultado(importados = 2, repetidos = 0), nuevo.copia.importar(viejo.copia.exportar()))

        assertEquals(viejo.todosLosGastos(), nuevo.todosLosGastos())
        assertEquals(viejo.categorias.obtenerTodas().first(), nuevo.categorias.obtenerTodas().first())
        assertEquals(viejo.presupuestos.obtenerTodos(), nuevo.presupuestos.obtenerTodos())
        assertEquals("Mascotas", nuevo.recordadas.obtener("ANA PEREZ"))
        val comercios = nuevo.comercios.obtenerTodos().first()
        assertEquals("El Ñandú", comercios.getValue("cafe el nandu").nombre)
        assertArrayEquals(LOGO, comercios.getValue("cafe el nandu").logo)
        assertEquals("Ana" to null, comercios.getValue("ana perez").let { it.nombre to it.logo })
        assertTrue(nuevo.suscripciones.esSuscripcion("ANA PEREZ"))
        assertFalse(nuevo.suscripciones.esSuscripcion("NETFLIX.COM"))
        assertEquals(AJUSTES, nuevo.suscripciones.obtenerAjustes().first().values.toList())
        nuevo.copia.importar(viejo.copia.exportar()) // no los repite
        assertEquals(RECHAZOS, nuevo.suscripciones.obtenerRechazos().first().map { it.copy(id = 0) })
        assertEquals("Martín Gómez", nuevo.preferencias.nombrePropio().first())
        assertEquals(setOf("com.brubank"), nuevo.preferencias.billeterasDeshabilitadas().first())
        assertEquals(Tema.OSCURO, nuevo.preferencias.tema().first())
        assertEquals(VistaConsumos.GRAFICO, nuevo.preferencias.vistaConsumos().first())
    }

    @Test
    fun `una copia de antes de las categorias nuevas no trae de vuelta las palabras que se movieron`() = runTest {
        val viejo = Telefono().apply {
            categorias.crear(Categoria("Comida", "🍔", "#FFB347", listOf("Rappi", "Carrefour", "El Ñandú")))
            categorias.crear(Categoria("Salud", "💊", "#FF6B6B", listOf("farmacia")))
        }
        val nuevo = Telefono().apply { categorias.sembrarPorDefectoSiVacio() }
        nuevo.copia.importar(viejo.copia.exportar())
        val comida = nuevo.categorias.obtenerPorNombre("Comida")!!.palabrasClave
        assertTrue("$comida", "El Ñandú" in comida && "Rappi" !in comida && "Carrefour" !in comida)
        assertEquals(listOf("farmacia"), nuevo.categorias.obtenerPorNombre("Salud")!!.palabrasClave)
    }

    @Test
    fun `una copia de antes de los temas no cambia el que esta elegido`() = runTest {
        val copia = telefonoConDatos().copia.exportar()
            .replace(Regex("\"(tema|vistaConsumos)\": \"[A-Z]+\",?\\s*"), "").replace(Regex(",(\\s*\\})"), "$1")
        assertTrue(copia, "OSCURO" !in copia && "GRAFICO" !in copia)
        val telefono = Telefono().apply { preferencias.setTema(Tema.CLARO) }
        telefono.copia.importar(copia)
        assertEquals(Tema.CLARO, telefono.preferencias.tema().first())
        assertEquals(VistaConsumos.LISTA, telefono.preferencias.vistaConsumos().first())
    }

    @Test
    fun `una copia de antes de las suscripciones trae todo como compra unica`() = runTest {
        val copia = telefonoConDatos().copia.exportar()
            .replace(Regex(",?\\s*\"suscripcion\": (true|false)"), "")
            .replace(Regex(",?\\s*\"(suscripciones|comprasUnicas|ajustesDeSuscripciones|pagosRechazados)\": \\[[^]]*]"), "").replace(Regex("\\{\\s*,"), "{")
        assertTrue(copia, "suscripcion" !in copia.lowercase())
        val telefono = Telefono()
        assertEquals(Resultado(importados = 2, repetidos = 0), telefono.copia.importar(copia))
        assertTrue(telefono.todosLosGastos().none { it.suscripcion })
    }

    @Test
    fun `importar dos veces no duplica y respeta la categoria cambiada despues`() = runTest {
        val telefono = telefonoConDatos()
        val archivo = telefono.copia.exportar()
        val guardado = telefono.gastos.obtenerTodos().first().first { it.descripcion == "Ana Perez" }
        telefono.gastos.insertar(guardado.copy(categoria = "Salud"))

        assertEquals(Resultado(importados = 0, repetidos = 2), telefono.copia.importar(archivo))
        assertEquals(listOf("Salud", "Comida"), telefono.todosLosGastos().map { it.categoria })
    }

    @Test
    fun `ponerle nombre a un gasto sin comercio no lo duplica al importar`() = runTest {
        val sinComercio = manual.copy(descripcion = SIN_COMERCIO, origen = OrigenGasto.NOTIFICACION)
        val telefono = Telefono().apply { gastos.insertar(sinComercio) }
        val antes = telefono.copia.exportar()
        val guardado = telefono.gastos.obtenerTodos().first().single()
        telefono.gastos.insertar(guardado.copy(comercio = "Panadería"))

        assertEquals(Resultado(importados = 0, repetidos = 1), telefono.copia.importar(antes))
        val nuevo = Telefono().apply { copia.importar(telefono.copia.exportar()) }
        assertEquals("Panadería", nuevo.todosLosGastos().single().comercio)
    }

    @Test
    fun `lee una copia de antes de los logos y con el nombre viejo de ARQ`() = runTest {
        val viejo = Telefono().apply { gastos.insertar(compra.copy(nombreBilletera = "ARQ")) }
        val copia = viejo.copia.exportar().replace("\"ARQ\"", "\"DolarApp\"")
            .replace(Regex("\"comercios\": \\[],?\\s*"), "").replace(Regex("\"comercio\": \"\",?\\s*"), "")
        assertTrue(copia, "comercio" !in copia && "DolarApp" in copia)
        assertEquals(Resultado(importados = 0, repetidos = 1), viejo.copia.importar(copia))
        assertEquals("ARQ", Telefono().apply { this.copia.importar(copia) }.todosLosGastos().single().nombreBilletera)
    }

    @Test
    fun `dos gastos iguales en el mismo minuto son dos gastos`() = runTest {
        val origen = Telefono().apply { repeat(2) { gastos.insertar(manual) } }
        val destino = Telefono().apply { gastos.insertar(manual) }
        assertEquals(Resultado(importados = 1, repetidos = 1), destino.copia.importar(origen.copia.exportar()))
    }

    @Test
    fun `el CSV no duplica lo que ya vino en la copia, ni al reves`() = runTest {
        val viejo = telefonoConDatos()
        val csv = escribirCsv(viejo.gastos.obtenerTodos().first())
        assertEquals(Resultado(importados = 0, repetidos = 2), viejo.copia.importar(csv))

        val nuevo = Telefono()
        assertEquals(Resultado(importados = 2, repetidos = 0), nuevo.copia.importar(csv))
        assertEquals(listOf(Moneda.ARS, Moneda.USD), nuevo.todosLosGastos().map { it.moneda })
        assertEquals(setOf("Comida", "Mascotas"), nuevo.categorias.obtenerTodas().first().map { it.nombre }.toSet())
        assertEquals(Resultado(importados = 0, repetidos = 2), nuevo.copia.importar(viejo.copia.exportar()))
    }

    @Test
    fun `lee el CSV de la version 1_0 y no toca la configuracion`() = runTest {
        val telefono = Telefono().apply { preferencias.setNombrePropio("Martín Gómez") }
        val csv = "\uFEFFFecha,Monto,Categoria,Descripcion,Origen,Billetera\r\n" +
            "31/12/2026 20:15,1500.5,Comida,Rappi,NOTIFICACION,Mercado Pago\r\n" +
            "31/12/2026 21:00,800.0,Otros,Kiosco,MANUAL,\r\n"
        assertEquals(Resultado(importados = 2, repetidos = 0), telefono.copia.importar(csv))
        val (kiosco, rappi) = telefono.todosLosGastos()
        assertEquals(listOf("", 800.0, OrigenGasto.MANUAL), listOf(kiosco.nombreBilletera, kiosco.monto, kiosco.origen))
        assertEquals(listOf("Mercado Pago", 1500.5, Moneda.ARS), listOf(rappi.nombreBilletera, rappi.monto, rappi.moneda))
        assertEquals("Martín Gómez", telefono.preferencias.nombrePropio().first())
    }

    @Test
    fun `un archivo que no sirve avisa y no importa nada`() = runTest {
        val bueno = telefonoConDatos().copia.exportar()
        val csv = "Fecha,Monto,Moneda,Categoria,Descripcion,Origen,Billetera\n01/01/2027 10:00,5.0,ARS,Otros,a,MANUAL,\n"
        mapOf(
            "" to "dañado",
            "hola" to "dañado",
            "{}" to "no es una copia",
            bueno.take(bueno.length / 2) to "dañado",
            bueno.replace("\"USD\"", "\"XXX\"") to "dañado",
            bueno.replace("#112233", "rojo") to "dañado",
            bueno.replace("AQIDBA==", "no es base64") to "dañado",
            bueno.replace("\"version\": 1", "\"version\": 2") to "más nueva",
            bueno.replace("2026-08-08", "2026-02-31") to "dañado",
            bueno.replace("ANUAL", "DIARIA") to "dañado",
            csv + "basura" to "línea 3",
            csv + "01/01/2027 10:00,NaN,ARS,Otros,a,MANUAL," to "línea 3",
        ).forEach { (archivo, esperado) ->
            val telefono = Telefono()
            try {
                telefono.copia.importar(archivo)
                fail("Importó: $archivo")
            } catch (e: ArchivoInvalidoException) {
                assertTrue("$esperado / ${e.message}", esperado in e.message!!)
            }
            assertEquals(emptyList<Gasto>(), telefono.todosLosGastos())
        }
    }

    private companion object {
        val LOGO = byteArrayOf(1, 2, 3, 4)
        val RECHAZOS = listOf(
            PagoRechazado(descripcion = "NETFLIX", monto = 9000.0, moneda = Moneda.ARS, fecha = 20, nombreBilletera = "AstroPay"),
            PagoRechazado(descripcion = "NUBE", monto = null, moneda = Moneda.ARS, fecha = 10, nombreBilletera = "Galicia", textoOriginal = "x")
        )
        val AJUSTES = listOf(
            AjusteSuscripcion("ana perez", LocalDate.of(2026, 8, 8), Frecuencia.ANUAL, terminada = 5L),
            AjusteSuscripcion("cafe el nandu"),
            AjusteSuscripcion("gym", precio = PrecioElegido(Moneda.USD, 20.0, fijado = 7L)),
            AjusteSuscripcion("nube", precio = PrecioElegido(Moneda.EUR, null, fijado = 8L))
        )
    }
}

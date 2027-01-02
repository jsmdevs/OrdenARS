package com.calvimonti.ordenars.ui.components

import com.calvimonti.ordenars.R
import com.calvimonti.ordenars.domain.model.Comercio
import com.calvimonti.ordenars.domain.model.Gasto
import com.calvimonti.ordenars.domain.model.OrigenGasto
import com.calvimonti.ordenars.domain.model.SIN_COMERCIO
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LogosDeComerciosTest {

    private fun revisar(vararg casos: Pair<String, Int?>) =
        casos.forEach { (nombre, logo) -> assertEquals(nombre, logo, logoIncluidoDe(nombre)) }

    @Test
    fun `reconoce los comercios incluidos por su nombre`() {
        val nombres = listOf(
            "Spotify", "YouTube", "Google One", "Apple", "TIDAL", "Microsoft", "Xbox", "HBO Max", "Google",
            "Google Play", "Prime Video", "Amazon Music", "Mercado Libre", "Deezer", "Samsung", "Disney Plus",
            "Netflix", "Paramount+", "Crunchyroll", "Twitch", "PedidosYa", "Rappi", "McDonald's", "Burger King",
            "Carrefour", "Coto", "Día", "Uber", "Cabify", "DiDi", "YPF", "App YPF", "Steam", "PlayStation", "Amazon", "Temu",
            "ChatGPT", "Shell", "Axion", "Puma", "Jumbo", "Disco", "Vea", "ChangoMás", "Personal", "Movistar", "Claro",
            "Tuenti", "Flow", "Edea", "Mostaza", "Starbucks", "Grido", "Frávega", "Easy", "Airbnb", "Booking", "Despegar",
            "Canva", "Camuzzi", "Telepase", "La Anónima", "Toledo", "Rapipago", "Pago Fácil", "Shein", "KFC", "Subway",
            "Havanna", "Nike", "Adidas", "AliExpress", "Claude", "Roblox", "Telecentro", "DirecTV", "DirecTV Go", "Edenor",
            "Edesur", "OSDE", "Smart Fit"
        )
        assertEquals(81, nombres.size)
        assertEquals(81, nombres.mapNotNull(::logoIncluidoDe).toSet().size)
    }

    @Test
    fun `reconoce las variantes que escriben las billeteras`() = revisar(
        "NETFLIX.COM" to R.drawable.comercio_netflix,
        "Spotify P1B2C3D4E5" to R.drawable.comercio_spotify,
        "PEDIDOSYA*HELADERIA VEN" to R.drawable.comercio_pedidosya,
        "MC DONALDS 123" to R.drawable.comercio_mcdonalds,
        "APPLE.COM/BILL" to R.drawable.comercio_apple,
        "DLO*UBER TRIP" to R.drawable.comercio_uber,
        "OPENAI *CHATGPT SUBSCR" to R.drawable.comercio_chatgpt,
        "STEAMGAMES.COM 4259522" to R.drawable.comercio_steam,
        "PARAMOUNTPLUS" to R.drawable.comercio_paramount,
        "Disney+" to R.drawable.comercio_disneyplus,
        "MERCADOLIBRE" to R.drawable.comercio_mercadolibre,
        "GRIDOCENTRO" to R.drawable.comercio_grido,
        "MCDONALDSCENTRO" to R.drawable.comercio_mcdonalds,
        "BURGERKINGCENTRO" to R.drawable.comercio_burgerking,
        "DIA TIENDA 25" to R.drawable.comercio_dia,
        "SUPERMERCADOS DIA" to R.drawable.comercio_dia,
        "DISCO SUC 45" to R.drawable.comercio_disco,
        "SUPERMERCADOS TOLEDO SA" to R.drawable.comercio_toledo,
        "CLARO ARGENTINA" to R.drawable.comercio_claro,
        "CLAUDE.AI SUBSCRIPTION" to R.drawable.comercio_claude,
        "ANTHROPIC" to R.drawable.comercio_claude,
        "PUMA ENERGY" to R.drawable.comercio_puma,
        "AIRBNB * HM123" to R.drawable.comercio_airbnb
    )

    @Test
    fun `lo especifico gana sobre la marca`() = revisar(
        "GOOGLE*ONE 11M" to R.drawable.comercio_googleone,
        "GOOGLE *YouTubePremium" to R.drawable.comercio_youtube,
        "GOOGLE*PLAY" to R.drawable.comercio_googleplay,
        "APP YPF" to R.drawable.comercio_ypfapp,
        "YPF FULL 123" to R.drawable.comercio_ypf,
        "DIRECTV GO" to R.drawable.comercio_directvgo,
        "DIRECTVGO" to R.drawable.comercio_directvgo,
        "DGO" to R.drawable.comercio_directvgo,
        "DIRECTV ARGENTINA" to R.drawable.comercio_directv,
        "PERSONAL FLOW" to R.drawable.comercio_personal,
        "PAGO FACIL EDEA" to R.drawable.comercio_edea,
        "GOOGLE*CLOUD" to R.drawable.comercio_google,
        "MICROSOFT*XBOX" to R.drawable.comercio_xbox,
        "MICROSOFT*365" to R.drawable.comercio_microsoft,
        "AMAZON PRIME VIDEO" to R.drawable.comercio_primevideo,
        "AMZN Music" to R.drawable.comercio_amazonmusic,
        "AMAZON.COM" to R.drawable.comercio_amazon,
        "PAYPAL *STEAM GAMES" to R.drawable.comercio_steam
    )

    @Test
    fun `no confunde nombres parecidos`() = revisar(
        "Día de la madre" to null,
        "Día 5" to null,
        "Farmacia del día" to null,
        "Mediodía" to null,
        "Uber Eats" to null,
        "UBEREATS" to null,
        "Uberaba" to null,
        "Cotorra" to null,
        "Gridlock" to null,
        "MCDONALDSON" to null,
        "Amazonas" to null,
        "Snapple" to null,
        "Steampunk" to null,
        "Disney Store" to null,
        "Mercado Pago" to null,
        "Personal trainer" to null,
        "Personal Pay" to null,
        "Disco rígido" to null,
        "Claro de Luna" to null,
        "Yoga Flow" to null,
        "Easy Taxi" to null,
        "Ferretería Toledo" to null,
        "Claude Perez" to null,
        "Puma Store" to null,
        "Canvas" to null,
        SIN_COMERCIO to null
    )

    @Test
    fun `solo los servicios elegidos suelen ser una suscripcion`() {
        val nombres = listOf(
            "NETFLIX.COM", "HBO Max", "Disney+", "AMZN PRIME VIDEO", "Paramount+", "Crunchyroll", "GOOGLE *YOUTUBE PREMIUM",
            "DIRECTV GO", "Spotify P1B2C3", "TIDAL", "Deezer", "Amazon Music", "GOOGLE*ONE 11M", "OPENAI *CHATGPT SUBSCR",
            "CLAUDE.AI SUBSCRIPTION", "Canva", "SMARTFIT"
        )
        assertEquals(17, nombres.size)
        assertEquals(nombres, nombres.filter(::sueleSerSuscripcion))
        val otros = listOf(
            "Google", "Google Play", "DirecTV", "Amazon", "Apple", "Disney Store", "Personal", "Edenor", "Twitch", "Uber",
            "Kiosco", SIN_COMERCIO
        )
        assertEquals(emptyList<String>(), otros.filter(::sueleSerSuscripcion))
    }

    private val gasto = Gasto(
        monto = 1.0, descripcion = "GOOGLE*ONE", categoria = "Servicios", fecha = 0,
        origen = OrigenGasto.NOTIFICACION, textoOriginal = "Pagaste \$1 en GOOGLE*ONE"
    )

    @Test
    fun `el nombre que puso el usuario gana y si no dice nada vale el del aviso`() {
        assertEquals(R.drawable.comercio_googleone, logoIncluidoDe(gasto, null))
        assertEquals(R.drawable.comercio_netflix, logoIncluidoDe(gasto, Comercio("google one", "Netflix")))
        assertEquals(R.drawable.comercio_googleone, logoIncluidoDe(gasto, Comercio("google one", "Mi nube")))
        val sinComercio = gasto.copy(descripcion = SIN_COMERCIO)
        assertNull(logoIncluidoDe(sinComercio, null))
        assertEquals(R.drawable.comercio_coto, logoIncluidoDe(sinComercio.copy(comercio = "Coto"), null))
    }

    @Test
    fun `una transferencia a una persona no lleva logo`() {
        val transferencia = gasto.copy(descripcion = "Coto Ana", categoria = "Transferencias")
        assertNull(logoIncluidoDe(transferencia, null))
        // Aunque después le cambie la categoría.
        val texto = "Transferiste \$ 1.000,00 a Coto Ana."
        assertNull(logoIncluidoDe(transferencia.copy(categoria = "Otros", textoOriginal = texto), null))
    }
}

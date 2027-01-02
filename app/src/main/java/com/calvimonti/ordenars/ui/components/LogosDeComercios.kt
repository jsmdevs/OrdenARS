package com.calvimonti.ordenars.ui.components

import androidx.annotation.DrawableRes
import com.calvimonti.ordenars.R
import com.calvimonti.ordenars.domain.model.Comercio
import com.calvimonti.ordenars.domain.model.Gasto
import com.calvimonti.ordenars.domain.model.claveDeConsumo
import com.calvimonti.ordenars.domain.model.normalizarNombre
import com.calvimonti.ordenars.domain.model.textoDelComercio
import com.calvimonti.ordenars.domain.usecase.CATEGORIA_TRANSFERENCIAS
import com.calvimonti.ordenars.service.NotificationParser

/**
 * [patron] busca palabras enteras: "uber" no está en "uberaba", "netflix\w*" sí en "netflixcom".
 * [suscripcion] es para lo que siempre o casi siempre se paga así; la lista la eligió el usuario.
 * [variosServicios] es para los que cobran cosas distintas con el mismo nombre: dos apps de
 * Google Play son dos suscripciones.
 */
private class LogoIncluido(
    @DrawableRes val logo: Int,
    patron: String,
    val suscripcion: Boolean = false,
    val variosServicios: Boolean = false
) {
    private val regex = Regex("""(?<!\w)(?:$patron)(?!\w)""")
    fun reconoce(nombre: String): Boolean = regex.containsMatchIn(nombre)
}

/**
 * Para nombres que también son palabras o apellidos: tiene que ser todo el texto, o
 * seguir con algo propio de un comercio. "DIA TIENDA 25" es el supermercado y "Día de
 * la madre" no; "Personal" es la empresa y "Personal trainer" no.
 */
private fun comoNombre(nombre: String): String =
    """^(?:merpago |mi )?$nombre(?: (?:tienda|argentina|online|digital|supermercados?|suc|sucursal|sa)(?: .*)?| \d{3,})?$""" +
        """|supermercados? $nombre"""

/**
 * Gana el primero que coincide, así que lo específico va antes que la marca que lo
 * contiene: "GOOGLE *YouTube" es YouTube y "MICROSOFT*XBOX" es Xbox. Los patrones se
 * comparan con normalizarNombre(): sin tildes, sin signos y en minúsculas.
 */
private val LOGOS_DE_COMERCIOS = listOf(
    LogoIncluido(R.drawable.comercio_spotify, """spotify\w*""", suscripcion = true),
    LogoIncluido(R.drawable.comercio_youtube, """youtube\w*""", suscripcion = true),
    LogoIncluido(R.drawable.comercio_netflix, """netflix\w*""", suscripcion = true),
    LogoIncluido(R.drawable.comercio_hbomax, """hbo|hbomax\w*""", suscripcion = true),
    // "Disney" solo es el servicio; "Disney Store" no.
    LogoIncluido(R.drawable.comercio_disneyplus, """disney ?plus|^disney$""", suscripcion = true),
    LogoIncluido(R.drawable.comercio_paramount, """paramount|paramount ?plus""", suscripcion = true),
    LogoIncluido(R.drawable.comercio_crunchyroll, """crunchyroll\w*""", suscripcion = true),
    LogoIncluido(R.drawable.comercio_twitch, """twitch\w*""", variosServicios = true),
    LogoIncluido(R.drawable.comercio_tidal, """tidal""", suscripcion = true),
    LogoIncluido(R.drawable.comercio_deezer, """deezer\w*""", suscripcion = true),
    LogoIncluido(R.drawable.comercio_chatgpt, """chatgpt\w*|openai\w*""", suscripcion = true),
    LogoIncluido(R.drawable.comercio_playstation, """playstation\w*|psn""", variosServicios = true),
    LogoIncluido(R.drawable.comercio_steam, """steam|steamgames\w*|steampowered\w*""", variosServicios = true),
    LogoIncluido(R.drawable.comercio_xbox, """xbox\w*|game ?pass""", variosServicios = true),
    LogoIncluido(R.drawable.comercio_pedidosya, """pedidos ?ya\w*""", variosServicios = true),
    LogoIncluido(R.drawable.comercio_rappi, """rappi\w*""", variosServicios = true),
    LogoIncluido(R.drawable.comercio_mcdonalds, """mc ?donald ?s?|arcos dorados"""),
    LogoIncluido(R.drawable.comercio_burgerking, """burger ?king"""),
    LogoIncluido(R.drawable.comercio_carrefour, """carrefour\w*"""),
    LogoIncluido(R.drawable.comercio_coto, """coto|coto ?digital\w*"""),
    LogoIncluido(R.drawable.comercio_dia, comoNombre("dia")),
    // Uber Eats es otro servicio, con otro logo.
    LogoIncluido(R.drawable.comercio_uber, """uber(?! ?eats)|uber ?trip"""),
    LogoIncluido(R.drawable.comercio_cabify, """cabify\w*"""),
    LogoIncluido(R.drawable.comercio_didi, """didi"""),
    LogoIncluido(R.drawable.comercio_ypfapp, """app ?ypf|ypf ?app"""),
    LogoIncluido(R.drawable.comercio_ypf, """ypf"""),
    LogoIncluido(R.drawable.comercio_temu, """temu|temucom"""),
    LogoIncluido(R.drawable.comercio_shell, """shell"""),
    LogoIncluido(R.drawable.comercio_axion, """axion"""),
    // "Puma" a secas es la estación; "Puma Store" puede ser la marca de ropa.
    LogoIncluido(R.drawable.comercio_puma, """^puma$|puma ?energy|puma pris"""),
    LogoIncluido(R.drawable.comercio_jumbo, """jumbo"""),
    LogoIncluido(R.drawable.comercio_disco, comoNombre("disco")),
    LogoIncluido(R.drawable.comercio_vea, comoNombre("vea")),
    LogoIncluido(R.drawable.comercio_changomas, """chango ?mas\w*|mas ?online"""),
    LogoIncluido(R.drawable.comercio_personal, comoNombre("personal") + """|personal flow|telecom personal"""),
    LogoIncluido(R.drawable.comercio_movistar, """movistar\w*"""),
    LogoIncluido(R.drawable.comercio_claro, comoNombre("claro")),
    LogoIncluido(R.drawable.comercio_tuenti, """tuenti\w*"""),
    LogoIncluido(R.drawable.comercio_flow, comoNombre("flow") + """|cablevision|fibertel"""),
    LogoIncluido(R.drawable.comercio_edea, """edea"""),
    LogoIncluido(R.drawable.comercio_edenor, """edenor"""),
    LogoIncluido(R.drawable.comercio_edesur, """edesur"""),
    LogoIncluido(R.drawable.comercio_camuzzi, """camuzzi\w*"""),
    LogoIncluido(R.drawable.comercio_telepase, """tele ?pase"""),
    LogoIncluido(R.drawable.comercio_mostaza, """mostaza"""),
    LogoIncluido(R.drawable.comercio_starbucks, """starbucks\w*"""),
    LogoIncluido(R.drawable.comercio_grido, """grido"""),
    LogoIncluido(R.drawable.comercio_kfc, """kfc"""),
    LogoIncluido(R.drawable.comercio_subway, """subway"""),
    LogoIncluido(R.drawable.comercio_havanna, """havanna\w*"""),
    LogoIncluido(R.drawable.comercio_fravega, """fravega\w*"""),
    LogoIncluido(R.drawable.comercio_easy, comoNombre("easy")),
    LogoIncluido(R.drawable.comercio_laanonima, """la ?anonima\w*"""),
    LogoIncluido(R.drawable.comercio_toledo, comoNombre("toledo") + """|super ?toledo"""),
    LogoIncluido(R.drawable.comercio_airbnb, """airbnb\w*"""),
    LogoIncluido(R.drawable.comercio_booking, """booking|bookingcom"""),
    LogoIncluido(R.drawable.comercio_despegar, """despegar|despegarcom"""),
    LogoIncluido(R.drawable.comercio_canva, """canva|canvacom""", suscripcion = true),
    LogoIncluido(R.drawable.comercio_shein, """shein\w*"""),
    LogoIncluido(R.drawable.comercio_aliexpress, """ali ?express\w*"""),
    LogoIncluido(R.drawable.comercio_nike, """nike|nikecom"""),
    LogoIncluido(R.drawable.comercio_adidas, """adidas\w*"""),
    LogoIncluido(R.drawable.comercio_claude, comoNombre("claude") + """|claude ?ai|claude (?:pro|max)|anthropic\w*""", suscripcion = true),
    LogoIncluido(R.drawable.comercio_roblox, """roblox\w*"""),
    LogoIncluido(R.drawable.comercio_telecentro, """telecentro"""),
    LogoIncluido(R.drawable.comercio_directvgo, """direct ?tv ?go\w*|directv ?go\w*|dgo""", suscripcion = true),
    LogoIncluido(R.drawable.comercio_directv, """directv\w*|direct? tv"""),
    LogoIncluido(R.drawable.comercio_osde, """osde"""),
    LogoIncluido(R.drawable.comercio_smartfit, """smart ?fit\w*""", suscripcion = true),
    LogoIncluido(R.drawable.comercio_mercadolibre, """mercado ?libre\w*""", variosServicios = true),
    LogoIncluido(R.drawable.comercio_primevideo, """prime ?video\w*""", suscripcion = true),
    LogoIncluido(R.drawable.comercio_amazonmusic, """(?:amazon|amzn) ?music""", suscripcion = true),
    LogoIncluido(R.drawable.comercio_googleone, """google ?one""", suscripcion = true),
    LogoIncluido(R.drawable.comercio_googleplay, """google ?play""", variosServicios = true),
    LogoIncluido(R.drawable.comercio_samsung, """samsung\w*""", variosServicios = true),
    LogoIncluido(R.drawable.comercio_amazon, """amazon|amzn""", variosServicios = true),
    LogoIncluido(R.drawable.comercio_google, """google""", variosServicios = true),
    LogoIncluido(R.drawable.comercio_microsoft, """microsoft\w*|msft""", variosServicios = true),
    LogoIncluido(R.drawable.comercio_apple, """apple|itunes""", variosServicios = true),
    // Al final: cobran por otros, y si el aviso dice por quién gana ese.
    LogoIncluido(R.drawable.comercio_rapipago, """rapipago\w*""", variosServicios = true),
    LogoIncluido(R.drawable.comercio_pagofacil, """pago ?facil\w*""", variosServicios = true)
)

/** El logo que trae la app para este comercio, o null si no lo conoce. */
@DrawableRes
internal fun logoIncluidoDe(nombre: String): Int? = incluidoDe(nombre)?.logo

/** True si es un servicio que se paga casi siempre como suscripción: Netflix sí, Google Play no. */
internal fun sueleSerSuscripcion(nombre: String): Boolean = incluidoDe(nombre)?.suscripcion == true

/**
 * Con qué se agrupan los pagos de una misma suscripción. [clave] es la de claveDeConsumo(), y
 * cada billetera puede escribir distinto el comercio: "SPOTIFY" y "DLO*SPOTIFY" son el mismo
 * servicio. Los que la app no conoce se unen si el usuario les puso el mismo nombre.
 */
internal fun claveDeServicio(clave: String, comercios: Map<String, Comercio> = emptyMap()): String {
    val nombre = comercios[clave]?.nombre?.let(::claveDeConsumo)
    val incluido = nombre?.let(::incluidoDe) ?: incluidoDe(clave)
    return if (incluido != null && !incluido.variosServicios) "servicio ${incluido.logo}" else nombre ?: clave
}

private fun incluidoDe(nombre: String): LogoIncluido? {
    val normalizado = normalizarNombre(nombre)
    return LOGOS_DE_COMERCIOS.firstOrNull { it.reconoce(normalizado) }
}

/**
 * Mira primero el nombre que puso el usuario y después el del aviso. Una transferencia
 * no lleva logo: el destinatario puede ser una persona de apellido Coto.
 */
@DrawableRes
internal fun logoIncluidoDe(gasto: Gasto, comercio: Comercio?): Int? {
    if (gasto.esTransferencia) return null
    return comercio?.nombre?.let(::logoIncluidoDe) ?: gasto.textoDelComercio?.let(::logoIncluidoDe)
}

/** También si el usuario le cambió la categoría: lo dice el aviso. */
internal val Gasto.esTransferencia: Boolean
    get() = categoria == CATEGORIA_TRANSFERENCIAS.nombre || NotificationParser.parsearTransferencia(textoOriginal) != null

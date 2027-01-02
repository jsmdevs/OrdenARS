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
 * Mercado Pago escribe todo pegado ("GRIDOCENTRO"), así que \w* va en los nombres inconfundibles.
 * [suscripcion] es para lo que siempre o casi siempre se paga así; la lista la eligió el usuario.
 * [variosServicios] es para los que cobran cosas distintas con el mismo nombre: dos apps de
 * Google Play son dos suscripciones.
 * [categoria] es la que se sugiere, o null si con ese nombre se cobra de todo.
 */
private class LogoIncluido(
    @DrawableRes val logo: Int,
    patron: String,
    val suscripcion: Boolean = false,
    val variosServicios: Boolean = false,
    val categoria: String? = null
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
    LogoIncluido(R.drawable.comercio_spotify, """spotify\w*""", suscripcion = true, categoria = "Entretenimiento"),
    LogoIncluido(R.drawable.comercio_youtube, """youtube\w*""", suscripcion = true, categoria = "Entretenimiento"),
    LogoIncluido(R.drawable.comercio_netflix, """netflix\w*""", suscripcion = true, categoria = "Entretenimiento"),
    LogoIncluido(R.drawable.comercio_hbomax, """hbo|hbomax\w*""", suscripcion = true, categoria = "Entretenimiento"),
    // "Disney" solo es el servicio; "Disney Store" no.
    LogoIncluido(R.drawable.comercio_disneyplus, """disney ?plus|^disney$""", suscripcion = true, categoria = "Entretenimiento"),
    LogoIncluido(R.drawable.comercio_paramount, """paramount|paramount ?plus""", suscripcion = true, categoria = "Entretenimiento"),
    LogoIncluido(R.drawable.comercio_crunchyroll, """crunchyroll\w*""", suscripcion = true, categoria = "Entretenimiento"),
    LogoIncluido(R.drawable.comercio_twitch, """twitch\w*""", variosServicios = true, categoria = "Entretenimiento"),
    LogoIncluido(R.drawable.comercio_tidal, """tidal""", suscripcion = true, categoria = "Entretenimiento"),
    LogoIncluido(R.drawable.comercio_deezer, """deezer\w*""", suscripcion = true, categoria = "Entretenimiento"),
    LogoIncluido(R.drawable.comercio_chatgpt, """chatgpt\w*|openai\w*""", suscripcion = true, categoria = "Productividad"),
    LogoIncluido(R.drawable.comercio_playstation, """playstation\w*|psn""", variosServicios = true, categoria = "Gaming"),
    LogoIncluido(R.drawable.comercio_steam, """steam|steamgames\w*|steampowered\w*""", variosServicios = true, categoria = "Gaming"),
    LogoIncluido(R.drawable.comercio_xbox, """xbox\w*|game ?pass""", variosServicios = true, categoria = "Gaming"),
    LogoIncluido(R.drawable.comercio_pedidosya, """pedidos ?ya\w*""", variosServicios = true, categoria = "Delivery"),
    LogoIncluido(R.drawable.comercio_rappi, """rappi\w*""", variosServicios = true, categoria = "Delivery"),
    LogoIncluido(R.drawable.comercio_mcdonalds, """mc ?donald ?s?|mc ?donalds(?!on)\w*|arcos dorados""", categoria = "Restaurant"),
    LogoIncluido(R.drawable.comercio_burgerking, """burger ?king\w*""", categoria = "Restaurant"),
    LogoIncluido(R.drawable.comercio_carrefour, """carrefour\w*""", categoria = "Supermercados"),
    LogoIncluido(R.drawable.comercio_coto, """coto|coto ?digital\w*""", categoria = "Supermercados"),
    LogoIncluido(R.drawable.comercio_dia, comoNombre("dia"), categoria = "Supermercados"),
    // Uber Eats es otro servicio, con otro logo.
    LogoIncluido(R.drawable.comercio_uber, """uber(?! ?eats)|uber ?trip""", categoria = "Transporte"),
    LogoIncluido(R.drawable.comercio_cabify, """cabify\w*""", categoria = "Transporte"),
    LogoIncluido(R.drawable.comercio_didi, """didi""", categoria = "Transporte"),
    LogoIncluido(R.drawable.comercio_ypfapp, """app ?ypf|ypf ?app""", categoria = "Auto"),
    LogoIncluido(R.drawable.comercio_ypf, """ypf""", categoria = "Auto"),
    LogoIncluido(R.drawable.comercio_temu, """temu|temucom""", categoria = "Shopping"),
    LogoIncluido(R.drawable.comercio_shell, """shell""", categoria = "Auto"),
    LogoIncluido(R.drawable.comercio_axion, """axion""", categoria = "Auto"),
    // "Puma" a secas es la estación; "Puma Store" puede ser la marca de ropa.
    LogoIncluido(R.drawable.comercio_puma, """^puma$|puma ?energy|puma pris""", categoria = "Auto"),
    LogoIncluido(R.drawable.comercio_jumbo, """jumbo""", categoria = "Supermercados"),
    LogoIncluido(R.drawable.comercio_disco, comoNombre("disco"), categoria = "Supermercados"),
    LogoIncluido(R.drawable.comercio_vea, comoNombre("vea"), categoria = "Supermercados"),
    LogoIncluido(R.drawable.comercio_changomas, """chango ?mas\w*|mas ?online""", categoria = "Supermercados"),
    LogoIncluido(R.drawable.comercio_personal, comoNombre("personal") + """|personal flow|telecom personal""", categoria = "Servicios"),
    LogoIncluido(R.drawable.comercio_movistar, """movistar\w*""", categoria = "Servicios"),
    LogoIncluido(R.drawable.comercio_claro, comoNombre("claro"), categoria = "Servicios"),
    LogoIncluido(R.drawable.comercio_tuenti, """tuenti\w*""", categoria = "Servicios"),
    LogoIncluido(R.drawable.comercio_flow, comoNombre("flow") + """|cablevision|fibertel""", categoria = "Servicios"),
    LogoIncluido(R.drawable.comercio_edea, """edea""", categoria = "Servicios"),
    LogoIncluido(R.drawable.comercio_edenor, """edenor""", categoria = "Servicios"),
    LogoIncluido(R.drawable.comercio_edesur, """edesur""", categoria = "Servicios"),
    LogoIncluido(R.drawable.comercio_camuzzi, """camuzzi\w*""", categoria = "Servicios"),
    LogoIncluido(R.drawable.comercio_telepase, """tele ?pase""", categoria = "Auto"),
    LogoIncluido(R.drawable.comercio_mostaza, """mostaza""", categoria = "Restaurant"),
    LogoIncluido(R.drawable.comercio_starbucks, """starbucks\w*""", categoria = "Comida"),
    LogoIncluido(R.drawable.comercio_grido, """grido\w*""", categoria = "Comida"),
    LogoIncluido(R.drawable.comercio_kfc, """kfc""", categoria = "Restaurant"),
    LogoIncluido(R.drawable.comercio_subway, """subway""", categoria = "Restaurant"),
    LogoIncluido(R.drawable.comercio_havanna, """havanna\w*""", categoria = "Comida"),
    LogoIncluido(R.drawable.comercio_fravega, """fravega\w*""", categoria = "Tecnología"),
    LogoIncluido(R.drawable.comercio_easy, comoNombre("easy"), categoria = "Hogar"),
    LogoIncluido(R.drawable.comercio_laanonima, """la ?anonima\w*""", categoria = "Supermercados"),
    LogoIncluido(R.drawable.comercio_toledo, comoNombre("toledo") + """|super ?toledo""", categoria = "Supermercados"),
    LogoIncluido(R.drawable.comercio_airbnb, """airbnb\w*""", categoria = "Viajes"),
    LogoIncluido(R.drawable.comercio_booking, """booking|bookingcom""", categoria = "Viajes"),
    LogoIncluido(R.drawable.comercio_despegar, """despegar|despegarcom""", categoria = "Viajes"),
    LogoIncluido(R.drawable.comercio_canva, """canva|canvacom""", suscripcion = true, categoria = "Productividad"),
    LogoIncluido(R.drawable.comercio_shein, """shein\w*""", categoria = "Vestimenta"),
    LogoIncluido(R.drawable.comercio_aliexpress, """ali ?express\w*""", categoria = "Shopping"),
    LogoIncluido(R.drawable.comercio_nike, """nike|nikecom""", categoria = "Vestimenta"),
    LogoIncluido(R.drawable.comercio_adidas, """adidas\w*""", categoria = "Vestimenta"),
    LogoIncluido(R.drawable.comercio_claude, comoNombre("claude") + """|claude ?ai|claude (?:pro|max)|anthropic\w*""", suscripcion = true, categoria = "Productividad"),
    LogoIncluido(R.drawable.comercio_roblox, """roblox\w*""", categoria = "Gaming"),
    LogoIncluido(R.drawable.comercio_telecentro, """telecentro""", categoria = "Servicios"),
    LogoIncluido(R.drawable.comercio_directvgo, """direct ?tv ?go\w*|directv ?go\w*|dgo""", suscripcion = true, categoria = "Entretenimiento"),
    LogoIncluido(R.drawable.comercio_directv, """directv\w*|direct? tv""", categoria = "Servicios"),
    LogoIncluido(R.drawable.comercio_osde, """osde""", categoria = "Salud"),
    LogoIncluido(R.drawable.comercio_smartfit, """smart ?fit\w*""", suscripcion = true, categoria = "Deportes"),
    LogoIncluido(R.drawable.comercio_mercadolibre, """mercado ?libre\w*""", variosServicios = true, categoria = "Shopping"),
    LogoIncluido(R.drawable.comercio_primevideo, """prime ?video\w*""", suscripcion = true, categoria = "Entretenimiento"),
    LogoIncluido(R.drawable.comercio_amazonmusic, """(?:amazon|amzn) ?music""", suscripcion = true, categoria = "Entretenimiento"),
    LogoIncluido(R.drawable.comercio_googleone, """google ?one""", suscripcion = true),
    LogoIncluido(R.drawable.comercio_googleplay, """google ?play""", variosServicios = true),
    LogoIncluido(R.drawable.comercio_samsung, """samsung\w*""", variosServicios = true, categoria = "Tecnología"),
    LogoIncluido(R.drawable.comercio_amazon, """amazon|amzn""", variosServicios = true, categoria = "Shopping"),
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

/** La categoría de un comercio conocido, o null si no lo conoce o vende de todo. */
internal fun categoriaConocidaDe(nombre: String): String? = incluidoDe(nombre)?.categoria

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

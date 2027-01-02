package com.calvimonti.ordenars.service

import com.calvimonti.ordenars.domain.model.Moneda
import com.calvimonti.ordenars.domain.model.SIN_COMERCIO
import com.calvimonti.ordenars.domain.model.sinProcesador

/** [monto] es null si el aviso no lo decía. */
data class RechazoDetectado(val comercio: String, val monto: Double?, val moneda: Moneda)

data class GastoDetectado(
    val monto: Double,
    val descripcion: String,
    val moneda: Moneda = Moneda.ARS
)

/**
 * Parsea el texto de una notificación de billetera para extraer un gasto.
 * [parsear] solo reconoce el patrón explícito de pago con monto ("Pagaste $X
 * en Y") — notificaciones de saldo, promociones o transferencias entrantes
 * no matchean a propósito, para no registrar gastos falsos con datos que no
 * podemos interpretar bien. [parsearCompraSinMonto] cubre el otro caso real
 * confirmado: una compra avisada sin monto en el texto — no alcanza para
 * un GastoDetectado, pero sirve para avisarle al usuario. Si en el uso real
 * las billeteras mandan otras frases, hay que sumar sus regex acá.
 */
object NotificationParser {

    // La moneda puede ir antes ("US$10,50") o después ("2.0 EUR") del número.
    private const val MONEDA =
        """(?i:US\$|U\${'$'}[SD]|AR\$|\$|€|USDC|USD|EUR|ARS|d[oó]lar(?:es)?|euros?|pesos?)"""
    private const val MONTO = """($MONEDA)?\s*([\d.,]+)\s*($MONEDA)?"""

    private val REGEX_PAGO = Regex("""[Pp]agaste?\s+$MONTO\s+en\s+(.+)""")

    // AstroPay avisa una compra aprobada como "3 USD en COMERCIO." y un rechazo
    // como "Tu compra de 2.0 EUR en COMERCIO fue rechazada". Anclado al principio
    // para no tomar promos ("Ganá 5 USD en tu próxima compra").
    private val REGEX_ASTROPAY = Regex("""^\s*(?:[Tt]u\s+compra\s+de\s+)?$MONTO\s+en\s+(.+)""")

    // Santander: título "Pagaste $2.700,00", texto "A COMERCIO con tu Tarjeta Santander
    // Visa Débito terminada en 1234, el 05/03/2026 a las 10:50 horas."
    private val REGEX_SANTANDER =
        Regex("""^\s*pagaste\s+$MONTO\s+a\s+(.+?)\s+con\s+tu\s+tarjeta(?!\p{L})""", RegexOption.IGNORE_CASE)

    // Un pago hecho, sin comercio: "Pagaste $5.000". Solo al empezar una oración
    // ("si pagaste..." no avisa un pago) y sin "$500 menos", que es un descuento.
    private val REGEX_PAGO_SIN_COMERCIO =
        Regex("""(?:^|[.!¡]\s*)(?:[Pp]agaste|[Cc]ompraste\s+por)\s+$MONTO(?![\d.,]*\d|\s*(?:de\s+)?menos)""")

    // "Tu compra de $5.000 fue aprobada". Sin el estado podría ser una promo.
    private val REGEX_COMPRA_APROBADA =
        Regex("""^\s*[Tt]u\s+(?:compra|pago)\s+(?:de|por)\s+$MONTO\s+(?:fue|ha sido|est[aá])\s+(\p{L}+)""")

    // Santander: título "Transferiste con éxito", texto "Enviaste $ 20.000,00 a
    // ANA PEREZ.". "Transferiste $X a ..." es la variante esperable en otras.
    private val REGEX_TRANSFERENCIA = Regex("""(?:[Ee]nviaste|[Tt]ransferiste)\s+$MONTO\s+a\s+(.+)""")

    // Un punto después de una abreviatura ("J. Perez", "Ma. Laura") es parte del nombre.
    private val REGEX_FIN_DESTINATARIO = Regex("""(?<=\p{L}{3})[.!]\s+(?=[\p{Lu}¡¿])""")

    // "a tu cuenta", "a tu CVU": plata que no salió del usuario.
    private val REGEX_DESTINO_PROPIO = Regex("""^(?:tus?|vos)(?!\p{L}).*""", RegexOption.IGNORE_CASE)

    // Separa el comercio de lo que sigue: " fue aprobada", ". Saldo disponible...".
    private val REGEX_FIN_COMERCIO = Regex("""\s+(?:fue|ha sido|est[aá])\s+(\p{L}+)|[.!]\s+(?=[\p{Lu}¡¿])""")
    private val REGEX_ESTADO_APROBADO =
        Regex("""aprobad[oa]|exitos[oa]|realizad[oa]|confirmad[oa]|procesad[oa]|autorizad[oa]""", RegexOption.IGNORE_CASE)

    // Personal Pay (y probablemente otras billeteras) avisan una compra sin
    // mencionar el monto en ningún lado de la notificación — solo el
    // comercio ("Compraste en PEDIDOSYA*HELADERIA VEN"). Confirmado con una
    // notificación real. No hay plata que extraer acá,
    // así que esto no devuelve un GastoDetectado — parsearCompraSinMonto()
    // se usa aparte para al menos avisarle al usuario que compró algo.
    private val REGEX_COMPRA_SIN_MONTO = Regex("""[Cc]ompraste\s+en\s+(.+)""")

    // Compras que no se concretaron. Usa (?!\p{L}) y no \b porque el final de
    // "rechazó" depende de cómo trate las tildes cada motor de regex. No incluye
    // "rechazá"/"rechazala": puede ser una instrucción dentro de un pago aprobado
    // ("si no fuiste vos, rechazala").
    private val REGEX_RECHAZO = Regex(
        """(?<!\p{L})(?:rechaz(?:ad[oa]s?|o|ó|amos|aron)|denegad[oa]s?|declinad[oa]s?|(?:fondos?|saldo)\s+insuficientes?)(?!\p{L})""",
        RegexOption.IGNORE_CASE
    )

    /** True si el título o el cuerpo avisan que el pago fue rechazado. */
    fun esRechazo(titulo: String, texto: String): Boolean =
        REGEX_RECHAZO.containsMatchIn("$titulo $texto")

    // "Tu compra de 2.0 EUR en COMERCIO fue rechazada" (AstroPay). Las otras frases
    // son supuestas: el resultado solo se usa si el comercio es una suscripción.
    private val REGEX_MONTO_RECHAZADO = Regex("""(?<![\p{L}\d])$MONTO\s+(?:en|a)\s+(.+)""")
    private val REGEX_COMERCIO_RECHAZADO =
        Regex("""(?:compra|compraste|pago|cobro|suscripci[oó]n)\s+(?:en|a|de)\s+(?![\d$€])(.+)""", RegexOption.IGNORE_CASE)
    private val REGEX_MOTIVO = Regex("""\s+por\s+|\s+porque\s+|,""", RegexOption.IGNORE_CASE)

    /** De qué comercio es un aviso que cumple [esRechazo], o null si no lo dice. */
    fun parsearRechazo(titulo: String, texto: String): RechazoDetectado? {
        val partes = listOf(titulo, texto).map { it.conEspaciosComunes() }
        for (parte in partes) {
            val match = REGEX_MONTO_RECHAZADO.find(parte) ?: continue
            // Sin moneda, el número puede ser otra cosa.
            if (match.groupValues[1].isEmpty() && match.groupValues[3].isEmpty()) continue
            val gasto = comercioRechazado(match.groupValues[4])?.let { armarGasto(match, it) } ?: continue
            return RechazoDetectado(gasto.descripcion, gasto.monto, gasto.moneda)
        }
        return partes.firstNotNullOfOrNull { REGEX_COMERCIO_RECHAZADO.find(it)?.let { m -> comercioRechazado(m.groupValues[1]) } }
            ?.let { RechazoDetectado(it, monto = null, Moneda.ARS) }
    }

    /** Corta donde termina el nombre: "NETFLIX fue rechazado por fondos insuficientes" es "NETFLIX". */
    private fun comercioRechazado(resto: String): String? =
        listOf(REGEX_FIN_COMERCIO, REGEX_RECHAZO, REGEX_MOTIVO).mapNotNull { it.find(resto)?.range?.first }
            .minOrNull().let { fin -> if (fin == null) resto else resto.take(fin) }
            .trim().trimEnd('.', '!', '?', ':').let(::sinProcesador).ifBlank { null }

    /**
     * Prueba el título y el cuerpo por separado antes de probar los dos
     * juntos. Como el regex de comercio es ".+" greedy, si el pago viene en
     * el título y el cuerpo es un boilerplate ("Con tu tarjeta Personal Pay"),
     * parsear el texto concatenado mete ese boilerplate en la descripción
     * (y "Personal" termina categorizando el gasto como Servicios).
     */
    fun parsearNotificacion(titulo: String, texto: String): GastoDetectado? =
        parsear(titulo) ?: parsear(texto) ?: parsear("$titulo $texto".trim())

    fun parsear(texto: String): GastoDetectado? {
        val match = REGEX_PAGO.find(texto.conEspaciosComunes()) ?: return null
        return armarGasto(match, comercio = match.groupValues[4])
    }

    /**
     * "3 USD en COMERCIO." o "Tu compra de 3 USD en COMERCIO ...". Se usa solo con
     * AstroPay: en otras billeteras esas frases pueden avisar otra cosa. Si dice que
     * terminó en algo que no es una aprobación ("fue cancelada"), no es un gasto.
     */
    fun parsearAstroPay(texto: String): GastoDetectado? {
        val match = REGEX_ASTROPAY.find(texto.conEspaciosComunes()) ?: return null
        // Sin moneda no se sabe qué se está guardando.
        if (match.groupValues[1].isEmpty() && match.groupValues[3].isEmpty()) return null
        val resto = match.groupValues[4]
        if (REGEX_DESTINO_PROPIO.matches(resto)) return null // "5 USD en tu cuenta"
        val fin = REGEX_FIN_COMERCIO.find(resto)
        val estado = fin?.groupValues?.get(1).orEmpty()
        if (estado.isNotEmpty() && !REGEX_ESTADO_APROBADO.matches(estado)) return null
        return armarGasto(match, comercio = if (fin == null) resto else resto.take(fin.range.first))
    }

    /** Compra con tarjeta de Santander: el monto va en el título y el comercio en el texto. */
    fun parsearSantander(titulo: String, texto: String): GastoDetectado? {
        val match = REGEX_SANTANDER.find("$titulo $texto".conEspaciosComunes()) ?: return null
        return armarGasto(match, comercio = match.groupValues[4])
    }

    /** Transferencia enviada a otra persona; la descripción es el destinatario. */
    fun parsearTransferencia(texto: String): GastoDetectado? {
        val match = REGEX_TRANSFERENCIA.find(texto.conEspaciosComunes()) ?: return null
        val destinatario = match.groupValues[4].split(REGEX_FIN_DESTINATARIO, limit = 2).first()
        if (REGEX_DESTINO_PROPIO.matches(destinatario)) return null
        return armarGasto(match, comercio = destinatario)
    }

    /**
     * Un pago que dice el monto pero no en qué comercio fue. Si tampoco lo dice el
     * título ("Compraste en X"), queda como [SIN_COMERCIO] para que lo complete el
     * usuario. Probar antes los otros: reconocen el comercio.
     */
    fun parsearPagoSinComercio(titulo: String, texto: String): GastoDetectado? {
        val match = listOf(titulo, texto).map { it.conEspaciosComunes() }.firstNotNullOfOrNull {
            REGEX_PAGO_SIN_COMERCIO.find(it)
                ?: REGEX_COMPRA_APROBADA.find(it)
                    ?.takeIf { compra -> REGEX_ESTADO_APROBADO.matches(compra.groupValues[4]) }
        } ?: return null
        // "Pagaste 3 cuotas": sin moneda, el número puede ser otra cosa.
        if (match.groupValues[1].isEmpty() && match.groupValues[3].isEmpty()) return null
        return armarGasto(match, comercio = parsearCompraSinMonto(titulo) ?: SIN_COMERCIO)
            ?.takeIf { it.monto > 0 }
    }

    private fun armarGasto(match: MatchResult, comercio: String): GastoDetectado? {
        val (antes, crudo, despues) = match.groupValues.drop(1)
        val monto = parsearMonto(crudo) ?: return null
        val descripcion = sinProcesador(comercio.trim().trimEnd('.', '!', '?'))
        if (descripcion.isBlank()) return null
        // "$10 USD": el código manda sobre el signo, que solo no dice qué moneda es.
        return GastoDetectado(monto, descripcion, parsearMoneda(despues.ifEmpty { antes }))
    }

    private fun parsearMoneda(crudo: String): Moneda {
        val moneda = crudo.uppercase()
        return when {
            moneda.startsWith("US") || moneda.startsWith("U$") || moneda.startsWith("D") -> Moneda.USD
            moneda.startsWith("E") || moneda == "€" -> Moneda.EUR
            else -> Moneda.ARS
        }
    }

    // Los montos formateados suelen traer espacios duros, que \s no reconoce.
    private fun String.conEspaciosComunes(): String = replace('\u00A0', ' ').replace('\u202F', ' ')

    /** Devuelve el nombre del comercio si el texto es una "compra sin monto", o null. */
    fun parsearCompraSinMonto(texto: String): String? {
        val match = REGEX_COMPRA_SIN_MONTO.find(texto) ?: return null
        val descripcion = sinProcesador(match.groupValues[1].trim().trimEnd('.', '!', '?'))
        return descripcion.ifBlank { null }
    }

    // Acepta el formato argentino ("1.500,50") y el inglés ("1,500.50", "2.0").
    // Si hay un solo separador, es de miles cuando lo siguen tres cifras.
    private fun parsearMonto(texto: String): Double? {
        val crudo = texto.trimEnd('.', ',') // el punto que cierra la oración
        val ultimo = crudo.indexOfLast { it == '.' || it == ',' }
        if (ultimo == -1) return crudo.toDoubleOrNull()
        val separador = crudo[ultimo]
        val otro = if (separador == '.') ',' else '.'
        val entero = crudo.take(ultimo)
        val decimales = crudo.drop(ultimo + 1)
        val esDeMiles = otro !in entero &&
            (separador in entero || (decimales.length == 3 && entero.trimStart('0').isNotEmpty()))
        return if (esDeMiles) {
            crudo.replace(separador.toString(), "").toDoubleOrNull()
        } else {
            "${entero.replace(otro.toString(), "")}.$decimales".toDoubleOrNull()
        }
    }
}

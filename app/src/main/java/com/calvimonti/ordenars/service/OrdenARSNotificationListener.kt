package com.calvimonti.ordenars.service

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.calvimonti.ordenars.data.repository.PreferenciasRepository
import com.calvimonti.ordenars.data.repository.SuscripcionRepository
import com.calvimonti.ordenars.domain.model.Gasto
import com.calvimonti.ordenars.domain.model.OrigenGasto
import com.calvimonti.ordenars.domain.model.PagoRechazado
import com.calvimonti.ordenars.domain.model.SIN_COMERCIO
import com.calvimonti.ordenars.domain.model.esNombrePropio
import com.calvimonti.ordenars.domain.usecase.CategorizarGastoUseCase
import com.calvimonti.ordenars.domain.usecase.CategorizarTransferenciaUseCase
import com.calvimonti.ordenars.domain.usecase.RegistrarGastoUseCase
import com.calvimonti.ordenars.domain.usecase.RegistrarRechazoUseCase
import com.calvimonti.ordenars.domain.usecase.VerificarAlertaPresupuestoUseCase
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Escucha TODAS las notificaciones que llegan al teléfono (una vez que el
 * usuario habilita "Acceso a notificaciones" para OrdenARS en los Ajustes
 * del sistema — Android no permite pedir este permiso con un diálogo común,
 * hay que ir a Ajustes). Filtra por [BILLETERAS_CONOCIDAS], intenta parsear
 * un gasto con [NotificationParser] y, si matchea, lo categoriza y guarda.
 */
@AndroidEntryPoint
class OrdenARSNotificationListener : NotificationListenerService() {

    @Inject lateinit var categorizarGastoUseCase: CategorizarGastoUseCase
    @Inject lateinit var categorizarTransferenciaUseCase: CategorizarTransferenciaUseCase
    @Inject lateinit var registrarGastoUseCase: RegistrarGastoUseCase
    @Inject lateinit var registrarRechazoUseCase: RegistrarRechazoUseCase
    @Inject lateinit var verificarAlertaPresupuestoUseCase: VerificarAlertaPresupuestoUseCase
    @Inject lateinit var preferenciasRepository: PreferenciasRepository
    @Inject lateinit var suscripcionRepository: SuscripcionRepository
    @Inject lateinit var notificadorCompraDetectada: NotificadorCompraDetectada

    // onNotificationPosted no es suspend, así que necesitamos un scope propio
    // para poder llamar a los use cases (que sí son suspend porque tocan Room).
    private val scopeServicio = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        super.onNotificationPosted(sbn)

        val paquete = paqueteSimulado(sbn.packageName, sbn.tag) ?: sbn.packageName
        val nombreBilletera = BILLETERAS_CONOCIDAS[paquete]
            ?: BILLETERAS_DE_PRUEBA[paquete]
            ?: return

        val extras = sbn.notification.extras
        val titulo = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val texto = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val textoCompleto = "$titulo $texto".trim()
        if (textoCompleto.isBlank()) return

        // Antes de buscar el monto: un rechazo no es un gasto, ni tampoco una
        // "compra sin monto" para avisarle al usuario. Si es de una suscripción, se ve en ella.
        if (NotificationParser.esRechazo(titulo, texto)) {
            val rechazo = NotificationParser.parsearRechazo(titulo, texto) ?: return
            scopeServicio.launch {
                if (!preferenciasRepository.billeteraHabilitada(paquete).first()) return@launch
                registrarRechazoUseCase(
                    PagoRechazado(
                        descripcion = rechazo.comercio,
                        monto = rechazo.monto,
                        moneda = rechazo.moneda,
                        fecha = fechaDeAviso(sbn.packageName, sbn.postTime),
                        nombreBilletera = nombreBilletera,
                        textoOriginal = textoCompleto
                    )
                )
            }
            return
        }

        val gastoDetectado = NotificationParser.parsearNotificacion(titulo, texto)
            ?: when (paquete) {
                PAQUETE_ASTROPAY -> NotificationParser.parsearAstroPay(texto)
                PAQUETE_SANTANDER -> NotificationParser.parsearSantander(titulo, texto)
                else -> null
            }
        val transferencia = if (gastoDetectado == null) {
            NotificationParser.parsearTransferencia(textoCompleto)
        } else {
            null
        }
        val detectado = gastoDetectado
            ?: transferencia
            ?: NotificationParser.parsearPagoSinComercio(titulo, texto)
        if (detectado != null) {
            scopeServicio.launch {
                val habilitada = preferenciasRepository.billeteraHabilitada(paquete).first()
                if (!habilitada) return@launch

                val categoria = if (transferencia != null) {
                    // Pasar plata entre cuentas propias no es un gasto.
                    val nombrePropio = preferenciasRepository.nombrePropio().first()
                    if (esNombrePropio(transferencia.descripcion, nombrePropio)) return@launch
                    categorizarTransferenciaUseCase(transferencia.descripcion)
                } else {
                    // "Sin comercio" no dice nada sobre la categoría.
                    categorizarGastoUseCase(detectado.descripcion.takeIf { it != SIN_COMERCIO }.orEmpty())
                }
                registrarGastoUseCase(
                    Gasto(
                        monto = detectado.monto,
                        descripcion = detectado.descripcion,
                        categoria = categoria,
                        fecha = fechaDeAviso(sbn.packageName, sbn.postTime),
                        origen = OrigenGasto.NOTIFICACION,
                        nombreBilletera = nombreBilletera,
                        textoOriginal = textoCompleto,
                        moneda = detectado.moneda,
                        suscripcion = suscripcionRepository.esSuscripcion(
                            detectado.descripcion, esTransferencia = transferencia != null
                        )
                    )
                )
                verificarAlertaPresupuestoUseCase(categoria)
            }
            return
        }

        // Sin monto en el texto (confirmado con Personal Pay): no hay nada que guardar todavía, pero avisamos con
        // una notificación para que el usuario complete el monto a mano.
        // Ojo: se parsea SOLO el título, no textoCompleto — el cuerpo suele
        // ser un boilerplate genérico ("Con tu tarjeta Personal Pay") sin
        // relación al comercio, y como el regex es ".+" greedy, si se le
        // pasa el texto concatenado se lo come entero de yapa (mismo motivo
        // por el que el pago con monto usa parsearNotificacion).
        val comercio = NotificationParser.parsearCompraSinMonto(titulo) ?: return
        scopeServicio.launch {
            val habilitada = preferenciasRepository.billeteraHabilitada(paquete).first()
            if (!habilitada) return@launch

            val categoria = categorizarGastoUseCase(comercio)
            notificadorCompraDetectada.notificar(descripcion = comercio, categoria = categoria)
        }
    }

    companion object {
        private const val PAQUETE_ASTROPAY = "com.astropaycard.android"
        private const val PAQUETE_SANTANDER = "ar.com.santander.rio.mbanking"

        // Package names verificados contra Play Store.
        val BILLETERAS_CONOCIDAS = mapOf(
            // Billeteras y bancos con presencia fuerte en Argentina
            "ar.com.personalpay" to "Personal Pay",
            "com.tarjetanaranja.ncuenta" to "Naranja X",
            "com.mercadopago.wallet" to "Mercado Pago",
            PAQUETE_SANTANDER to "Santander",
            "com.bbva.nxt_argentina" to "BBVA",
            "com.mosync.app_Banco_Galicia" to "Galicia",
            "ar.com.bna.digital" to "Banco Nación",
            "ar.com.bancoprovincia.CuentaDNI" to "Cuenta DNI",
            "ar.com.bancar.uala" to "Ualá",
            "com.brubank" to "Brubank",
            "com.playdigital.modo" to "MODO",
            // Apps de cripto / dólar digital
            "com.applemoncash" to "Lemon Cash",
            "com.belo.android" to "Belo",
            "com.bitso.wallet" to "Bitso",
            "com.binance.dev" to "Binance",
            "com.dolarapp" to "ARQ",
            "com.dukascopy.bank" to "Dukascopy",
            "com.azc.azcoiner" to "AZCoiner",
            PAQUETE_ASTROPAY to "AstroPay",
            // Otras formas de pago / transferencias
            "com.global66.cards" to "Global66",
            "com.transferwise.android" to "Wise",
            "com.samsung.android.spay" to "Samsung Pay",
            "com.sube.app" to "SUBE"
        )
    }
}

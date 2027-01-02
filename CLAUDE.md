# Consumos (fork de OrdenARS, de jsmdevs)

La app se llama "Consumos" para el usuario. El repo, el paquete y el código siguen diciendo OrdenARS. No cambiar
`applicationId`, `ordenars.db`, `preferencias_ordenars` ni el `FORMATO` de la copia: se perderían los datos o las copias viejas.
El logotipo está en `ic_launcher_*`, `ic_notificacion` y `LogoConsumos.kt`: si cambia uno, cambiar los tres.

App Android que registra gastos leyendo las notificaciones de billeteras y bancos argentinos.
Fork de `ErosCalvimonti/OrdenARS`, tomado en el commit `ef990af`. Responder en español rioplatense.

Este repo es público: no subir notificaciones reales con datos personales, claves ni keystores.

## Compilar y probar

- Tests: `./gradlew testDebugUnitTest`
- APK: `./gradlew assembleDebug` (JDK 17, Android SDK 35)
- Cada push a `main` corre los tests y sube el APK como artefacto `OrdenARS-debug` en GitHub Actions.
  Para cambios solo de documentación, agregar `[skip ci]` al mensaje del commit.

- Simular un aviso en debug: `adb shell "cmd notification post -t AstroPay AstroPay-1 '3 USD en TIENDA.'"`.
  La etiqueta (`AstroPay-1`) elige la billetera; cambiar el número en cada aviso.
- Solo en debug, Configuración carga y borra consumos de ejemplo (`app/src/debug/.../Ejemplos.kt`) y simula otra fecha
  (`FechaSimulada.kt`). Para saber qué día es, usar siempre `data/Reloj.kt`, no `System.currentTimeMillis()` ni `LocalDate.now()`.

## Dónde está cada cosa

Base: `app/src/main/java/com/calvimonti/ordenars/`

- `service/OrdenARSNotificationListener.kt`: recibe las notificaciones y filtra por `BILLETERAS_CONOCIDAS`.
- `service/NotificationParser.kt`: extrae monto y comercio con regex, y detecta pagos rechazados (`esRechazo`).
- `domain/model/Gasto.kt`, `data/local/entity/GastoEntity.kt`: modelo y tabla.
- `domain/model/Moneda.kt`: ARS, USD (incluye USDC) y EUR. Los totales nunca mezclan monedas (`totalPorMoneda`,
  `resumirPorMoneda`) y los presupuestos cuentan solo pesos (`soloEnPesos`).
- `data/local/`, `di/AppModule.kt`: Room, versión 7. Las migraciones son automáticas. La de 1 a 2 agrega `gastos.moneda`,
  `gastos.comercio`, `categorias_recordadas` y `comercios`.
- `domain/model/Suscripcion.kt`: arma cada suscripción (período, próximo cobro, estado) con sus pagos. Lo que el usuario
  corrige va en `ajustes_suscripciones`. Los servicios que entran solos como suscripción llevan `suscripcion = true` en
  `LogosDeComercios.kt`: esa lista se eligió a mano, no agregar otros sin preguntar.
  Los pagos del mismo servicio se agrupan con `claveDeServicio`, aunque cada billetera escriba distinto el comercio.
- `domain/model/PagoRechazado.kt`, `RegistrarRechazoUseCase.kt`: pagos rechazados, solo de suscripciones y en su propia
  tabla. No son gastos: nunca suman.
- `domain/usecase/CambiarCategoriaUseCase.kt`, `CategorizarGastoUseCase.kt`, `CategorizarTransferenciaUseCase.kt`: la categoría
  que el usuario elige para un comercio o destinatario se recuerda y gana sobre las palabras clave.
- `domain/model/Comercio.kt`, `EditarComercioUseCase.kt`: nombre y logo que el usuario le pone a un comercio, por
  `claveDeConsumo()`. Un pago sin comercio se guarda como `SIN_COMERCIO` y su nombre vale solo para ese gasto.
- `ui/components/Logos.kt`: logos de las billeteras (`res/drawable-nodpi/billetera_*`), por nombre. Una billetera nueva
  necesita el suyo. `PrepararLogo.kt` achica la imagen elegida.
- `ui/components/LogosDeComercios.kt`: logos que trae la app para comercios conocidos (`comercio_*`). Gana el que eligió el
  usuario. El orden de la lista importa: lo específico va antes que la marca ("Google One" antes que "Google").
- `ui/theme/Color.kt`: colores por tema (claro y oscuro). Se usan solo dentro de un composable. Lo que va sobre `Primario`
  se pinta con `SobrePrimario`. Un color nuevo de categoría necesita su tono para cada tema en `TONOS_DE_CATEGORIA`.
- `data/repository/CategoriasDeFabrica.kt`, `domain/model/GrupoDeCategorias.kt`: las 38 categorías, sus grupos y los colores
  del gráfico. Una nueva necesita emoji con ícono en `Iconos.deCategoria()`, grupo y una migración que la agregue.
- `ui/components/Iconos.kt`: íconos de línea. Las categorías de fábrica se guardan con su emoji y se muestran con su ícono;
  las del usuario muestran el emoji.
- `domain/model/MediosDePago.kt`: el medio de pago de un gasto manual se guarda en `nombreBilletera` (también Efectivo y Tarjeta).
- `domain/model/NombrePersona.kt`: reconoce transferencias al propio usuario. Su nombre se carga en Configuración:
  no ponerlo en el código, los tests ni el PR.
- `domain/usecase/CopiaSeguridadUseCase.kt`, `data/copia/`: copia de seguridad en JSON (exportar e importar) y CSV.
  Todo dato nuevo que el usuario cargue tiene que entrar en la copia.
- Más detalle en `docs/ARQUITECTURA.md`.

## Reglas del proyecto

- No subir claves al repo ni exponer los secretos de firma a los pull requests.
- No agregar el permiso `INTERNET` ni librerías de red, analítica o publicidad: los datos quedan en el teléfono.
- Mantener `android:allowBackup="false"`.
- No procesar notificaciones de apps fuera de la lista blanca.
- Todo cambio del esquema de Room necesita subir la versión y una migración que conserve los gastos.
- Todo cambio del parser va con tests en `NotificationParserTest.kt`.

## Hecho

- Revisión de seguridad del código en `ef990af`: no se encontró código malicioso ni de red.
- Copia de seguridad desactivada (`4038dc2`). Ese APK compiló y pasó los tests.

## Pendiente

1. **Avisos reales de otras billeteras.** Se vieron los de AstroPay (`parsearAstroPay`) y, de Santander, las
   transferencias y las compras con tarjeta (`parsearSantander`). En ARQ (`com.dolarapp`, antes DolarApp), un "$" solo se guarda como pesos: falta ver un aviso real.
   Pedir los textos sin datos personales.
2. **Firma fija.** El código y el workflow ya firman `OrdenARS-firmado` en cada push a `main` (ver `docs/FIRMA.md`).
   Los secretos ya están cargados. Falta comprobar que una actualización se instale sin desinstalar (la 0.1.0 es la primera).
   `versionCode` tiene que subir en cada actualización: Android no instala encima uno menor. `versionName` es solo el texto
   visible: el APK original decía 1.0 (código 1) y el dueño pidió seguir con 0.1.0 (código 2).
3. **CSV exportados.** Quedan en el almacenamiento de la app aunque se borre el historial.

## Sin verificar

- Los textos reales de los pagos rechazados: solo se vio uno, de AstroPay. El resto de las palabras de `esRechazo` son supuestas.
- Los permisos del APK final (solo se revisó el manifiesto del código, no el combinado con las dependencias).
- Que `gradle/wrapper/gradle-wrapper.jar` sea el oficial: comparar su SHA-256 con el publicado por Gradle.
- El funcionamiento en un celular real.

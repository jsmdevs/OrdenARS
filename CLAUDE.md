# OrdenARS (fork de jsmdevs)

App Android que registra gastos leyendo las notificaciones de billeteras y bancos argentinos.
Fork de `ErosCalvimonti/OrdenARS`, tomado en el commit `ef990af`. Responder en español rioplatense.

Este repo es público: no subir notificaciones reales con datos personales, claves ni keystores.

## Compilar y probar

- Tests: `./gradlew testDebugUnitTest`
- APK: `./gradlew assembleDebug` (JDK 17, Android SDK 35)
- Cada push a `main` corre los tests y sube el APK como artefacto `OrdenARS-debug` en GitHub Actions.
  Para cambios solo de documentación, agregar `[skip ci]` al mensaje del commit.

## Dónde está cada cosa

Base: `app/src/main/java/com/calvimonti/ordenars/`

- `service/OrdenARSNotificationListener.kt`: recibe las notificaciones y filtra por `BILLETERAS_CONOCIDAS`.
- `service/NotificationParser.kt`: extrae monto y comercio con regex, y detecta pagos rechazados (`esRechazo`).
- `domain/model/Gasto.kt`, `data/local/entity/GastoEntity.kt`: modelo y tabla.
- `data/local/`, `di/AppModule.kt`: Room. No hay migraciones todavía.
- `ui/screens/configuracion/ConfiguracionViewModel.kt`: exportación a CSV.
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

1. **Dólares.** `NotificationParser` lee `$10.50` como 1050, porque borra todos los puntos, e ignora
   `USD 10`, `US$10,50` y `10.50 USDC`. `Gasto` no guarda la moneda.
   Falta: reconocer USD/USDC, guardar la moneda (con migración), y separar por moneda los totales,
   las estadísticas, los presupuestos y el CSV.
   Antes de cerrar las regex, pedir textos de notificaciones reales de compras en dólares, sin datos personales.
2. **Firma fija.** El código y el workflow ya firman `OrdenARS-firmado` en cada push a `main` (ver `docs/FIRMA.md`).
   Los secretos ya están cargados. Falta comprobar que una actualización se instale sin desinstalar (la 1.1 es la primera).
   Subir `versionCode` y `versionName` en cada actualización.
3. **CSV exportados.** Quedan en el almacenamiento de la app aunque se borre el historial.

## Sin verificar

- Los textos reales de los pagos rechazados: las palabras de `esRechazo` son supuestas. Ajustarlas con avisos reales.
- Los permisos del APK final (solo se revisó el manifiesto del código, no el combinado con las dependencias).
- Que `gradle/wrapper/gradle-wrapper.jar` sea el oficial: comparar su SHA-256 con el publicado por Gradle.
- El funcionamiento en un celular real.

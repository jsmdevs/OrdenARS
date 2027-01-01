# Firma del APK

Android solo instala una actualización encima de la app anterior si las dos tienen la misma firma.
Por eso cada push a `main` genera `OrdenARS-firmado`, firmado siempre con la misma clave.
La clave no está en el repo: vive en GitHub Secrets y en la copia de respaldo del dueño.

## 1. Crear la clave (una sola vez)

Hace falta `keytool`, que viene con cualquier JDK y con Android Studio (carpeta `jbr/bin`).
Ejecutarlo fuera de la carpeta del repo:

```
keytool -genkeypair -keystore ordenars.p12 -storetype PKCS12 -alias ordenars -keyalg RSA -keysize 4096 -validity 10000 -dname "CN=OrdenARS"
```

Pide una contraseña y la confirmación. El alias tiene que ser `ordenars`.
El `CN` queda visible en el APK, así que no conviene poner datos personales.

## 2. Pasar el archivo a texto

Deja el contenido en el portapapeles:

- Windows (PowerShell): `[Convert]::ToBase64String([IO.File]::ReadAllBytes("$PWD\ordenars.p12")) | Set-Clipboard`
- macOS: `base64 -i ordenars.p12 | pbcopy`
- Linux: `base64 -w0 ordenars.p12 | xclip -selection clipboard`

Base64 no es cifrado: ese texto equivale al archivo de la clave.

## 3. Cargar los secretos

En el repo: **Settings > Secrets and variables > Actions > New repository secret**.

| Nombre | Valor |
|---|---|
| `ORDENARS_KEYSTORE_BASE64` | El texto del paso 2 |
| `ORDENARS_KEYSTORE_PASSWORD` | La contraseña del paso 1 |

## 4. Guardar un respaldo

Guardar `ordenars.p12` y la contraseña en un lugar seguro, por ejemplo un gestor de contraseñas.
GitHub no deja volver a leer un secreto. Si se pierde la clave, no se puede actualizar la app
instalada: hay que desinstalarla y se pierden los gastos.

## Qué APK instalar

- `OrdenARS-firmado`: el de uso diario. No es depurable ni incluye la billetera de prueba.
- `OrdenARS-debug`: solo para desarrollo. Su firma cambia, así que no sirve para actualizar.

Pasar de un APK de debug al firmado obliga a desinstalar una vez, y eso borra los gastos cargados.

## Compilar firmado en la computadora

Definir `ORDENARS_KEYSTORE_FILE` (ruta absoluta al `.p12`) y `ORDENARS_KEYSTORE_PASSWORD`, y correr
`./gradlew assembleRelease`. Sin esas variables el APK de release sale sin firmar.

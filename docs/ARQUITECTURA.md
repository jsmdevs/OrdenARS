# Arquitectura de OrdenARS

Este documento describe cómo está organizado el código y por qué se tomaron
las decisiones principales. Para la especificación funcional completa ver
[`REQUERIMIENTOS.md`](./REQUERIMIENTOS.md).

---

## Visión general

OrdenARS sigue **MVVM + Clean Architecture** con cinco paquetes de primer nivel:

```
com.calvimonti.ordenars/
├── data/            # Persistencia: Room (entities, DAOs, DB) + repositorios + DataStore
├── domain/          # Modelos de dominio y casos de uso (sin dependencias de Android UI)
├── ui/              # Pantallas Compose, ViewModels, navegación, componentes y tema
├── service/         # NotificationListenerService, parser y notificadores
└── di/              # Módulos de Hilt
```

```mermaid
flowchart LR
    subgraph UI["ui/"]
        S[Screens<br/>Compose] --> VM[ViewModels<br/>StateFlow]
    end
    subgraph DOMAIN["domain/"]
        UC[Use cases]
        M[Modelos]
    end
    subgraph DATA["data/"]
        R[Repositorios] --> DAO[DAOs Room]
        R --> DS[DataStore]
        DAO --> DB[(SQLite)]
    end
    subgraph SERVICE["service/"]
        L[NotificationListener] --> P[NotificationParser]
    end

    VM --> UC
    VM --> R
    UC --> R
    L --> UC
```

Reglas que se respetan en todo el código:

- La UI **nunca** toca la base de datos directamente: pasa por ViewModel → caso de uso / repositorio.
- El estado de cada pantalla se expone como `StateFlow`; la UI lo observa con `collectAsStateWithLifecycle`.
- Room devuelve `Flow`, así que cualquier cambio en la base (por ejemplo, un gasto detectado en segundo plano) se refleja solo en la UI.
- Todo el acceso a disco corre en coroutines, fuera del hilo principal.

---

## Detección automática de gastos

El corazón de la app es `OrdenARSNotificationListener`, un
`NotificationListenerService` que Android invoca cada vez que llega una
notificación al dispositivo.

```mermaid
sequenceDiagram
    participant B as Billetera (ej. Mercado Pago)
    participant A as Android
    participant L as OrdenARSNotificationListener
    participant P as NotificationParser
    participant C as CategorizarGastoUseCase
    participant R as RegistrarGastoUseCase
    participant DB as Room

    B->>A: Notificación "Pagaste $1.500 en Rappi"
    A->>L: onNotificationPosted(sbn)
    L->>L: ¿package en BILLETERAS_CONOCIDAS y habilitado?
    L->>P: parsearNotificacion(título, texto)
    alt Pago con monto
        P-->>L: GastoDetectado(1500.0, "Rappi")
        L->>C: categorizar("Rappi") → Comida
        L->>R: registrar gasto (origen = NOTIFICACION)
        R->>DB: insert + verificar alerta de presupuesto
    else Compra sin monto ("Compraste en …")
        P-->>L: nombre del comercio
        L->>A: Notificación propia "Tocá para cargar el monto"
    else No matchea
        P-->>L: null (se ignora)
    end
```

Puntos clave:

- **Lista blanca de billeteras.** Solo se procesan notificaciones de 23 apps de
  billeteras/bancos argentinos con package names verificados contra Play Store
  (`BILLETERAS_CONOCIDAS`). Todo lo demás se descarta sin leerse.
- **Parser conservador.** `NotificationParser` solo reconoce patrones
  explícitos de pago. Saldos, promociones o transferencias entrantes no
  matchean a propósito: es preferible no registrar un gasto que registrar uno
  falso.
- **Título y cuerpo por separado.** `parsearNotificacion` prueba primero el
  título, después el cuerpo y recién al final los dos juntos. Como el comercio
  se captura con `.+`, parsearlos concatenados metía el boilerplate del cuerpo
  ("Con tu tarjeta Personal Pay") en la descripción.
- **Formato de montos argentino.** El punto separa miles y la coma es el
  decimal (`"1.500,50"` → `1500.50`).
- **Compra sin monto.** Algunas billeteras (confirmado con Personal Pay) avisan
  la compra sin incluir el monto. En ese caso la app publica su propia
  notificación que abre *Agregar gasto* con la categoría y la descripción ya
  precargadas.
- **Pago sin comercio.** "Pagaste $5.000" se guarda como "Sin comercio" para que el
  usuario le ponga nombre. Solo si el aviso dice que el pago se hizo y en qué moneda.

---

## Categorización

`CategorizarGastoUseCase` busca coincidencias (sin distinguir mayúsculas)
entre la descripción del comercio y las palabras clave de cada categoría. Si
ninguna coincide, el gasto va a **Otros**. Las categorías y sus palabras clave
son editables desde la app.

Las palabras clave de hasta 3 letras (`Dia`, `YPF`) tienen que aparecer como
palabra completa: como substring, `Dia` metía en Comida a "Radio Taxi",
"Claudia" o "Diario". Las más largas siguen siendo substring para no perder
descriptores de tarjeta pegados (`STEAMPOWERED.COM`, `RAPPI*RESTO`). Una
palabra clave vacía se ignora.

| Categoría | Palabras clave por defecto |
|---|---|
| 🍔 Comida | McDonald's, Rappi, PedidosYa, supermercado, Carrefour, Dia |
| 🚗 Transporte | SUBE, Uber, Cabify, nafta, peaje, YPF, Shell |
| 🎮 Entretenimiento | Netflix, Spotify, Steam, cine |
| 💡 Servicios | Edesur, Edenor, Metrogas, Telecom, Personal, Movistar |
| 💊 Salud | farmacia, médico, clínica, OSDE, Swiss Medical |
| 💼 Productividad | ChatGPT, OpenAI, Claude.ai, Notion, Microsoft 365 |
| 📦 Otros | (fallback) |

---

## Persistencia

### Room

| Tabla | Clave primaria | Contenido |
|---|---|---|
| `gastos` | `id` autogenerado | monto, moneda (`ARS` / `USD` / `EUR`), descripción, categoría, fecha (epoch ms), origen (`MANUAL` / `NOTIFICACION`), billetera, texto original, nombre puesto a un gasto sin comercio y si es una suscripción |
| `categorias` | `nombre` | ícono (emoji), color (hex) y palabras clave (JSON) |
| `presupuestos` | `categoria` + `mes` + `anio` | monto máximo |
| `categorias_recordadas` | `clave` (comercio o destinatario normalizado) | categoría que eligió el usuario |
| `comercios` | `clave` (la misma) | nombre y logo (JPEG de 192 px) que eligió el usuario |
| `suscripciones` | `clave` (la misma) | si el usuario eligió que los próximos gastos del comercio se guarden como suscripción o como compra única |
| `ajustes_suscripciones` | `clave` (la misma) | lo que el usuario corrigió de una suscripción: inicio del período, cada cuánto se cobra, en qué moneda está el precio y cuándo la dejó |
| `pagos_rechazados` | `id` autogenerado | intentos de cobro rechazados de una suscripción: comercio, monto (si el aviso lo dice), moneda, fecha y billetera |

Cada gasto tiene una sola categoría y, aparte, es una suscripción o una compra
única. Así ningún gasto suma dos veces en los gráficos ni en los presupuestos.

Si el usuario no eligió nada, `esSuscripcion` (en `SuscripcionRepository.kt`) toma como
suscripción los 17 servicios marcados con `suscripcion = true` en `LogosDeComercios.kt`.
Una transferencia no entra en esa regla: el destinatario puede ser una persona.

Del resto, `posiblesSuscripciones` busca los comercios que cobraron dos meses seguidos en
fechas cercanas (4 días) y un monto parecido (hasta 25 % de diferencia). La app pregunta
una vez por cada uno en la sección Suscripciones, y la respuesta se guarda como cualquier otra marca.

Una suscripción no se guarda: `suscripcionesDe` la arma con los gastos marcados del
mismo comercio. Los períodos se cuentan desde el primer pago, o desde el inicio que
eligió el usuario, así que un pago demorado no corre los siguientes. Tres días
después de la fecha esperada sin un pago, pasa a "Sin cobro en la fecha".

Los pagos del mismo servicio van juntos aunque cada billetera escriba distinto el comercio
("SPOTIFY" y "DLO*SPOTIFY"): `claveDeServicio` usa el comercio reconocido o, si la app no lo
conoce, el nombre que le puso el usuario. No une lo que cobran Google Play, Apple, Amazon y
otros intermediarios, porque pueden ser servicios distintos.

Un pago rechazado va en su propia tabla, así ningún total lo suma. Avisa mientras ese período
no esté pago, hasta 30 días después del último intento.

El precio original es el del último cobro en dólares o euros, o el que cargó el usuario si es
posterior. Con uno, los aumentos se buscan solo en esa moneda. Nada se convierte: la app no usa internet.

El esquema se exporta a [`app/schemas/`](../app/schemas) y está versionado
para poder escribir migraciones sin pérdida de datos.

### DataStore

`PreferenciasRepository` guarda las preferencias livianas: si ya se vio el
onboarding, el nombre del usuario, qué billeteras están deshabilitadas y qué alertas de presupuesto
ya se dispararon en el mes.

---

## Alertas de presupuesto

Cada vez que se registra un gasto (manual o automático),
`VerificarAlertaPresupuestoUseCase` calcula el porcentaje usado del
presupuesto de esa categoría en el mes. Al cruzar el **80 %** o el **100 %**:

1. Se muestra un aviso in-app en Inicio y en Presupuestos.
2. Si el permiso `POST_NOTIFICATIONS` está otorgado,
   `NotificadorAlertasPresupuesto` publica además una notificación push.

Cada combinación categoría + mes + umbral se dispara una sola vez.

---

## UI

- **Jetpack Compose + Material 3**, con tema claro y oscuro (o el del sistema) y la tipografía
  [Inter](https://rsms.me/inter/) (licencia OFL, ver [`licenses/`](../licenses)).
- **Navegación** con `NavHost` y barra inferior de 3 ítems (Inicio, Agregar,
  Historial). Estadísticas y Configuración se abren desde Inicio; Presupuestos,
  tocando una categoría o desde Configuración.
- **Gráficos** de torta y barras dibujados a mano con `Canvas` / `drawArc`, sin
  librerías de terceros (`ui/components/Charts.kt`).

---

## Decisiones de diseño

| Decisión | Motivo |
|---|---|
| Sin backend, sin login, 100 % offline | Privacidad: los datos financieros nunca salen del teléfono. |
| Categorización por palabras clave (no ML) | Predecible, editable por el usuario y sin dependencias. |
| El nombre de la categoría es su PK y no se puede renombrar | Gastos y presupuestos la referencian como texto; renombrar implicaría una cascada manual. |
| `POST_NOTIFICATIONS` se pide desde Configuración | Android solo permite pedirlo desde una `Activity`, nunca desde un `Service`. |
| Gráficos propios con `Canvas` | Control total del estilo y cero dependencias extra. |
| Strings en español argentino | Público objetivo de la app. |

# Cora en Cora — Android

App de finanzas personales: cuentas, tarjetas, créditos, movimientos, metas de ahorro y calendario de pagos. Los datos viven en **PostgreSQL** vía **Supabase** (Auth + PostgREST).

---

## Arquitectura

### Vista general

```
┌─────────────────────┐     HTTPS/HTTP      ┌──────────────────────────┐
│  CoraCoraAndroid    │ ◄──────────────────► │  Supabase                │
│  Activities + UI    │   Auth + PostgREST   │  Auth · REST · Postgres  │
└─────────┬───────────┘                      └──────────────────────────┘
          │  Supabase Kotlin SDK 3.x
          │  (auth-kt + postgrest-kt)
          ▼
┌─────────────────────┐
│  Capa de datos      │
│  *Repository.kt     │  ← consultas suspend, DTOs kotlinx.serialization
│  ProductBalanceLimits│  ← reglas de negocio (límites de gasto)
└─────────────────────┘
```

### Patrón en Android

Arquitectura **pragmática en capas** (sin MVVM en todas las pantallas):

| Capa | Ubicación | Responsabilidad |
|------|-----------|-----------------|
| **UI** | `ui/*/*Activity.kt`, layouts XML, adapters | Presentación, navegación, validación de formularios |
| **ViewModel** | Solo `HomeViewModel` | Estado del Home con `StateFlow` |
| **Repositorios** | `data/*Repository.kt` | Acceso a Supabase, reglas de negocio |
| **DTOs** | `data/dto/*.kt` | Serialización JSON ↔ Kotlin |
| **Mappers** | `*Mapper.kt` | DTOs → modelos de UI |
| **Auth** | `auth/AuthService.kt`, `AuthManager.kt` | Login/registro y sesión |
| **Config** | `config/SupabaseClient.kt`, `AppConfig.kt` | URL, anon key, cliente singleton |

Los repositorios se instancian en Activities (sin Hilt/Koin).

### Comunicación entre pantallas

Navegación **Activity → Activity** con `Intent`.

| Patrón | Uso |
|--------|-----|
| **Extra con ID** | Destino recarga desde API (`EXTRA_PRODUCT_ID`, etc.) |
| **Parcelable** | Flujo multi-paso (`ProductDraft`) |
| **Activity Result** | Recargar tras operación OK (`setResult(RESULT_OK)`) |
| **Flags de stack** | Auth limpia back stack hacia Home |

### Flujos principales

```
Splash → Login/Register → Home
                              ├─ Wallet → ProductDetail → PayCard
                              ├─ Goals → CreateGoal / ContributeGoal
                              ├─ Calendar
                              ├─ FAB → CreateMovement / Alta producto
                              └─ Ver detalles productos → Wallet
```

### Modelo de datos (resumen)

- `Producto_Financiero` es la entidad padre; cada producto tiene **una** de: `Cuenta`, `Tarjeta` o `Credito`.
- `Movimiento_Financiero` registra ingresos/egresos/transferencias.
- `Meta_Ahorro` se vincula a una `Cuenta` origen.
- RLS en Postgres limita filas por `auth.uid()`.

### DTOs parciales

PostgREST suele devolver **embeds incompletos**. Usar DTOs dedicados (`ProductoForGoalDto`, `TarjetaPaymentDto`, etc.) para evitar errores como *Field 'id_producto' is required*.

---

## Comunicación con el backend

La app no tiene backend propio: habla directo con **Supabase**.

1. **`local.properties`** define `SUPABASE_URL` y `SUPABASE_ANON_KEY` (no commitear).
2. **`app/build.gradle.kts`** los inyecta en `BuildConfig`.
3. **`SupabaseClient.kt`** crea el cliente con `Auth` y `Postgrest`.
4. Los repositorios usan `SupabaseClient.postgrest["Tabla"].select|insert|update`.

```kotlin
// config/SupabaseClient.kt
val client = createSupabaseClient(
    supabaseUrl = AppConfig.supabaseUrlValue,
    supabaseKey = AppConfig.supabaseAnonKeyValue
) {
    install(Auth)
    install(Postgrest)
}
```

### Endpoints que usa la app

| Servicio | Ruta típica |
|----------|-------------|
| Auth | `{SUPABASE_URL}/auth/v1/` |
| REST (tablas) | `{SUPABASE_URL}/rest/v1/` |

### Autenticación

- Email + contraseña vía Supabase Auth (`AuthService`).
- Metadata en registro: `nombre_usuario`, `apellido`.
- JWT en el SDK; RLS en la BD por `auth.uid()`.

### Repositorios principales

| Operación | Repositorio |
|-----------|-------------|
| Home | `HomeRepository` |
| Movimientos | `MovementRepository` (+ `ProductBalanceLimits`) |
| Metas | `GoalRepository` |
| Wallet / detalle | `WalletRepository` |
| Pago tarjeta | `CardPaymentRepository` |
| Calendario | `CalendarRepository` |

---

## Requisitos

- JDK 17
- Android Studio (Ladybug+) o CLI con Android SDK
- `minSdk 26`, `compileSdk 36`
- Instancia **Supabase** accesible desde el emulador/dispositivo (URL + anon key)

---

## Cómo correr la app

### 1. Credenciales Supabase

```bash
cp local.properties.example local.properties
```

Editar `local.properties`:

| Entorno | `SUPABASE_URL` |
|---------|----------------|
| Emulador Android | `http://10.0.2.2:8000` (si Supabase corre en tu PC) |
| Dispositivo físico | `http://<IP-LAN-del-host>:8000` |
| Supabase Cloud | `https://<project-ref>.supabase.co` |

`SUPABASE_ANON_KEY`: clave **anon/public** del proyecto (Dashboard → Settings → API, o tu entorno local).

### 2. Compilar e instalar

```bash
./gradlew assembleDebug
./gradlew installDebug
```

O abrir el proyecto en Android Studio y Run.

### 3. HTTP local

`android:usesCleartextTraffic="true"` permite HTTP hacia Supabase en red local (no aplica si usás solo HTTPS en cloud).

---

## Estructura del código

```
app/src/main/java/ufg/amb0/cora_cora_android/
├── auth/              Splash, Login, Register, AuthService
├── config/            SupabaseClient, AppConfig
├── data/              Repositorios, DTOs, ProductBalanceLimits
├── ui/
│   ├── home/
│   ├── wallet/
│   ├── goals/
│   ├── calendar/
│   ├── movement/
│   └── product/
└── CoraCoraApplication.kt
```

Diseños UI de referencia: `.stitch/designs/`.

---

## Stack técnico

| Componente | Versión |
|------------|---------|
| Kotlin | 2.0.21 |
| AGP | 8.10.1 |
| Supabase Kotlin | BOM 3.0.0 |
| Ktor Android | 3.0.0 |
| Coroutines | 1.8.1 |
| Material | 1.14.0 |

---

## Troubleshooting

| Problema | Solución |
|----------|----------|
| `SUPABASE_URL must be defined` | Crear `local.properties` con URL y anon key |
| App no conecta en emulador | Usar `10.0.2.2`, no `localhost` |
| `Field 'id_producto' is required` | DTO incompatible con select parcial; usar DTO dedicado |
| Login crash por drawable | `./gradlew clean assembleDebug` y reinstalar |

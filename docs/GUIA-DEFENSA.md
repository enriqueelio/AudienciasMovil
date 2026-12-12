# Guía de defensa — Audiencias Móvil

> Documento de estudio para la defensa técnica del **Proyecto Final Integrador (Opción 1)**.
> Curso CFP-400 — Universidad Católica Boliviana “San Pablo” · Consejo de la Magistratura.
>
> **Integrantes:** Luis Enrique Elio Marin · Marcos Rosas Callau · Danna Jimenez
>
> **Regla de oro:** cada integrante debe poder explicar *qué hizo*, *por qué lo hizo así* y *dónde está en el código*. No memorizar; entender el flujo.

---

## 1. Ficha rápida del proyecto

| Dato | Valor |
|---|---|
| Nombre | **Audiencias Móvil** |
| Propuesta elegida | **Opción 1 — Proyecto Final Audiencias Móvil KMP** (la otra propuesta era modificar SirejApp) |
| Objetivo | Consultar, buscar, filtrar y ver el detalle de audiencias judiciales; persistencia local + clima en vivo |
| Plataformas | Android e iOS con **UI 100 % compartida** (Compose Multiplatform) |
| Módulo principal | `shared/src/commonMain/kotlin/com/audiencias/movil/` |
| Persistencia | SQLDelight / SQLite (`audiencias.db`) |
| Red | Ktor Client + kotlinx.serialization → Open-Meteo |
| DI | Koin |
| Pruebas | **13 pruebas** (9 SQLDelight + 2 Ktor + 2 formato de fecha) |
| APK | `androidApp/build/outputs/apk/debug/androidApp-debug.apk` |
| Repositorio | _completar URL de GitHub_ |
| Video | _completar URL del video_ |

### Stack con versiones (por si preguntan)

Kotlin **2.5.0** · Compose Multiplatform **1.13.0** · Material 3 **1.13.0** · Ktor **3.6.2** ·
Koin **4.2.2** · SQLDelight **2.4.1** · AGP **9.3.1** · `minSdk 28`, `compileSdk 37`.

---

## 2. Pitch de 60 segundos (para abrir la defensa)

> “Audiencias Móvil es una aplicación Android e iOS desarrollada con Kotlin Multiplatform y Compose Multiplatform para el Consejo de la Magistratura. Permite consultar la agenda de audiencias judiciales, buscar por código, juzgado o sala, filtrar por estado y ver el detalle de cada audiencia. Toda la interfaz y la lógica están compartidas en `commonMain`: usamos SQLDelight para persistencia local, Ktor para consumir el clima de Open-Meteo, Koin para inyección de dependencias y una arquitectura Clean con MVVM y StateFlow. El proyecto compila, genera APK y tiene 13 pruebas automatizadas.”

---

## 3. Cómo se evalúa (rúbrica de la Opción 1)

| Criterio | Puntos | Dónde está la evidencia |
|---|---:|---|
| Interfaz de Usuario (Compose) | 25 | `presentation/`: `HearingListScreen`, `HearingCard`, `StatusBadge`, `WeatherCard`, `HearingDetailScreen`; Material 3; buscador; chips; Master-Detail; estados Cargando/Éxito/Vacío/Error |
| Arquitectura limpia KMP | 20 | `domain/`, `data/`, `di/`, `presentation/` dentro de `commonMain`; sin `android.*` ni `java.*` en común |
| Peticiones HTTP (Ktor) | 20 | `data/remote/WeatherApi.kt`, `OpenMeteoDto.kt`, `KtorWeatherRepository.kt`, `NetworkModule.kt`, `WeatherViewModel` con reintento |
| SQLDelight y Koin | 25 | `Hearing.sq`, `SqlDelightHearingRepository`, `DriverFactory` expect/actual, módulos Koin |
| Video y documentación | 10 | Video de 8–12 min con los 3 integrantes + `README.md` |
| Pruebas unitarias (extra) | +10 | 13 pruebas en `commonTest` y `androidHostTest` |

**Mensaje clave:** la app cubre los 100 puntos base y busca los 10 extra con pruebas.

---

## 4. Arquitectura en un minuto

```text
androidApp/MainActivity ─┐
                         ├──> shared/commonMain/presentation/App.kt
iosApp/ContentView ──────┘             │
                                       ├── HearingListScreen (Compose)
                                       │        │ koinViewModel()
                                       │   HearingListViewModel
                                       │        │
                                       │   HearingRepository (interfaz)
                                       │        │
                                       │   SqlDelightHearingRepository
                                       │        │
                                       │   AudienciasDatabase (SQLite)
                                       │
                                       └── WeatherCard
                                                │ koinViewModel()
                                           WeatherViewModel
                                                │
                                           WeatherRepository (interfaz)
                                                │
                                           KtorWeatherRepository
                                                │
                                           WeatherApi → Open-Meteo
```

### Capas y responsabilidades

| Capa | Archivos clave | Responsabilidad |
|---|---|---|
| **domain** | `Hearing.kt`, `HearingStatus`, `Weather.kt`, `WeatherCode.kt`, `HearingRepository.kt`, `WeatherRepository.kt` | Modelos inmutables y contratos. No conoce Compose, SQLite ni Ktor. |
| **data** | `SqlDelightHearingRepository.kt`, `InMemoryHearingRepository.kt`, `KtorWeatherRepository.kt`, `WeatherApi.kt`, `OpenMeteoDto.kt`, `DriverFactory.kt` | Implementa los contratos: SQLite, HTTP, mapeo DTO → dominio. |
| **di** | `Koin.kt`, `PlatformModule.kt`, `DatabaseModule.kt`, `RepositoryModule.kt`, `NetworkModule.kt`, `AppModule.kt` | Construye el grafo de dependencias. |
| **presentation** | `App.kt`, `HearingListScreen.kt`, `HearingDetailScreen.kt`, `HearingCard.kt`, `StatusBadge.kt`, `WeatherCard.kt`, `HearingListViewModel.kt`, `WeatherViewModel.kt`, estados UI | UI Compose + estado + ViewModels. |

### Por qué esta arquitectura

- **Clean Architecture**: la UI no sabe si los datos vienen de SQLite o de una API; solo depende de interfaces del dominio.
- **MVVM + StateFlow**: el ViewModel retiene el estado y la UI lo observa; la pantalla no contiene lógica de negocio.
- **Todo en `commonMain`**: una sola implementación para Android e iOS; solo el arranque y los drivers son específicos de plataforma.

---

## 5. Flujos que deben saber explicar

### 5.1 Arranque de la app y Koin

1. **Android:** `AudienciasApplication.onCreate()` llama a `initKoin { androidLogger(); androidContext(...) }`.
   **iOS:** `iOSApp.swift` llama a `KoinKt.doInitKoin(configuration: nil)`.
2. `initKoin()` registra los módulos: `platformModule`, `databaseModule`, `repositoryModule`, `networkModule`, `appModule`.
3. `MainActivity` (Android) o `MainViewController()` (iOS) renderizan `App()`.
4. `HearingListScreen()` obtiene su ViewModel con `koinViewModel()`; `WeatherCard()` obtiene el suyo.

**Frase para la defensa:** “Koin resuelve el grafo: el ViewModel pide un `HearingRepository`, y Koin le entrega `SqlDelightHearingRepository`, que a su vez recibe la base de datos y el `DriverFactory` de la plataforma.”

### 5.2 Lista reactiva (SQLDelight → Flow → Compose)

```text
HearingListViewModel.uiState
  combine(snapshotFlow(query), snapshotFlow(statusFilter), retryTrigger)
    → flatMapLatest { repository.searchHearings(query, status) }
      → queries.searchHearings(...).asFlow().mapToList(Dispatchers.IO)
        → map { entidad → Hearing }
          → Success(lista) | Empty
            → collectAsStateWithLifecycle()
              → LazyColumn { HearingCard(...) }
```

- `asFlow().mapToList(Dispatchers.IO)`: SQLDelight convierte la consulta en un flujo que se re-emite cuando cambia la tabla, y la ejecuta en un hilo de E/S.
- `flatMapLatest`: al cambiar la búsqueda o el filtro, **cancela** la consulta anterior y lanza la nueva; evita resultados viejos.
- `stateIn(..., WhileSubscribed(5_000), Loading)`: mantiene el estado mientras la pantalla está visible y arranca en `Loading`.

### 5.3 Búsqueda y filtros

- El texto y el filtro viven en `HearingListViewModel` como `mutableStateOf`, con setters (`onQueryChange`, `onStatusFilterChange`).
- `snapshotFlow` convierte esos valores de Compose en un `Flow`.
- La consulta SQL busca en `code`, `court` y `location` con `LIKE`, y aplica `status` solo si no es `NULL`.
- `"Todas"` se traduce a `null` para no filtrar (`takeUnless { it == HearingStatus.ALL }`).
- El botón de limpiar (`X`) y “Restablecer filtros” vuelven a `""` + `"Todas"`.

### 5.4 Master-Detail sin librería de navegación

- `HearingListViewModel.selectedHearing: Hearing?` funciona como “ruta actual”.
- Si es `null`, se muestra la lista; si tiene valor, `HearingDetailScreen`.
- `onHearingSelected()` y `onBack()` cambian ese estado.
- **Ventaja:** menos dependencias y menos código para dos pantallas.
- **Tradeoff:** no hay integración con el botón Atrás del sistema; en la demo se usa “Volver a la lista”. Una mejora futura sería Navigation Compose o un `BackHandler`.

### 5.5 Clima (Ktor)

```text
WeatherViewModel.init → refresh()
  → WeatherRepository.getCurrentWeather()
    → WeatherApi.getCurrentWeather(-14.83, -64.9)
      → GET https://api.open-meteo.com/v1/forecast?latitude=...&longitude=...&current_weather=true
        → OpenMeteoResponse (DTO)
          → mapeo a Weather + weatherDescription(code)
            → WeatherUiState.Success | Error
              → WeatherCard
```

- `ContentNegotiation` + `Json { ignoreUnknownKeys = true }`: tolera campos nuevos de la API.
- `HttpTimeout`: 10 s para request, conexión y socket.
- El clima tiene **su propio ViewModel y su propio estado**. Si la API falla, la agenda local sigue funcionando y la tarjeta muestra “Clima no disponible” + “Reintentar”.

### 5.6 Errores y reintento

- La lista tiene `catch { emit(Error(...)) }` y un botón “Reintentar” que incrementa `retryTrigger`.
- `flatMapLatest` vuelve a suscribirse al repositorio, no solo repinta.
- El clima tiene `try/catch`, re-lanza `CancellationException` (buena práctica en corrutinas) y expone `Error`.

---

## 6. Decisiones técnicas y justificación (para preguntas “¿por qué?”)

| Decisión | Por qué | Tradeoff / mejora |
|---|---|---|
| KMP + Compose Multiplatform | Una sola UI y lógica para Android/iOS; menos duplicación y divergencia | iOS requiere Mac/Xcode para compilar |
| Clean Architecture en `commonMain` | Separación y testabilidad; el dominio no depende de frameworks | Más archivos para un proyecto pequeño |
| SQLDelight en vez de Room | Room es solo Android; SQLDelight es multiplataforma y genera código type-safe desde SQL | Curva inicial con `.sq` y drivers |
| `Flow` en los repositorios | La UI reacciona automáticamente a cambios en SQLite | Requiere entender corrutinas y `flatMapLatest` |
| Koin | DI pragmática, 100 % Kotlin, funciona en `commonMain`; `viewModelOf` integra con Compose | Errores de resolución ocurren en runtime, no en compilación |
| Ktor Client | Cliente HTTP multiplataforma con motores nativos (OkHttp/Darwin) | Más configuración que una librería específica |
| `dateTime` como `String` ISO-8601 | SQLite ordena cronológicamente como texto; sin dependencias de fechas en común | El formato se resuelve en presentación (`formatHearingDateTime`) |
| `status` como `String` + `HearingStatus` | Simplicidad para filtros y persistencia; los valores viven en constantes | Un `enum`/`sealed` daría más seguridad de tipos |
| Master-Detail con estado | Menos dependencias para dos pantallas | Falta manejo del botón Atrás del sistema |
| Datos semilla en `Hearing.sq` | La app abre con contenido demostrable sin backend | En producción vendrían de una API/servidor |
| Coordenadas fijas de Trinidad | La consigna permite una ciudad; evita permisos de ubicación | Se puede agregar selector de ciudad |

---

## 7. Demo en vivo (5 minutos) — paso a paso

> Ensayar al menos 3 veces. Tener la app ya instalada y abierta antes de la defensa.

1. **Pantalla principal (30 s).** Mostrar título, tarjeta de clima y lista de 6 audiencias.
   - Decir: “La agenda viene de SQLite; el clima, de Open-Meteo.”
2. **Búsqueda (40 s).** Escribir `trinidad` → quedan 3.
   - Explicar que busca en código, juzgado y sala.
3. **Filtro por estado (30 s).** Tocar `Programada` → quedan 2.
   - Explicar que búsqueda + filtro se combinan en SQL.
4. **Estado vacío (30 s).** Escribir `zzz` → “No se encontraron audiencias”.
   - Tocar “Restablecer filtros” → vuelve a 6.
5. **Detalle (45 s).** Abrir `AUD-2026-BEN-018`, mostrar código, juzgado, fecha/hora, sala, estado.
   - Volver con “Volver a la lista”.
6. **Clima (30 s).** Señalar temperatura, descripción y viento.
   - Si se quiere demostrar error: activar modo avión, tocar “Reintentar”, mostrar el estado de error, desactivar modo avión y reintentar. **Solo si el tiempo/la red lo permiten.**
7. **Pruebas (30 s).** Mostrar la salida de `.\gradlew.bat :shared:testAndroidHostTest` (mejor previamente ejecutada) o el reporte HTML.
8. **Cierre (15 s).** Repositorio y video en el README/PDF.

### Frases que conviene tener listas

- “La lista no se recarga manualmente: SQLDelight emite un nuevo `Flow` cuando cambia la base.”
- “El clima está aislado: si Open-Meteo falla, la agenda local no se cae.”
- “No hay lógica de negocio en la pantalla; la pantalla solo dibuja el estado que recibe del ViewModel.”

---

## 8. Reparto de la defensa (3 integrantes)

| Integrante | Tema principal | Tiempo sugerido | También responde |
|---|---|---:|---|
| **Luis Enrique Elio Marin** | Visión general, arquitectura KMP/Clean, Koin, integración Android/iOS, cierre | 3–4 min | Estructura de carpetas, `expect/actual`, arranque, decisiones |
| **Marcos Rosas Callau** | UI Compose/Material 3, Master-Detail, estados de pantalla, buscador/filtros, demo | 3–4 min | Componentes, `LazyColumn`, `FlowRow`, `collectAsStateWithLifecycle` |
| **Danna Jimenez** | SQLDelight, repositorios, `Flow`, Ktor/serialization, pruebas | 3–4 min | `.sq`, consultas, mapeo, `MockEngine`, `JdbcSqliteDriver` |

> Todos deben poder responder cualquier pregunta, aunque su compañero sea el “dueño” del tema. Practicar preguntas cruzadas.

---

## 9. Preguntas probables y respuestas

### Sobre KMP / Compose

**1. ¿Qué es Kotlin Multiplatform?**
Es una tecnología de JetBrains que permite compartir código Kotlin entre plataformas (Android, iOS, JVM, etc.). En este proyecto se comparte el dominio, los datos, la DI y la UI.

**2. ¿Qué diferencia hay entre KMP y Compose Multiplatform?**
KMP comparte lógica; Compose Multiplatform comparte además la interfaz. Aquí usamos ambos: una sola `@Composable` se ejecuta en Android y en iOS.

**3. ¿Cómo corre la misma UI en iOS?**
`MainViewController()` en `iosMain` envuelve `App()` con `ComposeUIViewController`; `ContentView.swift` lo muestra dentro de SwiftUI.

**4. ¿Qué es `expect/actual` y dónde se usa?**
Es el mecanismo de KMP para declarar un contrato común y darle implementación por plataforma. Se usa en `DriverFactory` (Android: `AndroidSqliteDriver`; iOS: `NativeSqliteDriver`) y en `platformModule`.

**5. ¿Por qué no usaron SwiftUI o XML?**
Porque el objetivo del curso es UI 100 % compartida y evitar duplicar pantallas y lógica. SwiftUI/XML habría duplicado el trabajo.

**6. ¿Hay código Android en `commonMain`?**
No. `commonMain` no importa `android.*` ni `java.*`; solo Kotlin, Compose, Ktor, SQLDelight y Koin multiplataforma. Lo específico está en `androidMain`/`iosMain`.

### Sobre SQLDelight

**7. ¿Qué es SQLDelight y por qué lo eligieron?**
Es una librería que genera código Kotlin type-safe a partir de archivos `.sq` (SQL real). Es multiplataforma, a diferencia de Room, y permite consultas reactivas como `Flow`.

**8. ¿Cómo se crea la base?**
El esquema está en `Hearing.sq`; en Android `AndroidSqliteDriver(AudienciasDatabase.Schema, context, "audiencias.db")`, en iOS `NativeSqliteDriver(...)`. El `INSERT` inicial carga 6 audiencias al crear la base.

**9. ¿Qué pasa si cambio el esquema en producción?**
SQLDelight soporta versiones y migraciones (`Schema.migrate`). Hoy es la versión 1; una mejora sería agregar migraciones al cambiar columnas.

**10. ¿Por qué `dateTime` es texto?**
Porque el formato ISO-8601 (`2026-12-10T09:30`) se ordena cronológicamente como texto en SQLite y evita dependencias de fechas en común. La capa de presentación lo muestra como `10/12/2026 09:30`.

**11. ¿Cómo se mantiene actualizada la lista?**
`queries.searchHearings(...).asFlow().mapToList(Dispatchers.IO)` emite una nueva lista cada vez que cambia la tabla; el ViewModel la convierte en estado y Compose la observa.

**12. ¿Qué hace `mapToList(Dispatchers.IO)`?**
Convierte el `Query` de SQLDelight en un `Flow<List<Entity>>` y ejecuta la consulta en el dispatcher de E/S para no bloquear la UI.

**13. ¿Por qué el buscador usa `LIKE`?**
Porque permite coincidencias parciales en código, juzgado y sala. SQLite ignora mayúsculas en ASCII; para Unicode completo se podría normalizar en Kotlin.

### Sobre Ktor / clima

**14. ¿Cómo consumen la API?**
`WeatherApi` hace `GET` a `https://api.open-meteo.com/v1/forecast` con latitud/longitud y `current_weather=true`; Ktor negocia JSON y `kotlinx.serialization` lo convierte en `OpenMeteoResponse`. Luego se mapea a `Weather`.

**15. ¿Qué pasa si no hay internet?**
La agenda local sigue disponible. La tarjeta de clima muestra “Clima no disponible” y un botón “Reintentar”. No se bloquea la pantalla principal.

**16. ¿Por qué el clima no está en el mismo ViewModel que la lista?**
Para aislar fallos y responsabilidades: un error de red no debe afectar la agenda. Cada tarjeta tiene su propio estado y ciclo de vida.

**17. ¿Qué es `ignoreUnknownKeys`?**
Una opción de `Json` que ignora campos que la API agregue y el DTO no declare; evita que la app falle ante cambios menores del servicio.

**18. ¿Por qué hay `HttpTimeout`?**
Para no dejar una petición colgada indefinidamente; si la API no responde en 10 s, se muestra el error y se puede reintentar.

**19. ¿Se puede cambiar la ciudad?**
Hoy las coordenadas están en `KtorWeatherRepository` (Trinidad). La consigna permite una ciudad; como mejora se puede agregar un selector y pasar latitud/longitud como parámetros.

### Sobre Koin / arquitectura

**20. ¿Cómo funciona Koin?**
Es un contenedor de DI: se declaran módulos con `single`, `singleOf` y `viewModelOf`; al arrancar, `startKoin` construye el grafo y resuelve dependencias por tipo.

**21. ¿Dónde se inicializa Koin?**
Android: `AudienciasApplication`. iOS: `iOSApp.swift` con `KoinKt.doInitKoin(configuration: nil)`.

**22. ¿Cómo llega el ViewModel a Compose?**
Con `koinViewModel()` en `HearingListScreen` y `WeatherCard`; Koin crea y conserva el ViewModel ligado al ciclo de vida.

**23. ¿Qué es `stateIn(WhileSubscribed(5000))`?**
Mantiene el `StateFlow` activo mientras haya suscriptores y hasta 5 s después de que el último se vaya; así se comparte el estado y se evitan recálculos innecesarios.

**24. ¿Qué hace `flatMapLatest`?**
Cancela el flujo anterior cuando llega un nuevo valor (nueva búsqueda/filtro) y se suscribe al nuevo. Evita mostrar resultados obsoletos.

**25. ¿Por qué el ViewModel usa `mutableStateOf` para query/filtro?**
Para que el `TextField` y los chips actualicen el estado de forma sincrónica y el cursor no salte; luego `snapshotFlow` lo convierte en flujo para la consulta.

**26. ¿Dónde está la lógica de negocio?**
En el dominio y los repositorios (filtrado, mapeo, contrato). El ViewModel orquesta estado; la pantalla solo dibuja y reporta eventos.

### Sobre pantallas / UX

**27. ¿Qué estados de UI manejan?**
Lista: `Loading`, `Success`, `Empty`, `Error`. Clima: `Loading`, `Success`, `Error`. Están modelados con `sealed interface` y `data object`/`data class`.

**28. ¿Por qué no usaron Navigation Compose?**
Para dos pantallas, un estado `selectedHearing` es suficiente y reduce dependencias. Es un tradeoff: no integra el botón Atrás del sistema; se puede migrar a Navigation Compose.

**29. ¿Hay formulario para crear/editar audiencias?**
La consigna lo marca como opcional. El repositorio ya expone `insertHearing` y `deleteHearing` (y están probados), pero la UI de formulario no está implementada; es la siguiente mejora natural.

**30. ¿Cómo se adapta a pantallas pequeñas?**
`safeDrawingPadding`, `LazyColumn`, `FlowRow` para los chips y `verticalScroll` en el detalle; no hay tamaños fijos que desborden.

### Sobre pruebas y entrega

**31. ¿Qué pruebas tienen?**
13: 9 de SQLDelight con `JdbcSqliteDriver.IN_MEMORY` (semilla, búsqueda por código/juzgado, filtro, combinación, insert, reemplazo, delete), 2 de Ktor con `MockEngine` (parseo y código desconocido) y 2 de formato de fecha.

**32. ¿Por qué prueban con base en memoria?**
Cada prueba parte de una base limpia y rápida, sin depender del dispositivo ni de archivos; el esquema y las consultas reales se ejecutan igual.

**33. ¿Cómo compilan el APK?**
`.\gradlew.bat :androidApp:assembleDebug`; el APK queda en `androidApp/build/outputs/apk/debug/`.

**34. ¿Cómo ejecutan las pruebas?**
`.\gradlew.bat :shared:testAndroidHostTest` (o el botón de Gradle en Android Studio).

---

## 10. Debilidades reales y cómo presentarlas

No hace falta esconderlas; presentarlas como decisiones y próximos pasos transmite madurez.

| Limitación | Cómo responder |
|---|---|
| Sin CRUD visual | “La consigna lo deja como opcional. El repositorio ya soporta insertar/eliminar y está probado; el formulario es la siguiente iteración.” |
| Sin botón Atrás del sistema en detalle | “El detalle tiene su acción ‘Volver’. Para producción migraríamos a Navigation Compose o un `BackHandler`.” |
| Ciudad del clima fija | “La consigna pide una ciudad; Trinidad está fija. Un selector de ciudad es una extensión simple.” |
| `status` como `String` | “Funciona y está centralizado en `HearingStatus`; un `enum` daría más seguridad de tipos.” |
| Sin migraciones de BD | “Hoy es la versión 1 del esquema; SQLDelight soporta migraciones cuando evolucione.” |
| Mensaje de error del clima técnico | “Se muestra el mensaje de la excepción; lo ideal es traducirlo a un texto amigable.” |

---

## 11. Checklist antes de la defensa

- [ ] `.\gradlew.bat :androidApp:assembleDebug` termina en **BUILD SUCCESSFUL**.
- [ ] `.\gradlew.bat :shared:testAndroidHostTest` termina en **BUILD SUCCESSFUL** (13 pruebas).
- [ ] APK instalado en el emulador/dispositivo y app abierta una vez.
- [ ] Modo avión probado (clima con error, agenda funciona) y luego desactivado.
- [ ] Borrar datos de la app si se quiere demostrar la carga inicial de 6 audiencias.
- [ ] README con nombres completos, distrito, API, comandos y estado.
- [ ] Repositorio en GitHub con el código actualizado (sin `local.properties`, sin credenciales).
- [ ] PDF de entrega con los dos enlaces: repositorio + video.
- [ ] Video de 8–12 min, todos los integrantes presentes, audio claro.
- [ ] Ensayo cronometrado al menos una vez.
- [ ] Cargadores, cable USB y backup del APK/video en el equipo.

### Comandos útiles

```bash
# Compilar APK
.\gradlew.bat :androidApp:assembleDebug

# Ejecutar pruebas
.\gradlew.bat :shared:testAndroidHostTest

# Ver reporte de pruebas
start shared\build\reports\tests\testAndroidHostTest\index.html
```

---

## 12. Plan B

- **No hay internet en la defensa:** la agenda funciona; el clima mostrará error. Tener capturas de respaldo y explicar el manejo de errores. Las imágenes de `docs/screenshots/` son anteriores al cambio a Trinidad: regenerarlas antes de usarlas en la defensa.
- **El emulador falla:** tener el APK en un dispositivo físico o un video grabado de respaldo.
- **No hay Mac para iOS:** mostrar `MainViewController.kt`, `iOSApp.swift` y explicar que la UI es la misma; el APK demuestra Android.
- **Pregunta que no saben:** “Ese detalle no lo profundizamos; lo revisamos y lo respondemos con el código” — y volver al archivo. Nunca inventar.

---

## 13. Plantilla para el PDF de entrega

```text
Proyecto Final Integrador — Opción 1: Audiencias Móvil KMP
Curso CFP-400 — Desarrollo de Aplicaciones Móviles

Integrantes:
- Luis Enrique Elio Marin — Distrito: Beni
- Marcos Rosas Callau — Distrito: Beni
- Danna Jimenez — Distrito: Tarija

Repositorio GitHub: [URL]
Video de sustentación: [URL]

API pública utilizada: Open-Meteo
Endpoint: https://api.open-meteo.com/v1/forecast?latitude=-14.83&longitude=-64.9&current_weather=true
```

> Verificar que el repositorio sea público (o accesible para el docente) y que el video no sea privado.

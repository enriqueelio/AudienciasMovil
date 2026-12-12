# Guion del video de sustentación — Audiencias Móvil

> **Duración objetivo: 10 a 11 minutos** (la consigna pide 8–12 min).
> Formato: grabación de pantalla + cámara opcional al inicio y cierre.
> Todos los integrantes deben aparecer y explicar su aporte.

**Integrantes:**

| Integrante | Rol en el video | Tiempo aproximado |
|---|---|---:|
| **Luis Enrique Elio Marin** | Introducción, objetivo, arquitectura, Koin, cierre | 4:00 |
| **Marcos Rosas Callau** | Demo funcional, detalle, clima, Ktor | 3:15 |
| **Danna Jimenez** | SQLDelight, repositorios, pruebas | 2:15 |

---

## 1. Antes de grabar (checklist técnico)

- [ ] Emulador **Pixel 7/8** encendido, app instalada y abierta una vez.
- [ ] Resolución de grabación **1920×1080** (o 1080p vertical si el curso lo pide).
- [ ] Micrófono probado; grabar 10 segundos y escuchar.
- [ ] Notificaciones de Windows/Android **desactivadas** (modo No molestar).
- [ ] Cerrar correo, WhatsApp Web, Moodle y pestañas personales.
- [ ] Android Studio abierto con el proyecto y las fuentes legibles (zoom ~130 %).
- [ ] Terminal abierta en `C:\Users\user\Documents\kotlin\AudienciasMovil`.
- [ ] README y repositorio de GitHub abiertos en pestañas limpias.
- [ ] Ejecutar antes (para que no tarde en cámara):
  - `.\gradlew.bat :androidApp:assembleDebug`
  - `.\gradlew.bat :shared:testAndroidHostTest`
- [ ] Tener a mano el APK y una grabación de respaldo de la demo.
- [ ] **No mostrar** credenciales, `local.properties` ni datos personales.

**Consejo:** graben por escenas y únanlas. Si se equivocan, repitan solo esa escena; no reinicien todo.

---

## 2. Escena por escena

### ESCENA 1 — Presentación (0:00 – 0:35)

**Visual:** cámara con los tres (o pantalla con tarjeta de título y nombres). Luego transición a la app.

**En pantalla:**
> Audiencias Móvil · Proyecto Final CFP-400 · Opción 1
> Luis Enrique Elio Marin · Marcos Rosas Callau · Danna Jimenez

**Narración:**

> **Luis:** “Buenos días. Somos Luis Enrique Elio Marin…”
>
> **Marcos:** “…Marcos Rosas Callau…”
>
> **Danna:** “…y Danna Jimenez.”
>
> **Luis:** “Y este es nuestro Proyecto Final Integrador: **Audiencias Móvil**, una aplicación Android e iOS desarrollada con Kotlin Multiplatform y Compose Multiplatform.”

---

### ESCENA 2 — Problema y objetivo (0:35 – 1:20)

**Visual:** pantalla principal de la app, con la lista y la tarjeta de clima.

**Narración (Luis):**

> “En el ámbito judicial, consultar la agenda de audiencias suele implicar revisar listas, buscar un código o un juzgado y confirmar la sala. Nuestro objetivo fue resolver ese flujo en una app móvil: consultar, buscar, filtrar y ver el detalle de cada audiencia.
>
> Además, la consigna pedía dos cosas: **persistencia local** para que la agenda funcione sin internet, y un **bloque de clima en vivo** desde una API pública. Usamos Open-Meteo, que es gratuita y no requiere clave.
>
> Toda la interfaz y la lógica están compartidas en el módulo `commonMain`: una sola implementación para Android e iOS.”

---

### ESCENA 3 — Demo: lista, búsqueda, filtros y estado vacío (1:20 – 2:50)

**Visual:** emulador. Hacer las acciones despacio y señalar con el cursor.

**Narración (Marcos):**

> “Esta es la pantalla principal. Arriba tenemos el clima actual de Trinidad y debajo la agenda con seis audiencias de ejemplo, cargadas desde la base local.
>
> Cada tarjeta muestra el código de la audiencia, el juzgado, la fecha y hora, la sala y un indicador de estado con color: azul para Programada, naranja para En Curso, verde para Finalizada y rojo para Suspendida.
>
> Vamos a buscar `trinidad`… *(escribir)* …y la lista se actualiza automáticamente. La búsqueda revisa código, juzgado y sala. No hay un botón de buscar: la consulta se ejecuta de forma reactiva.
>
> Ahora combino con el filtro `Programada`… *(tocar)* …y quedan solo las audiencias programadas de Trinidad. La búsqueda y el filtro se combinan en la misma consulta SQL.
>
> Si escribo algo que no existe, por ejemplo `zzz`… *(escribir)* …aparece el estado **Sin resultados**, con el botón ‘Restablecer filtros’. Lo toco y volvemos a la lista completa.
>
> Los chips también funcionan solos: si elijo `Finalizada`, veo únicamente las audiencias finalizadas.”

**Puntos que debe mencionar sí o sí:**
- La lista viene de SQLite, no de un arreglo en memoria.
- La búsqueda es reactiva (no hay botón).
- Los estados tienen color.
- El estado vacío permite restablecer.

---

### ESCENA 4 — Detalle y clima (2:50 – 3:50)

**Visual:** abrir una audiencia; luego volver y señalar la tarjeta de clima.

**Narración (Marcos):**

> “Al tocar una audiencia entramos al detalle, en un patrón Master-Detail. Vemos el código, el juzgado, la fecha y hora, la sala o enlace, el estado y el identificador interno. El botón ‘Volver a la lista’ nos regresa.
>
> La tarjeta de clima se actualiza al abrir la pantalla. Muestra temperatura, ciudad, descripción y velocidad del viento. Open-Meteo devuelve un código meteorológico y nosotros lo traducimos a texto: por ejemplo, el código 3 es ‘Nublado’.
>
> Si la API falla, la tarjeta muestra ‘Clima no disponible’ y un botón ‘Reintentar’, pero **la agenda local sigue funcionando**. Ese aislamiento es intencional: un problema de red no debe tumbar la consulta de audiencias.”

**Opcional (solo si el tiempo alcanza):** activar modo avión, tocar “Reintentar”, mostrar el error, desactivar y reintentar.

---

### ESCENA 5 — Arquitectura (3:50 – 5:20)

**Visual:** Android Studio con el árbol de `shared/src/commonMain/kotlin/com/audiencias/movil/`. Ir abriendo carpetas mientras se habla.

**Narración (Luis):**

> “La arquitectura sigue Clean Architecture y está dividida en cuatro capas dentro de `commonMain`.
>
> **Domain:** contiene los modelos inmutables, como `Hearing` y `Weather`, y los contratos de repositorio. No depende de Compose, de SQLite ni de Ktor.
>
> **Data:** contiene las implementaciones. `SqlDelightHearingRepository` accede a SQLite; `KtorWeatherRepository` consume Open-Meteo; `DriverFactory` es un `expect/actual` que crea el driver nativo en Android o iOS.
>
> **DI:** los módulos de Koin. `platformModule`, `databaseModule`, `repositoryModule`, `networkModule` y `appModule` construyen el grafo de dependencias.
>
> **Presentation:** las pantallas Compose, los componentes y los ViewModels con `StateFlow`.
>
> El flujo es siempre el mismo: la pantalla observa el estado del ViewModel; el ViewModel pide datos al repositorio; el repositorio decide si vienen de SQLite o de la red; y el resultado vuelve como estado inmutable a la UI.
>
> Android arranca en `MainActivity` y iOS en `MainViewController`, pero ambos renderizan el mismo `App()` compartido. Eso es lo que nos permite tener una sola interfaz para las dos plataformas.”

**Archivos para mostrar (abrir solo estos):**
- `domain/model/Hearing.kt`
- `domain/repository/HearingRepository.kt`
- `presentation/App.kt`
- `data/local/DriverFactory.kt`

---

### ESCENA 6 — Ktor y clima en código (5:20 – 6:10)

**Visual:** `data/remote/WeatherApi.kt` y `data/repository/KtorWeatherRepository.kt`.

**Narración (Marcos):**

> “La capa de red usa Ktor Client con `ContentNegotiation` y `kotlinx.serialization`. `WeatherApi` hace un `GET` al endpoint de Open-Meteo con latitud y longitud de Trinidad y `current_weather=true`.
>
> La respuesta se deserializa en un DTO, `OpenMeteoResponse`, y luego se mapea al modelo de dominio `Weather`. Así la UI nunca depende del formato externo de la API.
>
> Configuramos `ignoreUnknownKeys` para tolerar campos nuevos y un timeout de diez segundos para no dejar peticiones colgadas. El motor HTTP es OkHttp en Android y Darwin en iOS, pero el código de la API es el mismo.”

---

### ESCENA 7 — SQLDelight y reactividad (6:10 – 7:30)

**Visual:** `shared/src/commonMain/sqldelight/.../Hearing.sq` y `SqlDelightHearingRepository.kt`.

**Narración (Danna):**

> “La persistencia local usa SQLDelight. El esquema está en el archivo `Hearing.sq`: una tabla `HearingEntity` con id, código, juzgado, fecha y hora, sala y estado. El id es la clave primaria.
>
> El archivo también define las consultas: `selectAll`, `selectById`, `searchHearings`, `insertHearing` y `deleteHearing`. SQLDelight genera código Kotlin type-safe a partir de ese SQL; no escribimos strings de consultas a mano.
>
> La consulta de búsqueda usa `LIKE` sobre código, juzgado y sala, y aplica el estado solo si no es nulo. El estado `Todas` se traduce a nulo para no filtrar.
>
> En el repositorio, `asFlow().mapToList(Dispatchers.IO)` convierte la consulta en un flujo reactivo: cada vez que cambia la tabla, la UI recibe una nueva lista. Por eso el buscador y los filtros no necesitan recargar manualmente.
>
> También incluimos seis audiencias iniciales en el `INSERT` del archivo `.sq`, para que la app abra con datos demostrables. En un entorno real esos datos vendrían de un servidor.”

---

### ESCENA 8 — Koin e inyección (7:30 – 8:20)

**Visual:** `di/Koin.kt`, `di/RepositoryModule.kt`, `di/AppModule.kt`.

**Narración (Luis):**

> “Koin es nuestro contenedor de inyección de dependencias. En `Koin.kt` registramos cinco módulos: plataforma, base de datos, repositorios, red y presentación.
>
> `single` crea una sola instancia de la base y del cliente HTTP. `singleOf(::SqlDelightHearingRepository) { bind<HearingRepository>() }` asocia la implementación con el contrato del dominio. `viewModelOf` registra los ViewModels.
>
> En Android, Koin se inicia en `AudienciasApplication` con el contexto; en iOS, en `iOSApp.swift`. Las pantallas reciben el ViewModel con `koinViewModel()`, sin construir dependencias a mano.
>
> Esto nos da dos beneficios: desacoplamiento y testabilidad. Si mañana cambiamos SQLDelight por otra fuente, solo cambia el módulo de repositorio, no la UI.”

---

### ESCENA 9 — Pruebas y compilación (8:20 – 9:10)

**Visual:** terminal. Mostrar preferentemente la salida ya ejecutada o el reporte HTML.

**Narración (Danna):**

> “El proyecto tiene trece pruebas automatizadas. Nueve prueban el repositorio SQLDelight con una base SQLite en memoria: datos iniciales, búsqueda por código, búsqueda por juzgado, filtro por estado, combinación de búsqueda y filtro, inserción, reemplazo y eliminación.
>
> Dos pruebas usan `MockEngine` de Ktor para verificar el parseo del clima y la traducción de códigos desconocidos. Y dos pruebas cubren el formato de fecha.
>
> Para ejecutarlas usamos `.\gradlew.bat :shared:testAndroidHostTest`… *(mostrar BUILD SUCCESSFUL)* …y para generar el APK, `.\gradlew.bat :androidApp:assembleDebug`.
>
> Con esto demostramos que la lógica de datos y red funciona sin depender del emulador.”

**Tip:** si la terminal tarda, tener el video ya grabado de esta parte o mostrar el reporte HTML.

---

### ESCENA 10 — Cierre (9:10 – 10:10)

**Visual:** app en la pantalla principal; luego cámara con los tres (opcional) o tarjeta final con repo/video.

**Narración:**

> **Luis:** “Como equipo, dividimos el trabajo así: yo me encargué de la arquitectura, la inyección de dependencias y la integración Android/iOS…”
>
> **Marcos:** “…yo de la interfaz en Compose, la demo y la capa de clima con Ktor…”
>
> **Danna:** “…y yo de la persistencia con SQLDelight, los repositorios reactivos y las pruebas.”
>
> **Luis:** “Como mejoras futuras tenemos: el formulario para crear y editar audiencias, un selector de ciudad para el clima, migraciones de base de datos y navegación con soporte del botón Atrás del sistema.
>
> El repositorio y el video están enlazados en el README y en el PDF de entrega. Muchas gracias.”

**En pantalla final:**
> Repositorio: github.com/…
> Video: …
> Gracias.

---

## 3. Tomas de apoyo (grabar aparte y editar)

1. **Pantalla principal** con clima cargado.
2. **Búsqueda `trinidad`** y filtro `Programada`.
3. **Estado vacío** con `zzz` y “Restablecer filtros”.
4. **Detalle** de `AUD-2026-BEN-018`.
5. **Árbol de carpetas** `commonMain` (domain, data, di, presentation).
6. **`Hearing.sq`** con la tabla y las consultas.
7. **Terminal** con `BUILD SUCCESSFUL` de pruebas y APK.
8. **README** con nombres, API y comandos.

---

## 4. Descripción para YouTube / Drive

```text
Audiencias Móvil — Proyecto Final CFP-400 (Opción 1)
Aplicación Android + iOS con Kotlin Multiplatform y Compose Multiplatform.

Integrantes:
- Luis Enrique Elio Marin
- Marcos Rosas Callau
- Danna Jimenez

Stack: Kotlin Multiplatform, Compose Multiplatform, Material 3, SQLDelight,
Ktor Client, kotlinx.serialization y Koin.
API pública: Open-Meteo.

Capítulos:
0:00 Presentación
0:35 Problema y objetivo
1:20 Demo: lista, búsqueda y filtros
2:50 Detalle y clima
3:50 Arquitectura KMP
5:20 Ktor y API de clima
6:10 SQLDelight y reactividad
7:30 Koin e inyección de dependencias
8:20 Pruebas y compilación
9:10 Cierre

Repositorio: [URL]
```

---

## 5. Versión corta (si deben ajustarse a 8 minutos)

Mantener: intro (0:30), demo (1:30), arquitectura (1:00), SQLDelight (1:10), Ktor (0:40), pruebas (0:40), cierre (0:40). Recortar:
- La explicación detallada de Koin (dejarla en una frase).
- La demo del modo avión.
- Los detalles de versiones del stack.

**Nunca recortar:** la demo funcionando, la explicación de SQLDelight, la explicación de Ktor y la participación de los tres.

---

## 6. Errores que hay que evitar

- Leer el código línea por línea: explicar **qué hace y por qué**.
- Decir “esto lo hizo mi compañero” sin poder explicar el tema.
- Mostrar el escritorio con archivos personales o credenciales.
- Grabar con notificaciones o sin probar el audio.
- Pasar de 12 minutos: la consigna da un rango y el docente lo controla.
- Inventar respuestas: si no saben, decir “lo revisamos en el código” y volver al archivo.

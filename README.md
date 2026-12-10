# Audiencias Móvil

Aplicación multiplataforma (**Android + iOS**) desarrollada con **Kotlin Multiplatform**
y **Compose Multiplatform** para consultar, filtrar y dar seguimiento local a la agenda
de audiencias judiciales, con un bloque informativo del clima en vivo.

> Proyecto final — Curso de Formación Continua CFP-400: Desarrollo de Aplicaciones Móviles
> Universidad Católica Boliviana “San Pablo” (Sede Cochabamba) • Consejo de la Magistratura

## Integrantes

| Nombre completo | Distrito |
| --- | --- |
| _Completar_ | _Completar_ |
| _Completar_ | _Completar_ |
| _Completar_ | _Completar_ |

## API pública utilizada

[Open-Meteo](https://open-meteo.com/) — clima actual, gratuita y sin API key.
Endpoint: `https://api.open-meteo.com/v1/forecast?latitude=-17.39&longitude=-66.16&current_weather=true`

## Stack técnico

- **Kotlin Multiplatform** + **Compose Multiplatform** (UI compartida)
- **Material 3**
- **SQLDelight** (persistencia local SQLite)
- **Koin** (inyección de dependencias)
- **Ktor Client** + **kotlinx.serialization** (consumo de la API de clima)

## Arquitectura

```
shared/src/commonMain/kotlin/com/audiencias/movil/
├─ domain/        modelos y contratos de repositorio
├─ data/          implementaciones (SQLDelight, Ktor)
├─ di/            módulos de Koin e initKoin()
└─ presentation/  pantallas Compose y ViewModels
```

## Requisitos

- JDK 17 o superior
- Android Studio (incluye el SDK de Android)
- Xcode 15+ para compilar la app iOS (solo macOS)

## Ejecución

### Android

```bash
./gradlew :androidApp:assembleDebug
```

O abre el proyecto en Android Studio y ejecuta la configuración `androidApp`.

### iOS

```bash
open iosApp/iosApp.xcodeproj
```

Ejecuta desde Xcode en un simulador o dispositivo.

## Pruebas

```bash
./gradlew :shared:testAndroidHostTest
```

## Estado del proyecto

- [x] Fase 0 — Esqueleto KMP (Android + iOS) que compila
- [x] Fase 1 — Dominio de audiencias + SQLDelight + Koin
- [x] Fase 2 — Clima con Ktor (Open-Meteo)
- [x] Fase 3 — Lista, filtros y detalle (Master-Detail)
- [ ] Fase 4 — Pruebas y pulido
- [ ] Fase 5 — README final y video de sustentación

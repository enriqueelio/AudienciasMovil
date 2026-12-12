# Audiencias Móvil

Aplicación multiplataforma (**Android + iOS**) desarrollada con **Kotlin Multiplatform**
y **Compose Multiplatform** para consultar, filtrar y dar seguimiento local a la agenda
de audiencias judiciales, con un bloque informativo del clima en vivo.

> Proyecto final — Curso de Formación Continua CFP-400: Desarrollo de Aplicaciones Móviles
> Universidad Católica Boliviana “San Pablo” (Sede Cochabamba) • Consejo de la Magistratura

## Integrantes

| Nombre completo | Distrito |
| --- | --- |
| Luis Enrique Elio Marin | Beni |
| Marcos Rosas Callau | Beni |
| Danna Jimenez | Tarija |

## API pública utilizada

[Open-Meteo](https://open-meteo.com/) — clima actual, gratuita y sin API key.
Endpoint: `https://api.open-meteo.com/v1/forecast?latitude=-14.83&longitude=-64.9&current_weather=true` (Trinidad, Beni)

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

## Documentación de entrega

- [Guía de defensa](docs/GUIA-DEFENSA.md) — arquitectura, flujos, demo y preguntas probables.
- [Guion del video](docs/GUION-VIDEO.md) — reparto por integrante y narración escena por escena.
- [Documento de entrega (PDF)](docs/Entrega-Proyecto-Final-Audiencias-Movil.pdf) — portada, enlaces y evidencia de la rúbrica.
- [Resumen de defensa (PDF, 1 página)](docs/Resumen-Defensa-Una-Pagina.pdf) — hoja imprimible con demo, reparto y respuestas clave.

## Estado del proyecto

- [x] Fase 0 — Esqueleto KMP (Android + iOS) que compila
- [x] Fase 1 — Dominio de audiencias + SQLDelight + Koin
- [x] Fase 2 — Clima con Ktor (Open-Meteo)
- [x] Fase 3 — Lista, filtros y detalle (Master-Detail)
- [x] Fase 4 — Pruebas y pulido
- [ ] Fase 5 — Video de sustentación (README final listo)
